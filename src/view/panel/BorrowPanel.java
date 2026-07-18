package view.panel;

import dao.BorrowDAO;
import model.BorrowRecord;
import view.MainForm;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import com.library.util.ExcelExporter;

public class BorrowPanel extends JPanel {
    private BorrowDAO borrowDAO = new BorrowDAO();
    private DefaultTableModel model;
    private JTable table;
    private JTextField txtSearchBorrow;
    private JComboBox<String> cbFilterStatus; // ⚡ Menu សម្រាប់ជ្រើសរើសប្រភេទ Status
    private MainForm mainForm;

    public BorrowPanel(MainForm mainForm) {
        this.mainForm = mainForm;
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 🛠️ 1. រៀបចំ Action Header (Search & Filter Menu ដាក់ជិតគ្នា)
        JPanel actionHeader = new JPanel(new BorderLayout(10, 10));
        
        JPanel leftSearchFilterGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        
        // ប្រអប់ស្វែងរក
        txtSearchBorrow = new JTextField(15);
        JPanel searchSubGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        searchSubGroup.add(new JLabel("Search (Title/Member):")); 
        searchSubGroup.add(txtSearchBorrow);
        
        // ⚡ បង្កើត Dropdown Filter Menu
        String[] statuses = {"All Records", "Active Only", "Overdue Only", "Returned Only"};
        cbFilterStatus = new JComboBox<>(statuses);
        cbFilterStatus.setPreferredSize(new Dimension(130, 25));
        JPanel filterSubGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        filterSubGroup.add(new JLabel("Status Menu:"));
        filterSubGroup.add(cbFilterStatus);

        leftSearchFilterGroup.add(searchSubGroup);
        leftSearchFilterGroup.add(filterSubGroup);
        actionHeader.add(leftSearchFilterGroup, BorderLayout.WEST);

        // 🛠️ 2. Control Panel សម្រាប់ប៊ូតុងបញ្ជា
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        JButton btnBorrow = new JButton("Execute Book Issue Operation"); 
        btnBorrow.setBackground(new Color(155, 89, 182)); 
        btnBorrow.setForeground(Color.WHITE);
        
        JButton btnReturn = new JButton("Process Safe Return Handshake"); 
        btnReturn.setBackground(new Color(230, 126, 34)); 
        btnReturn.setForeground(Color.WHITE);
        
        JButton btnExportExcel = new JButton("Export to Excel"); 
        btnExportExcel.setBackground(new Color(46, 204, 113)); 
        btnExportExcel.setForeground(Color.WHITE);

        controlPanel.add(btnBorrow); 
        controlPanel.add(btnReturn);
        controlPanel.add(btnExportExcel);

        // 🛠️ 3. រៀបចំ Table
     // កូដចាស់៖ new String[]{"Rec ID", "Book ID", ...}
// កែទៅជា៖
model = new DefaultTableModel(new String[]{"No.", "Book ID", "Book Title", "Member Name", "Borrow Date", "Return Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(26);
        
        JPanel centerLayout = new JPanel(new BorderLayout(10, 10));
        centerLayout.add(actionHeader, BorderLayout.NORTH); 
        centerLayout.add(new JScrollPane(table), BorderLayout.CENTER);
        centerLayout.add(controlPanel, BorderLayout.SOUTH);
        add(centerLayout, BorderLayout.CENTER);

        // ⚡ 4. Event Listeners សម្រាប់ចាប់ការផ្លាស់ប្តូរ (Real-time Filtering)
        txtSearchBorrow.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refreshData(); }
            @Override public void removeUpdate(DocumentEvent e) { refreshData(); }
            @Override public void changedUpdate(DocumentEvent e) { refreshData(); }
        });

        // ពេលបុគ្គលិកចុចដូរលក្ខខណ្ឌនៅលើ Menu Dropdown
        cbFilterStatus.addActionListener(e -> refreshData());

        btnExportExcel.addActionListener(e -> {
            ExcelExporter.exportToCSV(table); 
        });

