package dao;

import config.DBConnection; 
import model.Book;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookDAO {
    
    // 🔍 មុខងារទាញយកទិន្នន័យសៀវភៅមកបង្ហាញលើ JTable
    public List<Book> getBooks(String search, String sortBy) {
        List<Book> list = new ArrayList<>();
        String sql = "SELECT BookID, Title, Author, ISBN, Quantity, AvailableQty FROM Books "
                   + "WHERE Title LIKE ? OR ISBN LIKE ?";
        
        if (sortBy.equals("Title") || sortBy.equals("Author") || sortBy.equals("ISBN")) {
            sql += " ORDER BY " + sortBy;
        } else {
            sql += " ORDER BY BookID";
        }

        try (Connection conn = DBConnection.getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, "%" + search + "%");
            ps.setString(2, "%" + search + "%");
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                list.add(new Book(
                    rs.getInt("BookID"),
                    rs.getString("Title"),
                    rs.getString("Author"),
                    rs.getString("ISBN"),
                    rs.getInt("Quantity"),     
                    rs.getInt("AvailableQty")  
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // ➕ មុខងារបន្ថែមសៀវភៅថ្មីចូលធ្នើ
    public boolean addBook(Book b) {
        String sql = "INSERT INTO Books (Title, Author, ISBN, Quantity, AvailableQty) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, b.getTitle());
            ps.setString(2, b.getAuthor());
            ps.setString(3, b.getIsbn());
            ps.setInt(4, b.getQuantity());
            ps.setInt(5, b.getQuantity()); 
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 📝 មុខងារកែប្រែព័ត៌មានសៀវភៅ
    public boolean updateBook(Book b) {
        String sql = "UPDATE Books SET Title = ?, Author = ?, ISBN = ?, Quantity = ?, AvailableQty = ? WHERE BookID = ?";
        try (Connection conn = DBConnection.getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, b.getTitle());
            ps.setString(2, b.getAuthor());
            ps.setString(3, b.getIsbn());
            ps.setInt(4, b.getQuantity());
            ps.setInt(5, b.getAvailableQty());
            ps.setInt(6, b.getBookId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

  
    public boolean deleteBook(int bookId) {
        String sql = "DELETE FROM Books WHERE BookID = ?";
        try (Connection conn = DBConnection.getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}