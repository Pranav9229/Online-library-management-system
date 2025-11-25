package main;

import model.*;
import database.*;
import interfaces.*;
import exceptions.*;
import collections.*;
import threading.*;
import java.util.*;
import java.util.concurrent.Future;

public class LibraryManagementSystem implements LibraryOperations {
    private BookDAO bookDAO;
    private MemberDAO memberDAO;
    private LoanDAO loanDAO;
    private BookCache bookCache;
    private MemberCache memberCache;
    private NotificationService notificationService;
    private ReportGenerator reportGenerator;

    public LibraryManagementSystem() {
        this.bookDAO = new BookDAO();
        this.memberDAO = new MemberDAO();
        this.loanDAO = new LoanDAO();
        this.bookCache = new BookCache(100); // Cache up to 100 books
        this.memberCache = new MemberCache(50); // Cache up to 50 members
        this.notificationService = NotificationService.getInstance();
        this.reportGenerator = new ReportGenerator();

        // Preload cache
        preloadCache();
    }

    private void preloadCache() {
        try {
            List<Book> books = bookDAO.getAllBooks();
            for (Book book : books) {
                bookCache.put(book.getId(), book);
            }

            List<Member> members = memberDAO.getAllMembers();
            for (Member member : members) {
                memberCache.put(member.getId(), member);
            }
        } catch (Exception e) {
            System.err.println("Error preloading cache: " + e.getMessage());
        }
    }

    // LibraryOperations implementation
    @Override
    public void addBook(Book book) throws LibraryException {
        try {
            bookDAO.addBook(book);
            bookCache.put(book.getId(), book);
            System.out.println("Book added successfully: " + book.getTitle());
        } catch (Exception e) {
            throw new LibraryException("Error adding book: " + e.getMessage(), e);
        }
    }

    @Override
    public void removeBook(int bookId) throws LibraryException {
        try {
            bookDAO.deleteBook(bookId);
            bookCache.remove(bookId);
            System.out.println("Book removed successfully: ID " + bookId);
        } catch (Exception e) {
            throw new LibraryException("Error removing book: " + e.getMessage(), e);
        }
    }

    @Override
    public void addMember(Member member) throws LibraryException {
        try {
            memberDAO.addMember(member);
            memberCache.put(member.getId(), member);
            System.out.println("Member added successfully: " + member.getName());
        } catch (Exception e) {
            throw new LibraryException("Error adding member: " + e.getMessage(), e);
        }
    }

    @Override
    public void removeMember(int memberId) throws LibraryException {
        try {
            memberDAO.deleteMember(memberId);
            memberCache.remove(memberId);
            System.out.println("Member removed successfully: ID " + memberId);
        } catch (Exception e) {
            throw new LibraryException("Error removing member: " + e.getMessage(), e);
        }
    }

    @Override
    public Loan borrowBook(int bookId, int memberId) throws LibraryException {
        try {
            // Check if book exists and is available
            Book book = bookCache.get(bookId);
            if (book == null) {
                book = bookDAO.getBookById(bookId);
                bookCache.put(bookId, book);
            }

            if (!book.isAvailable()) {
                throw new LibraryException("Book is not available for borrowing");
            }

            // Check if member exists and can borrow more books
            Member member = memberCache.get(memberId);
            if (member == null) {
                member = memberDAO.getMemberById(memberId);
                memberCache.put(memberId, member);
            }

            int activeLoans = loanDAO.getActiveLoanCount(memberId);
            if (activeLoans >= member.getMaxBooksAllowed()) {
                throw new LoanLimitExceededException(memberId, activeLoans, member.getMaxBooksAllowed());
            }

            // Create loan
            LocalDate loanDate = LocalDate.now();
            LocalDate dueDate = loanDate.plusWeeks(2); // 2 weeks loan period

            Loan loan = new Loan(0, book, member, loanDate, dueDate);
            loanDAO.createLoan(loan);

            // Update book availability
            book.borrowBook();
            bookDAO.updateBook(book);
            bookCache.put(bookId, book);

            // Send notification
            String message = String.format("You have successfully borrowed '%s'. Due date: %s",
                    book.getTitle(), dueDate);
            notificationService.sendNotification(member, message);

            System.out.println("Book borrowed successfully: " + book.getTitle());
            return loan;

        } catch (Exception e) {
            throw new LibraryException("Error borrowing book: " + e.getMessage(), e);
        }
    }

