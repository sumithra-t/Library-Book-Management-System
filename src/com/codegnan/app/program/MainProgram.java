package com.codegnan.app.program;

import com.codegnan.app.model.Librarian;
import com.codegnan.app.model.Member;
import com.codegnan.app.service.FileManager;
import com.codegnan.app.service.LibraryService;

import java.util.Scanner;

/**
 * Console entry point for the Library Book Management System.
 */
public class MainProgram {

    private static final Scanner sc = new Scanner(System.in);
    private static final LibraryService service = new LibraryService();
    private static final Librarian librarian = new Librarian();

    private static boolean loadFailed = false;
    private static boolean hasSessionChanges = false;

    public static void main(String[] args) {

        FileManager.createDataFolder();

        System.out.println("\n===== LOADING LIBRARY DATA =====");

        try {
            service.loadData();
        } catch (Exception e) {
            loadFailed = true;
            System.out.println("Loading failed: " + e.getMessage());
            System.out.println("Existing data files were preserved and will not be overwritten unless changes are saved.");
        }

        int choice;

        do {
            System.out.println("\n===== LIBRARY MANAGEMENT SYSTEM =====");
            System.out.println("1. Librarian Menu");
            System.out.println("2. Member Menu");
            System.out.println("0. Exit");
            System.out.print("Enter your choice: ");

            choice = readInt();

            switch (choice) {
                case 1 -> showLibrarianMenu();
                case 2 -> showMemberMenu();
                case 0 -> {
                    if (!loadFailed || hasSessionChanges) {
                        service.saveData();
                        System.out.println("Library data saved.");
                    } else {
                        System.out.println("Skipped saving to protect existing data files after load error.");
                    }
                    System.out.println("Thank you!");
                }
                default -> System.out.println("Invalid choice. Try again.");
            }

        } while (choice != 0);

        sc.close();
    }

    public static void showLibrarianMenu() {

        System.out.println();
        librarian.showProfile();

        int choice;

        do {
            System.out.println("\n===== LIBRARIAN MENU =====");
            System.out.println("1. Register Member");
            System.out.println("2. Add Book");
            System.out.println("3. View Books");
            System.out.println("4. Issue Book");
            System.out.println("5. Return Book");
            System.out.println("6. View Loans and Reports");
            System.out.println("0. Back");
            System.out.print("Enter your choice: ");

            choice = readInt();

            switch (choice) {
                case 1 -> {
                    System.out.print("Enter member name: ");
                    String name = readLineSafe();

                    System.out.print("Enter department: ");
                    String department = readLineSafe();

                    if (name.isBlank() || department.isBlank()) {
                        System.out.println("Name and department are required.");
                    } else if (service.registerMember(name, department)) {
                        hasSessionChanges = true;
                        service.saveData();
                    }
                }
                case 2 -> {
                    System.out.print("Enter book title: ");
                    String title = readLineSafe();

                    System.out.print("Enter author name: ");
                    String author = readLineSafe();

                    service.showCategories();
                    System.out.print("Enter category (name or 1-4): ");
                    String category = readLineSafe();

                    if (title.isBlank() || author.isBlank() || category.isBlank()) {
                        System.out.println("Title, author, and category are required.");
                    } else if (service.registerBook(title, author, category)) {
                        hasSessionChanges = true;
                        service.saveData();
                    }
                }
                case 3 -> service.showBooks();
                case 4 -> {
                    System.out.print("Enter Member ID: ");
                    int memberId = readInt();

                    System.out.print("Enter Book ID: ");
                    int bookId = readInt();

                    if (service.issueBook(memberId, bookId)) {
                        hasSessionChanges = true;
                        service.saveData();
                    }
                }
                case 5 -> {
                    System.out.print("Enter Loan ID: ");
                    int loanId = readInt();

                    if (service.returnBook(loanId)) {
                        hasSessionChanges = true;
                        service.saveData();
                    }
                }
                case 6 -> {
                    service.showLoans();
                    service.showReports();
                }
                case 0 -> System.out.println("Returning to Main Menu.");
                default -> System.out.println("Invalid choice. Try again.");
            }

        } while (choice != 0);
    }

    public static void showMemberMenu() {

        System.out.print("Enter Member ID: ");
        int memberId = readInt();

        Member member = service.findMember(memberId);
        if (member == null) {
            System.out.println("Member not found.");
            return;
        }

        int choice;

        do {
            System.out.println("\n===== MEMBER MENU =====");
            System.out.println("1. View My Profile");
            System.out.println("2. View Books");
            System.out.println("3. View My Borrowing History");
            System.out.println("0. Back");
            System.out.print("Enter your choice: ");

            choice = readInt();

            switch (choice) {
                case 1 -> member.showProfile();
                case 2 -> service.showBooks();
                case 3 -> service.showMemberHistory(memberId);
                case 0 -> System.out.println("Returning to Main Menu.");
                default -> System.out.println("Invalid choice. Try again.");
            }

        } while (choice != 0);
    }

    public static int readInt() {
        while (true) {
            if (!sc.hasNextLine()) {
                return 0;
            }
            String input = sc.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid number: ");
            }
        }
    }

    private static String readLineSafe() {
        if (!sc.hasNextLine()) {
            return "";
        }
        return sc.nextLine().trim();
    }
}
