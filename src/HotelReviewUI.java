import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;

public class HotelReviewUI extends JFrame {
    private JTable hotelTable;
    private JTextArea reviewText;
    private JComboBox<Integer> ratingBox;
    private JTextField userField;
    private JButton addReviewBtn, viewReviewsBtn, refreshBtn;
    private JPanel sidebar, contentPanel, aboutPanel, statsPanel;
    private CardLayout cardLayout;
    private HotelService service = new HotelService();

    public HotelReviewUI() {
        setTitle("🏨 Hotel Review Dashboard");
        setSize(1100, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(240, 245, 250));

        // ---------------- SIDEBAR ----------------
        sidebar = new JPanel();
        sidebar.setLayout(new GridLayout(10, 1, 0, 10));
        sidebar.setBackground(new Color(25, 45, 80));
        sidebar.setPreferredSize(new Dimension(200, 700));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        JLabel logo = new JLabel("Hotel Admin", JLabel.CENTER);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        logo.setForeground(Color.WHITE);
        logo.setBorder(BorderFactory.createEmptyBorder(10, 0, 20, 0));
        sidebar.add(logo);

        JButton hotelsBtn = createSidebarButton(" Hotels");
        JButton statsBtn = createSidebarButton(" Statistics");
        JButton aboutBtn = createSidebarButton(" About");
        JButton exitBtn = createSidebarButton(" Exit");

        sidebar.add(hotelsBtn);
        sidebar.add(statsBtn);
        sidebar.add(aboutBtn);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(exitBtn);

        add(sidebar, BorderLayout.WEST);

        // ---------------- MAIN CONTENT ----------------
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(Color.WHITE);

        contentPanel.add(createHotelPanel(), "HOTELS");
        contentPanel.add(createStatsPanel(), "STATS");
        contentPanel.add(createAboutPanel(), "ABOUT");

        add(contentPanel, BorderLayout.CENTER);

        // Sidebar actions
        hotelsBtn.addActionListener(e -> cardLayout.show(contentPanel, "HOTELS"));
        statsBtn.addActionListener(e -> {
            updateStatsPanel();
            cardLayout.show(contentPanel, "STATS");
        });
        aboutBtn.addActionListener(e -> cardLayout.show(contentPanel, "ABOUT"));
        exitBtn.addActionListener(e -> System.exit(0));

        setVisible(true);
    }

