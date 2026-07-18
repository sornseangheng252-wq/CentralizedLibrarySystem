package dao;

import config.DBConnection;
import model.Member;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MemberDAO {
    public boolean addMember(Member member) {
        String query = "INSERT INTO Members (FullName, Phone, Email) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection(); 
                PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setString(1, member.getFullName()); 
                pstmt.setString(2, member.getPhone()); 
                pstmt.setString(3, member.getEmail());
                               return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean updateMember(Member member) {
        String query = "UPDATE Members SET FullName = ?, "
                            + " Phone = ?, Email = ? "
                            + "WHERE MemberID = ?";
        try (Connection conn = DBConnection.getConnection(); 
               PreparedStatement pstmt = conn.prepareStatement(query)) {
               pstmt.setString(1, member.getFullName()); 
               pstmt.setString(2, member.getPhone());
               pstmt.setString(3, member.getEmail());
               pstmt.setInt(4, member.getMemberId());
                         return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace();            return false;
      }
    }

    public boolean deleteMember(int memberId) {
        String query = "DELETE FROM Members WHERE MemberID = ?";
        try (Connection conn = DBConnection.getConnection(); 
                PreparedStatement pstmt = conn.prepareStatement(query)) {
                    pstmt.setInt(1, memberId); return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public List<Member> getMembers(String keyword) {
        List<Member> members = new ArrayList<>();
        String query = "SELECT * FROM Members WHERE FullName LIKE ? OR Phone LIKE ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {
            String searchKey = "%" + keyword + "%";
            pstmt.setString(1, searchKey);
            pstmt.setString(2, searchKey);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                members.add(new Member(rs.getInt("MemberID"),
                                                              rs.getString("FullName"),
                                                              rs.getString("Phone"),
                                                              rs.getString("Email")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return members;
    }
}