package threading;

import model.Book;
import model.Member;
import model.Loan;
import database.BookDAO;
import database.MemberDAO;
import database.LoanDAO;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class ReportGenerator {
    private final ExecutorService executorService;
    private final BookDAO bookDAO;
    private final MemberDAO memberDAO;
    private final LoanDAO loanDAO;

    public ReportGenerator() {
        this.executorService = Executors.newCachedThreadPool();
        this.bookDAO = new BookDAO();
        this.memberDAO = new MemberDAO();
        this.loanDAO = new LoanDAO();
    }

    public Future<String> generateInventoryReport() {
        return executorService.submit(new Callable<String>() {
            @Override
            public String call() throws Exception {
                List<Book> books = bookDAO.getAllBooks();
                StringBuilder report = new StringBuilder();
                report.append("=== LIBRARY INVENTORY REPORT ===\n");
                report.append(String.format("%-5s %-20s %-15s %-10s %-8s %-8s\n",
                        "ID", "Title", "Author", "Genre", "Total", "Available"));
                report.append("-".repeat(80)).append("\n");

                for (Book book : books) {
                    report.append(String.format("%-5d %-20s %-15s %-10s %-8d %-8d\n",
                            book.getId(),
                            book.getTitle().length() > 20 ? book.getTitle().substring(0, 17) + "..." : book.getTitle(),
                            book.getAuthor().length() > 15 ? book.getAuthor().substring(0, 12) + "..." : book.getAuthor(),
                            book.getGenre(),
                            book.getTotalCopies(),
                            book.getAvailableCopies()));
                }

                report.append("\nTotal Books: ").append(books.size());
                return report.toString();
            }
        });
    }

    public Future<String> generateMemberReport() {
        return executorService.submit(new Callable<String>() {
            @Override
            public String call() throws Exception {
                List<Member> members = memberDAO.getAllMembers();
                StringBuilder report = new StringBuilder();
                report.append("=== MEMBER REPORT ===\n");
                report.append(String.format("%-5s %-15s %-20s %-10s\n",
                        "ID", "Name", "Email", "Premium"));
                report.append("-".repeat(60)).append("\n");

                int premiumCount = 0;
                for (Member member : members) {
                    report.append(String.format("%-5d %-15s %-20s %-10s\n",
                            member.getId(),
                            member.getName().length() > 15 ? member.getName().substring(0, 12) + "..." : member.getName(),
                            member.getEmail().length() > 20 ? member.getEmail().substring(0, 17) + "..." : member.getEmail(),
                            member.isPremium() ? "Yes" : "No"));

                    if (member.isPremium()) {
                        premiumCount++;
                    }
                }

                report.append("\nTotal Members: ").append(members.size());
                report.append("\nPremium Members: ").append(premiumCount);
                report.append("\nRegular Members: ").append(members.size() - premiumCount);
                return report.toString();
            }
        });
    }

    public Future<String> generateLoanReport() {
        return executorService.submit(new Callable<String>() {
            @Override
            public String call() throws Exception {
                List<Loan> activeLoans = loanDAO.getActiveLoans();
                StringBuilder report = new StringBuilder();
                report.append("=== ACTIVE LOANS REPORT ===\n");
                report.append(String.format("%-5s %-20s %-15s %-12s %-12s\n",
                        "ID", "Book", "Member", "Loan Date", "Due Date"));
                report.append("-".repeat(70)).append("\n");

                for (Loan loan : activeLoans) {
                    report.append(String.format("%-5d %-20s %-15s %-12s %-12s\n",
                            loan.getLoanId(),
                            loan.getBook().getTitle().length() > 20 ?
                                    loan.getBook().getTitle().substring(0, 17) + "..." : loan.getBook().getTitle(),
                            loan.getMember().getName().length() > 15 ?
                                    loan.getMember().getName().substring(0, 12) + "..." : loan.getMember().getName(),
                            loan.getLoanDate(),
                            loan.getDueDate()));
                }

                report.append("\nTotal Active Loans: ").append(activeLoans.size());
                return report.toString();
            }
        });
    }

    public void shutdown() {
        executorService.shutdown();
    }
}