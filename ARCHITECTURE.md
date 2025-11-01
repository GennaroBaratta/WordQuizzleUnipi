# WordQuizzle Architecture Documentation

This document provides a detailed technical overview of the WordQuizzle system architecture, design decisions, and implementation details.

## Table of Contents

1. [System Overview](#system-overview)
2. [Technology Stack](#technology-stack)
3. [Module Architecture](#module-architecture)
4. [Communication Protocols](#communication-protocols)
5. [Data Model](#data-model)
6. [Security Design](#security-design)
7. [Concurrency Model](#concurrency-model)
8. [Design Patterns](#design-patterns)
9. [Key Design Decisions](#key-design-decisions)
10. [Sequence Diagrams](#sequence-diagrams)

---

## System Overview

WordQuizzle is a distributed multiplayer word translation game built on a client-server architecture. The system consists of three main modules:

```
┌───────────────────────────────────────────────────────────────┐
│                    CLIENT APPLICATION                          │
│  ┌─────────────────────────────────────────────────────────┐  │
│  │           JavaFX GUI Layer                              │  │
│  │  - Login/Registration screens (FXML)                    │  │
│  │  - Dashboard with friend list and rankings              │  │
│  │  - Challenge interface and notifications                │  │
│  └─────────────────────────────────────────────────────────┘  │
│  ┌─────────────────────────────────────────────────────────┐  │
│  │           Client Logic Layer                            │  │
│  │  - WordQuizzleClient (TCP/UDP management)               │  │
│  │  - ChallengeListener (UDP receiver)                     │  │
│  │  - ChallengeSender (UDP sender)                         │  │
│  │  - Router (navigation controller)                       │  │
│  └─────────────────────────────────────────────────────────┘  │
│                                                                │
│         ↕ TCP (2919)          ↕ UDP (challenges)              │
└───────────────────────────────────────────────────────────────┘
                            ↓
┌───────────────────────────────────────────────────────────────┐
│                    SERVER APPLICATION                          │
│  ┌─────────────────────────────────────────────────────────┐  │
│  │           NIO Server Layer                              │  │
│  │  - WordQuizzleServer (ServerSocketChannel + Selector)   │  │
│  │  - Non-blocking I/O with SelectionKey multiplexing      │  │
│  │  - ThreadPoolExecutor for request handling              │  │
│  └─────────────────────────────────────────────────────────┘  │
│  ┌─────────────────────────────────────────────────────────┐  │
│  │           Business Logic Layer                          │  │
│  │  - CommandHandler (request processor)                   │  │
│  │  - Database (data management singleton)                 │  │
│  │  - Challenge (game logic)                               │  │
│  │  - TranslateService (external API)                      │  │
│  └─────────────────────────────────────────────────────────┘  │
│  ┌─────────────────────────────────────────────────────────┐  │
│  │           Data Layer                                    │  │
│  │  - users.json (user persistence)                        │  │
│  │  - dictionary (Italian words)                           │  │
│  └─────────────────────────────────────────────────────────┘  │
│  ┌─────────────────────────────────────────────────────────┐  │
│  │           RMI Services                                  │  │
│  │  - RegistrationImpl (port 9999)                         │  │
│  └─────────────────────────────────────────────────────────┘  │
└───────────────────────────────────────────────────────────────┘
                            ↓
┌───────────────────────────────────────────────────────────────┐
│                    SHARED MODULE                              │
│  - Registration interface (RMI)                               │
└───────────────────────────────────────────────────────────────┘
```

---

## Technology Stack

| Component | Technology | Version | Purpose |
|-----------|-----------|---------|---------|
| **Language** | Java | 11+ | Main programming language |
| **GUI Framework** | JavaFX | 14 | Client user interface |
| **UI Markup** | FXML | 14 | Declarative UI layouts |
| **Networking** | Java NIO | Java 11 | Non-blocking server I/O |
| **RPC** | Java RMI | Java 11 | Registration service |
| **Serialization** | Jackson | 2.11.2 | JSON data persistence |
| **Build Tool** | Maven | 4.0.0 | Dependency and build management |
| **Module System** | JPMS | Java 9+ | Module encapsulation |
| **Security** | PBKDF2-SHA512 | Java 11 | Password hashing |
| **HTTP Client** | Java HttpClient | Java 11 | Translation API calls |
| **External API** | MyMemory | - | Translation service |

---

## Module Architecture

### 1. Client Module (`org.baratta`)

**Purpose**: Provide a graphical user interface for players to interact with the game.

**Key Components**:

```
Client/
├── Main.java                        # JavaFX Application entry point
│   └── start(Stage) → Router.showLogin()
│
├── Router.java                      # Screen navigation singleton
│   ├── showLogin()
│   ├── showRegistration()
│   └── showDashboard()
│
├── Controllers/
│   ├── LoginController.java         # Login screen logic
│   │   └── handleLogin() → WordQuizzleClient.login()
│   ├── RegistrationController.java  # Registration form logic
│   │   └── handleRegister() → RMI.register()
│   ├── DashboardController.java     # Main game interface
│   │   ├── loadFriends()
│   │   ├── handleAddFriend()
│   │   ├── handleChallenge()
│   │   └── handleWordSubmission()
│   └── Notifications.java           # Challenge notification panel
│
└── logic/
    ├── WordQuizzleClient.java       # Singleton TCP/UDP client
    │   ├── connect()
    │   ├── login(username, password)
    │   ├── addFriend(username)
    │   ├── challenge(opponent)
    │   ├── sendWord(translation)
    │   └── getRanking()
    ├── ChallengeListener.java       # JavaFX Task for UDP receiver
    │   └── call() → listen for UDP challenges
    ├── ChallengeSender.java         # JavaFX Task for UDP sender
    │   └── call() → send UDP challenge request
    └── Notification.java            # Challenge notification model
```

**Design Patterns**:
- **Singleton**: `Router`, `WordQuizzleClient` (single instance per client)
- **MVC**: Controllers handle UI logic, separate from network logic
- **Observer**: JavaFX properties for reactive UI updates
- **Task Pattern**: Background threading for network operations

---

### 2. Server Module (`server`)

**Purpose**: Handle all game logic, user management, and coordinate challenges.

**Key Components**:

```
Server/
├── WordQuizzleServer.java           # Main server class
│   ├── main() → start NIO server + RMI registry
│   ├── ServerSocketChannel (port 2919)
│   ├── Selector for multiplexing
│   └── ThreadPoolExecutor (1-4 threads, queue=20)
│
├── CommandHandler.java              # Request processor (Runnable)
│   ├── run() → process client commands
│   ├── handleLogin()
│   ├── handleLogout()
│   ├── handleAddFriend()
│   ├── handleChallenge()
│   ├── handleWord()
│   ├── handleScore()
│   └── handleRank()
│
├── Database.java                    # Data management singleton
│   ├── users: ConcurrentHashMap<String, User>
│   ├── onlineUsers: ConcurrentHashMap<String, Connection>
│   ├── challenges: ConcurrentHashMap<String, Challenge>
│   ├── loadUsers() → load from users.json
│   ├── saveUsers() → persist to users.json
│   ├── addUser()
│   ├── authenticateUser()
│   ├── addFriend()
│   └── getRanking()
│
├── User.java                        # User data model
│   ├── username: String
│   ├── password: String (hashed)
│   ├── salt: String (Base64)
│   ├── friends: Set<String>
│   ├── score: int
│   └── challenge: Challenge
│
├── Challenge.java                   # Challenge game logic
│   ├── words: List<String> (4 Italian words)
│   ├── translations: List<String> (English translations)
│   ├── startTime: long
│   ├── CHALLENGE_DURATION = 60000ms
│   ├── checkTranslation(word, translation) → boolean
│   └── calculateScore() → int
│
├── Password.java                    # Security utilities
│   ├── hash(password, salt) → PBKDF2-SHA512
│   ├── generateSalt() → SecureRandom
│   └── verify(password, hash, salt) → boolean
│
├── RegistrationImpl.java            # RMI service implementation
│   └── register(username, password) → boolean
│
├── Dictionary.java                  # Word selection
│   ├── words: List<String> (1159 Italian words)
│   ├── loadDictionary()
│   └── getRandomWords(k=4) → List<String>
│
├── TranslateService.java            # External API integration
│   └── translate(word, fromLang, toLang) → String
│       └── HTTP GET to api.mymemory.translated.net
│
└── Connection.java                  # Client connection info
    ├── key: SelectionKey
    └── udpPort: int
```

**Design Patterns**:
- **Singleton**: `Database` (single source of truth)
- **Command Pattern**: `CommandHandler` processes different command types
- **Factory Method**: Challenge creation with random words
- **Thread Pool**: Executor service for concurrent request handling
- **Reactor Pattern**: NIO Selector for event-driven I/O

---

### 3. Shared Module (`shared`)

**Purpose**: Provide common interfaces used by both client and server.

```
Shared/
└── Registration.java                # RMI Remote interface
    └── register(String username, String password) throws RemoteException
```

**Why a Shared Module?**
- Ensures type safety between RMI client and server
- Single source of truth for remote interfaces
- Maven dependency management handles classpath

---

## Communication Protocols

### 1. TCP Protocol (Port 2919)

**Message Format**:
```
[4-byte length prefix (big-endian)][message string]
```

**Command Types**:

| Command | Format | Response |
|---------|--------|----------|
| `LOGIN` | `LOGIN username password` | `OK` or `KO [reason]` |
| `LOGOUT` | `LOGOUT` | `OK` |
| `ADD_FRIEND` | `ADD_FRIEND username` | `OK` or `KO [reason]` |
| `FRIEND_LIST` | `FRIEND_LIST` | JSON array of friends |
| `CHALLENGE` | `CHALLENGE opponent` | `OK` or `KO [reason]` |
| `WORD` | `WORD translation` | `OK` or `KO` |
| `SCORE` | `SCORE` | Integer score |
| `RANK` | `RANK` | JSON array of rankings |

**Example Flow**:
```
Client → Server: [14][LOGIN alice pass123]
Server → Client: [2][OK]

Client → Server: [17][ADD_FRIEND bob]
Server → Client: [2][OK]
```

### 2. UDP Protocol (Random Ports 33333+)

**Purpose**: Real-time challenge notifications and responses.

**Message Types**:

| Message | Direction | Purpose |
|---------|-----------|---------|
| `CHALLENGE [username]` | Server → Client | Notify user of incoming challenge |
| `OK` | Client → Server | Accept challenge |
| `KO` | Client → Server | Decline challenge |
| `STARTED` | Server → Both Clients | Challenge has begun |

**Why UDP?**
- Low latency for real-time notifications
- Challenge invites are not critical (can be declined if lost)
- Reduces TCP socket overhead

**Challenge Flow**:
```
1. Alice sends TCP command: CHALLENGE bob
2. Server sends UDP to Bob: CHALLENGE alice (with Alice's UDP port)
3. Bob responds via UDP: OK
4. Server sends UDP to both: STARTED
5. Both clients begin 60-second translation game
```

### 3. RMI Protocol (Port 9999)

**Purpose**: User registration service.

**Interface**:
```java
public interface Registration extends Remote {
    boolean register(String username, String password) throws RemoteException;
}
```

**Why RMI for Registration?**
- Demonstrates distributed service capability
- Type-safe remote invocation
- Separates registration concern from main TCP server
- Educational value (university project requirement)

---

## Data Model

### User Model

```java
public class User {
    private String username;         // Unique identifier
    private String password;         // PBKDF2-SHA512 hash
    private String salt;             // Base64-encoded salt
    private Set<String> friends;     // Friend usernames
    private int score;               // Total game score
    private Challenge challenge;     // Current active challenge

    // Getters and setters...
}
```

### Challenge Model

```java
public class Challenge {
    private List<String> words;           // 4 Italian words
    private List<String> translations;    // Correct English translations
    private int currentWordIndex;         // Progress tracker
    private int correctCount;             // Correct answers
    private int incorrectCount;           // Incorrect answers
    private long startTime;               // Challenge start timestamp
    private static final long DURATION = 60000;  // 60 seconds

    // Game logic methods...
}
```

### JSON Persistence

**users.json Structure**:
```json
{
  "alice": {
    "username": "alice",
    "password": "hashed_password_here",
    "salt": "base64_salt_here",
    "friends": ["bob", "charlie"],
    "score": 150
  },
  "bob": {
    "username": "bob",
    "password": "hashed_password_here",
    "salt": "base64_salt_here",
    "friends": ["alice"],
    "score": 200
  }
}
```

---

## Security Design

### Password Security

**Algorithm**: PBKDF2WithHmacSHA512

**Parameters**:
- **Iterations**: 65,536
- **Key Length**: 512 bits
- **Salt Length**: 16 bytes (random)

**Implementation**:
```java
public static String hash(String password, String salt) {
    PBEKeySpec spec = new PBEKeySpec(
        password.toCharArray(),
        Base64.getDecoder().decode(salt),
        65536,  // iterations
        512     // key length
    );
    SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA512");
    byte[] hash = factory.generateSecret(spec).getEncoded();
    return Base64.getEncoder().encodeToString(hash);
}
```

**Why PBKDF2?**
- Computationally expensive (prevents brute-force)
- NIST-approved algorithm
- Adjustable iteration count for future-proofing
- Built-in salt support

### Connection Authorization

Each client command is validated against the `SelectionKey` to ensure:
- The user is logged in
- The request comes from the authenticated connection
- The user has permission for the operation

---

## Concurrency Model

### Server-Side Concurrency

**Architecture**:
```
┌─────────────────────────────────────────────────────────┐
│         Main Thread (Selector Loop)                     │
│  while (true) {                                         │
│    selector.select()                                    │
│    for (SelectionKey key : selectedKeys) {              │
│      if (key.isAcceptable()) → accept new client        │
│      if (key.isReadable()) → submit to ThreadPool       │
│    }                                                     │
│  }                                                       │
└─────────────────────────────────────────────────────────┘
                        ↓
┌─────────────────────────────────────────────────────────┐
│         ThreadPoolExecutor                              │
│  - Core threads: 1                                      │
│  - Max threads: 4                                       │
│  - Queue capacity: 20                                   │
│  - Rejection policy: CallerRunsPolicy                   │
│                                                          │
│  CommandHandler tasks process client requests           │
└─────────────────────────────────────────────────────────┘
```

**Thread-Safe Data Structures**:
- `ConcurrentHashMap<String, User>` for user data
- `ConcurrentHashMap<String, Connection>` for online users
- `ConcurrentHashMap<String, Challenge>` for active challenges

**Why NIO + Thread Pool?**
- Single selector thread handles all I/O (scales to thousands of connections)
- Worker threads process business logic (CPU-bound work)
- No thread-per-connection overhead
- Graceful degradation under load (CallerRunsPolicy)

### Client-Side Concurrency

**JavaFX Threading Model**:
- **JavaFX Application Thread**: All UI updates
- **Background Tasks**: Network I/O operations
  - `ChallengeListener` task for UDP receiver
  - `ChallengeSender` task for UDP sender

**Platform.runLater()** ensures UI updates happen on JavaFX thread:
```java
Platform.runLater(() -> {
    notificationLabel.setText("Challenge received!");
});
```

---

## Design Patterns

### Singleton Pattern

**Usage**:
- `Router` (Client): Single navigation controller
- `WordQuizzleClient` (Client): Single TCP/UDP client instance
- `Database` (Server): Single source of truth for data

**Rationale**: These components manage shared state and should have exactly one instance.

### MVC (Model-View-Controller)

**Usage**: Client GUI architecture
- **Model**: `Notification`, `WordQuizzleClient` state
- **View**: FXML files (`Login.fxml`, `Dashboard.fxml`, etc.)
- **Controller**: `LoginController`, `DashboardController`

**Benefits**:
- Separation of concerns
- Testable controllers
- Reusable views

### Command Pattern

**Usage**: `CommandHandler` processes different command types
```java
switch (commandType) {
    case "LOGIN" -> handleLogin();
    case "LOGOUT" -> handleLogout();
    case "CHALLENGE" -> handleChallenge();
    // ...
}
```

### Reactor Pattern

**Usage**: NIO Selector for event-driven I/O
- Single thread monitors multiple channels
- Events dispatched to handlers
- Non-blocking operations

### Factory Method

**Usage**: Challenge creation with random word selection
```java
Dictionary.getRandomWords(4) → Challenge(words, translations)
```

---

## Key Design Decisions

### 1. Why Java NIO Instead of Traditional Sockets?

**Decision**: Use `ServerSocketChannel` with `Selector` instead of `ServerSocket` with thread-per-connection.

**Rationale**:
- **Scalability**: Handles thousands of concurrent connections with few threads
- **Resource Efficiency**: No thread creation overhead per client
- **Educational Value**: Demonstrates modern server architecture
- **Performance**: Better throughput under high load

**Trade-off**: More complex code than traditional blocking I/O

### 2. Why TCP for Commands and UDP for Challenges?

**Decision**: Use TCP for game commands and UDP for challenge notifications.

**Rationale**:
- **TCP**:
  - Reliable delivery for critical commands (login, scores)
  - Ordered message delivery
  - Connection state management
- **UDP**:
  - Low latency for real-time challenges
  - Acceptable loss (challenge declines are not critical)
  - Less overhead than TCP

### 3. Why RMI for Registration?

**Decision**: Use RMI for registration instead of TCP.

**Rationale**:
- **Educational**: Demonstrates distributed object invocation
- **Type Safety**: Compile-time interface checking
- **Separation of Concerns**: Registration is a distinct service
- **Requirement**: University project specification

### 4. Why JSON Instead of Java Serialization?

**Decision**: Use Jackson JSON for persistence instead of Java serialization.

**Rationale**:
- **Human-Readable**: Easy to inspect and debug
- **Cross-Platform**: Not tied to Java
- **Version Tolerance**: Better handling of schema changes
- **Security**: No deserialization vulnerabilities

### 5. Why PBKDF2-SHA512 for Passwords?

**Decision**: Use PBKDF2-SHA512 with 65,536 iterations.

**Rationale**:
- **Security**: Computationally expensive (slows brute-force attacks)
- **Standard**: NIST-approved algorithm
- **Built-in**: Available in Java standard library
- **Salting**: Prevents rainbow table attacks

### 6. Why JavaFX Instead of Swing?

**Decision**: Use JavaFX for GUI.

**Rationale**:
- **Modern**: More recent than Swing
- **FXML**: Declarative UI layouts separate from logic
- **CSS**: Styling flexibility
- **Performance**: Hardware-accelerated rendering
- **Active Development**: Better long-term support

---

## Sequence Diagrams

### User Login Flow

```
┌────────┐          ┌────────┐          ┌────────┐
│ Client │          │  TCP   │          │ Server │
└───┬────┘          └───┬────┘          └───┬────┘
    │                   │                   │
    │  LOGIN user pass  │                   │
    ├──────────────────>│  Forward command  │
    │                   ├──────────────────>│
    │                   │                   │
    │                   │  Validate creds   │
    │                   │  Check online     │
    │                   │<──────────────────┤
    │   OK + UDP port   │                   │
    │<──────────────────┤                   │
    │                   │                   │
    │  Start UDP        │                   │
    │  listener         │                   │
    │                   │                   │
```

### Challenge Flow

```
┌────────┐  ┌────────┐  ┌────────┐  ┌────────┐  ┌────────┐
│ Alice  │  │ TCP    │  │ Server │  │  UDP   │  │  Bob   │
└───┬────┘  └───┬────┘  └───┬────┘  └───┬────┘  └───┬────┘
    │           │           │           │           │
    │ CHALLENGE │           │           │           │
    │    bob    │           │           │           │
    ├──────────>│           │           │           │
    │           ├──────────>│ Check Bob │           │
    │           │           │  online   │           │
    │           │      OK   │           │           │
    │<──────────┤───────────┤           │           │
    │           │           │ CHALLENGE │           │
    │           │           │   alice   │           │
    │           │           ├──────────>│──────────>│
    │           │           │           │    OK     │
    │           │           │<──────────┤<──────────┤
    │           │           │           │           │
    │   STARTED │           │  STARTED  │           │
    │<──────────┤───────────┤──────────>│──────────>│
    │           │           │           │           │
    │  60-second word       │       word translation │
    │  translation game     │              game      │
    │           │           │           │           │
```

---

## Performance Considerations

### Server Bottlenecks

1. **Translation API**: External HTTP calls can be slow
   - **Solution**: Consider caching common translations

2. **JSON Persistence**: Blocking file I/O on every user change
   - **Solution**: Batch writes or use async I/O

3. **ThreadPool Size**: Limited to 4 worker threads
   - **Solution**: Tune based on CPU cores and workload

### Client Bottlenecks

1. **UI Thread Blocking**: Network calls on JavaFX thread
   - **Solution**: All network I/O uses background tasks

2. **UDP Listener**: Continuous polling
   - **Solution**: Use `DatagramChannel` with selector

---

## Future Architecture Improvements

1. **Microservices**: Split registration, challenges, and translations into separate services
2. **Database**: Replace JSON with PostgreSQL or MongoDB for better concurrency
3. **Caching**: Add Redis for leaderboard caching
4. **Load Balancing**: Support multiple server instances with shared state
5. **Message Queue**: Use Kafka/RabbitMQ for challenge notifications
6. **WebSocket**: Replace TCP with WebSocket for web client support
7. **Docker**: Containerize server for easy deployment
8. **Monitoring**: Add Prometheus + Grafana for observability

---

## Conclusion

WordQuizzle demonstrates a well-architected client-server application with:
- Modern networking (NIO, multi-protocol)
- Security best practices (PBKDF2, salt)
- Concurrent programming (thread pools, thread-safe collections)
- Clean separation of concerns (MVC, modular design)
- External service integration (REST API)
- Distributed computing (RMI)

The architecture balances educational value with practical software engineering principles, making it an excellent learning resource for distributed systems concepts.

---

**Document Version**: 1.0
**Last Updated**: 2025
**Maintainer**: Gennaro Baratta
