
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ReorderSuggestions extends JFrame {

    private JTable table;
    private DefaultTableModel model;

    private static final int TARGET_STOCK = 50;

    public ReorderSuggestions() {

        setTitle("Inventory Reorder Suggestions");
        setSize(850, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(15, 15));

        JLabel heading = new JLabel("REORDER SUGGESTIONS");
        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));

        add(heading, BorderLayout.NORTH);

        String[] columns = {
            "Product ID",
            "Product Name",
            "Category",
            "Current Stock",
            "Target Stock",
            "Suggested Reorder"
        };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 14)
        );

        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton refreshButton = new JButton("Refresh Suggestions");
        refreshButton.setFont(new Font("Arial", Font.BOLD, 14));

        refreshButton.addActionListener(e -> loadSuggestions());

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(refreshButton);

        add(bottomPanel, BorderLayout.SOUTH);

        loadSuggestions();
    }

    private void loadSuggestions() {

        model.setRowCount(0);

        String sql = "SELECT product_id, product_name, category, quantity "
                   + "FROM products WHERE quantity < ? "
                   + "ORDER BY quantity ASC";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                JOptionPane.showMessageDialog(
                    this,
                    "Database connection failed!"
                );
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, TARGET_STOCK);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        int productId = rs.getInt("product_id");
                        String name = rs.getString("product_name");
                        String category = rs.getString("category");
                        int quantity = rs.getInt("quantity");

                        int reorderQuantity = TARGET_STOCK - quantity;

                        model.addRow(new Object[] {
                            productId,
                            name,
                            category,
                            quantity,
                            TARGET_STOCK,
                            reorderQuantity
                        });
                    }
                }
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Error loading reorder suggestions: " + e.getMessage()
            );
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new ReorderSuggestions().setVisible(true);
        });
    }
}
