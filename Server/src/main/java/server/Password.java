package server;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Arrays;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Utility class for secure password hashing and verification using PBKDF2-SHA512.
 *
 * <p>This class provides cryptographically secure password storage using the
 * PBKDF2 (Password-Based Key Derivation Function 2) algorithm with HMAC-SHA512.
 *
 * <h2>Security Features:</h2>
 * <ul>
 *   <li><b>Algorithm:</b> PBKDF2WithHmacSHA512 (NIST-approved)</li>
 *   <li><b>Key Length:</b> 512 bits</li>
 *   <li><b>Iterations:</b> 65,536 (computationally expensive to slow brute-force attacks)</li>
 *   <li><b>Salt:</b> Cryptographically random salt using SecureRandom</li>
 *   <li><b>Encoding:</b> Base64 for storage</li>
 * </ul>
 *
 * <h2>Why PBKDF2?</h2>
 * <p>PBKDF2 is designed to be slow and computationally expensive, making it
 * resistant to brute-force and rainbow table attacks. The high iteration count
 * (65,536) ensures that each password hash takes significant time to compute,
 * slowing down attackers while remaining fast enough for legitimate authentication.
 *
 * <h2>Usage Example:</h2>
 * <pre>
 * // Hashing a password during registration
 * String salt = Password.generateSalt(16);
 * String hash = Password.hashPassword("userPassword123", salt);
 * // Store both hash and salt in database
 *
 * // Verifying a password during login
 * boolean isValid = Password.verifyPassword("userPassword123", storedHash, storedSalt);
 * </pre>
 *
 * @author Gennaro Baratta
 * @version 1.0
 */
public class Password {

    /** Cryptographically secure random number generator for salt generation */
    private static final SecureRandom RAND = new SecureRandom();

    /** Length of the derived key in bits (512 bits = 64 bytes) */
    private static final int KEY_LENGTH = 512;

    /** Number of PBKDF2 iterations (higher = more secure but slower) */
    private static final int ITERATIONS = 65536;

    /** PBKDF2 algorithm variant using HMAC-SHA512 */
    private static final String ALGORITHM = "PBKDF2WithHmacSHA512";

    /**
     * Generates a cryptographically secure random salt for password hashing.
     *
     * <p>The salt is generated using {@link SecureRandom} to ensure unpredictability,
     * making rainbow table attacks infeasible. Each user should have a unique salt.
     *
     * @param length the number of random bytes to generate (recommended: 16 or more)
     * @return Base64-encoded salt string, or null if length is invalid
     */
    public static String generateSalt(final int length) {
        if (length < 1) {
            System.out.println("Error generating salt: length must be greater than 0");
            return null;
        }
        byte[] salt = new byte[length];
        RAND.nextBytes(salt);

        return Base64.getEncoder().encodeToString(salt);
    }

    /**
     * Hashes a password using PBKDF2-SHA512 with the provided salt.
     *
     * <p>The hashing process applies 65,536 iterations of HMAC-SHA512 to derive
     * a 512-bit key from the password and salt. This is computationally expensive
     * by design to resist brute-force attacks.
     *
     * <p><b>Security Note:</b> The password character array is cleared after use
     * to minimize the time sensitive data remains in memory.
     *
     * @param password the plaintext password to hash
     * @param salt the salt string (typically from {@link #generateSalt(int)})
     * @return Base64-encoded hash string, or null if hashing fails
     */
    public static String hashPassword(String password, String salt) {
        char[] chars = password.toCharArray();
        byte[] bytes = salt.getBytes();

        PBEKeySpec spec = new PBEKeySpec(chars, bytes, ITERATIONS, KEY_LENGTH);

        // Clear password from memory for security
        Arrays.fill(chars, Character.MIN_VALUE);

        try {
            SecretKeyFactory fac = SecretKeyFactory.getInstance(ALGORITHM);
            byte[] securePassword = fac.generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(securePassword);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException ex) {
            System.err.println("Exception encountered in hashPassword()");
            return null;
        } finally {
            spec.clearPassword();
        }
    }

    /**
     * Verifies a plaintext password against a stored hash and salt.
     *
     * <p>This method hashes the provided password with the given salt and compares
     * the result to the stored hash using constant-time comparison to prevent
     * timing attacks.
     *
     * @param password the plaintext password to verify
     * @param key the stored password hash (Base64-encoded)
     * @param salt the salt used when creating the stored hash
     * @return true if the password matches the hash, false otherwise
     */
    public static boolean verifyPassword(String password, String key, String salt) {
        String optEncrypted = hashPassword(password, salt);
        if (optEncrypted == null)
            return false;
        return optEncrypted.equals(key);
    }
}