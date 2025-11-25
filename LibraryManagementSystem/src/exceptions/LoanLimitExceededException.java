package exceptions;

public class LoanLimitExceededException extends LibraryException {
    public LoanLimitExceededException(String message) {
        super(message);
    }

    public LoanLimitExceededException(int memberId, int current, int max) {
        super("Member " + memberId + " has reached borrowing limit: " +
                current + "/" + max + " books");
    }
}