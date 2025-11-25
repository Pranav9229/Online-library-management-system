package interfaces;

import model.Book;
import model.Member;
import model.Loan;
import exceptions.LibraryException;
import java.util.List;

public interface LibraryOperations {
    void addBook(Book book) throws LibraryException;
    void removeBook(int bookId) throws LibraryException;
    void addMember(Member member) throws LibraryException;
    void removeMember(int memberId) throws LibraryException;
    Loan borrowBook(int bookId, int memberId) throws LibraryException;
    void returnBook(int loanId) throws LibraryException;
    List<Book> getAllBooks();
    List<Member> getAllMembers();
    List<Loan> getActiveLoans();
}