import database.*;
import models.*;
import utils.*;

import java.util.List;
import java.util.Scanner;

/**
 * Main Console Application - Smart Supply Procurement Optimizer
 * This version works without JavaFX to test core functionality
 * 
 * Run this first to verify:
 * - Database connection works
 * - CRUD operations work
 * - PriorityQueue alerts work
 * - CSV export works
 */
public class Main {
    
    private static Scanner scanner = new Scanner(System.in);
    private static AlertManager alertManager = new AlertManager();

    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║   SMART SUPPLY PROCUREMENT OPTIMIZER - Console Edition    ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝\n");

        // Test database connection
        if (!DatabaseConnection.testConnection()) {
            System.err.println("\n✗ Database connection failed!");
            System.err.println("Please make sure:");
            System.err.println("  1. MySQL is running");
            System.err.println("  2. You've run the database/schema.sql script");
            System.err.println("  3. Database 'procurement_db' exists");
            return;
        }

        System.out.println("✓ Database connected successfully!\n");

        // Main menu loop
        boolean running = true;
        while (running) {
            displayMenu();
            int choice = getIntInput("Enter your choice: ");

            switch (choice) {
                case 1:
                    viewAllProducts();
                    break;
                case 2:
                    addNewProduct();
                    break;
                case 3:
                    viewProcurementAlerts();
                    break;
                case 4:
                    viewLowStockProducts();
                    break;
                case 5:
                    exportData();
                    break;
                case 6:
                    viewStatistics();
                    break;
                case 7:
                    testPriorityQueue();
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice! Please try again.\n");
            }
        }

