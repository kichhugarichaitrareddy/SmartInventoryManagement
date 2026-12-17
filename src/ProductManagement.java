
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ProductManagement extends JFrame {

    JTextField idField, nameField, categoryField;
    JTextField quantityField, purchaseField, sellingField;
    JTextField searchField;

    JTable productTable;
    DefaultTableModel model;

    public ProductManagement() {

        setTitle("Product Management");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Heading
        JLabel heading = new JLabel("PRODUCT MANAGEMENT");
        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setBorder(
            BorderFactory.createEmptyBorder(15, 20, 10, 10)
        );

        add(heading, BorderLayout.NORTH);

        // Input form
        JPanel form = new JPanel(new GridLayout(3, 4, 10, 10));
        form.setBorder(
            BorderFactory.createTitledBorder("Product Details")
        );

        idField = new JTextField();
        nameField = new JTextField();
        categoryField = new JTextField();
        quantityField = new JTextField();
        purchaseField = new JTextField();
        sellingField = new JTextField();

        form.add(new JLabel("Product ID:"));
        form.add(idField);
        form.add(new JLabel("Product Name:"));
        form.add(nameField);

        form.add(new JLabel("Category:"));
        form.add(categoryField);
        form.add(new JLabel("Quantity:"));
        form.add(quantityField);

        form.add(new JLabel("Purchase Price:"));
        form.add(purchaseField);
        form.add(new JLabel("Selling Price:"));
        form.add(sellingField);

        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        searchField = new JTextField(20);
        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show All");

        searchPanel.add(new JLabel("Search ID or Name:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);

        // Table
        String[] columns = {
            "ID", "Product Name", "Category",
            "Quantity", "Purchase Price", "Selling Price"
        };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        productTable = new JTable(model);
        productTable.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(productTable);

        // Buttons
        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 15, 10)
        );

        JButton addButton = new JButton("Add Product");
        JButton updateButton = new JButton("Update Product");
        JButton deleteButton = new JButton("Delete Product");
        JButton clearButton = new JButton("Clear Fields");

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);

        // Center layout
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBorder(
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        );

        centerPanel.add(form, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(searchPanel, BorderLayout.NORTH);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        centerPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);

        // Button actions
        addButton.addActionListener(e -> addProduct());

        updateButton.addActionListener(e -> updateProduct());

        deleteButton.addActionListener(e -> deleteProduct());

        searchButton.addActionListener(e -> searchProducts());

        showAllButton.addActionListener(e -> loadProducts());

        clearButton.addActionListener(e -> clearFields());

        // Select table row to fill form
        productTable.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()
                    && productTable.getSelectedRow() != -1) {

                int row = productTable.getSelectedRow();

                idField.setText(model.getValueAt(row, 0).toString());
                nameField.setText(model.getValueAt(row, 1).toString());
                categoryField.setText(model.getValueAt(row, 2).toString());
                quantityField.setText(model.getValueAt(row, 3).toString());
                purchaseField.setText(model.getValueAt(row, 4).toString());
                sellingField.setText(model.getValueAt(row, 5).toString());
            }
        });

        loadProducts();

        setVisible(true);
    }

    // ADD PRODUCT
    private void addProduct() {

        String sql = "INSERT INTO products " +
            "(product_id, product_name, category, quantity, " +
            "purchase_price, selling_price) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (con == null) {
                showMessage("Database connection failed!");
                return;
            }

            ps.setInt(1, Integer.parseInt(idField.getText().trim()));
            ps.setString(2, nameField.getText().trim());
            ps.setString(3, categoryField.getText().trim());
            ps.setInt(4, Integer.parseInt(quantityField.getText().trim()));
            ps.setDouble(5, Double.parseDouble(purchaseField.getText().trim()));
            ps.setDouble(6, Double.parseDouble(sellingField.getText().trim()));

            ps.executeUpdate();

            showMessage("Product added successfully!");

            loadProducts();
            clearFields();

        } catch (SQLException | NumberFormatException e) {
            showMessage("Error: " + e.getMessage());
        }
    }

    // DISPLAY PRODUCTS
    private void loadProducts() {

        model.setRowCount(0);

        String sql = "SELECT * FROM products ORDER BY product_id";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {

                while (rs.next()) {

                    model.addRow(new Object[] {
                        rs.getInt("product_id"),
                        rs.getString("product_name"),
                        rs.getString("category"),
                        rs.getInt("quantity"),
                        rs.getDouble("purchase_price"),
                        rs.getDouble("selling_price")
                    });
                }
            }

        } catch (SQLException e) {
            showMessage("Error loading products: " + e.getMessage());
        }
    }

    // UPDATE PRODUCT
    private void updateProduct() {

        String sql = "UPDATE products SET product_name=?, category=?, " +
            "quantity=?, purchase_price=?, selling_price=? WHERE product_id=?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, nameField.getText().trim());
                ps.setString(2, categoryField.getText().trim());
                ps.setInt(3, Integer.parseInt(quantityField.getText().trim()));
                ps.setDouble(4, Double.parseDouble(purchaseField.getText().trim()));
                ps.setDouble(5, Double.parseDouble(sellingField.getText().trim()));
                ps.setInt(6, Integer.parseInt(idField.getText().trim()));

                int rows = ps.executeUpdate();

                if (rows > 0) {
                    showMessage("Product updated successfully!");
                } else {
                    showMessage("Product ID not found!");
                }

                loadProducts();
                clearFields();
            }

        } catch (SQLException | NumberFormatException e) {
            showMessage("Error: " + e.getMessage());
        }
    }

    // DELETE PRODUCT
    private void deleteProduct() {

        if (idField.getText().trim().isEmpty()) {
            showMessage("Select a product first!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this product?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM products WHERE product_id=?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, Integer.parseInt(idField.getText().trim()));

                int rows = ps.executeUpdate();

                if (rows > 0) {
                    showMessage("Product deleted successfully!");
                } else {
                    showMessage("Product ID not found!");
                }

                loadProducts();
                clearFields();
            }

        } catch (SQLException | NumberFormatException e) {
            showMessage("Error: " + e.getMessage());
        }
    }

    // SEARCH PRODUCTS
    private void searchProducts() {

        model.setRowCount(0);

        String sql = "SELECT * FROM products " +
            "WHERE CAST(product_id AS CHAR) LIKE ? " +
            "OR product_name LIKE ? ORDER BY product_id";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                String search = "%" + searchField.getText().trim() + "%";

                ps.setString(1, search);
                ps.setString(2, search);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        model.addRow(new Object[] {
                            rs.getInt("product_id"),
                            rs.getString("product_name"),
                            rs.getString("category"),
                            rs.getInt("quantity"),
                            rs.getDouble("purchase_price"),
                            rs.getDouble("selling_price")
                        });
                    }
                }
            }

        } catch (SQLException e) {
            showMessage("Search error: " + e.getMessage());
        }
    }

    // CLEAR FIELDS
    private void clearFields() {

        idField.setText("");
        nameField.setText("");
        categoryField.setText("");
        quantityField.setText("");
        purchaseField.setText("");
        sellingField.setText("");
        searchField.setText("");

        productTable.clearSelection();
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> new ProductManagement());
    }
}

