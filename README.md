# Library Book Management System

A **Java 21 Object-Oriented Console Application** for managing library members, book catalogs, borrowing/return workflows, and real-time circulation reports using **UTF-8 flat-file persistence** (`java.nio.file`).

Built as a solo Java project for **Codegnan (`CDG-HYD-JFS-060`)** by **Tappeta Sumithra**.

---

## 1. Project Overview

The **Library Book Management System** digitizes day-to-day college/campus library operations through a structured, role-based console interface:

- **Librarians** can register members, catalog books across predefined categories, issue books while enforcing borrowing rules, process returns, inspect all loan transactions, and generate persistent circulation summary reports.
- **Members** can log in using their generated Member ID to inspect their profile, browse real-time book availability (`Available` / `Issued`), and review their personal borrowing history.

All records automatically persist across restarts in human-readable, pipe-delimited UTF-8 files under the local `data/` directory using atomic temporary-file writes and transactional startup validation.

---

## 2. Features

### Role-Based Menus
- **Main Menu (`MainProgram`)**
  1. Librarian Menu
  2. Member Menu
  0. Save & Exit
- **Librarian Menu (`Librarian` — ID `0`)**
  1. **Register Member** — Assigns an auto-incremented Member ID and validates non-blank name and department.
  2. **Add Book** — Assigns an auto-incremented Book ID and validates title, author, and category (accepts category name case-insensitively or numeric shortcut `1–4`: `Programming`, `Science`, `Literature`, `Other`).
  3. **View Books** — Displays catalog details along with live `Available` / `Issued` status.
  4. **Issue Book** — Links a valid Member ID and available Book ID into a new `ISSUED` loan with a generated Loan ID.
  5. **Return Book** — Transitions an active `ISSUED` loan to `RETURNED`.
  6. **View Loans and Reports** — Lists all loans and generates summary statistics saved to `data/report.txt`.
  0. Back to Main Menu
- **Member Menu (Authenticated by Member ID)**
  1. **View My Profile** — Displays Member ID, Name, and Department.
  2. **View Books** — Displays all catalog books and live availability.
  3. **View My Borrowing History** — Displays all past and active loans for the member with book titles.
  0. Back to Main Menu

### Business Rules & Reliability
- **Borrowing Limit:** Each member can hold at most **2 active (`ISSUED`) loans** at a time (`LibraryService.MAX_ACTIVE_LOANS_PER_MEMBER = 2`).
- **Single-Copy Availability:** An issued book cannot be issued again until it is returned (`LoanStatus.RETURNED`).
- **Input & Delimiter Safety:** Trims whitespace and rejects `|` or newline characters in user input to prevent corrupting pipe-delimited records.
- **Atomic File Writes:** Saves data to `<filename>.tmp` first and replaces the target file using `StandardCopyOption.ATOMIC_MOVE` (with `REPLACE_EXISTING` fallback).
- **Transactional Load & Corruption Guard:** Validates all IDs, categories, member/book foreign references, loan statuses, and borrowing limits into temporary collections before applying state; if startup loading fails, existing data files are protected from accidental overwrite on exit.

---

## 3. Tech Stack

| Layer | Technology / API |
| :--- | :--- |
| **Language** | Java 21 (JDK 21) |
| **Core Paradigms** | OOP (Abstraction, Inheritance, Polymorphism, Encapsulation), Enums |
| **Collections** | `List` / `ArrayList`, `Set` / `HashSet`, `Map` / `HashMap` |
| **File I/O** | Java NIO.2 (`Files`, `Path`, `Paths`, `StandardCopyOption`, UTF-8) |
| **IDE / Build** | IntelliJ IDEA (`.iml`) & Standard `javac` / `java` CLI |
| **Storage** | Local Flat-File Persistence (`data/*.txt`) |
| **Version Control** | Git & GitHub |

---

## 4. Project Structure

```text
Library-Book-Management-System/
├── .gitignore
├── Library-Book-Management-System.iml
├── README.md
├── data/
│   ├── books.txt          # Persisted book catalog
│   ├── loans.txt          # Persisted issue/return loan records
│   ├── members.txt        # Persisted registered members
│   └── report.txt         # Generated library analytics summary
└── src/
    └── com/codegnan/app/
        ├── model/
        │   ├── Book.java
        │   ├── Librarian.java
        │   ├── Loan.java
        │   ├── LoanStatus.java
        │   ├── Member.java
        │   └── User.java
        ├── program/
        │   └── MainProgram.java
        └── service/
            ├── FileManager.java
            └── LibraryService.java
```

---

## 5. Setup and Run Commands

### Prerequisites
- **Java Development Kit (JDK) 21** or higher installed (`java -version` and `javac -version`).
- **Git** (optional, for cloning).

### Option A: Command Line (Windows PowerShell / CMD)