        System.out.println("\nThank you for using Procurement Optimizer!");
        DatabaseConnection.closeConnection();
    }

    private static void displayMenu() {
        System.out.println("\n┌─────────────────────────────────────────────┐");
        System.out.println("│           MAIN MENU                         │");
        System.out.println("├─────────────────────────────────────────────┤");
        System.out.println("│ 1. View All Products                        │");
        System.out.println("│ 2. Add New Product                          │");
        System.out.println("│ 3. View Procurement Alerts (PriorityQueue)  │");
        System.out.println("│ 4. View Low Stock Products                  │");
        System.out.println("│ 5. Export Data to CSV                       │");
        System.out.println("│ 6. View Statistics                          │");
        System.out.println("│ 7. Test PriorityQueue Feature               │");
        System.out.println("│ 0. Exit                                     │");
        System.out.println("└─────────────────────────────────────────────┘");
    }

    private static void viewAllProducts() {
        System.out.println("\n=== ALL PRODUCTS ===\n");
        List<Product> products = ProductDAO.getAllProducts();

        if (products.isEmpty()) {
            System.out.println("No products found.");
            return;
        }

        System.out.printf("%-5s %-30s %-12s %-10s %-10s %-15s %-20s\n",
            "ID", "Name", "Price (₹)", "Stock", "Threshold", "Status", "Category");
        System.out.println("─".repeat(120));

        for (Product p : products) {
            System.out.printf("%-5d %-30s ₹%-11.2f %-10d %-10d %-15s %-20s\n",
                p.getProductId(),
                p.getName(),
                p.getPrice(),
                p.getQuantity(),
                p.getThreshold(),
                p.getStockStatus(),
                p.getCategory() != null ? p.getCategory().getCategoryName() : "N/A"
            );
        }

        System.out.println("\nTotal Products: " + products.size());
    }

    private static void addNewProduct() {
        System.out.println("\n=== ADD NEW PRODUCT ===\n");

        System.out.print("Product Name: ");
        String name = scanner.nextLine();

        double price = getDoubleInput("Price (₹): ");
        int quantity = getIntInput("Initial Quantity: ");
        int threshold = getIntInput("Reorder Threshold: ");

        // For simplicity, create product without category/supplier
        Product product = new Product(name, price, quantity, threshold, null, null);

        if (ProductDAO.addProduct(product)) {
            System.out.println("\n✓ Product added successfully! ID: " + product.getProductId());
        } else {
            System.out.println("\n✗ Failed to add product.");
        }
    }

    private static void viewProcurementAlerts() {
        System.out.println("\n=== PROCUREMENT ALERTS (PriorityQueue) ===\n");
        
        alertManager.generateAlerts();
        
        if (!alertManager.hasAlerts()) {
            System.out.println("✓ No procurement alerts - All stock levels are sufficient!");
            return;
        }

        System.out.println("Total Alerts: " + alertManager.getAlertCount());
        System.out.println("Critical Alerts: " + alertManager.getCriticalAlertCount());
        System.out.println();

        alertManager.printAlerts();
    }

    private static void viewLowStockProducts() {
        System.out.println("\n=== LOW STOCK PRODUCTS ===\n");
        List<Product> lowStock = ProductDAO.getLowStockProducts();

        if (lowStock.isEmpty()) {
            System.out.println("✓ No low stock products!");
            return;
        }

        System.out.printf("%-5s %-30s %-10s %-10s %-15s %-20s %-25s\n",
            "ID", "Name", "Stock", "Threshold", "Status", "Supplier", "Contact");
        System.out.println("─".repeat(130));

        for (Product p : lowStock) {
            System.out.printf("%-5d %-30s %-10d %-10d %-15s %-20s %-25s\n",
                p.getProductId(),
                p.getName(),
                p.getQuantity(),
                p.getThreshold(),
                p.getStockStatus(),
                p.getSupplier() != null ? p.getSupplier().getName() : "N/A",
                p.getSupplier() != null ? p.getSupplier().getContactEmail() : "N/A"
            );
        }

        System.out.println("\nTotal Low Stock Products: " + lowStock.size());
    }

    private static void exportData() {
        System.out.println("\n=== EXPORT DATA TO CSV ===\n");
        System.out.println("1. Export All Products");
        System.out.println("2. Export Procurement Alerts");
        System.out.println("0. Cancel");

        int choice = getIntInput("\nEnter choice: ");
        String desktopPath = CSVHandler.getDesktopPath();

        switch (choice) {
            case 1:
                String productFile = desktopPath + "products_export.csv";
                if (CSVHandler.exportProductsToCSV(productFile)) {
                    System.out.println("\n✓ Products exported to: " + productFile);
                }
                break;
            case 2:
                String alertFile = desktopPath + "procurement_alerts.csv";
                if (CSVHandler.exportAlertsToCSV(alertFile)) {
                    System.out.println("\n✓ Alerts exported to: " + alertFile);
                }
                break;
            case 0:
                return;
            default:
                System.out.println("Invalid choice!");
        }
    }

    private static void viewStatistics() {
        System.out.println("\n=== SYSTEM STATISTICS ===\n");

        List<Product> products = ProductDAO.getAllProducts();
        List<Category> categories = CategoryDAO.getAllCategories();
        List<Supplier> suppliers = SupplierDAO.getAllSuppliers();
        List<Product> lowStock = ProductDAO.getLowStockProducts();

        System.out.println("📦 Total Products: " + products.size());
        System.out.println("📁 Total Categories: " + categories.size());
        System.out.println("🏭 Total Suppliers: " + suppliers.size());
        System.out.println("⚠️  Low Stock Products: " + lowStock.size());

        // Calculate total inventory value
        double totalValue = products.stream()
            .mapToDouble(p -> p.getPrice() * p.getQuantity())
            .sum();
        System.out.printf("💰 Total Inventory Value: ₹%.2f\n", totalValue);

        // Stock status distribution
        long sufficient = products.stream().filter(p -> p.getStockStatus().equals("SUFFICIENT")).count();
        long low = products.stream().filter(p -> p.getStockStatus().equals("LOW STOCK")).count();
        long out = products.stream().filter(p -> p.getStockStatus().equals("OUT OF STOCK")).count();

        System.out.println("\n📊 Stock Status Distribution:");
        System.out.println("   ✓ Sufficient: " + sufficient);
        System.out.println("   ⚠ Low Stock: " + low);
        System.out.println("   ✗ Out of Stock: " + out);
    }

    private static void testPriorityQueue() {
        System.out.println("\n=== TESTING PRIORITYQUEUE FEATURE ===\n");
        System.out.println("This demonstrates how PriorityQueue automatically");
        System.out.println("orders alerts by urgency (Critical → High → Medium)\n");

        alertManager.generateAlerts();

        if (!alertManager.hasAlerts()) {
            System.out.println("No alerts to demonstrate. All products are well-stocked!");
            return;
        }

        System.out.println("Processing alerts one by one (highest priority first):\n");

        int count = 1;
        while (alertManager.hasAlerts()) {
            models.Alert alert = alertManager.processNextAlert();
            if (alert != null) {
                Product p = alert.getProduct();
                System.out.printf("%d. [%s] %s - Stock: %d/%d - Order: %d units\n",
                    count++,
                    alert.getPriorityLabel(),
                    p.getName(),
                    p.getQuantity(),
                    p.getThreshold(),
                    p.getReorderQuantity()
                );
            }
        }

        System.out.println("\n✓ All alerts processed in priority order!");
        System.out.println("This is the power of PriorityQueue - automatic sorting!");
    }

    // Helper methods
    private static int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a number.");
            }
        }
    }

    private static double getDoubleInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a valid number.");
            }
        }
    }
}
