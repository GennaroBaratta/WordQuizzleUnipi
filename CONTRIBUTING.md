# Contributing to WordQuizzle

First off, thank you for considering contributing to WordQuizzle! 🎉

It's people like you that make WordQuizzle such a great tool for language learners and competitive gamers.

## Table of Contents

- [Code of Conduct](#code-of-conduct)
- [How Can I Contribute?](#how-can-i-contribute)
  - [Reporting Bugs](#reporting-bugs)
  - [Suggesting Enhancements](#suggesting-enhancements)
  - [Your First Code Contribution](#your-first-code-contribution)
  - [Pull Requests](#pull-requests)
- [Style Guidelines](#style-guidelines)
  - [Git Commit Messages](#git-commit-messages)
  - [Java Code Style](#java-code-style)
  - [Documentation Style](#documentation-style)
- [Development Setup](#development-setup)
- [Testing](#testing)

---

## Code of Conduct

This project and everyone participating in it is governed by a simple principle: **Be respectful and constructive**.

### Our Standards

Examples of behavior that contributes to a positive environment:

- Using welcoming and inclusive language
- Being respectful of differing viewpoints and experiences
- Gracefully accepting constructive criticism
- Focusing on what is best for the community
- Showing empathy towards other community members

Examples of unacceptable behavior:

- Trolling, insulting/derogatory comments, and personal or political attacks
- Public or private harassment
- Publishing others' private information without explicit permission
- Other conduct which could reasonably be considered inappropriate

---

## How Can I Contribute?

### Reporting Bugs

Before creating bug reports, please check the existing issues to avoid duplicates. When creating a bug report, include as many details as possible:

**Bug Report Template:**

```markdown
**Describe the bug**
A clear and concise description of what the bug is.

**To Reproduce**
Steps to reproduce the behavior:
1. Go to '...'
2. Click on '...'
3. Enter '...'
4. See error

**Expected behavior**
A clear description of what you expected to happen.

**Screenshots**
If applicable, add screenshots to help explain your problem.

**Environment:**
 - OS: [e.g. Windows 10, Ubuntu 20.04]
 - Java Version: [e.g. OpenJDK 11.0.12]
 - Maven Version: [e.g. 3.8.1]

**Additional context**
Add any other context about the problem here.
```

### Suggesting Enhancements

Enhancement suggestions are tracked as GitHub issues. When creating an enhancement suggestion, include:

**Enhancement Template:**

```markdown
**Is your feature request related to a problem?**
A clear description of what the problem is. Ex. I'm always frustrated when [...]

**Describe the solution you'd like**
A clear and concise description of what you want to happen.

**Describe alternatives you've considered**
A clear description of any alternative solutions or features you've considered.

**Additional context**
Add any other context or screenshots about the feature request here.
```

### Your First Code Contribution

Unsure where to begin? You can start by looking through these issue labels:

- `good-first-issue` - Issues that should require only a few lines of code
- `help-wanted` - Issues that require more involvement but are good entry points

### Pull Requests

1. **Fork the repository** and create your branch from `main`
   ```bash
   git checkout -b feature/AmazingFeature
   ```

2. **Make your changes**
   - Follow the [code style guidelines](#java-code-style)
   - Add JavaDoc comments for new public methods/classes
   - Update documentation if needed

3. **Test your changes**
   - Ensure the server still starts and accepts connections
   - Test the client GUI to ensure no regressions
   - Add test cases if applicable

4. **Commit your changes**
   - Follow the [commit message guidelines](#git-commit-messages)
   - Make atomic commits (one logical change per commit)

5. **Push to your fork**
   ```bash
   git push origin feature/AmazingFeature
   ```

6. **Open a Pull Request**
   - Use a clear and descriptive title
   - Reference any related issues
   - Provide a detailed description of changes
   - Include screenshots for UI changes

**Pull Request Template:**

```markdown
## Description
Brief description of what this PR does.

## Type of Change
- [ ] Bug fix (non-breaking change that fixes an issue)
- [ ] New feature (non-breaking change that adds functionality)
- [ ] Breaking change (fix or feature that would cause existing functionality to not work as expected)
- [ ] Documentation update

## Related Issue(s)
Closes #<issue_number>

## Changes Made
- Change 1
- Change 2
- Change 3

## Screenshots (if applicable)
Add screenshots here

## Testing
Describe the tests you ran to verify your changes:
- [ ] Server starts successfully
- [ ] Client can connect and login
- [ ] New feature works as expected
- [ ] No regressions in existing functionality

## Checklist
- [ ] My code follows the style guidelines of this project
- [ ] I have performed a self-review of my own code
- [ ] I have commented my code, particularly in hard-to-understand areas
- [ ] I have made corresponding changes to the documentation
- [ ] My changes generate no new warnings
- [ ] I have tested my code thoroughly
```

---

## Style Guidelines

### Git Commit Messages

- Use the present tense ("Add feature" not "Added feature")
- Use the imperative mood ("Move cursor to..." not "Moves cursor to...")
- Limit the first line to 72 characters or less
- Reference issues and pull requests liberally after the first line
- Consider starting the commit message with an applicable emoji:
  - 🎨 `:art:` - Improving structure/format of the code
  - ⚡ `:zap:` - Improving performance
  - 🐛 `:bug:` - Fixing a bug
  - 🔥 `:fire:` - Removing code or files
  - ✨ `:sparkles:` - Introducing new features
  - 📝 `:memo:` - Writing docs
  - 🚀 `:rocket:` - Deploying stuff
  - 💄 `:lipstick:` - Updating the UI and style files
  - ✅ `:white_check_mark:` - Adding tests
  - 🔒 `:lock:` - Fixing security issues
  - ♻️ `:recycle:` - Refactoring code

**Example:**
```
✨ Add support for French-English translations

- Implement French dictionary loading
- Add language selection to UI
- Update TranslateService to handle French
- Update documentation

Closes #42
```

### Java Code Style

- **Indentation**: Use 4 spaces (no tabs)
- **Naming Conventions**:
  - Classes: `PascalCase` (e.g., `WordQuizzleServer`)
  - Methods: `camelCase` (e.g., `handleChallenge()`)
  - Constants: `UPPER_SNAKE_CASE` (e.g., `MAX_CHALLENGE_TIME`)
  - Variables: `camelCase` (e.g., `userName`)
- **Braces**: Opening brace on same line
  ```java
  if (condition) {
      // code
  }
  ```
- **Line Length**: Try to keep lines under 120 characters
- **JavaDoc**: Add JavaDoc for all public classes and methods
  ```java
  /**
   * Handles incoming challenge requests from clients.
   *
   * @param challenger The username of the user initiating the challenge
   * @param opponent The username of the user being challenged
   * @return true if the challenge was successfully initiated, false otherwise
   * @throws IllegalArgumentException if either username is null or empty
   */
  public boolean handleChallenge(String challenger, String opponent) {
      // implementation
  }
  ```

### Documentation Style

- Use clear, concise language
- Include code examples where appropriate
- Keep README.md up to date with new features
- Use proper Markdown formatting
- Add comments to explain "why" not "what"
  - ❌ Bad: `// Increment i`
  - ✅ Good: `// Skip invalid entries in the dictionary`

---

## Development Setup

### Prerequisites

- JDK 11 or higher
- Apache Maven 3.6+
- Git
- A Java IDE (IntelliJ IDEA recommended)

### Setting Up Your Development Environment

1. **Fork and clone the repository**
   ```bash
   git clone https://github.com/YOUR-USERNAME/WordQuizzleUnipi.git
   cd WordQuizzleUnipi
   ```

2. **Build the project**
   ```bash
   mvn clean install
   ```

3. **Import into your IDE**
   - IntelliJ IDEA: File → Open → Select the root `pom.xml`
   - Eclipse: File → Import → Existing Maven Projects

4. **Run the server**
   ```bash
   cd Server
   mvn exec:java
   ```

5. **Run the client (in a separate terminal)**
   ```bash
   cd Client
   mvn javafx:run
   ```

### Project Structure Overview

```
WordQuizzleUnipi/
├── Client/        - JavaFX client application
├── Server/        - NIO-based server
├── Shared/        - Common RMI interfaces
└── docs/          - Additional documentation
```

---

## Testing

### Manual Testing Checklist

Before submitting a PR, test the following scenarios:

**Server:**
- [ ] Server starts without errors
- [ ] Server accepts client connections
- [ ] Multiple clients can connect simultaneously
- [ ] Server handles disconnections gracefully

**Client:**
- [ ] User can register successfully
- [ ] User can login with correct credentials
- [ ] Login fails with incorrect credentials
- [ ] User can add friends
- [ ] User can view friend rankings
- [ ] User can send challenge requests
- [ ] User can receive and accept challenges
- [ ] Challenge gameplay works correctly (words, timer, scoring)
- [ ] UI is responsive and displays correctly

**Edge Cases:**
- [ ] What happens with very long usernames?
- [ ] What happens when challenging an offline user?
- [ ] What happens when network connection is lost during a challenge?
- [ ] What happens with special characters in passwords?

### Automated Testing

Currently, the project has limited automated tests. Contributing test cases is highly appreciated!

To add tests:
1. Add JUnit 5 dependency to the module's `pom.xml`
2. Create test classes in `src/test/java`
3. Run tests with `mvn test`

---

## Questions?

Don't hesitate to ask questions! You can:
- Open an issue with the `question` label
- Reach out to the maintainer on GitHub

---

## Recognition

Contributors will be recognized in the project README. Thank you for making WordQuizzle better! 🙏

---

**Happy Contributing!** 🚀
