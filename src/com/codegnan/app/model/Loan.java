package com.codegnan.app.model;

/**
 * Tracks a single issue/return transaction linking a Member and a Book.
 */
public class Loan {

    private final int id;
    private final int memberId;
    private final int bookId;
    private LoanStatus status;

    public Loan(int id, int memberId, int bookId) {
        this.id = id;
        this.memberId = memberId;
        this.bookId = bookId;
        this.status = LoanStatus.ISSUED;
    }

    public int getId() {
        return id;
    }

    public int getMemberId() {
        return memberId;
    }

    public int getBookId() {
        return bookId;
    }

    public LoanStatus getStatus() {
        return status;
    }

    /**
     * Marks an active loan as returned.
     *
     * @return true if status transitioned from ISSUED to RETURNED, false if already returned
     */
    public boolean markReturned() {
        if (status == LoanStatus.ISSUED) {
            status = LoanStatus.RETURNED;
            return true;
        }
        return false;
    }

    public void showLoanDetails() {
        System.out.println("Loan ID: " + id);
        System.out.println("Member ID: " + memberId);
        System.out.println("Book ID: " + bookId);
        System.out.println("Status: " + status);
    }
}
