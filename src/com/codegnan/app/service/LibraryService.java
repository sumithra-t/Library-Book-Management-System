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

    private static final String[] DEFAULT_CATEGORIES = {
            "Programming", "Science", "Literature", "Other"
    };

    private final String[] categories;

    private final ArrayList<Member> members = new ArrayList<>();
    private final ArrayList<Book> books = new ArrayList<>();
    private final ArrayList<Loan> loans = new ArrayList<>();

    private int nextMemberId = 1;
    private int nextBookId = 1;
    private int nextLoanId = 1;

    public LibraryService() {
        this(DEFAULT_CATEGORIES);
    }

    private LibraryService(String[] categories) {
        this.categories = categories.clone();
    }

    public String[] getCategories() {
        return categories.clone();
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

        Member newMember = new Member(nextMemberId, cleanName, cleanDepartment);
        List<String> lines = serializeMembers(members);
        lines.add(formatMemberLine(newMember));

        if (!FileManager.saveMembers(lines)) {
            System.out.println("Member registration canceled because saving failed.");
            return false;
        }

        members.add(newMember);
        System.out.println("Member " + nextMemberId + " saved.");
        System.out.println("Record saved.");
        nextMemberId++;
        return true;
    }

    public boolean addBook(String title, String author, String categoryInput) {
        String cleanTitle = sanitizeField(title, "Book title");
        String cleanAuthor = sanitizeField(author, "Author name");
        if (cleanTitle == null || cleanAuthor == null) {
            return false;
        }

        String resolvedCategory = resolveCategory(categoryInput);
        if (resolvedCategory == null) {
            System.out.println("Invalid book category. Choose 1-" + categories.length + ".");
            return false;
        }

        Book newBook = new Book(nextBookId, cleanTitle, cleanAuthor, resolvedCategory);
        List<String> lines = serializeBooks(books);
        lines.add(formatBookLine(newBook));

        if (!FileManager.saveBooks(lines)) {
            System.out.println("Book addition canceled because saving failed.");
            return false;
        }

        books.add(newBook);
        System.out.println("Book " + nextBookId + " saved.");
        System.out.println("Record saved.");
        nextBookId++;
        return true;
    }

    public void showBooks() {
        if (books.isEmpty()) {
            System.out.println("No records found.");
            return;
        }

        for (Book book : books) {
            book.showDetails();
            if (isBookAvailable(book.getId())) {
                System.out.println("Availability: Available");
            } else {
                System.out.println("Availability: Currently issued");
            }
            System.out.println();
        }
    }

    public Member findMember(int memberId) {
        for (Member member : members) {
            if (member.getId() == memberId) {
                return member;
            }
        }
        return null;
    }

    public boolean issueBook(int memberId, int bookId) {
        Member member = findMember(memberId);
        if (member == null) {
            System.out.println("Member not found.");
            return false;
        }

        Book book = findBook(bookId);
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

        Loan newLoan = new Loan(nextLoanId, memberId, bookId);
        List<String> lines = serializeLoans(loans);
        lines.add(formatLoanLine(newLoan.getId(), newLoan.getMemberId(), newLoan.getBookId(), newLoan.getStatus()));

        if (!FileManager.saveLoans(lines)) {
            System.out.println("Book issue canceled because saving failed.");
            return false;
        }

        loans.add(newLoan);
        System.out.println("Loan " + nextLoanId + " saved. Status: ISSUED");
        System.out.println("Record saved.");
        nextLoanId++;
        return true;
    }

    public boolean returnBook(int loanId) {
        Loan targetLoan = null;
        for (Loan loan : loans) {
            if (loan.getId() == loanId) {
                targetLoan = loan;
                break;
            }
        }

        if (targetLoan == null) {
            System.out.println("Loan not found.");
            return false;
        }

        if (targetLoan.getStatus() != LoanStatus.ISSUED) {
            System.out.println("Loan is already returned.");
            return false;
        }

        List<String> lines = new ArrayList<>();
        for (Loan loan : loans) {
            LoanStatus statusToWrite = (loan == targetLoan) ? LoanStatus.RETURNED : loan.getStatus();
            lines.add(formatLoanLine(loan.getId(), loan.getMemberId(), loan.getBookId(), statusToWrite));
        }

        if (!FileManager.saveLoans(lines)) {
            System.out.println("Book return canceled because saving failed.");
            return false;
        }

        targetLoan.markReturned();
        System.out.println("Loan " + targetLoan.getId() + " saved. Status: RETURNED");
        System.out.println("Book " + targetLoan.getBookId() + " is now available.");
        System.out.println("Record saved.");
        return true;
    }

    public void showLoans() {
        if (loans.isEmpty()) {
            System.out.println("No records found.");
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
            System.out.println("No records found.");
        }
    }

    public void showReport() {
        ReportTotals totals = calculateReportTotals();

        System.out.println("\n===== LIBRARY REPORT =====");
        System.out.println("Total Members: " + totals.totalMembers);
        System.out.println("Total Book Copies: " + totals.totalBooks);
        System.out.println("Issued Books: " + totals.issuedBooks);
        System.out.println("Available Books: " + totals.availableBooks);
        System.out.println("Total Loans: " + totals.totalLoans);
        System.out.println("Returned Books: " + totals.returnedLoans);
        System.out.println("Distinct Authors: " + totals.distinctAuthors);
    }

    public boolean saveReport() {
        ReportTotals totals = calculateReportTotals();
        List<String> reportData = new ArrayList<>();
        reportData.add("LIBRARY REPORT");
        reportData.add("-------------------------");
        reportData.add("Total Members: " + totals.totalMembers);
        reportData.add("Total Book Copies: " + totals.totalBooks);
        reportData.add("Issued Books: " + totals.issuedBooks);
        reportData.add("Available Books: " + totals.availableBooks);
        reportData.add("Total Loans: " + totals.totalLoans);
        reportData.add("Returned Books: " + totals.returnedLoans);
        reportData.add("Distinct Authors: " + totals.distinctAuthors);

        if (!FileManager.saveReport(reportData)) {
            System.out.println("Report could not be saved.");
            return false;
        }

        System.out.println("Report saved to report.txt.");
        System.out.println("Record saved.");
        return true;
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

        List<String> memberData = FileManager.loadMembers();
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

        List<String> bookData = FileManager.loadBooks();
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

        List<String> loanData = FileManager.loadLoans();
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
                    throw new IllegalArgumentException("Duplicate active book loan in loans.txt at line " + (i + 1));
                }
                int count = activeMemberCounts.getOrDefault(memberId, 0);
                if (count >= MAX_ACTIVE_LOANS_PER_MEMBER) {
                    throw new IllegalArgumentException("Member exceeds two active loans in loans.txt at line " + (i + 1));
                }
                activeMemberCounts.put(memberId, count + 1);
            }

            loadedLoans.add(loan);
            maxLoanId = Math.max(maxLoanId, id);
        }

        members.clear();
        members.addAll(loadedMembers);
        books.clear();
        books.addAll(loadedBooks);
        loans.clear();
        loans.addAll(loadedLoans);

        nextMemberId = maxMemberId + 1;
        nextBookId = maxBookId + 1;
        nextLoanId = maxLoanId + 1;

        System.out.println("Library data loaded successfully.");
    }

    private Book findBook(int bookId) {
        for (Book book : books) {
            if (book.getId() == bookId) {
                return book;
            }
        }
        return null;
    }

    private boolean isBookAvailable(int bookId) {
        for (Loan loan : loans) {
            if (loan.getBookId() == bookId && loan.getStatus() == LoanStatus.ISSUED) {
                return false;
            }
        }
        return true;
    }

    private int countAuthors() {
        HashSet<String> authors = new HashSet<>();
        for (Book book : books) {
            authors.add(book.getAuthor().trim().toUpperCase(Locale.ROOT));
        }
        return authors.size();
    }

    private ReportTotals calculateReportTotals() {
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
        return new ReportTotals(
                members.size(),
                books.size(),
                issued,
                available,
                loans.size(),
                returned,
                countAuthors()
        );
    }

    private List<String> serializeMembers(List<Member> source) {
        List<String> lines = new ArrayList<>();
        for (Member member : source) {
            lines.add(formatMemberLine(member));
        }
        return lines;
    }

    private List<String> serializeBooks(List<Book> source) {
        List<String> lines = new ArrayList<>();
        for (Book book : source) {
            lines.add(formatBookLine(book));
        }
        return lines;
    }

    private List<String> serializeLoans(List<Loan> source) {
        List<String> lines = new ArrayList<>();
        for (Loan loan : source) {
            lines.add(formatLoanLine(loan.getId(), loan.getMemberId(), loan.getBookId(), loan.getStatus()));
        }
        return lines;
    }

    private String formatMemberLine(Member member) {
        return member.getId() + "|" + member.getName() + "|" + member.getDepartment();
    }

    private String formatBookLine(Book book) {
        return book.getId() + "|" + book.getTitle() + "|" + book.getAuthor() + "|" + book.getCategory();
    }

    private String formatLoanLine(int id, int memberId, int bookId, LoanStatus status) {
        return id + "|" + memberId + "|" + bookId + "|" + status;
    }

    private String sanitizeField(String value, String fieldLabel) {
        if (value == null || value.isBlank()) {
            System.out.println(fieldLabel + " is required.");
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.contains("|") || trimmed.contains("\n") || trimmed.contains("\r")) {
            System.out.println(fieldLabel + " cannot contain '|' or line breaks.");
            return null;
        }
        return trimmed;
    }

    private String resolveCategory(String input) {
        if (input == null || input.isBlank()) {
            return null;
        }
        String trimmed = input.trim();

        try {
            int choice = Integer.parseInt(trimmed);
            if (choice >= 1 && choice <= categories.length) {
                return categories[choice - 1];
            }
            return null;
        } catch (NumberFormatException ignored) {
            return resolveCategoryNameOnly(trimmed);
        }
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

    private record ReportTotals(
            int totalMembers,
            int totalBooks,
            int issuedBooks,
            int availableBooks,
            int totalLoans,
            int returnedLoans,
            int distinctAuthors
    ) {
    }
}
