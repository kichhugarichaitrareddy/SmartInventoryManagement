
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class SalesManagement extends JFrame {

    JComboBox<String> productBox;
    JTextField quantityField;
    JLabel priceLabel, totalLabel;

    JTable salesTable;
    DefaultTableModel model;

    public SalesManagement() {

        setTitle("Sales Management");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel heading = new JLabel("SALES MANAGEMENT");
        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setBorder(
            BorderFactory.createEmptyBorder(15, 20, 10, 10)
        );

        add(heading, BorderLayout.NORTH);

        // Sales form
        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));
        form.setBorder(
            BorderFactory.createTitledBorder("Record New Sale")
        );

        productBox = new JComboBox<>();
        quantityField = new JTextField();

        priceLabel = new JLabel("0.00");
        totalLabel = new JLabel("0.00");

        form.add(new JLabel("Select Product:"));
        form.add(productBox);

        form.add(new JLabel("Quantity Sold:"));
        form.add(quantityField);

        form.add(new JLabel("Selling Price:"));
        form.add(priceLabel);

        form.add(new JLabel("Total Amount:"));
        form.add(totalLabel);

        JButton calculateButton = new JButton("Calculate Total");
        JButton sellButton = new JButton("Complete Sale");

        JPanel buttons = new JPanel();
        buttons.add(calculateButton);
        buttons.add(sellButton);

        JPanel top = new JPanel(new BorderLayout(10, 10));
        top.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        // Sales history table
        String[] columns = {
            "Sale ID", "Product ID", "Quantity Sold",
            "Total Amount", "Sale Date"
        };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        salesTable = new JTable(model);
        salesTable.setRowHeight(25);

        JPanel historyPanel = new JPanel(new BorderLayout());
        historyPanel.setBorder(
            BorderFactory.createTitledBorder("Sales History")
        );
        historyPanel.add(new JScrollPane(salesTable));

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.add(top, BorderLayout.NORTH);
        center.add(historyPanel, BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);

        productBox.addActionListener(e -> updatePrice());

        calculateButton.addActionListener(e -> calculateTotal());

        sellButton.addActionListener(e -> completeSale());

        loadProducts();
        loadSales();

        setVisible(true);
    }

    // Load products into dropdown
    private void loadProducts() {

        productBox.removeAllItems();

        String sql = "SELECT product_id, product_name FROM products";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {

                while (rs.next()) {

                    productBox.addItem(
                        rs.getInt("product_id") + " - " +
                        rs.getString("product_name")
                    );
                }
            }

        } catch (SQLException e) {
            showMessage(e.getMessage());
        }

        updatePrice();
    }

    // Get selected product price
    private void updatePrice() {

        String selected = (String) productBox.getSelectedItem();

        if (selected == null) return;

        try {
            int productId = Integer.parseInt(
                selected.split(" - ")[0]
            );

            try (Connection con = DBConnection.getConnection()) {

                if (con == null) return;

                String sql =
                    "SELECT selling_price FROM products WHERE product_id=?";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, productId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {
                            priceLabel.setText(
                                String.format("%.2f",
                                    rs.getDouble("selling_price"))
                            );
                        }
                    }
                }
            }

        } catch (Exception e) {
            showMessage("Unable to retrieve product price.");
        }
    }

    // Calculate total
    private void calculateTotal() {

        try {

            int quantity = Integer.parseInt(
                quantityField.getText().trim()
            );

            double price = Double.parseDouble(
                priceLabel.getText()
            );

            if (quantity <= 0) {
                showMessage("Quantity must be greater than zero.");
                return;
            }

            totalLabel.setText(
                String.format("%.2f", quantity * price)
            );

        } catch (NumberFormatException e) {
            showMessage("Enter a valid quantity.");
        }
    }

    // Complete sale and update stock
    private void completeSale() {

        String selected = (String) productBox.getSelectedItem();

        if (selected == null) {
            showMessage("No product available.");
            return;
        }

        try {

            int productId = Integer.parseInt(
                selected.split(" - ")[0]
            );

            int quantity = Integer.parseInt(
                quantityField.getText().trim()
            );

            if (quantity <= 0) {
                showMessage("Quantity must be greater than zero.");
                return;
            }

            try (Connection con = DBConnection.getConnection()) {

                if (con == null) return;

                con.setAutoCommit(false);

                try {

                    String stockSql =
                        "SELECT quantity, selling_price FROM products " +
                        "WHERE product_id=? FOR UPDATE";

                    int availableStock;
                    double price;

                    try (PreparedStatement ps =
                             con.prepareStatement(stockSql)) {

                        ps.setInt(1, productId);

                        try (ResultSet rs = ps.executeQuery()) {

                            if (!rs.next()) {
                                throw new SQLException("Product not found.");
                            }

                            availableStock = rs.getInt("quantity");
                            price = rs.getDouble("selling_price");
                        }
                    }

                    if (quantity > availableStock) {
                        throw new SQLException(
                            "Insufficient stock! Available: " +
                            availableStock
                        );
                    }

                    double total = quantity * price;

                    // Insert sale
                    String saleSql =
                        "INSERT INTO sales " +
                        "(product_id, quantity_sold, total_amount) " +
                        "VALUES (?, ?, ?)";

                    try (PreparedStatement ps =
                             con.prepareStatement(saleSql)) {

                        ps.setInt(1, productId);
                        ps.setInt(2, quantity);
                        ps.setDouble(3, total);

                        ps.executeUpdate();
                    }

                    // Update stock
                    String updateSql =
                        "UPDATE products SET quantity = quantity - ? " +
                        "WHERE product_id=?";

                    try (PreparedStatement ps =
                             con.prepareStatement(updateSql)) {

                        ps.setInt(1, quantity);
                        ps.setInt(2, productId);

                        ps.executeUpdate();
                    }

                    con.commit();

                    showMessage("Sale completed successfully!\n" +
                        "Total Amount: Rs. " + total);

                    quantityField.setText("");
                    totalLabel.setText("0.00");

                    loadProducts();
                    loadSales();

                } catch (SQLException e) {

                    con.rollback();
                    showMessage("Sale failed: " + e.getMessage());

                } finally {
                    con.setAutoCommit(true);
                }
            }

        } catch (SQLException | NumberFormatException e) {
            showMessage("Error: " + e.getMessage());
        }
    }

    // Load sales history
    private void loadSales() {

        model.setRowCount(0);

        String sql = "SELECT sale_id, product_id, quantity_sold, " +
            "total_amount, sale_date FROM sales ORDER BY sale_id DESC";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {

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
            showMessage("Unable to load sales: " + e.getMessage());
        }
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> new SalesManagement());
    }
}
