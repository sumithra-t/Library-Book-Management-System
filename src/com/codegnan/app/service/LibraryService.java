package com.codegnan.app.service;

import com.codegnan.app.model.Book;
import com.codegnan.app.model.Loan;
import com.codegnan.app.model.LoanStatus;
import com.codegnan.app.model.Member;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Core business service managing members, books, loans, reports, and text-file persistence.
 */
public class LibraryService {

    public static final int MAX_ACTIVE_LOANS_PER_MEMBER = 2;

    private final String[] categories = {
            "Programming", "Science", "Literature", "Other"
    };

    private List<Member> members = new ArrayList<>();
    private List<Book> books = new ArrayList<>();
    private List<Loan> loans = new ArrayList<>();

    private int nextMemberId = 1;
    private int nextBookId = 1;
    private int nextLoanId = 1;

    public List<String> getCategories() {
        return List.of(categories);
    }

    public List<Member> getMembers() {
        return List.copyOf(members);
    }

    public List<Book> getBooks() {
        return List.copyOf(books);
    }

    public List<Loan> getLoans() {
        return List.copyOf(loans);
    }

    public void showCategories() {
        System.out.println("\n===== BOOK CATEGORIES =====");
        for (int i = 0; i < categories.length; i++) {
            System.out.println((i + 1) + ". " + categories[i]);
        }
    }

    public boolean registerMember(String name, String department) {
        String cleanName = sanitizeField(name, "Member name");
        String cleanDepartment = sanitizeField(department, "Department");
        if (cleanName == null || cleanDepartment == null) {
            return false;
        }

        Member member = new Member(nextMemberId, cleanName, cleanDepartment);
        members.add(member);

        System.out.println("Member registered successfully.");
        System.out.println("Member ID: " + nextMemberId);

        nextMemberId++;
        return true;
    }

    public boolean registerBook(String title, String author, String category) {
        String cleanTitle = sanitizeField(title, "Book title");
        String cleanAuthor = sanitizeField(author, "Author name");
        if (cleanTitle == null || cleanAuthor == null) {
            return false;
        }

        String resolvedCategory = resolveCategory(category);
        if (resolvedCategory == null) {
            System.out.println("Invalid book category. Choose 1-" + categories.length + " or a valid category name.");
            return false;
        }

        Book book = new Book(nextBookId, cleanTitle, cleanAuthor, resolvedCategory);
        books.add(book);

        System.out.println("Book added successfully.");
        System.out.println("Book ID: " + nextBookId);

        nextBookId++;
        return true;
    }

    public boolean addMember(Member member) {
        if (member == null || member.getId() <= 0 || findMember(member.getId()) != null) {
            return false;
        }
        if (containsUnsafeDelimiter(member.getName()) || containsUnsafeDelimiter(member.getDepartment())) {
            return false;
        }

        members.add(member);
        if (member.getId() >= nextMemberId) {
            nextMemberId = member.getId() + 1;
        }
        return true;
    }

    public boolean addBook(Book book) {
        if (book == null || book.getId() <= 0 || findBook(book.getId()) != null) {
            return false;
        }
        if (containsUnsafeDelimiter(book.getTitle())
                || containsUnsafeDelimiter(book.getAuthor())
                || resolveCategory(book.getCategory()) == null) {
            return false;
        }

        books.add(book);
        if (book.getId() >= nextBookId) {
            nextBookId = book.getId() + 1;
        }
        return true;
    }

    public void showMembers() {
        if (members.isEmpty()) {
            System.out.println("No members found.");
            return;
        }

        for (Member member : members) {
            member.showProfile();
            System.out.println();
        }
    }

    public void showBooks() {
        if (books.isEmpty()) {
            System.out.println("No books found.");
            return;
        }

        for (Book book : books) {
            book.showDetails();
            if (isBookAvailable(book.getId())) {
                System.out.println("Availability: Available");
            } else {
                System.out.println("Availability: Issued");
            }
            System.out.println();
        }
    }

    public int countAuthors() {
        Set<String> authors = new HashSet<>();
        for (Book book : books) {
            authors.add(book.getAuthor().trim().toUpperCase(Locale.ROOT));
        }
        return authors.size();
    }

    public Member findMember(int memberId) {
        for (Member member : members) {
            if (member.getId() == memberId) {
                return member;
            }
        }
        return null;
    }

    public Book findBook(int bookId) {
        for (Book book : books) {
            if (book.getId() == bookId) {
                return book;
            }
        }
        return null;
    }

    public boolean isBookAvailable(int bookId) {
        for (Loan loan : loans) {
            if (loan.getBookId() == bookId && loan.getStatus() == LoanStatus.ISSUED) {
                return false;
            }
        }
        return true;
    }

