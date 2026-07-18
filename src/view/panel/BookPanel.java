package view.panel;

import dao.BookDAO;
import model.Book;
import view.MainForm;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class BookPanel extends JPanel {
    private BookDAO bookDAO = new BookDAO();
    private DefaultTableModel model;
    private JTable table;
    private JTextField txtSearch;
    private JComboBox<String> cbSort;
    private MainForm mainForm;

    public BookPanel(MainForm mainForm) {
        this.mainForm = mainForm;
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel actionHeader = new JPanel(new BorderLayout(10, 10));
        txtSearch = new JTextField(18);
        cbSort = new JComboBox<>(new String[]{"BookID", "Title", "Author", "ISBN"});
        
        JPanel searchGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        searchGroup.add(new JLabel("Live Query (Title/ISBN):")); searchGroup.add(txtSearch);
        
        JPanel sortGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        sortGroup.add(new JLabel("Sort Sequence:")); sortGroup.add(cbSort);
        
        actionHeader.add(searchGroup, BorderLayout.WEST);
        actionHeader.add(sortGroup, BorderLayout.EAST);

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        JButton btnAdd = new JButton("+ Add New Book"); btnAdd.setBackground(new Color(46, 204, 113)); btnAdd.setForeground(Color.WHITE);
        JButton btnUpdate = new JButton(" Edit Book Info"); btnUpdate.setBackground(new Color(52, 152, 219)); btnUpdate.setForeground(Color.WHITE);
        JButton btnDelete = new JButton("🗑️ Remove Selected"); btnDelete.setBackground(new Color(231, 76, 60)); btnDelete.setForeground(Color.WHITE);
        controlPanel.add(btnAdd); controlPanel.add(btnUpdate); controlPanel.add(btnDelete);

        if (MainForm.currentUser != null && !MainForm.currentUser.getRole().equalsIgnoreCase("ADMIN")) {
            btnDelete.setEnabled(false);
        }

        model = new DefaultTableModel(new String[]{"Book ID", "Title", "Author", "ISBN", "Total Qty", "Available Qty"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(26);
        
        JPanel centerLayout = new JPanel(new BorderLayout(10, 10));
        centerLayout.add(actionHeader, BorderLayout.NORTH);
        centerLayout.add(new JScrollPane(table), BorderLayout.CENTER);
        centerLayout.add(controlPanel, BorderLayout.SOUTH);
        add(centerLayout, BorderLayout.CENTER);

        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refreshData(); }
            @Override public void removeUpdate(DocumentEvent e) { refreshData(); }
            @Override public void changedUpdate(DocumentEvent e) { refreshData(); }
        });
        cbSort.addActionListener(e -> refreshData());

        btnAdd.addActionListener(e -> showBookDialog(null, "Register New Book Asset"));

        btnUpdate.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if(selectedRow < 0) {
                JOptionPane.showMessageDialog(this, "Please select a target row from the data grid first.");
                return;
            }
            int bId = Integer.parseInt(model.getValueAt(selectedRow, 0).toString());
            String title = model.getValueAt(selectedRow, 1).toString();
            String author = model.getValueAt(selectedRow, 2).toString();
            String isbn = model.getValueAt(selectedRow, 3).toString();
            int totalQty = Integer.parseInt(model.getValueAt(selectedRow, 4).toString());
            int availQty = Integer.parseInt(model.getValueAt(selectedRow, 5).toString());
            
            Book targetBook = new Book(bId, title, author, isbn, totalQty, availQty);
            showBookDialog(targetBook, "Modify Existing Book Records");
        });

        btnDelete.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if(selectedRow < 0) return;
            int bookId = (int)model.getValueAt(selectedRow, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "Proceed to wipe this structural entity record?", "Warning Alert", JOptionPane.YES_NO_OPTION);
            if(confirm == JOptionPane.YES_OPTION) {
                if(bookDAO.deleteBook(bookId)) { 
                    refreshData(); 
                   mainForm.refreshDashboardData();
                } else {
                    JOptionPane.showMessageDialog(this, "Integrity constraint failure: Book contains references in history.");
                }
            }
        });
    }

    public void refreshData() {
        model.setRowCount(0);
        try {
            for (Book b : bookDAO.getBooks(txtSearch.getText().trim(), cbSort.getSelectedItem().toString())) {
                model.addRow(new Object[]{b.getBookId(), b.getTitle(), b.getAuthor(), b.getIsbn(), b.getQuantity(), b.getAvailableQty()});
            }
        } catch (Exception ex) {
            System.out.println("Books Data Error: " + ex.getMessage());
        }
    }

    private void showBookDialog(Book current, String windowTitle) {
        JDialog diag = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), windowTitle, true);
        diag.setSize(400, 340);
        diag.setLocationRelativeTo(this);
        diag.setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(10, 12, 10, 12); c.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtID = new JTextField(current == null ? "(Auto Generated)" : String.valueOf(current.getBookId()));
        txtID.setEditable(false); txtID.setBackground(new Color(230,230,230));
        JTextField txtTitle = new JTextField(current == null ? "" : current.getTitle(), 15);
        JTextField txtAuthor = new JTextField(current == null ? "" : current.getAuthor(), 15);
        JTextField txtISBN = new JTextField(current == null ? "" : current.getIsbn(), 15);
        JTextField txtQty = new JTextField(current == null ? "1" : String.valueOf(current.getQuantity()), 15);

        c.gridx=0; c.gridy=0; diag.add(new JLabel("Target ID:"), c); c.gridx=1; diag.add(txtID, c);
        c.gridx=0; c.gridy=1; diag.add(new JLabel("Book Title:"), c); c.gridx=1; diag.add(txtTitle, c);
        c.gridx=0; c.gridy=2; diag.add(new JLabel("Author Signature:"), c); c.gridx=1; diag.add(txtAuthor, c);
        c.gridx=0; c.gridy=3; diag.add(new JLabel("ISBN Code:"), c); c.gridx=1; diag.add(txtISBN, c);
        c.gridx=0; c.gridy=4; diag.add(new JLabel("Book Quantity:"), c); c.gridx=1; diag.add(txtQty, c);

        JButton btnCommit = new JButton(current == null ? "Save Record" : "Apply Changes");
        btnCommit.setBackground(new Color(52, 152, 219)); btnCommit.setForeground(Color.WHITE);
        c.gridx=0; c.gridy=5; c.gridwidth=2; c.insets = new Insets(20, 12, 10, 12); diag.add(btnCommit, c);

        btnCommit.addActionListener(ev -> {
            if(txtTitle.getText().trim().isEmpty() || txtISBN.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(diag, "Title schema elements and identity keys cannot be blank.");
                return;
            }
            try {
                int qty = Integer.parseInt(txtQty.getText().trim()); 
                boolean success = false;
                if(current == null) { 
                    Book b = new Book(0, txtTitle.getText().trim(), txtAuthor.getText().trim(), txtISBN.getText().trim(), qty, qty);
                    success = bookDAO.addBook(b);
                } else { 
                    int currentlyBorrowed = current.getQuantity() - current.getAvailableQty();
                    int newAvailableQty = qty - currentlyBorrowed;
                    if (newAvailableQty < 0) {
                        JOptionPane.showMessageDialog(diag, "ចំនួនសៀវភៅសរុបមិនអាចតិចជាងចំនួនកំពុងខ្ចីទេ!");
                        return;
                    }
                    Book b = new Book(current.getBookId(), txtTitle.getText().trim(), txtAuthor.getText().trim(), txtISBN.getText().trim(), qty, newAvailableQty);
                    success = bookDAO.updateBook(b);
                }
                if (success) {
                    refreshData();
                    mainForm.refreshBorrowData(); 
                 mainForm.refreshDashboardData();
                    diag.dispose();
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(diag, "Quantity must be an integer.");
            }
        });
        diag.setVisible(true);
    }
}