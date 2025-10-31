# 🎮 WordQuizzle

[![Java](https://img.shields.io/badge/Java-11-orange.svg)](https://www.oracle.com/java/)
[![JavaFX](https://img.shields.io/badge/JavaFX-14-blue.svg)](https://openjfx.io/)
[![Maven](https://img.shields.io/badge/Maven-4.0.0-red.svg)](https://maven.apache.org/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

> A multiplayer word translation quiz game where friends compete in real-time Italian-to-English translation challenges.

## 📖 About The Project

WordQuizzle is a competitive multiplayer game that challenges players to translate Italian words to English as quickly and accurately as possible. Built with Java 11 and JavaFX, it demonstrates advanced networking concepts including NIO-based server architecture, RMI for distributed services, and multi-protocol communication (TCP/UDP).

### The Problem It Solves

Learning languages can be tedious and boring. WordQuizzle gamifies the translation learning process by:
- Making vocabulary practice competitive and engaging
- Allowing friends to challenge each other in real-time
- Providing instant feedback and scoring
- Creating a social learning environment with leaderboards

### Screenshots

<!-- TODO: Add screenshot of the login screen here -->
![Login Screen](docs/screenshots/login.png)

<!-- TODO: Add screenshot of the dashboard with friend list -->
![Dashboard](docs/screenshots/dashboard.png)

<!-- TODO: Add GIF demonstrating a challenge in action -->
![Challenge Demo](docs/screenshots/challenge-demo.gif)

> **Note**: To add actual screenshots, create a `docs/screenshots/` directory and add images of the application in action.

---

## ✨ Features

- **🔐 User Authentication**: Secure registration and login with PBKDF2-SHA512 password hashing
- **👥 Friend System**: Add friends and build your competitive network
- **⚔️ Real-time Challenges**: Challenge friends to 60-second translation battles
- **📊 Leaderboard**: Track your score and ranking against your friends
- **🎯 Instant Feedback**: Know immediately if your translation is correct or incorrect
- **🌐 External API Integration**: Uses MyMemory Translation API for accurate Italian-English translations
- **📱 Beautiful UI**: Modern JavaFX interface with FXML and CSS styling
- **⚡ High Performance**: NIO-based server with asynchronous I/O for handling multiple concurrent users
- **💾 Data Persistence**: JSON-based user data storage with Jackson

---

## 🏗️ Architecture

WordQuizzle follows a client-server architecture with three main modules:

```
┌─────────────────────────────────────────────────────────────┐
│                  CLIENT (JavaFX GUI)                        │
│  • Login/Registration screens                              │
│  • Dashboard with friend rankings                          │
│  • Challenge notifications and game interface              │
│                                                             │
│         TCP (2919) ↕         UDP (challenges) ↕            │
└─────────────────────────────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────────────┐
│                  SERVER (Java NIO)                          │
│  • NIO-based TCP server for game commands                  │
│  • ThreadPoolExecutor for concurrent request handling      │
│  • Database singleton for user/challenge management        │
│  • RMI registry for registration service (port 9999)       │
│  • Integration with MyMemory Translation API               │
└─────────────────────────────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────────────┐
│                  SHARED (RMI Interfaces)                    │
│  • Common RMI interfaces used by both client and server     │
└─────────────────────────────────────────────────────────────┘
```

### Communication Protocols

- **TCP (Port 2919)**: Main client-server communication for commands (login, logout, friend operations, challenge requests, word submissions, rankings)
- **UDP**: Peer-to-peer challenge notifications and responses
- **RMI (Port 9999)**: Remote method invocation for user registration service

For detailed architecture documentation, see [ARCHITECTURE.md](ARCHITECTURE.md).

---

## 🚀 Quick Start

### Prerequisites

- Java Development Kit (JDK) 11 or higher
- Apache Maven 3.6 or higher
- Internet connection (for translation API)

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/GennaroBaratta/WordQuizzleUnipi.git
   cd WordQuizzleUnipi
   ```

2. **Build the project**
   ```bash
   mvn clean install
   ```

3. **Start the server**

   In one terminal window:
   ```bash
   cd Server
   mvn exec:java
   ```

   You should see:
   ```
   Server started on port 2919
   RMI Registry running on port 9999
   ```

4. **Start the client(s)**

   In another terminal window (you can open multiple for different users):
   ```bash
   cd Client
   mvn javafx:run
   ```

5. **Create an account and start playing!**

---

## 📚 Usage

### Registration

1. Launch the client application
2. Click "Register" on the login screen
3. Choose a unique username and secure password
4. Confirm your password and submit

### Adding Friends

1. Log in to your account
2. In the dashboard, enter a friend's username in the "Add Friend" field
3. Click "Add Friend" button
4. Both users become friends automatically (bidirectional relationship)

### Challenging Friends

1. From your dashboard, you'll see a list of your friends with their scores
2. Click the "Challenge" button next to a friend's name
3. Wait for them to accept the challenge
4. Once accepted, you have 60 seconds to translate 4 random Italian words to English
5. Type each translation and press Enter
6. Scoring:
   - ✅ Correct answer: **+10 points**
   - ❌ Incorrect answer: **-5 points**
   - 🏆 Winner gets **+3 bonus points**

### Viewing Rankings

Click the "Show Ranking" button to see your score compared to all your friends, sorted from highest to lowest.

---

## 🛠️ System Requirements

### Development Environment

- **Java**: JDK 11 or higher
- **Build Tool**: Apache Maven 3.6+
- **IDE** (optional): IntelliJ IDEA, Eclipse, or NetBeans with JavaFX support

### Dependencies

The project uses Maven for dependency management. Key dependencies include:

#### Client Module
- JavaFX 14 (controls, fxml)
- Jackson 2.11.2 (JSON processing)

#### Server Module
- Jackson 2.11.2 (JSON persistence)
- Java NIO (built-in)
- Java RMI (built-in)

#### Shared Module
- Java RMI interfaces

All dependencies are automatically downloaded by Maven during the build process.

### Runtime Requirements

- **Memory**: Minimum 256 MB RAM
- **Network**: Active internet connection for translation API
- **Ports**:
  - Server requires ports 2919 (TCP) and 9999 (RMI) to be available
  - Clients use random high ports (33333+) for UDP challenge notifications

---

## 🗂️ Project Structure

```
WordQuizzleUnipi/
├── pom.xml                              # Root Maven configuration
├── README.md                            # This file
├── LICENSE                              # MIT License
├── CONTRIBUTING.md                      # Contribution guidelines
├── ARCHITECTURE.md                      # Detailed architecture documentation
├── .gitignore                           # Git ignore rules
│
├── Client/                              # JavaFX client application
│   ├── pom.xml
│   └── src/main/
│       ├── java/org/baratta/
│       │   ├── Main.java                # Application entry point
│       │   ├── Router.java              # Screen navigation controller
│       │   ├── *Controller.java         # FXML controllers for each screen
│       │   └── logic/                   # Client networking logic
│       │       ├── WordQuizzleClient.java    # TCP/UDP client
│       │       ├── ChallengeListener.java    # UDP challenge listener
│       │       └── ...
│       └── resources/org/baratta/
│           ├── *.fxml                   # UI layouts
│           └── style.css                # CSS styling
│
├── Server/                              # Server application
│   ├── pom.xml
│   ├── dictionary                       # Italian words dictionary (1,159 words)
│   ├── users.json                       # User data persistence
│   └── src/main/java/server/
│       ├── WordQuizzleServer.java       # Main NIO server
│       ├── Database.java                # Data management singleton
│       ├── CommandHandler.java          # Request processor
│       ├── Password.java                # PBKDF2 password hashing
│       ├── Challenge.java               # Challenge game logic
│       ├── TranslateService.java        # MyMemory API integration
│       └── ...
│
└── Shared/                              # Shared RMI interfaces
    ├── pom.xml
    └── src/main/java/shared/
        └── Registration.java            # RMI registration interface
```

---

## 🧪 Building and Testing

### Build All Modules

```bash
# Clean and build all modules
mvn clean install

# Build specific module
cd Client
mvn clean package
```

### Run the Server

```bash
cd Server
mvn exec:java

# Or use the compiled JAR
java -jar target/Server-1.0-SNAPSHOT.jar
```

### Run the Client

```bash
cd Client
mvn javafx:run

# Or use the Maven wrapper
./mvnw javafx:run
```

### Common Issues

**Problem**: `Port 2919 already in use`
- **Solution**: Make sure no other instance of the server is running. Use `lsof -i :2919` (Linux/Mac) or `netstat -ano | findstr :2919` (Windows) to find and kill the process.

**Problem**: JavaFX runtime components are missing
- **Solution**: Ensure you're using JDK 11 or higher and Maven is downloading JavaFX dependencies correctly. The JavaFX Maven plugin handles this automatically.

**Problem**: Cannot connect to translation API
- **Solution**: Check your internet connection. The server uses `api.mymemory.translated.net` which must be accessible.

---

## 🤝 Contributing

Contributions are what make the open-source community such an amazing place to learn, inspire, and create. Any contributions you make are **greatly appreciated**!

Please see [CONTRIBUTING.md](CONTRIBUTING.md) for detailed guidelines on:
- Code of Conduct
- How to submit issues
- How to propose new features
- Pull request process
- Code style guidelines

### Quick Contribution Guide

1. Fork the Project
2. Create your Feature Branch (`git checkout -b feature/AmazingFeature`)
3. Commit your Changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the Branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

---

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

The MIT License is permissive and allows you to:
- ✅ Use the code commercially
- ✅ Modify the code
- ✅ Distribute the code
- ✅ Use the code privately

With the requirement to:
- 📋 Include the original license and copyright notice

---

## 👨‍💻 Author

**Gennaro Baratta**

- GitHub: [@GennaroBaratta](https://github.com/GennaroBaratta)
- Project Link: [https://github.com/GennaroBaratta/WordQuizzleUnipi](https://github.com/GennaroBaratta/WordQuizzleUnipi)

---

## 🙏 Acknowledgments

- [MyMemory Translation API](https://mymemory.translated.net/) for providing free translation services
- [JavaFX](https://openjfx.io/) for the excellent GUI framework
- [Jackson](https://github.com/FasterXML/jackson) for JSON processing
- University of Pisa - Computer Science Department

---

## 📊 Project Statistics

- **Language**: Java 11
- **Lines of Code**: ~2,500+
- **Modules**: 3 (Client, Server, Shared)
- **Dictionary**: 1,159 Italian words
- **Security**: PBKDF2-SHA512 with 65,536 iterations

---

## 🔮 Future Enhancements

Potential improvements for future versions:

- [ ] Support for more language pairs (French-English, Spanish-English, etc.)
- [ ] Tournament mode with multiple players
- [ ] Persistent chat between friends
- [ ] Achievement system and badges
- [ ] Mobile client (Android/iOS)
- [ ] Docker containerization for easy deployment
- [ ] Comprehensive unit and integration tests
- [ ] Admin dashboard for server monitoring
- [ ] Custom word lists per user
- [ ] Difficulty levels (beginner, intermediate, advanced)

---

## 📞 Support

If you encounter any issues or have questions:

1. Check the [Issues](https://github.com/GennaroBaratta/WordQuizzleUnipi/issues) page
2. Read through [ARCHITECTURE.md](ARCHITECTURE.md) for technical details
3. Open a new issue with detailed information about your problem

---

<div align="center">

**Made with ❤️ for language learners and competitive gamers**

If you find this project useful, please consider giving it a ⭐!

</div>
