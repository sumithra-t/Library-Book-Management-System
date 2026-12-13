# Library-Book-Management-System

Core Java (JDK 21) console-based Library Book Management System using Object-Oriented Programming, Arrays, Collections, and UTF-8 File Handling.

## 1. Project Overview

The **Library Book Management System** is a role-based, menu-driven Java console application built for a small college library to store member and book records, track which member borrowed each physical copy, and record returns.

Libraries relying on informal notes or manual registers struggle to track available copies and active borrowers, leading to duplicate issues and missed borrowing limits. This application solves that by providing strict `Scanner` validation, real-time copy availability, a two-book active loan limit per member, distinct-author reporting, and crash-resistant UTF-8 text-file persistence across restarts.

## 2. Key Features

### Member Records Module
- Built-in `Librarian` (ID `0`) registers members with required name and department and auto-generated IDs starting at `1`.
- Members access the Member Menu using their Member ID (no passwords) to view their profile, browse books, and view only their own borrowing history.

### Book Catalogue Module
- Adds physical book copies with unique generated IDs, title, author, and category selected from a fixed `String[4]` menu (`1. Programming`, `2. Science`, `3. Literature`, `4. Other`) with bounds-checked indexing.
- Displays every copy with its ID and live `Available` or `Currently issued` availability status.

### Book Issue and Return Module
- Issues available books as `ISSUED` loans after verifying existing member and book IDs, refusing duplicate active loans on a book and enforcing a maximum of 2 active loans per member.
- Transitions active `ISSUED` loans to `RETURNED`, refuses a second return, and preserves returned loan history so copies can be re-issued.

### Simple Reports & Persistence Module
- Displays total members, total copies, issued/available copies, total/returned loans, and distinct authors counted via `HashSet` (`.trim().toUpperCase(Locale.ROOT)`), with a `Save report` prompt to write `data/report.txt`.
- Uses UTF-8 `BufferedReader` and `BufferedWriter` (`Files.newBufferedReader` / `Files.newBufferedWriter` with `try-with-resources`), transactional startup validation (stopping with filename and line number on errors), and atomic `.tmp` + `Files.move(..., REPLACE_EXISTING)` saves per affected file with in-memory rollback on failure.

## 3. User Roles, OOP & Data Structures

- **Roles:** **Librarian** (`ID 0`: Register member, Add book, View books, Issue book, Return book, View loans and reports) and **Member** (`Member ID`: View my profile, View books, View my borrowing history).
- **OOP (`com.codegnan.app.model`):** Abstract `User` base class, `Librarian` and `Member` subclasses (inheritance, private fields/encapsulation, abstraction, polymorphism via `User.showProfile()`), `Book`, `Loan`, and `LoanStatus` enum (`ISSUED`, `RETURNED`).
- **Arrays & Collections:** `String[4]` for categories (`clone()` copy protection), `ArrayList` for `members`, `books`, and `loans`, and `HashSet<String>` for distinct authors.
- **Data Files (`data/`):** `members.txt` (`id|name|department`), `books.txt` (`id|title|author|category`), `loans.txt` (`id|memberId|bookId|status`), and `report.txt`.

## 4. Project Structure

```text
Library-Book-Management-System/
├── data/
│   ├── members.txt
│   ├── books.txt
│   ├── loans.txt
│   └── report.txt
├── src/com/codegnan/app/
│   ├── model/             # User, Librarian, Member, Book, Loan, LoanStatus
│   ├── service/           # LibraryService, FileManager
│   └── program/           # MainProgram
├── .gitignore
├── Library-Book-Management-System.iml
└── README.md
```




