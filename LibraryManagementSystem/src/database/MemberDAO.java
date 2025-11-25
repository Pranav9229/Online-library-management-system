package database;

import model.Member;
import exceptions.MemberNotFoundException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MemberDAO {
    private Connection connection;

    public MemberDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public void addMember(Member member) throws SQLException {
        String sql = "INSERT INTO members (membership_id, name, email, phone, address, is_premium) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, member.getMembershipId());
            stmt.setString(2, member.getName());
            stmt.setString(3, member.getEmail());
            stmt.setString(4, member.getPhone());
            stmt.setString(5, member.getAddress());
            stmt.setBoolean(6, member.isPremium());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        member.setId(generatedKeys.getInt(1));
                    }
                }
            }
        }
    }

    public Member getMemberById(int memberId) throws SQLException, MemberNotFoundException {
        String sql = "SELECT * FROM members WHERE member_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, memberId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return extractMemberFromResultSet(rs);
                } else {
                    throw new MemberNotFoundException(memberId);
                }
            }
        }
    }

    public List<Member> getAllMembers() throws SQLException {
        List<Member> members = new ArrayList<>();
        String sql = "SELECT * FROM members ORDER BY name";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                members.add(extractMemberFromResultSet(rs));
            }
        }
        return members;
    }

    public void updateMember(Member member) throws SQLException, MemberNotFoundException {
        String sql = "UPDATE members SET membership_id = ?, name = ?, email = ?, " +
                "phone = ?, address = ?, is_premium = ? WHERE member_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, member.getMembershipId());
            stmt.setString(2, member.getName());
            stmt.setString(3, member.getEmail());
            stmt.setString(4, member.getPhone());
            stmt.setString(5, member.getAddress());
            stmt.setBoolean(6, member.isPremium());
            stmt.setInt(7, member.getId());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new MemberNotFoundException(member.getId());
            }
        }
    }

    public void deleteMember(int memberId) throws SQLException, MemberNotFoundException {
        String sql = "DELETE FROM members WHERE member_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, memberId);
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new MemberNotFoundException(memberId);
            }
        }
    }

    private Member extractMemberFromResultSet(ResultSet rs) throws SQLException {
        Member member = new Member(
                rs.getInt("member_id"),
                rs.getString("membership_id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("address"),
                rs.getBoolean("is_premium")
        );
        member.setRegistrationDate(rs.getDate("registration_date").toLocalDate());
        return member;
    }
}