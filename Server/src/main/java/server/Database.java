package server;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.*;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.nio.channels.SelectionKey;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * Singleton database class managing all user data, active connections, and game state.
 *
 * <p>This class serves as the central data repository for the WordQuizzle server,
 * providing thread-safe access to user information, friend relationships, online users,
 * and active challenges. It uses Jackson for JSON serialization and persistence.
 *
 * <h2>Key Responsibilities:</h2>
 * <ul>
 *   <li>User registration and authentication</li>
 *   <li>User login/logout management</li>
 *   <li>Friend list operations (add, list)</li>
 *   <li>Challenge coordination between users</li>
 *   <li>Score tracking and ranking calculation</li>
 *   <li>Data persistence to JSON files</li>
 * </ul>
 *
 * <h2>Thread Safety:</h2>
 * <p>Uses {@link ConcurrentHashMap} for thread-safe access to user data and online users.
 * All public methods are designed to be safely called from multiple threads.
 *
 * <h2>Persistence:</h2>
 * <p>User data is persisted to individual JSON files in the {@code ./users/} directory
 * and merged into a single {@code users.json} file for efficient loading.
 *
 * @see User
 * @see Challenge
 * @see Connection
 * @author Gennaro Baratta
 * @version 1.0
 */
final public class Database {
    /** Number of words per challenge */
    final int K = 4;

    /** Starting UDP port for challenge notifications (ephemeral port range: 49152-65535) */
    private final AtomicInteger UDPport = new AtomicInteger(49152);

    /** Thread-safe map of all registered users (username → User) */
    private ConcurrentHashMap<String, User> users = null;

    /** Thread-safe map of currently online users (username → Connection) */
    private final ConcurrentHashMap<String, Connection> onlineUsers = new ConcurrentHashMap<>();

    /** Jackson ObjectMapper for JSON serialization/deserialization */
    private ObjectMapper objectMapper = null;

    /** Dictionary containing Italian words for challenges */
    private final Dictionary dictionary = new Dictionary();

    private void merge() throws IOException {
        PrintWriter pw;
        try {
            pw = new PrintWriter("./users.json");
        } catch (FileNotFoundException e1) {
            // TODO Auto-generated catch block
            e1.printStackTrace();
            return;
        }
        final File folder = new File("./users");
        String[] fileNames = folder.list();
        pw.println("{");
        int i;
        if (fileNames != null && fileNames.length > 0) {
            for (i = 0; i < fileNames.length - 1; i++) {
                File f = new File(folder, fileNames[i]);
                BufferedReader br;
                try {
                    br = new BufferedReader(new FileReader(f));
                } catch (FileNotFoundException e) {
                    e.printStackTrace();
                    break;
                }
                String line = br.readLine();
                while (line != null) {
                    pw.println(line);
                    line = br.readLine();
                }
                pw.println(",");
                br.close();
            }

            File f = new File(folder, fileNames[i]);
            BufferedReader br = null;
            try {
                br = new BufferedReader(new FileReader(f));
            } catch (FileNotFoundException e) {
                e.printStackTrace();
            }
            String line = br != null ? br.readLine() : null;
            while (line != null) {
                pw.println(line);
                line = br.readLine();
                br.close();
            }

        }
        pw.println("}");
        pw.flush();
    }

    private Database() {
        try {
            merge();
            File usersJSON = new File("./users.json");
            objectMapper = new ObjectMapper();
            users = objectMapper.readValue(usersJSON, new TypeReference<>() {
            });
        } catch (IOException e) {
            // TODO Auto-generated catch blockBufferedReader br = null;
            e.printStackTrace();
        }
    }

    /**
     * Singleton holder using the Bill Pugh initialization-on-demand pattern.
     *
     * <p>This approach provides lazy initialization with thread safety and no synchronization overhead.
     * The singleton instance is created only when {@link #getInstance()} is first called.
     */
    private static class SingletonHelper {
        private static final Database database = new Database();
    }

    /**
     * Returns the singleton instance of the Database.
     *
     * <p>Thread-safe lazy initialization using the Bill Pugh singleton pattern.
     *
     * @return the single Database instance
     */
    public static Database getInstance() {
        return SingletonHelper.database;
    }

    boolean isRegistered(String name) {
        return users.containsKey(name);
    }

