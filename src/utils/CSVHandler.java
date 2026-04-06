package utils;

import models.Product;
import models.Sale;
import database.ProductDAO;

import java.io.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * CSVHandler - Handles CSV import/export for products and sales
 * Demonstrates File I/O using BufferedReader and BufferedWriter
 */
public class CSVHandler {

    /**
     * Export products to CSV file
     */
    public static boolean exportProductsToCSV(String filepath) {
        List<Product> products = ProductDAO.getAllProducts();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filepath))) {
            // Write header
            writer.write("Product ID,Name,Price,Quantity,Threshold,Stock Status,Category,Supplier,Supplier Email,Supplier Phone\n");

            // Write product data
            for (Product p : products) {
                writer.write(String.format("%d,%s,%.2f,%d,%d,%s,%s,%s,%s,%s\n",
                    p.getProductId(),
                    escapeCsv(p.getName()),
                    p.getPrice(),
                    p.getQuantity(),
                    p.getThreshold(),
                    p.getStockStatus(),
                    p.getCategory() != null ? escapeCsv(p.getCategory().getCategoryName()) : "",
                    p.getSupplier() != null ? escapeCsv(p.getSupplier().getName()) : "",
                    p.getSupplier() != null ? escapeCsv(p.getSupplier().getContactEmail()) : "",
                    p.getSupplier() != null ? escapeCsv(p.getSupplier().getPhone()) : ""
                ));
            }

            System.out.println("✓ Exported " + products.size() + " products to " + filepath);
            return true;

        } catch (IOException e) {
            System.err.println("✗ Error exporting products: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Export procurement alerts to CSV
     */
    public static boolean exportAlertsToCSV(String filepath) {
        AlertManager alertManager = new AlertManager();
        alertManager.generateAlerts();
        List<models.Alert> alerts = alertManager.getAllAlertsSorted();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filepath))) {
            // Write header
            writer.write("Priority,Product Name,Current Stock,Threshold,Status,Recommended Order,Supplier,Supplier Email,Supplier Phone\n");

            // Write alert data
            for (models.Alert alert : alerts) {
                Product p = alert.getProduct();
                writer.write(String.format("%s,%s,%d,%d,%s,%d,%s,%s,%s\n",
                    alert.getPriorityLabel(),
                    escapeCsv(p.getName()),
                    p.getQuantity(),
                    p.getThreshold(),
                    p.getStockStatus(),
                    p.getReorderQuantity(),
                    p.getSupplier() != null ? escapeCsv(p.getSupplier().getName()) : "",
                    p.getSupplier() != null ? escapeCsv(p.getSupplier().getContactEmail()) : "",
                    p.getSupplier() != null ? escapeCsv(p.getSupplier().getPhone()) : ""
                ));
            }

            System.out.println("✓ Exported " + alerts.size() + " alerts to " + filepath);
            return true;

        } catch (IOException e) {
            System.err.println("✗ Error exporting alerts: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Export sales report to CSV
     */
    public static boolean exportSalesToCSV(String filepath, List<Sale> sales) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filepath))) {
            // Write header
            writer.write("Sale ID,Product Name,Quantity Sold,Unit Price,Total Amount,Sale Date,Staff Name\n");

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

            // Write sales data
            for (Sale sale : sales) {
                writer.write(String.format("%d,%s,%d,%.2f,%.2f,%s,%s\n",
                    sale.getSaleId(),
                    escapeCsv(sale.getProduct().getName()),
                    sale.getQuantitySold(),
                    sale.getProduct().getPrice(),
                    sale.getTotalAmount(),
                    sale.getSaleDate().format(formatter),
                    escapeCsv(sale.getStaffName())
                ));
            }

            System.out.println("✓ Exported " + sales.size() + " sales records to " + filepath);
            return true;

        } catch (IOException e) {
            System.err.println("✗ Error exporting sales: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Import products from CSV file
     * Format: Name,Price,Quantity,Threshold,CategoryId,SupplierId
     */
    public static int importProductsFromCSV(String filepath) {
        int importedCount = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(filepath))) {
            String line;
            boolean firstLine = true;

            while ((line = reader.readLine()) != null) {
                // Skip header
                if (firstLine) {
                    firstLine = false;
                    continue;
                }

                // Parse CSV line
                String[] parts = line.split(",");
                if (parts.length >= 4) {
                    try {
                        String name = parts[0].trim();
                        double price = Double.parseDouble(parts[1].trim());
                        int quantity = Integer.parseInt(parts[2].trim());
                        int threshold = Integer.parseInt(parts[3].trim());

                        // Create basic product (without category/supplier for simplicity)
                        Product product = new Product(name, price, quantity, threshold, null, null);
                        
                        if (ProductDAO.addProduct(product)) {
                            importedCount++;
                        }

                    } catch (NumberFormatException e) {
                        System.err.println("Skipping invalid line: " + line);
                    }
                }
            }

            System.out.println("✓ Imported " + importedCount + " products from " + filepath);

        } catch (IOException e) {
            System.err.println("✗ Error importing products: " + e.getMessage());
            e.printStackTrace();
        }

        return importedCount;
    }

    /**
     * Escape CSV special characters
     */
    private static String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        
        // If contains comma, quote, or newline, wrap in quotes and escape quotes
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        
        return value;
    }

    /**
     * Get user's desktop path for saving files
     */
    public static String getDesktopPath() {
        String userHome = System.getProperty("user.home");
        return userHome + File.separator + "Desktop" + File.separator;
    }
}
