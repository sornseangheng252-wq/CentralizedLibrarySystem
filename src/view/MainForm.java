package view;

import model.User;
import view.panel.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

public class MainForm extends JFrame {
    private CardLayout cardLayout = new CardLayout();
    private JPanel centerCardPanel = new JPanel(cardLayout);

    private BookPanel bookPanel;
    private MemberPanel memberPanel;
    private BorrowPanel borrowPanel;
    private DashboardPanel dashboardPanel; 

    private JButton btnMenuBooks;
    private JButton btnMenuMembers;
    private JButton btnMenuBorrows;
    private JButton btnMenuDashboard; 

    public static User currentUser; 


    private final Color SIDEBAR_BG = new Color(24, 34, 45);       // ពណ៌គ្រាប់ខ្មៅដិត (Very Deep Slate)
    private final Color MENU_DEFAULT_BG = new Color(33, 47, 60);  // ពណ៌ប៊ូតុងធម្មតា
    private final Color MENU_HOVER_BG = new Color(44, 62, 80);    // ពណ៌ប៊ូតុងពេល Hover
    private final Color MENU_ACTIVE_BG = new Color(52, 152, 219); // ពណ៌ប៊ូតុងពេល Active (Neon Blue)

    public MainForm() {
        setTitle("Centralized Library Management System");
        setSize(1280, 800); 
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // UI Font Setup 
        Font khmerFont = new Font("Leelawadee UI", Font.PLAIN, 14);
        Font khmerBold = new Font("Leelawadee UI", Font.BOLD, 14);
        UIManager.put("Label.font", khmerFont);
        UIManager.put("Button.font", khmerBold);
        UIManager.put("Table.font", khmerFont);
        UIManager.put("TableHeader.font", khmerBold);
        UIManager.put("TextField.font", khmerFont);

        setLayout(new BorderLayout());

        
        try {
            dashboardPanel = new DashboardPanel();
        } catch (Exception e) {
            dashboardPanel = new DashboardPanel(); 
        }
        bookPanel = new BookPanel(this);
        memberPanel = new MemberPanel(this);
        borrowPanel = new BorrowPanel(this);


        centerCardPanel.add(dashboardPanel, "DASHBOARD_ANALYTICS"); 
        centerCardPanel.add(bookPanel, "BOOKS_CATALOG");
        centerCardPanel.add(memberPanel, "MEMBERS_REGISTRY");
        centerCardPanel.add(borrowPanel, "BORROW_RETURN"); 

        add(createUniversitySidebar(), BorderLayout.WEST);
        add(centerCardPanel, BorderLayout.CENTER);

      
        setMenuActive(btnMenuDashboard);
        cardLayout.show(centerCardPanel, "DASHBOARD_ANALYTICS");
        refreshDashboardData();
    }

    public void refreshDashboardData() {
        if (dashboardPanel != null) {
            dashboardPanel.refreshData();
        }
    }

    public void refreshBookData() { 
        if (bookPanel != null) { bookPanel.refreshData(); }
    }
    
    public void refreshMemberData() { 
        if (memberPanel != null) { memberPanel.refreshData(); }
    }
    
    public void refreshBorrowData() { 
        if (borrowPanel != null) { borrowPanel.refreshData(); }
    }

    private JPanel createUniversitySidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(SIDEBAR_BG); 
        sidebar.setPreferredSize(new Dimension(280, 750));
        sidebar.setBorder(BorderFactory.createEmptyBorder(30, 18, 25, 18)); 

