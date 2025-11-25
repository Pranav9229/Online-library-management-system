package model;

import java.util.ArrayList;
import java.util.List;

public class Member extends Person implements Notifiable {
    private String membershipId;
    private String address;
    private int maxBooksAllowed;
    private List<Book> borrowedBooks;
    private boolean isPremium;

    public Member(int id, String membershipId, String name, String email,
                  String phone, String address, boolean isPremium) {
        super(id, name, email, phone);
        this.membershipId = membershipId;
        this.address = address;
        this.isPremium = isPremium;
        this.maxBooksAllowed = isPremium ? 10 : 5;
        this.borrowedBooks = new ArrayList<>();
    }

    // Getters and setters
    public String getMembershipId() { return membershipId; }
    public void setMembershipId(String membershipId) {
        this.membershipId = membershipId;
    }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public int getMaxBooksAllowed() { return maxBooksAllowed; }
    public void setMaxBooksAllowed(int maxBooksAllowed) {
        this.maxBooksAllowed = maxBooksAllowed;
    }

    public List<Book> getBorrowedBooks() { return borrowedBooks; }
    public boolean isPremium() { return isPremium; }
    public void setPremium(boolean premium) { isPremium = premium; }

    public boolean canBorrowMoreBooks() {
        return borrowedBooks.size() < maxBooksAllowed;
    }

    public void borrowBook(Book book) {
        if (canBorrowMoreBooks()) {
            borrowedBooks.add(book);
            book.borrowBook();
        }
    }

    public void returnBook(Book book) {
        borrowedBooks.remove(book);
        book.returnBook();
    }

    @Override
    public String getDisplayInfo() {
        return String.format("Member: %s (%s) - Borrowed: %d/%d books",
                name, membershipId, borrowedBooks.size(), maxBooksAllowed);
    }

    @Override
    public void sendNotification(String message) {
        System.out.println("Notification to " + email + ": " + message);
    }

    @Override
    public String toString() {
        return String.format("Member[ID: %d, Membership: %s, Name: %s, Email: %s, " +
                        "Phone: %s, Address: %s, Premium: %s, Borrowed: %d/%d]",
                id, membershipId, name, email, phone, address,
                isPremium, borrowedBooks.size(), maxBooksAllowed);
    }
}