    boolean register(User user) {
        User alreadyExisting = users.putIfAbsent(user.getUsername(), user);
        if (alreadyExisting == null)
            update(user);
        return alreadyExisting == null;
    }

    /**
     * Authenticates a user and registers their connection if login is successful.
     *
     * <p>This method performs the following checks:
     * <ol>
     *   <li>Verifies the user is registered</li>
     *   <li>Validates the password using PBKDF2-SHA512</li>
     *   <li>Ensures the user is not already logged in</li>
     *   <li>Registers the user's TCP connection and UDP port</li>
     * </ol>
     *
     * @param username the username attempting to login
     * @param password the plaintext password to verify
     * @param key the SelectionKey associated with this client's TCP connection
     * @param port the UDP port on which the client is listening for challenge notifications
     * @return "OK" on successful login, or an error message describing the failure
     */
    public String login(String username, String password, SelectionKey key, Integer port) {
        if (port == null)
            return "Porta mancante";
        if (isRegistered(username)) {
            User user = users.get(username);
            if (Password.verifyPassword(password, user.getHash(), user.getSalt())) {
                if (!onlineUsers.containsKey(username)) {
                    Connection conn = new Connection(key, port);
                    Connection conn2 = onlineUsers.put(username, conn);
                    if (conn2 == null) {
                        return "OK";
                    } else {
                        return "Utente già online";
                    }
                }
                return "Utente già online";
            }
            return "Nome utente o password non corretti";
        }
        return "Utente non registrato";
    }