        //  រង្វង់ Avatar (កែច្នៃឱ្យមានរង្វង់ផ្ទៃពណ៌ខៀវស្អាត មិនចេញពណ៌ខ្មៅងងឹតទេ)
        ImageAvatar avatar = new ImageAvatar();
        avatar.setMaximumSize(new Dimension(90, 90));
        avatar.setPreferredSize(new Dimension(90, 90));
        avatar.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // បង្កើតរូបភាពលំនាំដើមពណ៌ខៀវស្រទន់ រាល់ពេលរត់កូដដំបូង
        BufferedImage defaultAvatar = new BufferedImage(90, 90, BufferedImage.TYPE_INT_ARGB);
        Graphics2D gImg = defaultAvatar.createGraphics();
        gImg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        gImg.setColor(new Color(52, 152, 219, 40));
        gImg.fillOval(0, 0, 90, 90);
        gImg.setColor(new Color(52, 152, 219));
        gImg.setFont(new Font("Segoe UI", Font.BOLD, 28));
        gImg.drawString("RUPP", 10, 55);
        gImg.dispose();
        avatar.setIcon(new ImageIcon(defaultAvatar));

        avatar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        avatar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                JFileChooser fileChooser = new JFileChooser();
                fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Image Files", "jpg", "png", "jpeg"));
                if (fileChooser.showOpenDialog(MainForm.this) == JFileChooser.APPROVE_OPTION) {
                    Image scaledImg = new ImageIcon(fileChooser.getSelectedFile().getAbsolutePath()).getImage().getScaledInstance(90, 90, Image.SCALE_SMOOTH);
                    avatar.setIcon(new ImageIcon(scaledImg));
                }
            }
        });

        JLabel lblUniName = new JLabel("Royal University of Phnom Penh");
        lblUniName.setFont(new Font("Leelawadee UI", Font.BOLD, 13)); 
        lblUniName.setForeground(new Color(174, 182, 191)); 
        lblUniName.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Container ម៉ឺនុយ
        JPanel menuContainer = new JPanel(new GridLayout(4, 1, 0, 12)); 
        menuContainer.setOpaque(false); 
        menuContainer.setMaximumSize(new Dimension(250, 210)); 

        //បន្ថែម Icons បែបស្ទីលទំនើប (Emoji Unicode Support គ្រប់កុំព្យូទ័រទាំងអស់)
        btnMenuDashboard = createModernMenuButton("Dashboard"); 
        btnMenuBooks = createModernMenuButton("Books Catalog");
        btnMenuMembers = createModernMenuButton("Members Registry");
        btnMenuBorrows = createModernMenuButton("Borrow & Return");

        btnMenuDashboard.addActionListener(e -> { cardLayout.show(centerCardPanel, "DASHBOARD_ANALYTICS"); setMenuActive(btnMenuDashboard); refreshDashboardData(); });
        btnMenuBooks.addActionListener(e -> { cardLayout.show(centerCardPanel, "BOOKS_CATALOG"); setMenuActive(btnMenuBooks); refreshBookData(); });
        btnMenuMembers.addActionListener(e -> { cardLayout.show(centerCardPanel, "MEMBERS_REGISTRY"); setMenuActive(btnMenuMembers); refreshMemberData(); });
        btnMenuBorrows.addActionListener(e -> { cardLayout.show(centerCardPanel, "BORROW_RETURN"); setMenuActive(btnMenuBorrows); refreshBorrowData(); });

        menuContainer.add(btnMenuDashboard); 
        menuContainer.add(btnMenuBooks); 
        menuContainer.add(btnMenuMembers); 
        menuContainer.add(btnMenuBorrows); 

        // ប៊ូតុងចាកចេញ (Sign Out Button)
        JButton btnLogout = new JButton(" Logout") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btnLogout.setFont(new Font("Leelawadee UI", Font.BOLD, 14));
        btnLogout.setBackground(new Color(231, 76, 60)); 
        btnLogout.setForeground(Color.WHITE); 
        btnLogout.setContentAreaFilled(false);
        btnLogout.setBorderPainted(false);
        btnLogout.setFocusPainted(false);
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogout.setMaximumSize(new Dimension(244, 42)); 
        btnLogout.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogout.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btnLogout.setBackground(new Color(192, 57, 43)); }
            public void mouseExited(MouseEvent e) { btnLogout.setBackground(new Color(231, 76, 60)); }
        });
        btnLogout.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "ចាកចេញពីគណនីមែនទេ?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                this.dispose(); 
                executeReloginProcess(); 
            }
        });

        // Glassmorphism User Card Info ខាងក្រោម
        JPanel statsPanel = new JPanel(new GridLayout(2, 1, 4, 4)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 12)); 
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
            }
        };
        statsPanel.setOpaque(false); 
        statsPanel.setBorder(new EmptyBorder(12, 15, 12, 15));
        
        JLabel s1 = new JLabel(" Status: Connected"); 
        s1.setFont(new Font("Leelawadee UI", Font.BOLD, 12));
        s1.setForeground(new Color(46, 204, 113)); 
        
        String authDetail = (currentUser != null) ? currentUser.getFullName() : "Librarian Mode";
        JLabel s2 = new JLabel("User: " + authDetail); 
        s2.setFont(new Font("Leelawadee UI", Font.PLAIN, 13));
        s2.setForeground(new Color(236, 240, 241));
        
        statsPanel.add(s1); 
        statsPanel.add(s2); 
        statsPanel.setMaximumSize(new Dimension(244, 75));
        statsPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // ផ្គុំ Layout Sidebar
        sidebar.add(avatar); sidebar.add(Box.createRigidArea(new Dimension(0, 12)));
        sidebar.add(lblUniName); sidebar.add(Box.createRigidArea(new Dimension(0, 35))); 
        sidebar.add(menuContainer); sidebar.add(Box.createRigidArea(new Dimension(0, 25)));
        sidebar.add(btnLogout); sidebar.add(Box.createVerticalGlue()); 
        sidebar.add(statsPanel);

        return sidebar;
    }

    //🛠️ មុខងារបង្កើតប៊ូតុង Flat UI មូលជ្រុង រួមទាំង Hover Effects ស្អាតប្លែកភ្នែក
    private JButton createModernMenuButton(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10); 
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Leelawadee UI", Font.BOLD, 14)); 
        btn.setForeground(new Color(212, 230, 241)); 
        btn.setBackground(MENU_DEFAULT_BG); 
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false); 
        btn.setBorderPainted(false); 
        btn.setHorizontalAlignment(SwingConstants.LEFT); 
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20)); 
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (btn.getBackground() != MENU_ACTIVE_BG) {
                    btn.setBackground(MENU_HOVER_BG);
                }
            }
            @Override
            public void mouseExited(MouseEvent e) {
                if (btn.getBackground() != MENU_ACTIVE_BG) {
                    btn.setBackground(MENU_DEFAULT_BG);
                }
            }
        });
        return btn;
    }

    private void setMenuActive(JButton activeBtn) {
        JButton[] buttons = {btnMenuBooks, btnMenuMembers, btnMenuBorrows, btnMenuDashboard};
        for (JButton btn : buttons) {
            if (btn == activeBtn) { 
                btn.setBackground(MENU_ACTIVE_BG); 
                btn.setForeground(Color.WHITE);
            } else { 
                btn.setBackground(MENU_DEFAULT_BG); 
                btn.setForeground(new Color(174, 182, 191));
            }
        }
    }

    private void executeReloginProcess() {
        SwingUtilities.invokeLater(() -> {
            LoginDialog loginDialog = new LoginDialog(null); loginDialog.setVisible(true);
            User loggedUser = loginDialog.getAuthenticatedUser();
            if (loggedUser != null) {
                MainForm.currentUser = loggedUser; 
                new MainForm().setVisible(true); 
            } else { System.exit(0); }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LoginDialog loginDialog = new LoginDialog(null); loginDialog.setVisible(true);
            User loggedUser = loginDialog.getAuthenticatedUser();
            if (loggedUser != null) {
                MainForm.currentUser = loggedUser; 
                new MainForm().setVisible(true); 
            } else { System.exit(0); }
        });
    }
}