```powershell
# 1. Clone the repository
git clone https://github.com/sumithra-t/Library-Book-Management-System.git
cd Library-Book-Management-System

# 2. Compile all Java sources targeting Java 21
New-Item -ItemType Directory -Force out\production\Library-Book-Management-System | Out-Null
$sources = Get-ChildItem -Path src -Filter *.java -Recurse | Select-Object -ExpandProperty FullName
javac --release 21 -d out\production\Library-Book-Management-System $sources

# 3. Run the application from the project root (so ./data is resolved correctly)
java -cp out\production\Library-Book-Management-System com.codegnan.app.program.MainProgram
```

### Option B: Command Line (macOS / Linux / Git Bash)

```bash
git clone https://github.com/sumithra-t/Library-Book-Management-System.git
cd Library-Book-Management-System

mkdir -p out/production/Library-Book-Management-System
javac --release 21 -d out/production/Library-Book-Management-System $(find src -name "*.java")
java -cp out/production/Library-Book-Management-System com.codegnan.app.program.MainProgram
```

### Option C: IntelliJ IDEA
1. Open the `Library-Book-Management-System` folder in **IntelliJ IDEA**.
2. Go to **File -> Project Structure -> Project** and verify **SDK** is set to **JDK 21** (language level 21).
3. Ensure the Working Directory in the Run Configuration is the project root (`Library-Book-Management-System`) so `data/` loads from the root folder.
4. Run `src/com/codegnan/app/program/MainProgram.java`.

---

## 6. Environment Variables

**No environment variables, API keys, or external database credentials are required.**

- The application uses relative local directory `data/` (created automatically by `FileManager.createDataFolder()` if absent).
- Ensure the current working directory when launching `MainProgram` is the repository root so `data/members.txt`, `data/books.txt`, `data/loans.txt`, and `data/report.txt` are read from and saved to the expected folder.

---

## 7. API & Database / Persistence Notes

This is a **standalone console application** (no HTTP/REST server or external SQL database). Application state is managed through the **Service Layer API** and persisted in **pipe-delimited (`|`) UTF-8 files** under `data/`.

### Service & Persistence Layer (`com.codegnan.app.service`)
- **`LibraryService`**:
  - `registerMember(name, department)` / `registerBook(title, author, category)`
  - `findMember(memberId)` / `findBook(bookId)` / `isBookAvailable(bookId)`
  - `issueBook(memberId, bookId)` / `returnBook(loanId)`
  - `showBooks()` / `showMembers()` / `showLoans()` / `showMemberHistory(memberId)` / `showReports()`
  - `saveData()` / `loadData()`
- **`FileManager`**:
  - `createDataFolder()` — Ensures `data/` exists.
  - `saveFile(fileName, data)` — Writes UTF-8 lines to `<fileName>.tmp` and performs an atomic replace.
  - `readFile(fileName)` — Reads UTF-8 lines safely (returns an empty list if the file does not yet exist).

### File-Based Storage Schema (`data/*.txt`)

| File | Format (Pipe-Delimited) | Example Record | Validation Enforced on `loadData()` |
| :--- | :--- | :--- | :--- |
| `data/members.txt` | `id\|name\|department` | `1\|Ananya Rao\|CSE` | Positive integer `id`, unique `id`, 3 non-blank fields |
| `data/books.txt` | `id\|title\|author\|category` | `1\|Java Basics\|R Kumar\|Programming` | Positive integer `id`, unique `id`, 4 fields, valid category |
| `data/loans.txt` | `id\|memberId\|bookId\|status` | `1\|1\|1\|RETURNED` | Valid `id`, existing `memberId` & `bookId`, `ISSUED`/`RETURNED`, max 2 active loans/member, max 1 active loan/book |
| `data/report.txt` | Formatted Summary Text | `Total Members: 4` | Regenerated automatically when viewing reports (`Option 6`) |

---

## 8. Team Member Contributions

**Workspace Type:** Solo Project — **Tappeta Sumithra** (`CDG-HYD-JFS-060`)

| Area | Contribution Details |
| :--- | :--- |
| **Object-Oriented Domain Model** | Designed abstract `User` base class, `Librarian` and `Member` subclasses, `Book`, `Loan`, and `LoanStatus` enum (`com.codegnan.app.model`). |
| **Business Logic & Reporting** | Implemented `LibraryService` with member/book registration, category validation, max-2-book borrowing enforcement, case-insensitive distinct author counting, and analytics reporting. |
| **File Persistence Engine** | Built `FileManager` using Java NIO.2 UTF-8 I/O, atomic `.tmp` writes, and transactional data loading/integrity validation. |
| **Console UI & Validation** | Implemented `MainProgram` menu-driven workflows for Librarian and Member roles with safe input parsing and session persistence guards. |
| **Testing & Documentation** | Verified compilation (`JDK 21`), end-to-end console workflows, unit test scenarios, GitHub repository setup, and Codegnan project presentation. |