    public boolean issueBook(int memberId, int bookId) {
        Member member = findMember(memberId);
        Book book = findBook(bookId);

        if (member == null) {
            System.out.println("Member not found.");
            return false;
        }

        if (book == null) {
            System.out.println("Book not found.");
            return false;
        }

        if (!isBookAvailable(bookId)) {
            System.out.println("Book is already issued.");
            return false;
        }

        int activeCount = 0;
        for (Loan loan : loans) {
            if (loan.getMemberId() == memberId && loan.getStatus() == LoanStatus.ISSUED) {
                activeCount++;
            }
        }

        if (activeCount >= MAX_ACTIVE_LOANS_PER_MEMBER) {
            System.out.println("Member cannot borrow more than two books.");
            return false;
        }

        Loan loan = new Loan(nextLoanId, memberId, bookId);
        loans.add(loan);

        System.out.println("Book issued successfully. Loan ID: " + nextLoanId);
        nextLoanId++;
        return true;
    }

    public boolean returnBook(int loanId) {
        for (Loan loan : loans) {
            if (loan.getId() == loanId) {
                if (loan.markReturned()) {
                    System.out.println("Book returned successfully.");
                    return true;
                }
                System.out.println("Book is already returned.");
                return false;
            }
        }

        System.out.println("Loan not found.");
        return false;
    }

    public void showLoans() {
        if (loans.isEmpty()) {
            System.out.println("No loan records found.");
            return;
        }

        for (Loan loan : loans) {
            loan.showLoanDetails();
            System.out.println();
        }
    }

    public void showMemberHistory(int memberId) {
        if (findMember(memberId) == null) {
            System.out.println("Member not found.");
            return;
        }

        boolean found = false;
        for (Loan loan : loans) {
            if (loan.getMemberId() == memberId) {
                loan.showLoanDetails();
                Book book = findBook(loan.getBookId());
                if (book != null) {
                    System.out.println("Book Title: " + book.getTitle());
                }
                System.out.println();
                found = true;
            }
        }

        if (!found) {
            System.out.println("No borrowing history found.");
        }
    }

    public void showReports() {
        int issued = 0;
        int returned = 0;

        for (Loan loan : loans) {
            if (loan.getStatus() == LoanStatus.ISSUED) {
                issued++;
            } else {
                returned++;
            }
        }

        int available = Math.max(0, books.size() - issued);

        System.out.println("\n===== LIBRARY REPORT =====");
        System.out.println("Total Members: " + members.size());
        System.out.println("Total Book Copies: " + books.size());
        System.out.println("Issued Books: " + issued);
        System.out.println("Available Books: " + available);
        System.out.println("Total Loans: " + loans.size());
        System.out.println("Returned Books: " + returned);
        System.out.println("Distinct Authors: " + countAuthors());

        saveReport(issued, returned, available);
    }

    private void saveReport(int issued, int returned, int available) {
        List<String> reportData = new ArrayList<>();
        reportData.add("LIBRARY REPORT");
        reportData.add("-------------------------");
        reportData.add("Total Members: " + members.size());
        reportData.add("Total Book Copies: " + books.size());
        reportData.add("Issued Books: " + issued);
        reportData.add("Available Books: " + available);
        reportData.add("Total Loans: " + loans.size());
        reportData.add("Returned Books: " + returned);
        reportData.add("Distinct Authors: " + countAuthors());

        if (FileManager.saveFile("report.txt", reportData)) {
            System.out.println("Report saved to report.txt");
        }
    }

    public boolean saveData() {
        List<String> memberData = new ArrayList<>();
        for (Member member : members) {
            memberData.add(member.getId() + "|" + member.getName() + "|" + member.getDepartment());
        }
        boolean membersSaved = FileManager.saveFile("members.txt", memberData);

        List<String> bookData = new ArrayList<>();
        for (Book book : books) {
            bookData.add(book.getId() + "|" + book.getTitle() + "|" + book.getAuthor() + "|" + book.getCategory());
        }
        boolean booksSaved = FileManager.saveFile("books.txt", bookData);

        List<String> loanData = new ArrayList<>();
        for (Loan loan : loans) {
            loanData.add(loan.getId() + "|" + loan.getMemberId() + "|" + loan.getBookId() + "|" + loan.getStatus());
        }
        boolean loansSaved = FileManager.saveFile("loans.txt", loanData);

        return membersSaved && booksSaved && loansSaved;
    }