    public String logout(String username) {
        if (isRegistered(username)) {
            SelectionKey key = onlineUsers.remove(username).getKey();
            users.get(username).getChallenge().stop();
            if (key != null) {
                key.cancel();
                try {
                    key.channel().close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
                return "OK";
            }
            return "Utente non connesso";
        }
        return "Utente non registrato";
    }

    public String getOnlineUser(SelectionKey key) {
        Iterator<String> iterator = onlineUsers.keySet().iterator();
        String username;
        while (iterator.hasNext()) {
            username = iterator.next();
            if (onlineUsers.get(username).getKey().equals(key)) {
                return username;
            }
        }
        return null;
    }

    public String add_friend(String username, String friendname, SelectionKey key2) {
        SelectionKey key = onlineUsers.get(username).getKey();
        if (key != null) {
            if (key.equals(key2)) {
                User friend = users.get(friendname);
                User user = users.get(username);
                if (friend != null) {
                    if (user.addFriend(friendname)) {
                        friend.addFriend(username);
                        update(user);
                        update(friend);
                        return "OK";
                    }
                    return "Amicizia già esistente";
                }
                return "Utente non esistente";
            }
            return "Non autorizzato";
        }
        return "Utente non connesso";
    }

    public void update(User user) {
        FileWriter fw;
        try {
            fw = new FileWriter(new File("./users/" + user.getUsername()));
            fw.write("\"" + user.getUsername() + "\"" + ":");
            fw.append(objectMapper.writeValueAsString(user));
            fw.close();
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

    }

    public String friend_list(String username, SelectionKey key2) {
        SelectionKey key = onlineUsers.get(username).getKey();
        if (key != null) {
            if (key.equals(key2)) {
                User user = users.get(username);
                ObjectMapper objectMapper = new ObjectMapper();
                try {
                    return objectMapper.writeValueAsString(user.getFriends());
                } catch (JsonProcessingException e) {
                    e.printStackTrace();
                }
            }
            return "Non autorizzato";
        }
        return "Utente non connesso";
    }

    public String getScore(String username, SelectionKey key2) {
        SelectionKey key = onlineUsers.get(username).getKey();
        if (key != null) {
            if (key.equals(key2)) {
                User user = users.get(username);
                return String.valueOf(user.getScore());
            }
            return "Non autorizzato";
        }
        return "Utente non connesso";
    }

    public String getRank(String username) {
        User user = users.get(username);
        if (user != null) {
            Set<String> friends = user.getFriends();
            Map<String, Integer> unsorted = new HashMap<>();
            unsorted.put(username, user.getScore());
            for (String friend : friends) {
                unsorted.put(friend, users.get(friend).getScore());
            }
            Map<String, Integer> rank = unsorted.entrySet().stream()
                    .sorted(Collections.reverseOrder(Map.Entry.comparingByValue())).collect(Collectors
                            .toMap(Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e2, LinkedHashMap::new));
            ObjectMapper objectMapper = new ObjectMapper();
            try {
                return objectMapper.writeValueAsString(rank);
            } catch (JsonProcessingException e) {
                e.printStackTrace();
            }
        }
        return "Utente non registrato";
    }

    /**
     * Initiates a challenge between two users if they are friends and both online.
     *
     * <p>This method coordinates the challenge flow:
     * <ol>
     *   <li>Validates both users are online and authorized</li>
     *   <li>Sends UDP challenge request to the opponent</li>
     *   <li>Waits for UDP response (accept/decline) with 15-second timeout</li>
     *   <li>If accepted, sends "STARTED" signal to both users</li>
     *   <li>Initializes Challenge objects for both users with 4 random words</li>
     * </ol>
     *
     * <p>The challenge uses UDP for real-time notifications:
     * <ul>
     *   <li>Server → Opponent: "CHALLENGE [username]"</li>
     *   <li>Opponent → Server: "OK" (accept) or "KO" (decline)</li>
     *   <li>Server → Both: "STARTED"</li>
     * </ul>
     *
     * @param username the user initiating the challenge
     * @param friendname the friend being challenged
     * @param key2 the SelectionKey to verify authorization
     * @return "OK" if challenge accepted, "KO" if declined, or error message
     */
    public String challenge(String username, String friendname, SelectionKey key2) {
        SelectionKey key = onlineUsers.get(username).getKey();
        Connection friendConnection = onlineUsers.get(friendname);
        if (key != null && (friendConnection != null)) {
            User user = users.get(username);
            if (user.getChallenge().isStarted()) {
                return "Sfida in corso";
            }
            if (key.equals(key2) && user.getFriends().contains(friendname)) {
                int port = UDPport.getAndAdd(1);
                String name = "LocalHost";
                byte[] buffer = new byte[100];
                DatagramPacket receivedPacket = new DatagramPacket(buffer, buffer.length);
                try (DatagramSocket server = new DatagramSocket(port)) {
                    server.setSoTimeout(15000);
                    String s = "CHALLENGE " + username;
                    buffer = s.getBytes();
                    DatagramPacket toSend = new DatagramPacket(buffer, buffer.length, InetAddress.getByName(name),
                            friendConnection.getUDPport());
                    server.send(toSend);
                    server.receive(receivedPacket);
                    UDPport.decrementAndGet();
                    byte[] destBuf = new byte[receivedPacket.getLength()];
                    System.arraycopy(receivedPacket.getData(), receivedPacket.getOffset(), destBuf, 0, destBuf.length);
                    String replay = new String(destBuf);
                    if (replay.startsWith("OK")) {
                        String x="STARTED";
                        toSend.setData(x.getBytes());
                        server.send(toSend);
                        List<String> words = dictionary.getWordsToTranslate(K);
                        user.getChallenge().start(users.get(friendname),words);
                        users.get(friendname).getChallenge().start(user,words);
                    }
                    return replay;
                } catch (SocketTimeoutException e) {
                    return "Sfida non accettata";
                } catch (IOException e) {
                    e.printStackTrace();
                    return e.getMessage();
                }
            }
            return "Non autorizzato";
        }
        return "Utente non connesso";
    }

    public String word(String word, SelectionKey key) {
        User user = users.get(getOnlineUser(key));
        Challenge challenge = user.getChallenge();
        if (challenge != null) {
            String isRight = "";
            if (word != null) {
                if (challenge.addWord(word) == 0) {
                    user.addScore(10);
                    isRight = "Risposta esatta, ";
                } else {
                    user.addScore(-5);
                    isRight = "Risposta sbagliata, ";
                }
            }
            String response = user.getChallenge().nextWordToTranslate();
            if (response.startsWith("Sfida terminata") || response.startsWith("Tempo scaduto")) {
                if (challenge.getFriend().getChallenge().getGuessed() < challenge.getGuessed()) {
                    user.addScore(10);
                }
                challenge.stop();
                update(user);
                return response+isRight;
            }
            return isRight + response;
        }
        return "Sfida non esistente";
    }
}