    // ---------------- SIDEBAR BUTTONS ----------------
    private JButton createSidebarButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setBackground(new Color(25, 45, 80));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                btn.setBackground(new Color(40, 70, 120));
            }
            public void mouseExited(MouseEvent evt) {
                btn.setBackground(new Color(25, 45, 80));
            }
        });
        return btn;
    }

    // ---------------- HOTEL PANEL ----------------
    private JPanel createHotelPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel(" Hotel Management", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        panel.add(title, BorderLayout.NORTH);

        String[] cols = {"ID", "Hotel Name", "Location", "Description", "Average Rating"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        hotelTable = new JTable(model);
        hotelTable.setRowHeight(28);
        hotelTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        hotelTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        hotelTable.setSelectionBackground(new Color(25, 45, 80));
        hotelTable.setSelectionForeground(Color.WHITE);

        JScrollPane tableScroll = new JScrollPane(hotelTable);
        tableScroll.setBorder(BorderFactory.createEmptyBorder());
        panel.add(tableScroll, BorderLayout.CENTER);

        JPanel reviewPanel = createReviewPanel(model);
        panel.add(reviewPanel, BorderLayout.SOUTH);

        loadHotels(model);
        return panel;
    }

    private JPanel createReviewPanel(DefaultTableModel model) {
        JPanel reviewPanel = new JPanel(new GridBagLayout());
        reviewPanel.setBackground(new Color(248, 248, 248));
        reviewPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        userField = new JTextField();
        ratingBox = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5});
        reviewText = new JTextArea(3, 20);
        reviewText.setLineWrap(true);
        reviewText.setWrapStyleWord(true);
        JScrollPane commentScroll = new JScrollPane(reviewText);

        addReviewBtn = createActionButton(" Add Review", new Color(0, 153, 51));
        viewReviewsBtn = createActionButton(" View Reviews", new Color(25, 45, 80));
        refreshBtn = createActionButton(" Refresh", new Color(255, 153, 0));

        gbc.gridx = 0; gbc.gridy = 0;
        reviewPanel.add(new JLabel("👤 Name:"), gbc);
        gbc.gridx = 1; reviewPanel.add(userField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        reviewPanel.add(new JLabel("⭐ Rating:"), gbc);
        gbc.gridx = 1; reviewPanel.add(ratingBox, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        reviewPanel.add(new JLabel("💬 Comment:"), gbc);
        gbc.gridx = 1; reviewPanel.add(commentScroll, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        btnPanel.setBackground(new Color(248, 248, 248));
        btnPanel.add(addReviewBtn);
        btnPanel.add(viewReviewsBtn);
        btnPanel.add(refreshBtn);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        reviewPanel.add(btnPanel, gbc);

        addReviewBtn.addActionListener(e -> addReview());
        viewReviewsBtn.addActionListener(e -> viewReviews());
        refreshBtn.addActionListener(e -> {
            model.setRowCount(0);
            loadHotels(model);
        });

        return reviewPanel;
    }

    private JButton createActionButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(color.darker()); }
            public void mouseExited(MouseEvent e) { btn.setBackground(color); }
        });
        return btn;
    }

    // ---------------- STATISTICS PANEL ----------------
    private JPanel createStatsPanel() {
        statsPanel = new JPanel();
        statsPanel.setLayout(new GridLayout(1, 3, 20, 20));
        statsPanel.setBackground(new Color(245, 247, 250));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(60, 80, 60, 80));

        return statsPanel;
    }

    private void updateStatsPanel() {
        statsPanel.removeAll();

        int totalHotels = 0, totalReviews = 0;
        double avgRating = 0.0;

        try (Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/hotel_review", "root", "ADTgjmpw1@")) {

            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM hotels");
            if (rs.next()) totalHotels = rs.getInt(1);

            rs = st.executeQuery("SELECT COUNT(*) FROM reviews");
            if (rs.next()) totalReviews = rs.getInt(1);

            rs = st.executeQuery("SELECT ROUND(AVG(rating), 2) FROM reviews");
            if (rs.next()) avgRating = rs.getDouble(1);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error fetching stats: " + e.getMessage());
        }

        statsPanel.add(createStatCard(" Total Hotels", String.valueOf(totalHotels), new Color(0, 123, 255)));
        statsPanel.add(createStatCard(" Total Reviews", String.valueOf(totalReviews), new Color(40, 167, 69)));
        statsPanel.add(createStatCard(" Average Rating", (totalReviews == 0 ? "No Reviews" : avgRating + " / 5"), new Color(255, 193, 7)));

        statsPanel.revalidate();
        statsPanel.repaint();
    }

    private JPanel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(color);
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        card.setForeground(Color.WHITE);

        JLabel titleLbl = new JLabel(title, JLabel.CENTER);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLbl.setForeground(Color.WHITE);

        JLabel valueLbl = new JLabel(value, JLabel.CENTER);
        valueLbl.setFont(new Font("Segoe UI", Font.BOLD, 36));
        valueLbl.setForeground(Color.WHITE);

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(valueLbl, BorderLayout.CENTER);

        card.setOpaque(true);
        return card;
    }

    // ---------------- ABOUT PANEL ----------------
    private JPanel createAboutPanel() {
        JPanel aboutPanel = new JPanel(new BorderLayout());
        aboutPanel.setBackground(new Color(250, 250, 250));

        JLabel title = new JLabel("About This Application", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));
        aboutPanel.add(title, BorderLayout.NORTH);

        JTextArea info = new JTextArea(
                "\nThis Hotel Review Dashboard is built using Java Swing.\n" +
                "It connects to MySQL to store hotel information and customer reviews.\n\n" +
                "✨ Features:\n" +
                "• Dashboard-style navigation\n" +
                "• Real-time hotel & review management\n" +
                "• Statistics & analytics view\n" +
                "• Modern responsive layout\n\n" +
                "Created by Lav Kumar and Shorya Kumar"
        );
        info.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        info.setEditable(false);
        info.setLineWrap(true);
        info.setWrapStyleWord(true);
        info.setBackground(new Color(250, 250, 250));
        info.setMargin(new Insets(20, 40, 20, 40));

        aboutPanel.add(info, BorderLayout.CENTER);
        return aboutPanel;
    }

    // ---------------- CORE FUNCTIONS ----------------
    private void loadHotels(DefaultTableModel model) {
        try {
            ArrayList<String[]> hotels = service.getHotels();
            for (String[] h : hotels) model.addRow(h);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "❌ Error loading hotels: " + e.getMessage());
        }
    }

    private void addReview() {
        int row = hotelTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "⚠️ Please select a hotel first!");
            return;
        }
        try {
            int hotelId = Integer.parseInt(hotelTable.getValueAt(row, 0).toString());
            String user = userField.getText().trim();
            int rating = (int) ratingBox.getSelectedItem();
            String comment = reviewText.getText().trim();

            if (user.isEmpty() || comment.isEmpty()) {
                JOptionPane.showMessageDialog(this, "⚠️ Please fill in all fields!");
                return;
            }

            service.addReview(hotelId, user, rating, comment);
            JOptionPane.showMessageDialog(this, "✅ Review added successfully!");
            ((DefaultTableModel) hotelTable.getModel()).setRowCount(0);
            loadHotels((DefaultTableModel) hotelTable.getModel());
            userField.setText("");
            reviewText.setText("");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "❌ Error: " + ex.getMessage());
        }
    }

    private void viewReviews() {
        int row = hotelTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "⚠️ Please select a hotel first!");
            return;
        }
        try {
            int hotelId = Integer.parseInt(hotelTable.getValueAt(row, 0).toString());
            ResultSet rs = service.getReviews(hotelId);
            StringBuilder sb = new StringBuilder();
            sb.append("Reviews for ").append(hotelTable.getValueAt(row, 1)).append(":\n\n");

            boolean found = false;
            while (rs.next()) {
                found = true;
                sb.append(" ").append(rs.getInt("rating"))
                        .append(" - ").append(rs.getString("user_name"))
                        .append(": ").append(rs.getString("comment")).append("\n\n");
            }

            if (!found) sb.append("No reviews yet!");
            JOptionPane.showMessageDialog(this, sb.toString());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "❌ Error fetching reviews: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(HotelReviewUI::new);
    }
}