    /**
     * Loads members, books, and loans transactionally so a validation error never leaves partial state.
     */
    public void loadData() throws IOException {
        List<Member> loadedMembers = new ArrayList<>();
        List<Book> loadedBooks = new ArrayList<>();
        List<Loan> loadedLoans = new ArrayList<>();

        Set<Integer> memberIds = new HashSet<>();
        Set<Integer> bookIds = new HashSet<>();
        Set<Integer> loanIds = new HashSet<>();
        Set<Integer> activeBooks = new HashSet<>();
        Map<Integer, Integer> activeMemberCounts = new HashMap<>();

        int maxMemberId = 0;
        int maxBookId = 0;
        int maxLoanId = 0;

        List<String> memberData = FileManager.readFile("members.txt");
        for (int i = 0; i < memberData.size(); i++) {
            String line = memberData.get(i);
            if (line.isBlank()) {
                continue;
            }
            String[] parts = line.split("\\|", -1);
            if (parts.length != 3 || parts[1].isBlank() || parts[2].isBlank()) {
                throw new IllegalArgumentException("Invalid members.txt at line " + (i + 1));
            }

            int id = parseId(parts[0], "members.txt", i + 1);
            if (!memberIds.add(id)) {
                throw new IllegalArgumentException("Duplicate member ID in members.txt at line " + (i + 1));
            }

            loadedMembers.add(new Member(id, parts[1].trim(), parts[2].trim()));
            maxMemberId = Math.max(maxMemberId, id);
        }

        List<String> bookData = FileManager.readFile("books.txt");
        for (int i = 0; i < bookData.size(); i++) {
            String line = bookData.get(i);
            if (line.isBlank()) {
                continue;
            }
            String[] parts = line.split("\\|", -1);
            if (parts.length != 4 || parts[1].isBlank() || parts[2].isBlank() || parts[3].isBlank()) {
                throw new IllegalArgumentException("Invalid books.txt at line " + (i + 1));
            }

            int id = parseId(parts[0], "books.txt", i + 1);
            if (!bookIds.add(id)) {
                throw new IllegalArgumentException("Duplicate book ID in books.txt at line " + (i + 1));
            }

            String validCategory = resolveCategoryNameOnly(parts[3].trim());
            if (validCategory == null) {
                throw new IllegalArgumentException("Invalid category in books.txt at line " + (i + 1));
            }

            loadedBooks.add(new Book(id, parts[1].trim(), parts[2].trim(), validCategory));
            maxBookId = Math.max(maxBookId, id);
        }

        List<String> loanData = FileManager.readFile("loans.txt");
        for (int i = 0; i < loanData.size(); i++) {
            String line = loanData.get(i);
            if (line.isBlank()) {
                continue;
            }
            String[] parts = line.split("\\|", -1);
            if (parts.length != 4) {
                throw new IllegalArgumentException("Invalid loans.txt at line " + (i + 1));
            }

            int id = parseId(parts[0], "loans.txt", i + 1);
            int memberId = parseId(parts[1], "loans.txt", i + 1);
            int bookId = parseId(parts[2], "loans.txt", i + 1);

            if (!loanIds.add(id)) {
                throw new IllegalArgumentException("Duplicate loan ID in loans.txt at line " + (i + 1));
            }
            if (!memberIds.contains(memberId)) {
                throw new IllegalArgumentException("Member not found in loans.txt at line " + (i + 1));
            }
            if (!bookIds.contains(bookId)) {
                throw new IllegalArgumentException("Book not found in loans.txt at line " + (i + 1));
            }

            LoanStatus status;
            try {
                status = LoanStatus.valueOf(parts[3].trim());
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Invalid loan status in loans.txt at line " + (i + 1));
            }

            Loan loan = new Loan(id, memberId, bookId);
            if (status == LoanStatus.RETURNED) {
                loan.markReturned();
            } else {
                if (!activeBooks.add(bookId)) {
                    throw new IllegalArgumentException("Book has multiple active loans at line " + (i + 1));
                }
                int count = activeMemberCounts.getOrDefault(memberId, 0);
                if (count >= MAX_ACTIVE_LOANS_PER_MEMBER) {
                    throw new IllegalArgumentException("Member has more than two active loans at line " + (i + 1));
                }
                activeMemberCounts.put(memberId, count + 1);
            }

            loadedLoans.add(loan);
            maxLoanId = Math.max(maxLoanId, id);
        }

        this.members = loadedMembers;
        this.books = loadedBooks;
        this.loans = loadedLoans;
        this.nextMemberId = maxMemberId + 1;
        this.nextBookId = maxBookId + 1;
        this.nextLoanId = maxLoanId + 1;

        System.out.println("Library data loaded successfully.");
    }

    private String sanitizeField(String value, String fieldLabel) {
        if (value == null || value.isBlank()) {
            System.out.println(fieldLabel + " is required.");
            return null;
        }
        String trimmed = value.trim();
        if (containsUnsafeDelimiter(trimmed)) {
            System.out.println(fieldLabel + " cannot contain '|' or line breaks.");
            return null;
        }
        return trimmed;
    }

    private boolean containsUnsafeDelimiter(String value) {
        return value == null || value.isBlank()
                || value.contains("|")
                || value.contains("\n")
                || value.contains("\r");
    }

    private String resolveCategory(String input) {
        if (input == null || input.isBlank()) {
            return null;
        }
        String trimmed = input.trim();

        try {
            int index = Integer.parseInt(trimmed);
            if (index >= 1 && index <= categories.length) {
                return categories[index - 1];
            }
        } catch (NumberFormatException ignored) {
            // Fall through to category name matching
        }

        return resolveCategoryNameOnly(trimmed);
    }

    private String resolveCategoryNameOnly(String input) {
        for (String item : categories) {
            if (item.equalsIgnoreCase(input)) {
                return item;
            }
        }
        return null;
    }

    private int parseId(String value, String fileName, int lineNumber) {
        try {
            int id = Integer.parseInt(value.trim());
            if (id <= 0) {
                throw new NumberFormatException();
            }
            return id;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid ID in " + fileName + " at line " + lineNumber);
        }
    }
}