    @Override
    public void returnBook(int loanId) throws LibraryException {
        try {
            Loan loan = loanDAO.getLoanById(loanId);
            if (loan == null) {
                throw new LibraryException("Loan not found with ID: " + loanId);
            }

            loan.returnBook();
            loanDAO.updateLoan(loan);

            // Update book availability
            Book book = loan.getBook();
            book.returnBook();
            bookDAO.updateBook(book);
            bookCache.put(book.getId(), book);

            // Send notification if there's a fine
            if (loan.getFineAmount() > 0) {
                String message = String.format("Book '%s' returned. Fine amount: $%.2f",
                        book.getTitle(), loan.getFineAmount());
                notificationService.sendNotification(loan.getMember(), message);
            }

            System.out.println("Book returned successfully: " + book.getTitle());

        } catch (Exception e) {
            throw new LibraryException("Error returning book: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Book> getAllBooks() {
        try {
            return bookDAO.getAllBooks();
        } catch (Exception e) {
            System.err.println("Error getting all books: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public List<Member> getAllMembers() {
        try {
            return memberDAO.getAllMembers();
        } catch (Exception e) {
            System.err.println("Error getting all members: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public List<Loan> getActiveLoans() {
        try {
            return loanDAO.getActiveLoans();
        } catch (Exception e) {
            System.err.println("Error getting active loans: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // Additional methods
    public List<Book> searchBooks(String keyword) {
        return bookDAO.searchByKeyword(keyword);
    }

    public List<Book> searchBooksByTitle(String title) {
        return bookDAO.searchByTitle(title);
    }

    public List<Book> searchBooksByAuthor(String author) {
        return bookDAO.searchByAuthor(author);
    }

    public void generateReports() {
        try {
            System.out.println("Generating reports...");

            Future<String> inventoryReport = reportGenerator.generateInventoryReport();
            Future<String> memberReport = reportGenerator.generateMemberReport();
            Future<String> loanReport = reportGenerator.generateLoanReport();

            // Wait for all reports to complete
            System.out.println("\n" + inventoryReport.get());
            System.out.println("\n" + memberReport.get());
            System.out.println("\n" + loanReport.get());

        } catch (Exception e) {
            System.err.println("Error generating reports: " + e.getMessage());
        }
    }

    public void shutdown() {
        reportGenerator.shutdown();
        notificationService.shutdown();
        DatabaseConnection.getInstance().closeConnection();
    }

    // Demo method
    public static void main(String[] args) {
        LibraryManagementSystem library = new LibraryManagementSystem();

        try {
            // Demo: Add some sample data
            System.out.println("=== ONLINE LIBRARY MANAGEMENT SYSTEM ===\n");

            // Add sample books
            Book book1 = new Book(0, "978-0134685991", "Effective Java", "Joshua Bloch",
                    "Programming", 2018, 5, 49.99);
            Book book2 = new Book(0, "978-0201633610", "Design Patterns", "Erich Gamma",
                    "Software Engineering", 1994, 3, 59.99);

            library.addBook(book1);
            library.addBook(book2);

            // Add sample member
            Member member1 = new Member(0, "MEM001", "John Doe", "john@email.com",
                    "123-456-7890", "123 Main St", false);
            library.addMember(member1);

            // Search books
            System.out.println("\n=== SEARCHING BOOKS ===");
            List<Book> searchResults = library.searchBooks("Java");
            for (Book book : searchResults) {
                System.out.println(book);
            }

            // Borrow book
            System.out.println("\n=== BORROWING BOOK ===");
            Loan loan = library.borrowBook(book1.getId(), member1.getId());
            System.out.println("Loan created: " + loan);

            // Generate reports
            System.out.println("\n=== GENERATING REPORTS ===");
            library.generateReports();

        } catch (Exception e) {
            System.err.println("Error in demo: " + e.getMessage());
            e.printStackTrace();
        } finally {
            library.shutdown();
        }
    }
}