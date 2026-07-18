package view;

import dao.UserDAO;
import model.User;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginDialog extends JDialog {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnCancel;
    private User authenticatedUser = null;
    private UserDAO userDAO = new UserDAO();

    public LoginDialog(Frame parent) {
        super(parent, "RUPP Access Gate", true);
        
        Font fontLabel = new Font("Leelawadee UI", Font.BOLD, 13);
        Font fontInput = new Font("Segoe UI", Font.PLAIN, 15);
        
        // ️ កំណត់ឱ្យផ្ទាំងដំណើរការពេញអេក្រង់កុំព្យូទ័រ (Full Screen)
        setUndecorated(true); 
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(screenSize.width, screenSize.height);

        //  ធំបង្អស់គ្របពេញអេក្រង់ (លាយពណ៌លឿងខ្ចីព័ទ្ធជុំវិញ)
        JPanel outerPanel = new JPanel(new GridBagLayout());
        outerPanel.setBackground(new Color(255, 235, 165)); 
        setContentPane(outerPanel);

        //  Card Component (ប្រអប់កណ្ដាលផ្ទុក Form និង ព័ត៌មាន)
        JPanel centralCard = new JPanel(new GridLayout(1, 2, 30, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24); // មូលជ្រុងប្រអប់កណ្ដាល
                g2.dispose();
            }
        };
        centralCard.setOpaque(false);
        centralCard.setPreferredSize(new Dimension(750, 460));
        centralCard.setBorder(new EmptyBorder(40, 45, 40, 45));
        
        // ញាត់ប្រអប់កណ្ដាលឱ្យចំ Center នៃអេក្រង់ធំ
        outerPanel.add(centralCard);

        // =========================================================================
        // ⬅️ LEFT SIDE: Welcome Text & Login Form (Box Input Fields)
        // =========================================================================
        JPanel leftPanel = new JPanel();
        leftPanel.setOpaque(false);
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));

        JLabel lblWelcome = new JLabel("RUPP Library Welcomes");
        lblWelcome.setFont(new Font("Leelawadee UI", Font.BOLD, 20));
        lblWelcome.setForeground(new Color(44, 62, 80));
        
        JLabel lblSub = new JLabel("Hey friend, please log in.");
        lblSub.setFont(new Font("Leelawadee UI", Font.PLAIN, 13));
        lblSub.setForeground(new Color(127, 140, 141));

        leftPanel.add(lblWelcome);
        leftPanel.add(Box.createRigidArea(new Dimension(0, 4)));
        leftPanel.add(lblSub);
        leftPanel.add(Box.createRigidArea(new Dimension(0, 25)));

        Color defaultBoxColor = new Color(210, 215, 225);
        Color focusedBoxColor = new Color(41, 128, 185);

        // Username Box Field
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(fontLabel);
        lblUser.setForeground(new Color(100, 110, 120));
        
        txtUsername = new JTextField();
        txtUsername.setFont(fontInput);
        txtUsername.setMaximumSize(new Dimension(310, 38));
        txtUsername.setPreferredSize(new Dimension(310, 38));
        txtUsername.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(defaultBoxColor, 1, true),
                BorderFactory.createEmptyBorder(0, 12, 0, 12)
        ));
        
        txtUsername.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                txtUsername.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(focusedBoxColor, 2, true),
                        BorderFactory.createEmptyBorder(0, 11, 0, 11)
                ));
                lblUser.setForeground(focusedBoxColor);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                txtUsername.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(defaultBoxColor, 1, true),
                        BorderFactory.createEmptyBorder(0, 12, 0, 12)
                ));
                lblUser.setForeground(new Color(100, 110, 120));
            }
        });

        leftPanel.add(lblUser);
        leftPanel.add(Box.createRigidArea(new Dimension(0, 6)));
        leftPanel.add(txtUsername);
        leftPanel.add(Box.createRigidArea(new Dimension(0, 18)));

        // Password Box Field
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(fontLabel);
        lblPass.setForeground(new Color(100, 110, 120));
        
        txtPassword = new JPasswordField();
        txtPassword.setFont(fontInput);
        txtPassword.setMaximumSize(new Dimension(310, 38));
        txtPassword.setPreferredSize(new Dimension(310, 38));
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(defaultBoxColor, 1, true),
                BorderFactory.createEmptyBorder(0, 12, 0, 12)
        ));
        
        txtPassword.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                txtPassword.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(focusedBoxColor, 2, true),
                        BorderFactory.createEmptyBorder(0, 11, 0, 11)
                ));
                lblPass.setForeground(focusedBoxColor);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                txtPassword.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(defaultBoxColor, 1, true),
                        BorderFactory.createEmptyBorder(0, 12, 0, 12)
                ));
                lblPass.setForeground(new Color(100, 110, 120));
            }
        });

        leftPanel.add(lblPass);
        leftPanel.add(Box.createRigidArea(new Dimension(0, 6)));
        leftPanel.add(txtPassword);
        leftPanel.add(Box.createRigidArea(new Dimension(0, 28)));

        // =========================================================================
        //  BUTTONS STACK (កែសម្រួលពណ៌ និង Hover Effects ឱ្យទាក់ទាញ)
        // =========================================================================
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        btnPanel.setOpaque(false);

        //  ប៊ូតុង Login (ពណ៌បៃតងរលោង Flat Green)
        Color loginNormalColor = new Color(46, 204, 113);   
        Color loginHoverColor  = new Color(39, 174, 96);    
        Color loginPressedColor = new Color(30, 130, 76);   

        btnLogin = new JButton("Login");
        btnLogin.setFont(new Font("Leelawadee UI", Font.BOLD, 14));
        btnLogin.setForeground(Color.WHITE); 
        btnLogin.setBackground(loginNormalColor);
        btnLogin.setBorder(BorderFactory.createEmptyBorder()); 
        btnLogin.setPreferredSize(new Dimension(115, 38));
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.setFocusPainted(false);

        btnLogin.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnLogin.setBackground(loginHoverColor);
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnLogin.setBackground(loginNormalColor);
            }
            @Override
            public void mousePressed(java.awt.event.MouseEvent evt) {
                btnLogin.setBackground(loginPressedColor);
            }
            @Override
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                btnLogin.setBackground(loginHoverColor);
            }
        });

        // ប៊ូតុង Cancel (ពណ៌ក្រហម Flat Red)
        Color cancelNormalColor = new Color(231, 76, 60);    
        Color cancelHoverColor  = new Color(192, 57, 43);    
        Color cancelPressedColor = new Color(150, 40, 27);   

        btnCancel = new JButton(" Cancel");
        btnCancel.setFont(new Font("Leelawadee UI", Font.BOLD, 14));
        btnCancel.setForeground(Color.WHITE); 
        btnCancel.setBackground(cancelNormalColor);
        btnCancel.setBorder(BorderFactory.createEmptyBorder());
        btnCancel.setPreferredSize(new Dimension(115, 38));
        btnCancel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCancel.setFocusPainted(false);

        btnCancel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnCancel.setBackground(cancelHoverColor);
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnCancel.setBackground(cancelNormalColor);
            }
            @Override
            public void mousePressed(java.awt.event.MouseEvent evt) {
                btnCancel.setBackground(cancelPressedColor);
            }
            @Override
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                btnCancel.setBackground(cancelHoverColor);
            }
        });

        btnPanel.add(btnLogin);
        btnPanel.add(Box.createRigidArea(new Dimension(15, 0))); 
        btnPanel.add(btnCancel);
        leftPanel.add(btnPanel);

        // =========================================================================
        // RIGHT SIDE: Info Card Overlay
        // =========================================================================
        JPanel rightPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(254, 249, 231)); 
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.setColor(new Color(249, 231, 159));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                g2.dispose();
            }
        };
        rightPanel.setOpaque(false);
        rightPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));

        JLabel lblInfoTitle = new JLabel("System Information");
        lblInfoTitle.setFont(new Font("Leelawadee UI", Font.BOLD, 16));
        lblInfoTitle.setForeground(new Color(180, 130, 20));
        lblInfoTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JSeparator separator = new JSeparator();
        separator.setMaximumSize(new Dimension(200, 2));
        separator.setForeground(new Color(244, 208, 63));

        JLabel lblDetail1 = new JLabel("<html><b>📍 Node Location:</b> RUPP Campus II</html>");
        JLabel lblDetail2 = new JLabel("<html><b>🕒 Operational Hours:</b> 07:30 AM - 05:00 PM</html>");
        JLabel lblDetail3 = new JLabel("<html><b>📚 Centralized Core Database Connection:</b> Active</html>");
        
        Font fontDetail = new Font("Leelawadee UI", Font.PLAIN, 13);
        Color colorDetail = new Color(100, 90, 60);
        
        JLabel[] details = {lblDetail1, lblDetail2, lblDetail3};
        for (JLabel lbl : details) {
            lbl.setFont(fontDetail);
            lbl.setForeground(colorDetail);
            lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        rightPanel.add(lblInfoTitle);
        rightPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        rightPanel.add(separator);
        rightPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        rightPanel.add(lblDetail1); rightPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        rightPanel.add(lblDetail2); rightPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        rightPanel.add(lblDetail3);

        centralCard.add(leftPanel);
        centralCard.add(rightPanel);

        // =========================================================================
        // ⚡ Event Listeners Logic
        // =========================================================================
     // =========================================================================
btnLogin.addActionListener(e -> {
    String username = txtUsername.getText().trim();
    String password = new String(txtPassword.getPassword()).trim();
    
    if (username.isEmpty() || password.isEmpty()) {
        JOptionPane.showMessageDialog(this, "សូមបំពេញព័ត៌មានឱ្យបានគ្រប់គ្រាន់!", "Validation Error", JOptionPane.WARNING_MESSAGE);
        return;
    }
    
    User user = userDAO.authenticate(username, password);
    if (user != null) {
        authenticatedUser = user;
        
        // 1. Customize Font for the success alert box
        UIManager.put("OptionPane.messageFont", new Font("Leelawadee UI", Font.PLAIN, 15));
        
        // 2. Fetch user details (Assuming your User class has getName() or getUsername())
        String displayName = user.getUsername(); 
        
        // 3. Show Success Welcome Message
        JOptionPane.showMessageDialog(
                this, 
                "ស្វាគមន៍មកកាន់ប្រព័ន្ធ, " + displayName + "!\nការចូលប្រើប្រាស់ទទួលបានជោគជ័យ។", 
                "Login Successful", 
                JOptionPane.INFORMATION_MESSAGE
        );
        
        dispose(); 
    } else {
        UIManager.put("OptionPane.messageFont", new Font("Leelawadee UI", Font.PLAIN, 14));
        JOptionPane.showMessageDialog(this, "ឈ្មោះអ្នកប្រើប្រាស់ ឬ លេខសម្ងាត់មិនត្រឹមត្រូវឡើយ!",
                "Authentication Failure", JOptionPane.ERROR_MESSAGE);
    }
});

        btnCancel.addActionListener(e -> {
            authenticatedUser = null;
            System.exit(0); 
        });

        setLocationRelativeTo(null); 
    }

    public User getAuthenticatedUser() { return authenticatedUser; }
}