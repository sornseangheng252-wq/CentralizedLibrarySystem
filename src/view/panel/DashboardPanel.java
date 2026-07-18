package view.panel;

import dao.BookDAO;
import dao.MemberDAO;
import dao.BorrowDAO;
import model.BorrowRecord;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.RingPlot;
import org.jfree.data.general.DefaultPieDataset;

public class DashboardPanel extends JPanel {

    private BookDAO bookDAO = new BookDAO();
    private MemberDAO memberDAO = new MemberDAO();
    private BorrowDAO borrowDAO = new BorrowDAO();
    
    private static final int BORROW_DEADLINE_DAYS = 7; 
    private JLabel lblTotalBooks, lblTotalMembers, lblActiveBorrows, lblOverdueBooks;
    private JPanel chartContainerPanel;

    public DashboardPanel() {
        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        setBackground(new Color(248, 249, 250));

        // 1. Header Control Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(44, 62, 80));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));
        
        JLabel lblTitle = new JLabel("Centralized System Activity & Asset Tracking Dashboard");
        lblTitle.setFont(new Font("Leelawadee UI", Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle, BorderLayout.WEST);
        add(headerPanel, BorderLayout.NORTH);

        JPanel mainBodyPanel = new JPanel(new BorderLayout(20, 0));
        mainBodyPanel.setOpaque(false);

        JPanel gridPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        gridPanel.setOpaque(false);
        gridPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 15, 0));

        gridPanel.add(createMetricCard("TOTAL BOOK ASSETS", lblTotalBooks = new JLabel("0"), new Color(52, 152, 219)));
        gridPanel.add(createMetricCard("REGISTERED MEMBERS", lblTotalMembers = new JLabel("0"), new Color(46, 204, 113)));
        gridPanel.add(createMetricCard("ACTIVE BORROWS", lblActiveBorrows = new JLabel("0"), new Color(241, 196, 15)));
        gridPanel.add(createMetricCard("OVERDUE DEADLINES", lblOverdueBooks = new JLabel("0"), new Color(231, 76, 60))); 

        mainBodyPanel.add(gridPanel, BorderLayout.NORTH);

        // 3. Dynamic Chart & Sidebar Center Container
        chartContainerPanel = new JPanel(new BorderLayout(20, 0));
        chartContainerPanel.setOpaque(false);
        
        mainBodyPanel.add(chartContainerPanel, BorderLayout.CENTER);
        add(mainBodyPanel, BorderLayout.CENTER);

