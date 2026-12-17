
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class Reports extends JFrame {

    JLabel revenueValue;
    JLabel productsSoldValue;
    JLabel inventoryValue;
    JLabel profitValue;

    DefaultTableModel model;

    public Reports() {

        setTitle("Inventory Reports and Analytics");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(15, 15));

        JLabel heading = new JLabel("REPORTS & ANALYTICS");
        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setBorder(
            BorderFactory.createEmptyBorder(15, 20, 10, 10)
        );

        add(heading, BorderLayout.NORTH);

        // Summary cards
        JPanel cards = new JPanel(new GridLayout(1, 4, 15, 15));

        revenueValue = new JLabel("0.00");
        productsSoldValue = new JLabel("0");
        inventoryValue = new JLabel("0.00");
        profitValue = new JLabel("0.00");

        cards.add(createCard("Total Revenue", revenueValue));
        cards.add(createCard("Products Sold", productsSoldValue));
        cards.add(createCard("Inventory Value", inventoryValue));
        cards.add(createCard("Estimated Profit", profitValue));

        // Sales table
        String[] columns = {
            "Sale ID", "Product ID",
            "Quantity Sold", "Revenue", "Sale Date"
        };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        table.setRowHeight(25);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(
            BorderFactory.createTitledBorder("Sales Report")
        );

        tablePanel.add(new JScrollPane(table));

        JButton refreshButton = new JButton("Refresh Reports");

        JPanel bottom = new JPanel();
        bottom.add(refreshButton);

        JPanel center = new JPanel(new BorderLayout(15, 15));
        center.setBorder(
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        );

        center.add(cards, BorderLayout.NORTH);
        center.add(tablePanel, BorderLayout.CENTER);
        center.add(bottom, BorderLayout.SOUTH);

        add(center, BorderLayout.CENTER);

        refreshButton.addActionListener(e -> loadReports());

        loadReports();

        setVisible(true);
    }

    private JPanel createCard(String title, JLabel value) {

        JPanel card = new JPanel(new GridLayout(2, 1, 5, 5));

        card.setBackground(Color.WHITE);

        card.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(210, 215, 225)
                ),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
            )
        );

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Arial", Font.BOLD, 14));

        value.setFont(new Font("Arial", Font.BOLD, 21));
        value.setForeground(new Color(35, 100, 170));

        card.add(heading);
        card.add(value);

        return card;
    }

    private void loadReports() {

        model.setRowCount(0);

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            // Revenue and products sold
            String salesSQL =
                "SELECT COALESCE(SUM(total_amount),0), " +
                "COALESCE(SUM(quantity_sold),0) FROM sales";

            double revenue = 0;
            int sold = 0;

            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(salesSQL)) {

                if (rs.next()) {
                    revenue = rs.getDouble(1);
                    sold = rs.getInt(2);
                }
            }

            // Inventory value
            String inventorySQL =
                "SELECT COALESCE(SUM(quantity * purchase_price),0) " +
                "FROM products";

            double inventory = 0;

            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(inventorySQL)) {

                if (rs.next()) {
                    inventory = rs.getDouble(1);
                }
            }

            // Estimated profit from sales
            String profitSQL =
                "SELECT COALESCE(SUM(" +
                "(s.total_amount - s.quantity_sold * p.purchase_price)" +
                "),0) FROM sales s " +
                "JOIN products p ON s.product_id = p.product_id";

            double profit = 0;

            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(profitSQL)) {

                if (rs.next()) {
                    profit = rs.getDouble(1);
                }
            }

            revenueValue.setText(String.format("Rs. %.2f", revenue));
            productsSoldValue.setText(String.valueOf(sold));
            inventoryValue.setText(String.format("Rs. %.2f", inventory));
            profitValue.setText(String.format("Rs. %.2f", profit));

            // Sales history
            String historySQL =
                "SELECT sale_id, product_id, quantity_sold, " +
                "total_amount, sale_date FROM sales " +
                "ORDER BY sale_date DESC";

            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(historySQL)) {

                while (rs.next()) {

                    model.addRow(new Object[] {
                        rs.getInt("sale_id"),
                        rs.getInt("product_id"),
                        rs.getInt("quantity_sold"),
                        rs.getDouble("total_amount"),
                        rs.getTimestamp("sale_date")
                    });
                }
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Unable to load reports: " + e.getMessage()
            );
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> new Reports());
    }
}

