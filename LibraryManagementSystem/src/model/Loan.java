package model;

import java.time.LocalDate;

public class Loan {
    private int loanId;
    private Book book;
    private Member member;
    private LocalDate loanDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private double fineAmount;
    private String status;

    public Loan(int loanId, Book book, Member member, LocalDate loanDate,
                LocalDate dueDate) {
        this.loanId = loanId;
        this.book = book;
        this.member = member;
        this.loanDate = loanDate;
        this.dueDate = dueDate;
        this.returnDate = null;
        this.fineAmount = 0.0;
        this.status = "ACTIVE";
    }

    // Getters and setters
    public int getLoanId() { return loanId; }
    public void setLoanId(int loanId) { this.loanId = loanId; }

    public Book getBook() { return book; }
    public void setBook(Book book) { this.book = book; }

    public Member getMember() { return member; }
    public void setMember(Member member) { this.member = member; }

    public LocalDate getLoanDate() { return loanDate; }
    public void setLoanDate(LocalDate loanDate) { this.loanDate = loanDate; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }

    public double getFineAmount() { return fineAmount; }
    public void setFineAmount(double fineAmount) { this.fineAmount = fineAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public boolean isOverdue() {
        return LocalDate.now().isAfter(dueDate) && returnDate == null;
    }

    public void calculateFine() {
        if (isOverdue()) {
            long daysOverdue = java.time.temporal.ChronoUnit.DAYS.between(dueDate, LocalDate.now());
            this.fineAmount = daysOverdue * 1.0; // $1 per day
        }
    }

    public void returnBook() {
        this.returnDate = LocalDate.now();
        this.status = "RETURNED";
        calculateFine();
    }

    @Override
    public String toString() {
        return String.format("Loan[ID: %d, Book: %s, Member: %s, Loan Date: %s, " +
                        "Due Date: %s, Return Date: %s, Fine: $%.2f, Status: %s]",
                loanId, book.getTitle(), member.getName(), loanDate,
                dueDate, returnDate, fineAmount, status);
    }
}