        // ទាញទិន្នន័យដំបូងមកបង្ហាញ
        refreshData();
    }

    public void refreshData() {
        int totalBooks = 0, totalMembers = 0, activeBorrows = 0, overdueBooks = 0;
        List<BorrowRecord> allRecords = new ArrayList<>();
        
        try {
            totalBooks = bookDAO.getBooks("", "BookID").size();
            totalMembers = memberDAO.getMembers("").size();
            allRecords = borrowDAO.getAllRecords();
            
            LocalDate today = LocalDate.now();
            for (BorrowRecord record : allRecords) {
                if (record.getReturnDate() == null) {
                    activeBorrows++; 
                    if (record.getBorrowDate() != null) {
                        String dateStr = record.getBorrowDate().toString().trim();
                        if (dateStr.length() >= 10) dateStr = dateStr.substring(0, 10);
                        LocalDate borrowDate = LocalDate.parse(dateStr);
                        long daysElapsed = ChronoUnit.DAYS.between(borrowDate, today);
                        if (daysElapsed > BORROW_DEADLINE_DAYS) {
                            overdueBooks++; 
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Dashboard Data Engine Error: " + e.getMessage());
        }

        // ធ្វើបច្ចុប្បន្នភាពលេខលើ Cards
        lblTotalBooks.setText(String.valueOf(totalBooks));
        lblTotalMembers.setText(String.valueOf(totalMembers));
        lblActiveBorrows.setText(String.valueOf(activeBorrows));
        lblOverdueBooks.setText(String.valueOf(overdueBooks));

        // សម្អាត Container ក្រាហ្វិកចាស់
        chartContainerPanel.removeAll();

        // 🌟 ៤. ប្ដូរមកប្រើប្រាស់គូរក្រាហ្វកងរង្វង់ (Donut Chart) វិញ
        DefaultPieDataset dataset = new DefaultPieDataset();
        
        int booksOnShelf = Math.max(0, totalBooks - activeBorrows);
        int normalBorrows = Math.max(0, activeBorrows - overdueBooks);

        dataset.setValue("Books on Shelf", booksOnShelf);
        dataset.setValue("Active Borrows", normalBorrows);
        dataset.setValue("Overdue Borrows", overdueBooks);

        JFreeChart chart = ChartFactory.createRingChart(null, dataset, true, true, false);
        RingPlot plot = (RingPlot) chart.getPlot(); 

        plot.setBackgroundPaint(Color.WHITE);               
        plot.setOutlineVisible(false);                        
        plot.setShadowPaint(null);                                    
        plot.setLabelGenerator(new org.jfree.chart.labels.StandardPieSectionLabelGenerator("{1}"));

        // រៀបចំស្ទីល Font និងពណ៌អក្សរឱ្យមើលទៅ Modern ស្រឡះភ្នែក
        plot.setLabelFont(new Font("Leelawadee UI", Font.BOLD, 12));
        plot.setLabelLinkPaint(Color.LIGHT_GRAY); 
        plot.setLabelBackgroundPaint(new Color(255, 255, 255, 180)); 
        plot.setLabelOutlinePaint(null); 
        plot.setLabelShadowPaint(null);         

        plot.setSectionDepth(0.30);
        plot.setInnerSeparatorExtension(0.0);
      
        plot.setSectionPaint("Books on Shelf", new Color(52, 152, 219));  
        plot.setSectionPaint("Active Borrows", new Color(241, 196, 15));   
        plot.setSectionPaint("Overdue Borrows", new Color(231, 76, 60));   

        if (chart.getLegend() != null) {
            chart.getLegend().setItemFont(new Font("Leelawadee UI", Font.PLAIN, 12));
            chart.getLegend().setBorder(0, 0, 0, 0); 
        }

        final int finalTotalBooks = totalBooks;
        final int finalActiveBorrows = activeBorrows;

        ChartPanel chartPanel = new ChartPanel(chart) {
            @Override
            public void paintComponent(Graphics g) {
                super.paintComponent(g); 
                
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int centerX = getWidth() / 2;
                int centerY = getHeight() / 2;
                
                double borrowPercentage = finalTotalBooks > 0 ? ((double) finalActiveBorrows / finalTotalBooks) * 100 : 0;
                String textPercentage = String.format("%.0f%%", borrowPercentage); 
                
                g2.setFont(new Font("Leelawadee UI", Font.BOLD, 32)); 
                g2.setColor(new Color(44, 62, 80)); 
                
                FontMetrics fm1 = g2.getFontMetrics();
                int x1 = centerX - (fm1.stringWidth(textPercentage) / 2);
                int y1 = centerY + 5; 
                g2.drawString(textPercentage, x1, y1);
                
                String textSub = "Total Borrowed";
                g2.setFont(new Font("Leelawadee UI", Font.PLAIN, 12));
                g2.setColor(new Color(127, 140, 141)); 
                
                FontMetrics fm2 = g2.getFontMetrics();
                int x2 = centerX - (fm2.stringWidth(textSub) / 2);
                int y2 = centerY + 25; 
                g2.drawString(textSub, x2, y2);
                
                g2.dispose();
            }
        };

        chartPanel.setBackground(Color.WHITE);
        chartPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(230, 235, 240), 1, true),
            " Books Circulation Status ",
            0, 0, new Font("Leelawadee UI", Font.BOLD, 14), new Color(52, 73, 94)
        ));
        chartContainerPanel.add(chartPanel, BorderLayout.CENTER);

        // 🌟 ៦. កែច្នៃផ្នែក Right Sidebar Segment (Top 3 Books) ទៅជា Progress Bars
        JPanel rightSidebarPanel = new JPanel();
        rightSidebarPanel.setLayout(new BoxLayout(rightSidebarPanel, BoxLayout.Y_AXIS));
        rightSidebarPanel.setOpaque(false);
        rightSidebarPanel.setPreferredSize(new Dimension(320, 400)); 

        JLabel lblTopTitle = new JLabel("Top 3 Most Popular Books");
        lblTopTitle.setFont(new Font("Leelawadee UI", Font.BOLD, 15));
        lblTopTitle.setForeground(new Color(44, 62, 80));
        lblTopTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        rightSidebarPanel.add(lblTopTitle);
        rightSidebarPanel.add(Box.createRigidArea(new Dimension(0, 15))); // បង្កើនគម្លាតបន្តិច

        List<Map.Entry<String, Long>> topBooks = getTopBorrowedBooks(allRecords);
        Color[] rankColors = {new Color(241, 196, 15), new Color(149, 165, 166), new Color(211, 84, 0)};
        
        // ចាប់យកចំនួនដងដែលខ្ចីច្រើនជាងគេបង្អស់ ដើម្បីធ្វើជាចំណុច Max នៃ Progress Bar 
        long maxBorrowCount = (topBooks != null && !topBooks.isEmpty()) ? topBooks.get(0).getValue() : 10;
        
        for (int i = 0; i < 3; i++) {
            if (i < topBooks.size()) {
                Map.Entry<String, Long> entry = topBooks.get(i);
                // 🌟 បោះតម្លៃឡូជិកថ្មីចូលទៅក្នុងមុខងារ Custom JProgressBar
                rightSidebarPanel.add(createTopBookCard(i + 1, entry.getKey(), entry.getValue(), maxBorrowCount, rankColors[i]));
            } else {
                rightSidebarPanel.add(createTopBookCard(i + 1, "No data record found", 0, maxBorrowCount, Color.LIGHT_GRAY));
            }
            rightSidebarPanel.add(Box.createRigidArea(new Dimension(0, 12))); // គម្លាតរវាង Progress Bars
        }

        rightSidebarPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        rightSidebarPanel.add(createDeadlineRuleCard(BORROW_DEADLINE_DAYS));

        chartContainerPanel.add(rightSidebarPanel, BorderLayout.EAST);
        
        chartContainerPanel.revalidate();
        chartContainerPanel.repaint();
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

    // 🌟 មុខងារបង្កើតកាត Top 3 ថ្មីដែលបានលុប Card Border ចេញ និងបន្ថែមរបារ Progress Bar ស្ដើង
    private JPanel createTopBookCard(int rank, String title, long currentCount, long maxCount, Color rankColor) {
        if (title.length() > 28) {
            title = title.substring(0, 25) + "...";
        }

        // បង្កើត Container បែប Minimalist (Opaque = false) លែងមានគូរប្រអប់ជុំវិញនាំទើសភ្នែក
        JPanel container = new JPanel(new BorderLayout(12, 4));
        container.setOpaque(false);
        container.setMaximumSize(new Dimension(310, 65));
        container.setPreferredSize(new Dimension(310, 65));
        container.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // ១. បង្ហាញអក្សរចំណាត់ថ្នាក់ស្ទីលថ្មី (#01, #02, #03)
        String rankStr = String.format("#%02d", rank);
        JLabel lblRank = new JLabel(rankStr);
        lblRank.setFont(new Font("Leelawadee UI", Font.BOLD, 16));
        lblRank.setForeground(rankColor); 
        lblRank.setPreferredSize(new Dimension(38, 30));
        lblRank.setVerticalAlignment(SwingConstants.TOP);

        // ២. ផ្នែកកណ្ដាល (ចំណងជើងសៀវភៅ និង ចំនួនដង)
        JPanel textPanel = new JPanel(new BorderLayout());
        textPanel.setOpaque(false);

        JLabel lblBookTitle = new JLabel(title);
        lblBookTitle.setFont(new Font("Leelawadee UI", Font.BOLD, 13));
        lblBookTitle.setForeground(new Color(44, 62, 80));

        JLabel lblCount = new JLabel(currentCount + " times");
        lblCount.setFont(new Font("Leelawadee UI", Font.BOLD, 12));
        lblCount.setForeground(new Color(127, 140, 141));

        textPanel.add(lblBookTitle, BorderLayout.WEST);
        textPanel.add(lblCount, BorderLayout.EAST);

        // ៣. របារ Progress Bar ស្ដើងនៅខាងក្រោម (កម្រាស់ 5px ទាន់សម័យ)
        JProgressBar progressBar = new JProgressBar(0, (int) maxCount);
        progressBar.setValue((int) currentCount);
        progressBar.setPreferredSize(new Dimension(310, 5)); 
        progressBar.setStringPainted(false); 
        progressBar.setBorder(BorderFactory.createEmptyBorder());
        progressBar.setBackground(new Color(235, 240, 245)); 
        progressBar.setForeground(rankColor); 

        // ផ្គុំ Layout បញ្ចូលគ្នា
        container.add(lblRank, BorderLayout.WEST);
        
        JPanel centerContainer = new JPanel(new BorderLayout(0, 6));
        centerContainer.setOpaque(false);
        centerContainer.add(textPanel, BorderLayout.NORTH);
        centerContainer.add(progressBar, BorderLayout.SOUTH);
        
        container.add(centerContainer, BorderLayout.CENTER);
        container.setAlignmentX(Component.LEFT_ALIGNMENT);

        return container;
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
        card.setMaximumSize(new Dimension(310, 80));
        card.setPreferredSize(new Dimension(310, 80));
        card.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JLabel lblRuleTitle = new JLabel(" Borrow Deadline Guideline:");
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

    private JPanel createMetricCard(String title, JLabel lblValue, Color accentColor) {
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
        card.setPreferredSize(new Dimension(220, 90));
        card.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Leelawadee UI", Font.BOLD, 11));
        lblTitle.setForeground(new Color(149, 165, 166));

        lblValue.setFont(new Font("Arial", Font.BOLD, 26));
        lblValue.setForeground(new Color(44, 62, 80));

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblValue, BorderLayout.CENTER);

        return card;
    }
}