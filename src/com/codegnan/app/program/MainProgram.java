package com.codegnan.app.program;

import com.codegnan.app.model.Librarian;
import com.codegnan.app.model.Member;
import com.codegnan.app.model.User;
import com.codegnan.app.service.FileManager;
import com.codegnan.app.service.LibraryService;

import java.util.Locale;
import java.util.Scanner;

/**
 * Console entry point for the Library Book Management System.
 */
public class MainProgram {

    private static final Scanner sc = new Scanner(System.in);
    private static final LibraryService service = new LibraryService();
    private static final Librarian librarian = new Librarian();

    public static void main(String[] args) {
        if (!FileManager.createDataFolder()) {
            System.out.println("Unable to prepare data folder. Stopping normal operation.");
            sc.close();
            return;
        }

        System.out.println("\n===== LOADING LIBRARY DATA =====");
        try {
            service.loadData();
        } catch (Exception e) {
            System.out.println("Loading failed: " + e.getMessage());
            System.out.println("Please fix the data file and restart the application.");
            sc.close();
            return;
        }

        int choice;
        do {
            System.out.println("\n===== LIBRARY MANAGEMENT SYSTEM =====");
            System.out.println("1. Librarian menu");
            System.out.println("2. Member menu");
            System.out.println("0. Exit");
            System.out.print("Enter your choice: ");

            choice = readInt();

            switch (choice) {
                case 1 -> showLibrarianMenu();
                case 2 -> showMemberMenu();
                case 0 -> System.out.println("Thank you!");
                default -> System.out.println("Invalid choice. Try again.");
            }
        } while (choice != 0);

        sc.close();
    }

    public static void showLibrarianMenu() {
        System.out.println();
        User currentUser = librarian;
        currentUser.showProfile();

        int choice;
        do {
            System.out.println("\n===== LIBRARIAN MENU =====");
            System.out.println("1. Register member");
            System.out.println("2. Add book");
            System.out.println("3. View books");
            System.out.println("4. Issue book");
            System.out.println("5. Return book");
            System.out.println("6. View loans and reports");
            System.out.println("0. Back");
            System.out.print("Enter your choice: ");

            choice = readInt();

            switch (choice) {
                case 1 -> {
                    System.out.print("Enter member name: ");
                    String name = readLineSafe();

                    System.out.print("Enter department: ");
                    String department = readLineSafe();

                    service.registerMember(name, department);
                }
                case 2 -> {
                    System.out.print("Enter book title: ");
                    String title = readLineSafe();

                    System.out.print("Enter author name: ");
                    String author = readLineSafe();

                    if (title.isBlank() || author.isBlank()) {
                        System.out.println("Title and author are required.");
                        break;
                    }
                    if (title.contains("|") || author.contains("|")) {
                        System.out.println("Title and author cannot contain '|'.");
                        break;
                    }

                    service.showCategories();
                    String selectedCategory = readCategoryChoice(service.getCategories());
                    if (selectedCategory != null) {
                        service.addBook(title, author, selectedCategory);
                    }
                }
                case 3 -> service.showBooks();
                case 4 -> {
                    System.out.print("Enter Member ID: ");
                    int memberId = readInt();

                    System.out.print("Enter Book ID: ");
                    int bookId = readInt();

                    service.issueBook(memberId, bookId);
                }
                case 5 -> {
                    System.out.print("Enter Loan ID: ");
                    int loanId = readInt();

                    service.returnBook(loanId);
                }
                case 6 -> {
                    service.showLoans();
                    service.showReport();
                    offerSaveReport();
                }
                case 0 -> System.out.println("Returning to Main Menu.");
                default -> System.out.println("Invalid choice. Try again.");
            }
        } while (choice != 0);
    }

    public static void showMemberMenu() {
        System.out.print("Enter member ID: ");
        int memberId = readInt();

        Member member = service.findMember(memberId);
        if (member == null) {
            System.out.println("Member not found.");
            return;
        }

        User currentUser = member;
        int choice;
        do {
            System.out.println("\n===== MEMBER MENU =====");
            System.out.println("1. View my profile");
            System.out.println("2. View books");
            System.out.println("3. View my borrowing history");
            System.out.println("0. Back");
            System.out.print("Enter your choice: ");

            choice = readInt();

            switch (choice) {
                case 1 -> currentUser.showProfile();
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
                System.out.print("Invalid number. Please enter a valid number: ");
            }
        }
    }

    private static String readCategoryChoice(String[] categories) {
        System.out.print("Enter category choice (1-" + categories.length + "): ");
        while (true) {
            if (!sc.hasNextLine()) {
                return null;
            }
            String input = sc.nextLine().trim();
            try {
                int choice = Integer.parseInt(input);
                if (choice >= 1 && choice <= categories.length) {
                    return categories[choice - 1];
                }
            } catch (NumberFormatException ignored) {
                // Prompt again below
            }
            System.out.print("Invalid category choice. Enter 1-" + categories.length + ": ");
        }
    }

    private static void offerSaveReport() {
        System.out.print("Save report to report.txt? (y/n): ");
        while (true) {
            if (!sc.hasNextLine()) {
                return;
            }
            String answer = sc.nextLine().trim().toLowerCase(Locale.ROOT);
            if (answer.equals("y") || answer.equals("yes") || answer.equals("1")) {
                service.saveReport();
                return;
            }
            if (answer.equals("n") || answer.equals("no") || answer.equals("0")) {
                System.out.println("Report not saved.");
                return;
            }
            System.out.print("Invalid choice. Enter y or n: ");
        }
    }

    private static String readLineSafe() {
        if (!sc.hasNextLine()) {
            return "";
        }
        return sc.nextLine().trim();
    }
}
