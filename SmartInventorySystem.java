import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/** Smart Inventory and Stock Management System for Retail Stores. */
public class SmartInventorySystem {
    private static final Scanner input = new Scanner(System.in);
    private static final List<Product> products = new ArrayList<>();
    private static final Path DATA_DIR = Paths.get("data");
    private static final Path PRODUCTS_FILE = DATA_DIR.resolve("products.csv");
    private static final Path SALES_FILE = DATA_DIR.resolve("sales.csv");
    private static final int LOW_STOCK_LIMIT = 5;
    private static BigDecimal totalSales = BigDecimal.ZERO;

    static class Product {
        int id, quantity;
        String name, category;
        BigDecimal purchasePrice, sellingPrice;
        Product(int id, String name, String category, int quantity,
                BigDecimal purchasePrice, BigDecimal sellingPrice) {
            this.id = id; this.name = name; this.category = category;
            this.quantity = quantity; this.purchasePrice = purchasePrice;
            this.sellingPrice = sellingPrice;
        }
    }

    public static void main(String[] args) {
        initializeStorage();
        loadProducts();
        loadSales();
        System.out.println("\n===============================================");
        System.out.println("     SMART INVENTORY MANAGEMENT SYSTEM");
        System.out.println("              FOR RETAIL STORES");
        System.out.println("===============================================");
        int choice;
        do {
            showMenu();
            choice = readInt("Enter your choice: ");
            switch (choice) {
                case 1 -> addProduct();
                case 2 -> displayProducts(products);
                case 3 -> searchProduct();
                case 4 -> updateProduct();
                case 5 -> deleteProduct();
                case 6 -> sellProduct();
                case 7 -> lowStockProducts();
                case 8 -> salesReport();
                case 9 -> dashboard();
                case 0 -> System.out.println("Thank you for using Smart Inventory System!");
                default -> System.out.println("Invalid choice. Select a number from 0 to 9.");
            }
        } while (choice != 0);
    }

    private static void showMenu() {
        System.out.println("\n--------------- MAIN MENU ----------------");
        System.out.println("1. Add Product          6. Sell Product");
        System.out.println("2. Display All Products 7. Low Stock Products");
        System.out.println("3. Search Product       8. Sales Report");
        System.out.println("4. Update Product       9. Dashboard");
        System.out.println("5. Delete Product       0. Exit");
        System.out.println("-------------------------------------------");
    }

