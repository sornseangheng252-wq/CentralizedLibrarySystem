package view;

import dao.BookDAO;
import dao.MemberDAO;
import dao.BorrowDAO;
import model.BorrowRecord;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class DashboardFrame extends JFrame {

    private BookDAO bookDAO = new BookDAO();
    private MemberDAO memberDAO = new MemberDAO();
    private BorrowDAO borrowDAO = new BorrowDAO();
    
    private static final int BORROW_DEADLINE_DAYS = 7; 

    public DashboardFrame() {
        setTitle("System Analytics & Deadline Monitor");
        setSize(1150, 700); 
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(248, 249, 250));

        Font headerFont = new Font("Leelawadee UI", Font.BOLD, 20);
        setLayout(new BorderLayout(20, 20));

        // 1. Header Control Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(44, 62, 80));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(18, 25, 18, 25));
        
        JLabel lblTitle = new JLabel("📊 Centralized System Activity & Asset Tracking Dashboard");
        lblTitle.setFont(headerFont);
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle, BorderLayout.WEST);
        add(headerPanel, BorderLayout.NORTH);

        // Fetch analytical relational streams via Data Access Objects
        int totalBooks = 0, totalMembers = 0, activeBorrows = 0, overdueBooks = 0;
        List<BorrowRecord> allRecords = new ArrayList<>();
        try {
            // កែតម្រូវឱ្យត្រូវនឹង Method ពិតប្រាកដក្នុង Class DAO របស់ប្រូ
         totalBooks = bookDAO.getBooks("", "BookID").size();
         totalMembers = memberDAO.getMembers("").size();
            allRecords = borrowDAO.getAllRecords();
            
            LocalDate today = LocalDate.now();
            for (BorrowRecord record : allRecords) {
                if (record.getReturnDate() == null) {
                    activeBorrows++; 
                    
                    if (record.getBorrowDate() != null) {
                        // យន្តការបំប្លែងថ្ងៃខែប្រកបដោយសុវត្ថិភាព ការពារការគាំង Runtime
                        String dateStr = record.getBorrowDate().toString().trim();
                        if (dateStr.length() >= 10) {
                            dateStr = dateStr.substring(0, 10);
                        }
                        LocalDate borrowDate = LocalDate.parse(dateStr);
                        long daysElapsed = ChronoUnit.DAYS.between(borrowDate, today);
                        if (daysElapsed > BORROW_DEADLINE_DAYS) {
                            overdueBooks++; 
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Analytics Core Data Engine Error: " + e.getMessage());
        }

        // 2. Metrics Grid Layout Panel
        JPanel gridPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        gridPanel.setOpaque(false);
        gridPanel.setBorder(BorderFactory.createEmptyBorder(10, 25, 5, 25));

        gridPanel.add(createMetricCard("TOTAL BOOK ASSETS", String.valueOf(totalBooks), new Color(52, 152, 219)));
        gridPanel.add(createMetricCard("REGISTERED MEMBERS", String.valueOf(totalMembers), new Color(46, 204, 113)));
        gridPanel.add(createMetricCard("ACTIVE BORROWS", String.valueOf(activeBorrows), new Color(241, 196, 15)));
        gridPanel.add(createMetricCard("OVERDUE DEADLINES", String.valueOf(overdueBooks), new Color(231, 76, 60))); 

        JPanel mainBodyPanel = new JPanel(new BorderLayout(20, 0));
        mainBodyPanel.setOpaque(false);
        mainBodyPanel.add(gridPanel, BorderLayout.NORTH);

        // 3. Dynamic Daily Line Matrix Graph
        TreeMap<String, Integer> dailyDataMap = processDailyTransactionData(allRecords);
        JPanel chartPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                int padding = 50;
                int labelPadding = 40;

                g2.setColor(Color.WHITE);
                g2.fillRoundRect(15, 10, w - 25, h - 25, 15, 15);
                g2.setColor(new Color(230, 235, 240));
                g2.drawRoundRect(15, 10, w - 26, h - 26, 15, 15);

                g2.setColor(new Color(52, 73, 94));
                g2.setFont(new Font("Leelawadee UI", Font.BOLD, 14));
                g2.drawString("Daily Borrowing Activity Trends (Upper / Down Matrix)", 35, 38);

                if (dailyDataMap.isEmpty()) {
                    g2.setFont(new Font("Leelawadee UI", Font.PLAIN, 13));
                    g2.drawString("No transactional data entries found inside database log...", w / 2 - 150, h / 2);
                    return;
                }

                int startX = padding + labelPadding;
                int endX = w - padding;
                int startY = h - padding - labelPadding;
                int endY = padding + 20;

                int maxBorrowCount = Collections.max(dailyDataMap.values());
                if (maxBorrowCount < 5) maxBorrowCount = 5;

                int numYDivisions = 5;
                g2.setFont(new Font("Arial", Font.PLAIN, 11));
                for (int i = 0; i <= numYDivisions; i++) {
                    int y = startY - i * (startY - endY) / numYDivisions;
                    int value = i * maxBorrowCount / numYDivisions;
                    g2.setColor(new Color(245, 247, 250));
                    g2.drawLine(startX, y, endX, y);
                    g2.setColor(new Color(149, 165, 166));
                    g2.drawString(String.valueOf(value), startX - 25, y + 4);
                }

                g2.setColor(new Color(189, 195, 199));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawLine(startX, startY, endX, startY);
                g2.drawLine(startX, startY, startX, endY);

                List<Point> graphPoints = new ArrayList<>();
                List<String> datesKeyList = new ArrayList<>(dailyDataMap.keySet());
                double xScale = ((double) (endX - startX)) / (datesKeyList.size() - 1 == 0 ? 1 : datesKeyList.size() - 1);
                double yScale = ((double) (startY - endY)) / maxBorrowCount;

                for (int i = 0; i < datesKeyList.size(); i++) {
                    int x = (int) (i * xScale + startX);
                    int y = (int) (startY - (dailyDataMap.get(datesKeyList.get(i)) * yScale));
                    graphPoints.add(new Point(x, y));
                }

                g2.setColor(new Color(155, 89, 182));
                g2.setStroke(new BasicStroke(2.5f));
                for (int i = 0; i < graphPoints.size() - 1; i++) {
                    g2.drawLine(graphPoints.get(i).x, graphPoints.get(i).y, graphPoints.get(i + 1).x, graphPoints.get(i + 1).y);
                }

                for (int i = 0; i < graphPoints.size(); i++) {
                    int x = graphPoints.get(i).x;
                    int y = graphPoints.get(i).y;
                    g2.setColor(new Color(155, 89, 182));
                    g2.fillOval(x - 4, y - 4, 8, 8);
                    g2.setColor(Color.WHITE);
                    g2.fillOval(x - 2, y - 2, 4, 4);

                    g2.setColor(new Color(44, 62, 80));
                    g2.setFont(new Font("Arial", Font.BOLD, 11));
                    g2.drawString(String.valueOf(dailyDataMap.get(datesKeyList.get(i))), x - 3, y - 10);

                    g2.setColor(new Color(52, 73, 94));
                    g2.setFont(new Font("Arial", Font.PLAIN, 11));
                    Graphics2D g2d = (Graphics2D) g2.create();
                    g2d.translate(x, startY + 12);
                    g2d.rotate(Math.toRadians(25));
                    g2d.drawString(datesKeyList.get(i), 0, 0);
                    g2d.dispose();
                }
            }
        };
        chartPanel.setOpaque(false);
        mainBodyPanel.add(chartPanel, BorderLayout.CENTER);

        // 4. Fixed Right Sidebar Segment
        JPanel rightSidebarPanel = new JPanel();
        rightSidebarPanel.setLayout(new BoxLayout(rightSidebarPanel, BoxLayout.Y_AXIS));
        rightSidebarPanel.setOpaque(false);
        rightSidebarPanel.setPreferredSize(new Dimension(350, 400)); 
        rightSidebarPanel.setBorder(BorderFactory.createEmptyBorder(15, 5, 15, 25));

        JLabel lblTopTitle = new JLabel("🏆 Top 3 Most Popular Books");
        lblTopTitle.setFont(new Font("Leelawadee UI", Font.BOLD, 15));
        lblTopTitle.setForeground(new Color(44, 62, 80));
        lblTopTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        rightSidebarPanel.add(lblTopTitle);
        rightSidebarPanel.add(Box.createRigidArea(new Dimension(0, 12)));

        List<Map.Entry<String, Long>> topBooks = getTopBorrowedBooks(allRecords);
        Color[] rankColors = {new Color(241, 196, 15), new Color(189, 195, 199), new Color(211, 84, 0)};
        
        for (int i = 0; i < 3; i++) {
            if (i < topBooks.size()) {
                Map.Entry<String, Long> entry = topBooks.get(i);
                rightSidebarPanel.add(createTopBookCard(i + 1, entry.getKey(), entry.getValue() + " times", rankColors[i]));
            } else {
                rightSidebarPanel.add(createTopBookCard(i + 1, "No data record found", "0 times", Color.LIGHT_GRAY));
            }
            rightSidebarPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        }

        rightSidebarPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        rightSidebarPanel.add(createDeadlineRuleCard(BORROW_DEADLINE_DAYS));

        mainBodyPanel.add(rightSidebarPanel, BorderLayout.EAST);
        add(mainBodyPanel, BorderLayout.CENTER);
    }

    private TreeMap<String, Integer> processDailyTransactionData(List<BorrowRecord> records) {
        TreeMap<String, Integer> sortedDataMap = new TreeMap<>();
        if (records == null) return sortedDataMap;
        for (BorrowRecord r : records) {
            if (r.getBorrowDate() != null) {
                String dateStr = r.getBorrowDate().toString();
                if (dateStr.length() >= 10) dateStr = dateStr.substring(0, 10);
                sortedDataMap.put(dateStr, sortedDataMap.getOrDefault(dateStr, 0) + 1);
            }
        }
        return sortedDataMap;
    }

    private List<Map.Entry<String, Long>> getTopBorrowedBooks(List<BorrowRecord> records) {
        if (records == null || records.isEmpty()) return new ArrayList<>();
        return records.stream()
                .filter(r -> r.getBookTitle() != null)
                .collect(Collectors.groupingBy(BorrowRecord::getBookTitle, Collectors.counting()))
                .entrySet().stream()
                .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
                .limit(3)
                .collect(Collectors.toList());
    }

    private JPanel createTopBookCard(int rank, String title, String count, Color badgeColor) {
        if(title.length() > 28) {
            title = title.substring(0, 25) + "...";
        }
        
        JPanel card = new JPanel(new BorderLayout(15, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(new Color(230, 235, 240));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            }
        };
        card.setOpaque(false);
        card.setMaximumSize(new Dimension(340, 75));
        card.setPreferredSize(new Dimension(340, 75));
        card.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JPanel badgePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(badgeColor);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Arial", Font.BOLD, 14));
                g2.drawString(String.valueOf(rank), getWidth()/2 - 4, getHeight()/2 + 5);
            }
        };
        badgePanel.setOpaque(false);
        badgePanel.setPreferredSize(new Dimension(35, 35));

        JPanel infoPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        infoPanel.setOpaque(false);

        JLabel lblBookTitle = new JLabel(title);
        lblBookTitle.setFont(new Font("Leelawadee UI", Font.BOLD, 13));
        lblBookTitle.setForeground(new Color(44, 62, 80));

        JLabel lblCount = new JLabel("Total Borrowed: " + count);
        lblCount.setFont(new Font("Leelawadee UI", Font.PLAIN, 12));
        lblCount.setForeground(new Color(127, 140, 141));

        infoPanel.add(lblBookTitle);
        infoPanel.add(lblCount);

        card.add(badgePanel, BorderLayout.WEST);
        card.add(infoPanel, BorderLayout.CENTER);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        return card;
    }

    private JPanel createDeadlineRuleCard(int limitDays) {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(240, 244, 248));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(new Color(186, 203, 216));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            }
        };
        card.setOpaque(false);
        card.setMaximumSize(new Dimension(340, 85));
        card.setPreferredSize(new Dimension(340, 85));
        card.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));

        JLabel lblRuleTitle = new JLabel("📅 Borrow Deadline Guideline:");
        lblRuleTitle.setFont(new Font("Leelawadee UI", Font.BOLD, 12));
        lblRuleTitle.setForeground(new Color(44, 62, 80));

        JLabel lblRuleDesc = new JLabel("<html>Standard limit allocation is set to <b>" + limitDays + " days</b>.<br>Records exceeding this metric register as overdue.</html>");
        lblRuleDesc.setFont(new Font("Leelawadee UI", Font.PLAIN, 11));
        lblRuleDesc.setForeground(new Color(84, 110, 122));

        card.add(lblRuleTitle, BorderLayout.NORTH);
        card.add(lblRuleDesc, BorderLayout.CENTER);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        return card;
    }

    private JPanel createMetricCard(String title, String value, Color accentColor) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(accentColor);
                g2.fillRect(0, 0, 8, getHeight());
                g2.setColor(new Color(225, 228, 232));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            }
        };
        card.setOpaque(false);
        card.setLayout(new BorderLayout());
        card.setPreferredSize(new Dimension(240, 95));
        card.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Leelawadee UI", Font.BOLD, 11));
        lblTitle.setForeground(new Color(149, 165, 166));

        JLabel lblValue = new JLabel(value);
        lblValue.setFont(new Font("Arial", Font.BOLD, 26));
        lblValue.setForeground(new Color(44, 62, 80));

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblValue, BorderLayout.CENTER);

        return card;
    }
}