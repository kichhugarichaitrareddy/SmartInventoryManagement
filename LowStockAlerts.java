

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class LowStockAlerts extends JFrame {

    private JTable alertTable;
    private DefaultTableModel model;

    public LowStockAlerts() {

        setTitle("Low Stock Alerts");
        setSize(850, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(15, 15));

        JLabel title = new JLabel("Low Stock Alerts");
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 10, 20)
        );

        add(title, BorderLayout.NORTH);

        model = new DefaultTableModel(
            new String[]{
                "Product ID",
                "Product Name",
                "Category",
                "Available Quantity",
                "Alert Status"
            }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        alertTable = new JTable(model);
        alertTable.setRowHeight(30);

        add(new JScrollPane(alertTable), BorderLayout.CENTER);

        JButton refreshButton = new JButton("Refresh Alerts");

        refreshButton.addActionListener(e -> loadAlerts());

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(refreshButton);

        add(bottomPanel, BorderLayout.SOUTH);

        loadAlerts();

        setVisible(true);
    }

    private void loadAlerts() {

        model.setRowCount(0);

        String sql =
            "SELECT product_id, product_name, category, quantity " +
            "FROM products WHERE quantity <= 10 " +
            "ORDER BY quantity ASC";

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

                    String status = quantity == 0
                        ? "OUT OF STOCK"
                        : "LOW STOCK";

                    model.addRow(new Object[]{
                        rs.getInt("product_id"),
                        rs.getString("product_name"),
                        rs.getString("category"),
                        quantity,
                        status
                    });
                }
            }

            if (model.getRowCount() == 0) {
                JOptionPane.showMessageDialog(
                    this,
                    "Great! No low-stock products found."
                );
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Error loading alerts: " + e.getMessage()
            );
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> new LowStockAlerts());
    }
}