    private static void initializeStorage() {
        try {
            Files.createDirectories(DATA_DIR);
            if (Files.notExists(PRODUCTS_FILE)) Files.createFile(PRODUCTS_FILE);
            if (Files.notExists(SALES_FILE)) Files.createFile(SALES_FILE);
        } catch (IOException e) {
            System.out.println("Could not initialize data files: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void addProduct() {
        System.out.println("\n--- ADD PRODUCT ---");
        int id = readInt("Product ID: ");
        if (id <= 0 || findProduct(id) != null) {
            System.out.println("ID must be positive and unique."); return;
        }
        String name = readText("Product name: ");
        String category = readText("Category: ");
        int quantity = readInt("Quantity: ");
        BigDecimal purchase = readMoney("Purchase price (Rs.): ");
        BigDecimal selling = readMoney("Selling price (Rs.): ");
        if (name.isBlank() || category.isBlank() || quantity < 0 || purchase.signum() < 0 || selling.signum() < 0) {
            System.out.println("Invalid details. Product was not added."); return;
        }
        products.add(new Product(id, name, category, quantity, purchase, selling));
        if (saveProducts()) System.out.println("Product added successfully.");
        else { products.remove(products.size() - 1); System.out.println("Could not save product."); }
    }

    private static void displayProducts(List<Product> list) {
        System.out.println("\n-------------------------------- PRODUCT LIST --------------------------------");
        if (list.isEmpty()) { System.out.println("No products found."); return; }
        System.out.printf("%-7s %-20s %-16s %8s %13s %13s%n", "ID", "NAME", "CATEGORY", "QTY", "PURCHASE", "SELLING");
        System.out.println("-----------------------------------------------------------------------------");
        for (Product p : list)
            System.out.printf("%-7d %-20s %-16s %8d %13s %13s%n", p.id, clip(p.name,20), clip(p.category,16), p.quantity, money(p.purchasePrice), money(p.sellingPrice));
    }

    private static void searchProduct() {
        System.out.println("\n1. Search by ID  2. Search by name  3. Search by category");
        int type = readInt("Choose search type: ");
        List<Product> found = new ArrayList<>();
        if (type == 1) {
            Product p = findProduct(readInt("Enter product ID: "));
            if (p != null) found.add(p);
        } else if (type == 2 || type == 3) {
            String key = readText("Enter search text: ").toLowerCase(Locale.ROOT);
            for (Product p : products) {
                String field = type == 2 ? p.name : p.category;
                if (field.toLowerCase(Locale.ROOT).contains(key)) found.add(p);
            }
        } else { System.out.println("Invalid search type."); return; }
        displayProducts(found);
    }

    private static void updateProduct() {
        int id = readInt("Enter product ID to update: ");
        Product p = findProduct(id);
        if (p == null) { System.out.println("Product not found."); return; }
        System.out.println("Press Enter to keep the current value.");
        String name = readText("Name [" + p.name + "]: ");
        String category = readText("Category [" + p.category + "]: ");
        String qty = readText("Quantity [" + p.quantity + "]: ");
        String purchase = readText("Purchase price [" + money(p.purchasePrice) + "]: ");
        String selling = readText("Selling price [" + money(p.sellingPrice) + "]: ");
        try {
            String oldName=p.name, oldCategory=p.category; int oldQty=p.quantity;
            BigDecimal oldPurchase=p.purchasePrice, oldSelling=p.sellingPrice;
            if (!name.isBlank()) p.name=name;
            if (!category.isBlank()) p.category=category;
            if (!qty.isBlank()) p.quantity=Integer.parseInt(qty);
            if (!purchase.isBlank()) p.purchasePrice=new BigDecimal(purchase).setScale(2,RoundingMode.HALF_UP);
            if (!selling.isBlank()) p.sellingPrice=new BigDecimal(selling).setScale(2,RoundingMode.HALF_UP);
            if (p.name.isBlank() || p.category.isBlank() || p.quantity < 0 || p.purchasePrice.signum()<0 || p.sellingPrice.signum()<0) throw new IllegalArgumentException();
            if (saveProducts()) System.out.println("Product updated successfully.");
            else { p.name=oldName; p.category=oldCategory; p.quantity=oldQty; p.purchasePrice=oldPurchase; p.sellingPrice=oldSelling; System.out.println("Save failed; old details restored."); }
        } catch (Exception e) { System.out.println("Invalid input. No changes saved."); }
    }

    private static void deleteProduct() {
        int id = readInt("Enter product ID to delete: ");
        Product p = findProduct(id);
        if (p == null) { System.out.println("Product not found."); return; }
        String confirm = readText("Delete " + p.name + "? (yes/no): ");
        if (confirm.equalsIgnoreCase("yes")) {
            products.remove(p);
            if (saveProducts()) System.out.println("Product deleted.");
            else { products.add(p); System.out.println("Could not save deletion; product restored."); }
        } else System.out.println("Deletion cancelled.");
    }

    private static void sellProduct() {
        int id = readInt("Enter product ID: ");
        Product p = findProduct(id);
        if (p == null) { System.out.println("Product not found."); return; }
        int qty = readInt("Quantity to sell: ");
        if (qty <= 0 || qty > p.quantity) { System.out.println("Enter a valid quantity. Available stock: " + p.quantity); return; }
        BigDecimal amount = p.sellingPrice.multiply(BigDecimal.valueOf(qty)).setScale(2,RoundingMode.HALF_UP);
        int oldQty = p.quantity;
        p.quantity -= qty;
        String record = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) + "," + id + "," + qty + "," + amount;
        try {
            Files.writeString(SALES_FILE, record + System.lineSeparator(), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            if (!saveProducts()) throw new IOException("Could not save product stock.");
            totalSales = totalSales.add(amount);
            System.out.println("Sale recorded. Amount: Rs. " + money(amount) + ". Remaining stock: " + p.quantity);
        } catch (IOException e) {
            p.quantity = oldQty;
            System.out.println("Sale could not be completed: " + e.getMessage());
        }
    }

    private static void lowStockProducts() {
        List<Product> low = new ArrayList<>();
        for (Product p : products) if (p.quantity < LOW_STOCK_LIMIT) low.add(p);
        System.out.println("\nProducts with fewer than " + LOW_STOCK_LIMIT + " units:");
        displayProducts(low);
    }

    private static void salesReport() {
        System.out.println("\n--------------- SALES REPORT ---------------");
        System.out.println("Total sales revenue: Rs. " + money(totalSales));
        try {
            long count = Files.lines(SALES_FILE).count();
            System.out.println("Number of recorded sales: " + count);
        } catch (IOException e) { System.out.println("Could not read sales file."); }
    }

    private static void dashboard() {
        int units = 0, lowCount = 0;
        BigDecimal cost = BigDecimal.ZERO, salesValue = BigDecimal.ZERO, profit = BigDecimal.ZERO;
        for (Product p : products) {
            units += p.quantity;
            if (p.quantity < LOW_STOCK_LIMIT) lowCount++;
            cost = cost.add(p.purchasePrice.multiply(BigDecimal.valueOf(p.quantity)));
            salesValue = salesValue.add(p.sellingPrice.multiply(BigDecimal.valueOf(p.quantity)));
            profit = profit.add(p.sellingPrice.subtract(p.purchasePrice).multiply(BigDecimal.valueOf(p.quantity)));
        }
        System.out.println("\n============== INVENTORY DASHBOARD ==============");
        System.out.println("Total different products : " + products.size());
        System.out.println("Total units in stock     : " + units);
        System.out.println("Low-stock products       : " + lowCount);
        System.out.println("Inventory purchase value: Rs. " + money(cost));
        System.out.println("Potential sales value    : Rs. " + money(salesValue));
        System.out.println("Expected profit on stock : Rs. " + money(profit));
        System.out.println("Total sales revenue      : Rs. " + money(totalSales));
        System.out.println("=================================================");
    }

    private static Product findProduct(int id) {
        for (Product p : products) if (p.id == id) return p;
        return null;
    }
    private static boolean saveProducts() {
        try (BufferedWriter w = Files.newBufferedWriter(PRODUCTS_FILE, StandardCharsets.UTF_8)) {
            for (Product p : products) {
                w.write(p.id + "," + encode(p.name) + "," + encode(p.category) + "," + p.quantity + "," + money(p.purchasePrice) + "," + money(p.sellingPrice));
                w.newLine();
            }
            return true;
        } catch (IOException e) { System.out.println("File error: " + e.getMessage()); return false; }
    }
    private static void loadProducts() {
        try (BufferedReader r = Files.newBufferedReader(PRODUCTS_FILE, StandardCharsets.UTF_8)) {
            String line;
            while ((line = r.readLine()) != null) try {
                String[] d = line.split(",", -1);
                if (d.length != 6) continue;
                int id=Integer.parseInt(d[0]);
                if (findProduct(id)==null) products.add(new Product(id,decode(d[1]),decode(d[2]),Integer.parseInt(d[3]),new BigDecimal(d[4]),new BigDecimal(d[5])));
            } catch (RuntimeException ignored) { System.out.println("Skipped an invalid product record."); }
        } catch (IOException e) { System.out.println("Could not load products: " + e.getMessage()); }
    }
    private static void loadSales() {
        try (BufferedReader r = Files.newBufferedReader(SALES_FILE, StandardCharsets.UTF_8)) {
            String line;
            while ((line = r.readLine()) != null) {
                String[] d=line.split(",");
                if (d.length==4) try { totalSales=totalSales.add(new BigDecimal(d[3])); } catch (NumberFormatException ignored) { }
            }
        } catch (IOException e) { System.out.println("Could not load sales: " + e.getMessage()); }
    }
    private static int readInt(String prompt) {
        while (true) try { System.out.print(prompt); return Integer.parseInt(input.nextLine().trim()); }
        catch (NumberFormatException e) { System.out.println("Please enter a whole number."); }
    }
    private static String readText(String prompt) { System.out.print(prompt); return input.nextLine().trim(); }
    private static BigDecimal readMoney(String prompt) {
        while (true) try { System.out.print(prompt); BigDecimal v=new BigDecimal(input.nextLine().trim()).setScale(2,RoundingMode.HALF_UP); if(v.signum()<0) throw new NumberFormatException(); return v; }
        catch (NumberFormatException e) { System.out.println("Enter a valid non-negative amount."); }
    }
    private static String money(BigDecimal v) { return v.setScale(2,RoundingMode.HALF_UP).toPlainString(); }
    private static String encode(String s) { return Base64.getEncoder().encodeToString(s.getBytes(StandardCharsets.UTF_8)); }
    private static String decode(String s) { return new String(Base64.getDecoder().decode(s), StandardCharsets.UTF_8); }
    private static String clip(String s, int max) { return s.length()<=max ? s : s.substring(0,max-3)+"..."; }
}
