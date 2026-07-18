package dao;

import config.DBConnection;
import model.BorrowRecord;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class BorrowDAO {

    // ⚡ មុខងារប្រតិបត្តិការខ្ចីសៀវភៅ (Borrow Book Operation + Limit 5 Books Check)
    public boolean borrowBook(int bookId, int memberId) {
        // SQL សម្រាប់ត្រួតពិនិត្យច្បាប់បណ្ណាល័យពិតប្រាកដ
        String checkLimitSql = "SELECT COUNT(*) "
                + "FROM BorrowRecords "
                + "WHERE MemberID = ?"
                + " AND ReturnDate IS NULL";
        String checkBookSql = "SELECT AvailableQty "
                + "FROM Books "
                + "WHERE BookID = ?";
        String checkMemberSql = "SELECT MemberID "
                + "FROM Members"
                + " WHERE MemberID = ?";
        
        String updateBookSql = "UPDATE Books SET AvailableQty = AvailableQty - 1 WHERE BookID = ?";
        String insertBorrowSql = "INSERT INTO BorrowRecords (BookID, MemberID, BorrowDate) VALUES (?, ?, GETDATE())";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); 

            // 1. ពិនិត្យមើលវត្តមាន Member ID
            try (PreparedStatement psCheckMem = conn.prepareStatement(checkMemberSql)) {
                psCheckMem.setInt(1, memberId);
                ResultSet rsMem = psCheckMem.executeQuery();
                if (!rsMem.next()) {
                    JOptionPane.showMessageDialog(null, "Client Holder ID (Member ID) does not exist!", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return false;
                }
            }

            // 2. ពិនិត្យមើលច្បាប់កំណត់ (Borrow Limit Policy - មិនឱ្យលើសពី ៥ ក្បាល)
            try (PreparedStatement psCheckLimit = conn.prepareStatement(checkLimitSql)) {
                psCheckLimit.setInt(1, memberId);
                ResultSet rsLimit = psCheckLimit.executeQuery();
                if (rsLimit.next() && rsLimit.getInt(1) >= 5) { // 💡 កែសម្រួលមក Limit 5 ក្បាលដើម្បីតេស្ត UI ពណ៌ក្រហម
                    // បោះ Signal ទៅឱ្យ MainForm ចាប់យកទៅប្តូរពណ៌ក្រហមលើ UI ភ្លាមៗ
                    throw new RuntimeException("LIMIT_EXCEEDED");
                }
            }

            // 3. ពិនិត្យមើលវត្តមានសៀវភៅ និងចំនួនសល់លើធ្នើ
            try (PreparedStatement psCheckBook = conn.prepareStatement(checkBookSql)) {
                psCheckBook.setInt(1, bookId);
                ResultSet rsBook = psCheckBook.executeQuery();
                if (rsBook.next()) {
                    int available = rsBook.getInt("AvailableQty");
                    if (available <= 0) {
                        throw new RuntimeException("OUT_OF_STOCK");
                    }
                } else {
                    JOptionPane.showMessageDialog(null, "Target Asset ID (Book ID) does not exist!", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return false; 
                }
            }

            // 4. ធ្វើបច្ចុប្បន្នភាពដក AvailableQty លើធ្នើ
            try (PreparedStatement psUpdate = conn.prepareStatement(updateBookSql)) {
                psUpdate.setInt(1, bookId);
                psUpdate.executeUpdate();
            }

            // 5. បញ្ចូលប្រវត្តិការខ្ចីថ្មីចូលក្នុងតារាងយោង
            try (PreparedStatement psInsert = conn.prepareStatement(insertBorrowSql)) {
                psInsert.setInt(1, bookId);
                psInsert.setInt(2, memberId);
                psInsert.executeUpdate();
            }

            conn.commit(); 
            return true;

        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            e.printStackTrace();
            return false;
        } catch (RuntimeException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
   
            throw e;
        } catch (Exception e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }

    // ✓ មុខងារប្រតិបត្តិការសងសៀវភៅវិញ (Return Book + Auto Fine Calculation)
    public boolean returnBook(int recordId, int bookId) {
        String getBorrowDateSql = "SELECT BorrowDate FROM BorrowRecords WHERE RecordID = ?";
        String updateRecordSql = "UPDATE BorrowRecords SET ReturnDate = GETDATE() WHERE RecordID = ? AND ReturnDate IS NULL";
        String updateBookSql = "UPDATE Books SET AvailableQty = AvailableQty + 1 WHERE BookID = ?";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // 1. ទាញយកថ្ងៃខែដែលបានខ្ចី ដើម្បីយកមកគណនាថ្ងៃហួសកំណត់
            LocalDate borrowDate = null;
            try (PreparedStatement psGetDate = conn.prepareStatement(getBorrowDateSql)) {
                psGetDate.setInt(1, recordId);
                ResultSet rs = psGetDate.executeQuery();
                if (rs.next()) {
                    Date sDate = rs.getDate("BorrowDate");
                    if (sDate != null) {
                        borrowDate = sDate.toLocalDate();
                    }
                }
            }

            // 2. គណនាប្រាក់ពិន័យ ប្រសិនបើហួសកាលកំណត់ (អនុញ្ញាតឱ្យខ្ចី ៧ ថ្ងៃ)
            if (borrowDate != null) {
                int allowedDays = 7;
                LocalDate today = LocalDate.now();
                long daysBetween = ChronoUnit.DAYS.between(borrowDate, today);
                
                long overdueDays = daysBetween - allowedDays;
                if (overdueDays > 0) {
                    double fineAmount = overdueDays * 1000; // ១ ថ្ងៃ ពិន័យ ១,០០0 រៀល
                    JOptionPane.showMessageDialog(null, 
                        "⚠️ សងសៀវភៅហួសកាលកំណត់ចំនួន៖ " + overdueDays + " ថ្ងៃ!\n" +
                        "💵 ប្រាក់ពិន័យសរុបដែលត្រូវបង់៖ " + fineAmount + " រៀល", 
                        "Late Return Handshake Fine", JOptionPane.WARNING_MESSAGE);
                }
            }

            // 3. ធ្វើបច្ចុប្បន្នភាពកំណត់ថ្ងៃសងចូលប្រព័ន្ធ
            try (PreparedStatement psRec = conn.prepareStatement(updateRecordSql)) {
                psRec.setInt(1, recordId);
                if (psRec.executeUpdate() == 0) return false; // ការពារករណីសងរាយការណ៍ជាន់គ្នា
            }

            // 4. បញ្ជូនសៀវភៅត្រឡប់ទៅលើធ្នើវិញ (AvailableQty + 1)
            try (PreparedStatement psBook = conn.prepareStatement(updateBookSql)) {
                psBook.setInt(1, bookId);
                psBook.executeUpdate();
            }

            conn.commit();
            return true;

        } catch (Exception e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }

    // 📋 ទាញយកប្រវត្តិខ្ចី-សងទាំងអស់មកបង្ហាញលើ JTable
    public List<BorrowRecord> getAllRecords() {
        List<BorrowRecord> list = new ArrayList<>();
        String sql = "SELECT r.RecordID, r.BookID, b.Title AS BookTitle, m.FullName AS MemberName, r.BorrowDate, r.ReturnDate "
                   + "FROM BorrowRecords r "
                   + "JOIN Books b ON r.BookID = b.BookID "
                   + "JOIN Members m ON r.MemberID = m.MemberID "
                   + "ORDER BY r.RecordID DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new BorrowRecord(
                    rs.getInt("RecordID"),
                    rs.getInt("BookID"),
                    rs.getString("BookTitle"),
                    rs.getString("MemberName"),
                    rs.getDate("BorrowDate"),
                    rs.getDate("ReturnDate")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}