# Library Book Management System

A console-based standalone Java 21 application developed to manage library members, book catalogs, issue/return workflows, and summary reporting. This project demonstrates practical Object-Oriented Programming, Collections, validation, and atomic UTF-8 file persistence.

---

## Project Overview

The **Library Book Management System** replaces informal manual registers with a structured, role-based console interface for small college libraries.

Librarians can register members, catalog books under validated categories, issue and return copies while enforcing borrowing limits, and generate saved analytics reports. Members can log in using their Member ID to inspect their profile, check live book availability, and view their personal borrowing history. All records persist across restarts in pipe-delimited UTF-8 text files under `data/`.

---

## Technologies Used

- **Programming Language:** Java
- **Java Version:** Java 21 (JDK 21)
- **Application Type:** Console-Based Standalone Application
- **Storage / Persistence:** UTF-8 Flat-File Storage (`java.nio.file`)
- **IDE:** IntelliJ IDEA / Eclipse / VS Code
- **Build Tool:** Standalone `javac` / Not Applicable

---

## Concepts Covered

- Java Fundamentals & Control Flow
- Object-Oriented Programming (Abstraction, Inheritance, Polymorphism, Encapsulation)
- Abstract Classes (`User`) and Subclasses (`Librarian`, `Member`)
- Enums (`LoanStatus`) and Java Records (`ReportTotals`)
- Collections Framework (`ArrayList`, `HashSet`, `HashMap`) & Arrays (`String[]`)
- Java 21 Rule `switch` Expressions
- Exception Handling & `Scanner` Input Validation
- Java NIO.2 UTF-8 File I/O (`BufferedReader`, `BufferedWriter`, atomic temp-file writes)

---

## Features

### Main Menu (`MainProgram`)
1. Open Librarian Menu (`Librarian`, ID `0`).
2. Open Member Menu (verified by Member ID).
3. Exit cleanly after startup data validation.

### Librarian Menu (`ID 0`)
1. **Register member** — Auto-generates Member IDs starting at `1` and validates non-blank name and department.
2. **Add book** — Auto-generates Book IDs and selects a category from `1. Programming`, `2. Science`, `3. Literature`, `4. Other`.
3. **View books** — Displays every copy with live `Available` or `Currently issued` status.
4. **Issue book** — Verifies member and book existence, prevents double-issuing an active book, and enforces a maximum of **2 active loans per member**.
5. **Return book** — Transitions an `ISSUED` loan to `RETURNED`, preventing duplicate returns and making the copy available again.
6. **View loans and reports** — Displays all loan records, prints library summary statistics (including case-insensitive distinct author count), and prompts (`y/n`) to save `data/report.txt`.

### Member Menu (Login by Member ID)
1. **View my profile** — Displays Member ID, Name, and Department via `User.showProfile()`.
2. **View books** — Lists all catalog books and live availability.
3. **View my borrowing history** — Shows past and active loans for the member along with book titles.

---

## Project Structure

```text
Library-Book-Management-System/
│
├── data/
│   ├── books.txt
│   ├── loans.txt
│   ├── members.txt
│   └── report.txt
│
├── src/
│   └── com/
│       └── codegnan/
│           └── app/
│               ├── model/
│               │   ├── Book.java
│               │   ├── Librarian.java
│               │   ├── Loan.java
│               │   ├── LoanStatus.java
│               │   ├── Member.java
│               │   └── User.java
│               ├── program/
│               │   └── MainProgram.java
│               └── service/
│                   ├── FileManager.java
│                   └── LibraryService.java
│
├── .gitignore
├── Library-Book-Management-System.iml
└── README.md
```

---

## Prerequisites

Make sure the following software is installed:

- Java Development Kit (**JDK 21** or above)
- Any Java IDE (IntelliJ IDEA, Eclipse, VS Code) or a terminal
- Git (for cloning and version control)

---

## How to Run the Project

### Step 1: Clone the Repository

```cmd
git clone https://github.com/sumithra-t/Library-Book-Management-System.git
```

### Step 2: Navigate to the Project Directory

```cmd
cd Library-Book-Management-System
```

### Step 3: Compile the Java Files

**Windows Command Prompt (`cmd`):**

```cmd
if not exist out\production\Library-Book-Management-System mkdir out\production\Library-Book-Management-System
javac --release 21 -d out\production\Library-Book-Management-System -sourcepath src src\com\codegnan\app\program\MainProgram.java
```

**macOS / Linux / Git Bash:**

```bash
mkdir -p out/production/Library-Book-Management-System
javac --release 21 -d out/production/Library-Book-Management-System $(find src -name "*.java")
```

### Step 4: Execute the Application

Run from the project root so the local `data/` folder resolves correctly:

```cmd
java -cp out\production\Library-Book-Management-System com.codegnan.app.program.MainProgram
```

**IntelliJ IDEA:** Open the project folder, ensure **Project SDK** is set to **JDK 21** (working directory set to the project root), and run `MainProgram.main()`.

---

## Environment Variables

**No environment variables, API keys, or external database credentials are required.**

- The application automatically creates and reads from the relative `data/` folder at runtime via `FileManager.createDataFolder()`.

---

## Sample Application Output

```text
Data folder ready.

===== LOADING LIBRARY DATA =====
Library data loaded successfully.

===== LIBRARY MANAGEMENT SYSTEM =====
1. Librarian menu
2. Member menu
0. Exit
Enter your choice: 1

Library ID: 0
Name: Librarian
Role: Librarian

===== LIBRARIAN MENU =====
1. Register member
2. Add book
3. View books
4. Issue book
5. Return book
6. View loans and reports
0. Back
Enter your choice: 1
Enter member name: Rahul
Enter department: ECE
Member 2 saved.
Record saved.

Enter your choice: 6
...
===== LIBRARY REPORT =====
Total Members: 7
Total Book Copies: 5
Issued Books: 2
Available Books: 3
Total Loans: 5
Returned Books: 3
Distinct Authors: 4
Save report to report.txt? (y/n): y
Report saved to report.txt.
Record saved.

Enter your choice: 0
Returning to Main Menu.

===== LIBRARY MANAGEMENT SYSTEM =====
1. Librarian menu
2. Member menu
0. Exit
Enter your choice: 0
Thank you!
```

---

## Learning Outcomes

After studying and implementing this project, learners will be able to:

- Design layered Java applications (`model`, `service`, `program`).
- Apply OOP concepts (abstraction, inheritance, polymorphism, encapsulation, enums, and records).
- Implement menu-driven console workflows with strong input validation.
- Enforce real-world business rules such as copy availability and per-member loan quotas.
- Persist structured records safely using Java NIO.2 UTF-8 atomic file operations.

---

## Future Enhancements

- Add issue/due dates (`LocalDate`) and overdue fine calculation.
- Integrate a MySQL relational database using JDBC or Spring Boot REST APIs.
- Support keyword search and filtering by book title, author, or category.
- Add role-based password authentication and automated JUnit 5 test coverage.

---

## Author & Contributions

**Tappeta Sumithra** — Solo Developer (`Codegnan Batch: CDG-HYD-JFS-060`)

- **GitHub:** https://github.com/sumithra-t
- **Contributions:** Designed the OOP domain hierarchy (`User`, `Librarian`, `Member`, `Book`, `Loan`, `LoanStatus`), implemented `LibraryService` business rules and reporting, built `FileManager` atomic UTF-8 file persistence, developed the `MainProgram` console workflows, and prepared tests and submission documentation.

---

## License

This project is available for educational and learning purposes.
