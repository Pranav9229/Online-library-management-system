package database;

import model.Loan;
import model.Book;
import model.Member;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LoanDAO {
    private Connection connection;
    private BookDAO bookDAO;
    private MemberDAO memberDAO;

    public LoanDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
        this.bookDAO = new BookDAO();
        this.memberDAO = new MemberDAO();
    }

    public void createLoan(Loan loan) throws SQLException {
        String sql = "INSERT INTO loans (book_id, member_id, loan_date, due_date, return_date, fine_amount, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, loan.getBook().getId());
            stmt.setInt(2, loan.getMember().getId());
            stmt.setDate(3, Date.valueOf(loan.getLoanDate()));
            stmt.setDate(4, Date.valueOf(loan.getDueDate()));
            stmt.setDate(5, loan.getReturnDate() != null ? Date.valueOf(loan.getReturnDate()) : null);
            stmt.setDouble(6, loan.getFineAmount());
            stmt.setString(7, loan.getStatus());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        loan.setLoanId(generatedKeys.getInt(1));
                    }
                }
            }
        }
    }

    public Loan getLoanById(int loanId) throws SQLException {
        String sql = "SELECT l.*, b.*, m.* FROM loans l " +
                "JOIN books b ON l.book_id = b.book_id " +
                "JOIN members m ON l.member_id = m.member_id " +
                "WHERE l.loan_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, loanId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return extractLoanFromResultSet(rs);
                }
            }
        }
        return null;
    }

    public List<Loan> getActiveLoans() throws SQLException {
        List<Loan> loans = new ArrayList<>();
        String sql = "SELECT l.*, b.*, m.* FROM loans l " +
                "JOIN books b ON l.book_id = b.book_id " +
                "JOIN members m ON l.member_id = m.member_id " +
                "WHERE l.status = 'ACTIVE' ORDER BY l.due_date";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                loans.add(extractLoanFromResultSet(rs));
            }
        }
        return loans;
    }

    public List<Loan> getLoansByMemberId(int memberId) throws SQLException {
        List<Loan> loans = new ArrayList<>();
        String sql = "SELECT l.*, b.*, m.* FROM loans l " +
                "JOIN books b ON l.book_id = b.book_id " +
                "JOIN members m ON l.member_id = m.member_id " +
                "WHERE l.member_id = ? ORDER BY l.loan_date DESC";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, memberId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    loans.add(extractLoanFromResultSet(rs));
                }
            }
        }
        return loans;
    }

    public void updateLoan(Loan loan) throws SQLException {
        String sql = "UPDATE loans SET return_date = ?, fine_amount = ?, status = ? WHERE loan_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setDate(1, loan.getReturnDate() != null ? Date.valueOf(loan.getReturnDate()) : null);
            stmt.setDouble(2, loan.getFineAmount());
            stmt.setString(3, loan.getStatus());
            stmt.setInt(4, loan.getLoanId());

            stmt.executeUpdate();
        }
    }

    public int getActiveLoanCount(int memberId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM loans WHERE member_id = ? AND status = 'ACTIVE'";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, memberId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    private Loan extractLoanFromResultSet(ResultSet rs) throws SQLException {
        // Extract book
        Book book = bookDAO.extractBookFromResultSet(rs);

        // Extract member
        Member member = memberDAO.extractMemberFromResultSet(rs);

        // Create loan
        Loan loan = new Loan(
                rs.getInt("loan_id"),
                book,
                member,
                rs.getDate("loan_date").toLocalDate(),
                rs.getDate("due_date").toLocalDate()
        );

        Date returnDate = rs.getDate("return_date");
        if (returnDate != null) {
            loan.setReturnDate(returnDate.toLocalDate());
        }

        loan.setFineAmount(rs.getDouble("fine_amount"));
        loan.setStatus(rs.getString("status"));

        return loan;
    }
}