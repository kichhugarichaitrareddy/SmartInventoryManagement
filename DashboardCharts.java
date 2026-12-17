
import javax.swing.*;
import java.awt.*;
import java.sql.*;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

public class DashboardCharts extends JFrame {

    public DashboardCharts() {

        setTitle("Inventory Analytics");
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab("Sales Overview", createSalesChart());
        tabs.addTab("Stock Distribution", createStockChart());

        add(tabs);

        setVisible(true);
    }

    // Sales chart
    private JPanel createSalesChart() {

        DefaultCategoryDataset dataset =
            new DefaultCategoryDataset();

        String sql =
            "SELECT DATE(sale_date) AS sale_day, " +
            "SUM(total_amount) AS revenue " +
            "FROM sales " +
            "GROUP BY DATE(sale_date) " +
            "ORDER BY sale_day";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return errorPanel("Database connection failed!");
            }

            try (
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
            ) {

                while (rs.next()) {

                    String date = rs.getString("sale_day");
                    double revenue = rs.getDouble("revenue");

                    dataset.addValue(
                        revenue,
                        "Sales Revenue",
                        date
                    );
                }
            }

        } catch (SQLException e) {

            return errorPanel(
                "Error loading sales chart: " + e.getMessage()
            );
        }

        JFreeChart chart = ChartFactory.createLineChart(
            "Daily Sales Revenue",
            "Date",
            "Revenue",
            dataset
        );

        return new ChartPanel(chart);
    }

    // Stock distribution chart
    private JPanel createStockChart() {

        DefaultPieDataset<String> dataset =
            new DefaultPieDataset<>();

        String sql =
            "SELECT category, SUM(quantity) AS total_stock " +
            "FROM products " +
            "GROUP BY category";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return errorPanel("Database connection failed!");
            }

            try (
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
            ) {

                while (rs.next()) {

                    String category = rs.getString("category");

                    if (category == null || category.trim().isEmpty()) {
                        category = "Uncategorized";
                    }

                    int quantity = rs.getInt("total_stock");

                    dataset.setValue(category, quantity);
                }
            }

        } catch (SQLException e) {

            return errorPanel(
                "Error loading stock chart: " + e.getMessage()
            );
        }

        JFreeChart chart = ChartFactory.createPieChart(
            "Stock Distribution by Category",
            dataset,
            true,
            true,
            false
        );

        return new ChartPanel(chart);
    }

    // Display errors
    private JPanel errorPanel(String message) {

        JPanel panel = new JPanel(new BorderLayout());

        JLabel label = new JLabel(
            message,
            SwingConstants.CENTER
        );

        panel.add(label, BorderLayout.CENTER);

        return panel;
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(
            () -> new DashboardCharts()
        );
    }
}
