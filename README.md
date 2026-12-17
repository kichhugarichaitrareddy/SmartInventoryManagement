# Smart Inventory and Stock Management System

A Java console prototype for the PBL project **Smart Inventory and Stock Management System for Retail Stores**.

## Features
- Add, display, search, update and delete products
- Record sales and automatically reduce stock
- Identify low-stock products (quantity below 5)
- Sales report and inventory dashboard
- CSV file persistence across program restarts
- Input validation and unique product IDs

## Requirements
- JDK 17 or later (the code uses modern Java switch syntax)
- VS Code with the Java Extension Pack, IntelliJ IDEA, Eclipse, or a terminal

## Run using a terminal
1. Install a JDK and verify it:
   ```bash
   java -version
   javac -version
   ```
2. Open a terminal in the project folder (`SmartInventoryPBL`).
3. Compile:
   ```bash
   javac -d out src/SmartInventorySystem.java
   ```
4. Run:
   ```bash
   java -cp out SmartInventorySystem
   ```

On Windows PowerShell, the same commands work. The program creates `data/products.csv` and `data/sales.csv` automatically. Keep the `data` folder beside the project when running it so the saved inventory remains available.

## Run in VS Code
1. Install a JDK 17+.
2. Install the **Extension Pack for Java** in VS Code.
3. Open this entire folder (`SmartInventoryPBL`) in VS Code.
4. Open `src/SmartInventorySystem.java` and click **Run** above `main`, or use the terminal commands above.

## Sample data (optional)
Choose **1. Add Product** in the running application and enter your own product details. The program starts with an empty inventory so that your demonstration data is genuinely entered through the application.

## GitHub
Create a new public repository on GitHub, for example `smart-inventory-management-system`. Upload the contents of this folder (README.md, `src/`, and `data/`). Do not upload compiled `.class` files or your personal IDE settings.

This is a Java console application. GitHub stores and versions the source code; GitHub Pages cannot run a Java console program as a live website. To demonstrate it, run it locally in VS Code/IntelliJ/Eclipse or from a terminal. A hosted web version would require a separate web application and hosting setup.
