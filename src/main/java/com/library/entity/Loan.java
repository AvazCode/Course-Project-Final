package com.library.entity;

import java.time.LocalDate;

/**
 * The fact that a member borrowed one copy of a book.
 */
public class Loan extends BaseEntity {

    private long bookId;
    private long memberId;
    private LocalDate issueDate;
    private LocalDate dueDate;
    private LocalDate returnDate;

    public Loan() {
    }

    public Loan(long id, long bookId, long memberId, LocalDate issueDate,
                LocalDate dueDate, LocalDate returnDate) {
        super(id);
        this.bookId = bookId;
        this.memberId = memberId;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
    }

    public long getBookId() {
        return bookId;
    }

    public void setBookId(long bookId) {
        this.bookId = bookId;
    }

    public long getMemberId() {
        return memberId;
    }

    public void setMemberId(long memberId) {
        this.memberId = memberId;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(LocalDate issueDate) {
        this.issueDate = issueDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public boolean isReturned() {
        return returnDate != null;
    }

    /**
     * Calculates the status of the loan relative to the given date.
     *
     * @param today the date to evaluate against
     * @return current loan status
     */
    public LoanStatus getStatus(LocalDate today) {
        if (isReturned()) {
            return LoanStatus.RETURNED;
        }
        return today.isAfter(dueDate) ? LoanStatus.OVERDUE : LoanStatus.ACTIVE;
    }

    @Override
    public String toString() {
        return "Loan{id=" + getId() + ", bookId=" + bookId + ", memberId=" + memberId
                + ", issued=" + issueDate + ", due=" + dueDate + ", returned=" + returnDate + '}';
    }
}