        btnBorrow.addActionListener(e -> {
            JDialog diag = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Borrow Book", true);
            diag.setSize(380, 250); diag.setLocationRelativeTo(this);
            diag.setLayout(new GridBagLayout());
            GridBagConstraints c = new GridBagConstraints();
            c.insets = new Insets(8, 10, 8, 10); c.fill = GridBagConstraints.HORIZONTAL;

            JTextField txtBookID = new JTextField(15);
            JTextField txtIDMem = new JTextField(15);

            c.gridx=0; c.gridy=0; diag.add(new JLabel("Target Asset ID:"), c); c.gridx=1; diag.add(txtBookID, c);
            c.gridx=0; c.gridy=1; diag.add(new JLabel("Client Holder ID:"), c); c.gridx=1; diag.add(txtIDMem, c);

            JButton btnSubmit = new JButton("Authorize Distribution");
            btnSubmit.setBackground(new Color(155, 89, 182)); btnSubmit.setForeground(Color.WHITE);
            c.gridx=0; c.gridy=2; c.gridwidth=2; c.insets = new Insets(15, 10, 8, 10); diag.add(btnSubmit, c);

            btnSubmit.addActionListener(ev -> {
                if(txtBookID.getText().trim().isEmpty() || txtIDMem.getText().trim().isEmpty()) return;
                try {
                    int bid = Integer.parseInt(txtBookID.getText().trim());
                    int mid = Integer.parseInt(txtIDMem.getText().trim());
                    if(borrowDAO.borrowBook(bid, mid)) {
                        refreshData();
                        mainForm.refreshBookData(); 
                        mainForm.refreshDashboardData();
                        diag.dispose();
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(diag, "IDs must be integers.");
                } catch (RuntimeException ex) {
                    JOptionPane.showMessageDialog(diag, "Error: " + ex.getMessage());
                }
            });
            diag.setVisible(true);
        });

       btnReturn.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if(selectedRow < 0) { 
                JOptionPane.showMessageDialog(this, "Select a record first."); 
                return; 
            }
            
            // ⚡ វិធីទាញយក Record ID ពិតប្រាកដពី Database មកប្រើដោយសុវត្ថិភាព
            try {
                int bid = (int) model.getValueAt(selectedRow, 1); // Column 1 គឺ Book ID
                String memName = (String) model.getValueAt(selectedRow, 3); // Column 3 គឺ Member Name
                
                // ស្វែងរក Record ID ពិតប្រាកដពី Database ផ្អែកលើទិន្នន័យដែលបានរើស
                int actualRecordId = -1;
                for (BorrowRecord r : borrowDAO.getAllRecords()) {
                    if (r.getBookId() == bid && 
                        r.getMemberName().equals(memName) && 
                        r.getReturnDate() == null) { // យកតែ Record ណាដែលមិនទាន់បានប្រគល់
                        actualRecordId = r.getRecordId();
                        break;
                    }
                }

                if (actualRecordId != -1 && borrowDAO.returnBook(actualRecordId, bid)) {
                    refreshData();
                    mainForm.refreshBookData(); 
                    mainForm.refreshDashboardData();
                } else {
                    JOptionPane.showMessageDialog(this, "មិនអាចស្វែងរកកំណត់ត្រាខ្ចីសៀវភៅនេះឡើយ!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error processing return: " + ex.getMessage());
            }
        });
    }

   // 🔄 មុខងារ Real-time Fetching, Filtering & Auto-Numbering
    public void refreshData() {
        // ១. កែប្រែក្បាល Column ទីមួយឱ្យទៅជា "No." ជំនួសឱ្យ "Rec ID" ដើម្បីកុំឱ្យ User ច្រឡំ
        model.setRowCount(0);
        try {
            String keyword = txtSearchBorrow.getText().trim().toLowerCase();
            String selectedFilter = (String) cbFilterStatus.getSelectedItem();
            LocalDate today = LocalDate.now();

            // ⚡ បង្កើតអថេរសម្រាប់រាប់លេខរៀងរត់ពី 1 ឡើងទៅជានិច្ច
            int rowNumber = 1; 

            for (BorrowRecord r : borrowDAO.getAllRecords()) {
                String title = r.getBookTitle() != null ? r.getBookTitle().toLowerCase() : "";
                String memName = r.getMemberName() != null ? r.getMemberName().toLowerCase() : "";
                
                // 🔍 ពិនិត្យលក្ខខណ្ឌស្វែងរក (Search Text Match)
                boolean matchesKeyword = keyword.isEmpty() || title.contains(keyword) || memName.contains(keyword);
                if (!matchesKeyword) continue;

                // ⚙️ វិភាគស្ថានភាពកំណត់ត្រានីមួយៗ
                boolean isReturned = r.getReturnDate() != null;
                boolean isOverdue = false;

                // គណនារក Overdue ផ្អែកលើច្បាប់ ៧ ថ្ងៃនៃប្រព័ន្ធ
                if (!isReturned && r.getBorrowDate() != null) {
                    LocalDate borrowDate = LocalDate.parse(r.getBorrowDate().toString());
                    long daysBetween = java.time.temporal.ChronoUnit.DAYS.between(borrowDate, today);
                    if (daysBetween > 7) { 
                        isOverdue = true;
                    }
                }

                // Filter តាម Menu Option ដែលបានជ្រើសរើស
                if (selectedFilter.equals("Active Only") && (isReturned || isOverdue)) continue;
                if (selectedFilter.equals("Overdue Only") && (isReturned || !isOverdue)) continue;
                if (selectedFilter.equals("Returned Only") && !isReturned) continue;

                // រៀបចំអក្សរបង្ហាញ Status
                String statusStr;
                if (isReturned) {
                    statusStr = "Returned (" + r.getReturnDate() + ")";
                } else if (isOverdue) {
                    statusStr = "Overdue";
                } else {
                    statusStr = "Active";
                }

                // 📥 ញាត់ទិន្នន័យចូល Table Row
                model.addRow(new Object[]{
                    rowNumber++,       // ⚡ បង្ហាញលេខរៀង (1, 2, 3...) ទោះបីជាលុបជួរណាក៏វារាប់ឡើងវិញត្រូវជានិច្ច
                    r.getBookId(),      // រក្សាទុក Book ID ធម្មតា
                    r.getBookTitle(),   // រក្សាទុក Book Title ធម្មតា
                    r.getMemberName(),  // រក្សាទុក Member Name ធម្មតា
                    r.getBorrowDate(),  // រក្សាទុក Borrow Date ធម្មតា
                    statusStr           // Status
                });
            }
        } catch (Exception ex) {
            System.out.println("Fetch & Filter Failure: " + ex.getMessage());
         }
    }
}