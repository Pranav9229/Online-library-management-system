package exceptions;

public class BookNotFoundException extends LibraryException {
    public BookNotFoundException(String message) {
        super(message);
    }

    public BookNotFoundException(int bookId) {
        super("Book with ID " + bookId + " not found");
    }
}