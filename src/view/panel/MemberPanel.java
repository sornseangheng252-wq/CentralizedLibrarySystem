package view.panel;

import dao.MemberDAO;
import model.Member;
import view.MainForm;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class MemberPanel extends JPanel {
    private MemberDAO memberDAO = new MemberDAO();
    private DefaultTableModel model;
    private JTable table;
    private JTextField txtSearch;
    private MainForm mainForm;

    public MemberPanel(MainForm mainForm) {
        this.mainForm = mainForm;
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel actionHeader = new JPanel(new BorderLayout(10, 10));
        txtSearch = new JTextField(18);
        JPanel searchGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        searchGroup.add(new JLabel("Lookup Identity (Name/Phone):")); searchGroup.add(txtSearch);
        actionHeader.add(searchGroup, BorderLayout.WEST);

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        JButton btnAdd = new JButton("+ Enroll Member"); btnAdd.setBackground(new Color(46, 204, 113)); btnAdd.setForeground(Color.WHITE);
        JButton btnUpdate = new JButton(" Modify Profiling"); btnUpdate.setBackground(new Color(52, 152, 219)); btnUpdate.setForeground(Color.WHITE);
        JButton btnDelete = new JButton("🗑️ De-register Account"); btnDelete.setBackground(new Color(231, 76, 60)); btnDelete.setForeground(Color.WHITE);
        controlPanel.add(btnAdd); controlPanel.add(btnUpdate); controlPanel.add(btnDelete);

        if (MainForm.currentUser != null && !MainForm.currentUser.getRole().equalsIgnoreCase("ADMIN")) {
            btnDelete.setEnabled(false);
        }

        model = new DefaultTableModel(new String[]{"Member ID", "Full Name", "Phone Network", "Email Address"}, 0) {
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

        btnAdd.addActionListener(e -> showMemberDialog(null, "Account Enrolment Form"));

        btnUpdate.addActionListener(e -> {
            int r = table.getSelectedRow();
            if(r < 0) { JOptionPane.showMessageDialog(this, "No row highlighted."); return; }
            Member targetMem = new Member(
                (int)model.getValueAt(r, 0),
                model.getValueAt(r, 1).toString(),
                model.getValueAt(r, 2).toString(),
                model.getValueAt(r, 3).toString()
            );
            showMemberDialog(targetMem, "Update Profile");
        });

        btnDelete.addActionListener(e -> {
            int r = table.getSelectedRow();
            if(r < 0) return;
            int memId = (int)model.getValueAt(r, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "Revoke administrative clearance?", "Confirm", JOptionPane.YES_NO_OPTION);
            if(confirm == JOptionPane.YES_OPTION) {
                if(memberDAO.deleteMember(memId)) { 
                    refreshData(); 
            mainForm.refreshDashboardData();
                } else {
                    JOptionPane.showMessageDialog(this, "Cannot delete! Member has historical records.");
                }
            }
        });
    }

    public void refreshData() {
        model.setRowCount(0);
        try {
            for (Member m : memberDAO.getMembers(txtSearch.getText().trim())) {
                model.addRow(new Object[]{m.getMemberId(), m.getFullName(), m.getPhone(), m.getEmail()});
            }
        } catch (Exception ex) {
            System.out.println("Members Error: " + ex.getMessage());
        }
    }

    private void showMemberDialog(Member current, String windowTitle) {
        JDialog diag = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), windowTitle, true);
        diag.setSize(400, 300);
        diag.setLocationRelativeTo(this);
        diag.setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(10, 12, 10, 12); c.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtID = new JTextField(current == null ? "(Auto Assigned)" : String.valueOf(current.getMemberId()));
        txtID.setEditable(false); txtID.setBackground(new Color(230,230,230));
        JTextField txtName = new JTextField(current == null ? "" : current.getFullName(), 15);
        JTextField txtPhone = new JTextField(current == null ? "" : current.getPhone(), 15);
        JTextField txtEmail = new JTextField(current == null ? "" : current.getEmail(), 15);

        c.gridx=0; c.gridy=0; diag.add(new JLabel("Identity ID:"), c); c.gridx=1; diag.add(txtID, c);
        c.gridx=0; c.gridy=1; diag.add(new JLabel("Full Name:"), c); c.gridx=1; diag.add(txtName, c);
        c.gridx=0; c.gridy=2; diag.add(new JLabel("Phone No:"), c); c.gridx=1; diag.add(txtPhone, c);
        c.gridx=0; c.gridy=3; diag.add(new JLabel("Email Address:"), c); c.gridx=1; diag.add(txtEmail, c);

        JButton btnCommit = new JButton(current == null ? "Verify & Save" : "Update Cache");
        btnCommit.setBackground(new Color(52, 152, 219)); btnCommit.setForeground(Color.WHITE);
        c.gridx=0; c.gridy=4; c.gridwidth=2; c.insets = new Insets(20, 12, 10, 12); diag.add(btnCommit, c);

        btnCommit.addActionListener(ev -> {
            if(txtName.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(diag, "Name cannot be blank.");
                return;
            }
            boolean success = false;
            if(current == null) {
                Member m = new Member(0, txtName.getText().trim(), txtPhone.getText().trim(), txtEmail.getText().trim());
                success = memberDAO.addMember(m);
            } else {
                Member m = new Member(current.getMemberId(), txtName.getText().trim(), txtPhone.getText().trim(), txtEmail.getText().trim());
                success = memberDAO.updateMember(m);
            }
            if(success) {
                refreshData();
                mainForm.refreshBorrowData(); 
            mainForm.refreshDashboardData();
                diag.dispose();
            }
        });
        diag.setVisible(true);
    }
}