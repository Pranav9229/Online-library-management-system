package exceptions;

public class MemberNotFoundException extends LibraryException {
    public MemberNotFoundException(String message) {
        super(message);
    }

    public MemberNotFoundException(int memberId) {
        super("Member with ID " + memberId + " not found");
    }
}