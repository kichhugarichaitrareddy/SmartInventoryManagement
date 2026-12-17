
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.sql.*;

public class Dashboard extends JFrame {

    private JLabel productsValue;
    private JLabel stockValue;
    private JLabel inventoryValue;
    private JLabel salesValue;
    private JLabel lowStockValue;

    private final Color SIDEBAR = new Color(25, 35, 55);
    private final Color BACKGROUND = new Color(242, 245, 250);
    private final Color BLUE = new Color(45, 110, 210);

    public Dashboard() {

        setTitle("Smart Inventory Management System");
        setSize(1250, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setBackground(SIDEBAR);
        sidebar.setPreferredSize(new Dimension(245, 800));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("  SMART INVENTORY");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Arial", Font.BOLD, 20));
        logo.setBorder(new EmptyBorder(30, 10, 35, 10));

        sidebar.add(logo);

        addSidebarButton(sidebar, "Dashboard");
        addSidebarButton(sidebar, "Products");
        addSidebarButton(sidebar, "Stock Management");
        addSidebarButton(sidebar, "Low Stock Alerts");
        addSidebarButton(sidebar, "Reorder Suggestions");
        addSidebarButton(sidebar, "Sales");
        addSidebarButton(sidebar, "Reports");
        addSidebarButton(sidebar, "Analytics");

        sidebar.add(Box.createVerticalGlue());

        addSidebarButton(sidebar, "Exit");

        // Main content
        JPanel mainPanel = new JPanel(new BorderLayout(20, 25));
        mainPanel.setBackground(BACKGROUND);
        mainPanel.setBorder(new EmptyBorder(30, 35, 30, 35));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel headingPanel = new JPanel();
        headingPanel.setLayout(new BoxLayout(headingPanel, BoxLayout.Y_AXIS));
        headingPanel.setOpaque(false);

        JLabel title = new JLabel("Dashboard");
        title.setFont(new Font("Arial", Font.BOLD, 30));
        title.setForeground(new Color(30, 40, 60));

        JLabel subtitle = new JLabel(
            "Welcome to your Inventory Management System"
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);

        headingPanel.add(title);
        headingPanel.add(Box.createVerticalStrut(8));
        headingPanel.add(subtitle);

        JButton refreshButton = new JButton("Refresh Data");
        refreshButton.setFont(new Font("Arial", Font.BOLD, 13));
        refreshButton.setBackground(BLUE);
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFocusPainted(false);
        refreshButton.setBorder(new EmptyBorder(12, 20, 12, 20));

        refreshButton.addActionListener(e -> loadDashboardData());

        header.add(headingPanel, BorderLayout.WEST);
        header.add(refreshButton, BorderLayout.EAST);

        // Summary cards
        JPanel cardsPanel = new JPanel(new GridLayout(3, 2, 20, 20));
        cardsPanel.setOpaque(false);

        productsValue = createValueLabel();
        stockValue = createValueLabel();
        inventoryValue = createValueLabel();
        salesValue = createValueLabel();
        lowStockValue = createValueLabel();

        cardsPanel.add(createCard(
            "TOTAL PRODUCTS", productsValue, "Products registered"
        ));

        cardsPanel.add(createCard(
            "TOTAL STOCK UNITS", stockValue, "Units currently available"
        ));

        cardsPanel.add(createCard(
            "INVENTORY VALUE", inventoryValue, "Based on purchase prices"
        ));

        cardsPanel.add(createCard(
            "TOTAL SALES", salesValue, "Total recorded revenue"
        ));

        cardsPanel.add(createCard(
            "LOW STOCK PRODUCTS", lowStockValue, "Products needing attention"
        ));

        // Information panel
        JPanel infoPanel = new JPanel(new BorderLayout());
        infoPanel.setBackground(Color.WHITE);
        infoPanel.setBorder(
            new CompoundBorder(
                new LineBorder(new Color(225, 230, 238)),
                new EmptyBorder(18, 20, 18, 20)
            )
        );

        JLabel infoTitle = new JLabel("Inventory Management");
        infoTitle.setFont(new Font("Arial", Font.BOLD, 17));

        JLabel infoText = new JLabel(
            "Manage products, monitor stock, record sales and analyse reports."
        );
        infoText.setFont(new Font("Arial", Font.PLAIN, 13));
        infoText.setForeground(Color.GRAY);

        JPanel infoContent = new JPanel();
        infoContent.setLayout(new BoxLayout(infoContent, BoxLayout.Y_AXIS));
        infoContent.setOpaque(false);

        infoContent.add(infoTitle);
        infoContent.add(Box.createVerticalStrut(8));
        infoContent.add(infoText);

        infoPanel.add(infoContent, BorderLayout.CENTER);

        JPanel content = new JPanel(new BorderLayout(20, 20));
        content.setOpaque(false);

        content.add(cardsPanel, BorderLayout.CENTER);
        content.add(infoPanel, BorderLayout.SOUTH);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(content, BorderLayout.CENTER);

        add(sidebar, BorderLayout.WEST);
        add(mainPanel, BorderLayout.CENTER);

        loadDashboardData();

        setVisible(true);
    }

    // Create sidebar buttons
    private void addSidebarButton(JPanel sidebar, String name) {

        JButton button = new JButton(name);

        button.setMaximumSize(new Dimension(245, 48));
        button.setPreferredSize(new Dimension(245, 48));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("Arial", Font.PLAIN, 15));
        button.setForeground(Color.WHITE);
        button.setBackground(SIDEBAR);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 25, 10, 10));

        button.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        button.addActionListener(e -> openModule(name));

        sidebar.add(button);
    }

    // Open application modules
    private void openModule(String name) {

        switch (name) {

            case "Dashboard":
                loadDashboardData();
                break;

            case "Products":
                new ProductManagement();
                break;

            case "Stock Management":
                new StockManagement();
                break;

            case "Low Stock Alerts":
                new LowStockAlerts();
                break;

            case "Reorder Suggestions":
                new ReorderSuggestions().setVisible(true);
                break;

            case "Sales":
                new SalesManagement();
                break;

            case "Reports":
                new Reports();
                break;

            case "Analytics":
                new DashboardCharts();
                break;

            case "Exit":
                System.exit(0);
                break;
        }
    }

    // Create card value label
    private JLabel createValueLabel() {

        JLabel label = new JLabel("0");
        label.setFont(new Font("Arial", Font.BOLD, 29));
        label.setForeground(BLUE);

        return label;
    }

    // Create dashboard summary card
    private JPanel createCard(
        String title,
        JLabel value,
        String description
    ) {

        JPanel card = new JPanel(new BorderLayout(5, 12));

        card.setBackground(Color.WHITE);

        card.setBorder(
            new CompoundBorder(
                new LineBorder(new Color(225, 230, 238)),
                new EmptyBorder(22, 22, 22, 22)
            )
        );

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Arial", Font.BOLD, 13));
        heading.setForeground(new Color(90, 100, 115));

        JLabel descriptionLabel = new JLabel(description);
        descriptionLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        descriptionLabel.setForeground(Color.GRAY);

        JPanel valuePanel = new JPanel(new BorderLayout());
        valuePanel.setOpaque(false);
        valuePanel.add(value, BorderLayout.WEST);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setOpaque(false);

        bottomPanel.add(valuePanel);
        bottomPanel.add(Box.createVerticalStrut(8));
        bottomPanel.add(descriptionLabel);

        card.add(heading, BorderLayout.NORTH);
        card.add(bottomPanel, BorderLayout.CENTER);

        return card;
    }

    // Load dashboard values from MySQL
    private void loadDashboardData() {

        String productQuery =
            "SELECT COUNT(*), " +
            "COALESCE(SUM(quantity), 0), " +
            "COALESCE(SUM(quantity * purchase_price), 0), " +
            "COALESCE(SUM(CASE WHEN quantity <= 10 THEN 1 ELSE 0 END), 0) " +
            "FROM products";

        String salesQuery =
            "SELECT COALESCE(SUM(total_amount), 0) FROM sales";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {

                JOptionPane.showMessageDialog(
                    this,
                    "Database connection failed!"
                );

                return;
            }

            try (
                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery(productQuery)
            ) {

                if (rs.next()) {

                    productsValue.setText(
                        String.valueOf(rs.getInt(1))
                    );

                    stockValue.setText(
                        String.valueOf(rs.getInt(2))
                    );

                    inventoryValue.setText(
                        String.format("%.2f", rs.getDouble(3))
                    );

                    lowStockValue.setText(
                        String.valueOf(rs.getInt(4))
                    );
                }
            }

            try (
                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery(salesQuery)
            ) {

                if (rs.next()) {

                    salesValue.setText(
                        String.format("%.2f", rs.getDouble(1))
                    );
                }
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Error loading dashboard: " + e.getMessage()
            );
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> new Dashboard());
    }
}
