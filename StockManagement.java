
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class StockManagement extends JFrame {

    private JTable stockTable;
    private DefaultTableModel model;
    private JTextField searchField;
    private JTextField productIdField;
    private JTextField quantityField;

    public StockManagement() {

        setTitle("Stock Management");
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(15, 15));

        // Heading
        JLabel title = new JLabel("Stock Management");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 10, 20)
        );

        add(title, BorderLayout.NORTH);

        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout(10, 15));
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(10, 20, 20, 20)
        );

        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        searchField = new JTextField(20);

        JButton searchButton = new JButton("Search");
        JButton refreshButton = new JButton("Refresh");

        searchPanel.add(new JLabel("Product Name:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        mainPanel.add(searchPanel, BorderLayout.NORTH);

        // Stock table
        model = new DefaultTableModel(
            new String[]{
                "Product ID",
                "Product Name",
                "Category",
                "Available Quantity",
                "Purchase Price",
                "Selling Price",
                "Stock Status"
            }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        stockTable = new JTable(model);
        stockTable.setRowHeight(28);

        JScrollPane scrollPane = new JScrollPane(stockTable);

        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Update stock panel
        JPanel updatePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        productIdField = new JTextField(8);
        quantityField = new JTextField(8);

        JButton updateButton = new JButton("Update Stock");

        updatePanel.add(new JLabel("Product ID:"));
        updatePanel.add(productIdField);

        updatePanel.add(new JLabel("New Quantity:"));
        updatePanel.add(quantityField);

        updatePanel.add(updateButton);

        mainPanel.add(updatePanel, BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);

        // Button actions
        refreshButton.addActionListener(e -> loadStock());

        searchButton.addActionListener(e -> searchStock());

        updateButton.addActionListener(e -> updateStock());

        loadStock();

        setVisible(true);
    }

    // Load all stock records
    private void loadStock() {

        model.setRowCount(0);

        String sql = "SELECT * FROM products ORDER BY product_id";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                JOptionPane.showMessageDialog(
                    this, "Database connection failed!"
                );
                return;
            }

            try (
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
            ) {

                while (rs.next()) {

                    int quantity = rs.getInt("quantity");

                    String status;

                    if (quantity == 0) {
                        status = "Out of Stock";
                    } else if (quantity <= 10) {
                        status = "Low Stock";
                    } else {
                        status = "Available";
                    }

                    model.addRow(new Object[]{
                        rs.getInt("product_id"),
                        rs.getString("product_name"),
                        rs.getString("category"),
                        quantity,
                        rs.getDouble("purchase_price"),
                        rs.getDouble("selling_price"),
                        status
                    });
                }
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Error loading stock: " + e.getMessage()
            );
        }
    }

    // Search products
    private void searchStock() {

        String search = searchField.getText().trim();

        model.setRowCount(0);

        String sql =
            "SELECT * FROM products WHERE product_name LIKE ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                JOptionPane.showMessageDialog(
                    this, "Database connection failed!"
                );
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, "%" + search + "%");

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        int quantity = rs.getInt("quantity");

                        String status;

                        if (quantity == 0) {
                            status = "Out of Stock";
                        } else if (quantity <= 10) {
                            status = "Low Stock";
                        } else {
                            status = "Available";
                        }

                        model.addRow(new Object[]{
                            rs.getInt("product_id"),
                            rs.getString("product_name"),
                            rs.getString("category"),
                            quantity,
                            rs.getDouble("purchase_price"),
                            rs.getDouble("selling_price"),
                            status
                        });
                    }
                }
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Search error: " + e.getMessage()
            );
        }
    }

    // Update product quantity
    private void updateStock() {

        try {

            int productId = Integer.parseInt(
                productIdField.getText().trim()
            );

            int quantity = Integer.parseInt(
                quantityField.getText().trim()
            );

            if (quantity < 0) {
                JOptionPane.showMessageDialog(
                    this, "Quantity cannot be negative!"
                );
                return;
            }

            String sql =
                "UPDATE products SET quantity = ? WHERE product_id = ?";

            try (Connection con = DBConnection.getConnection()) {

                if (con == null) {
                    JOptionPane.showMessageDialog(
                        this, "Database connection failed!"
                    );
                    return;
                }

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, quantity);
                    ps.setInt(2, productId);

                    int rows = ps.executeUpdate();

                    if (rows > 0) {

                        JOptionPane.showMessageDialog(
                            this, "Stock updated successfully!"
                        );

                        productIdField.setText("");
                        quantityField.setText("");

                        loadStock();

                    } else {

                        JOptionPane.showMessageDialog(
                            this, "Product ID not found!"
                        );
                    }
                }
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this, "Enter valid numeric values!"
            );

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Update error: " + e.getMessage()
            );
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> new StockManagement());
    }
}