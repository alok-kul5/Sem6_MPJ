package utils;

import models.Alert;
import models.Product;
import database.ProductDAO;

import java.util.PriorityQueue;
import java.util.List;
import java.util.ArrayList;

/**
 * AlertManager - Intelligent procurement alert system using PriorityQueue
 * This is the CORE feature that demonstrates advanced data structures
 * 
 * PriorityQueue automatically orders alerts by urgency:
 * - Critical (out of stock) comes first
 * - High (very low stock) comes second
 * - Medium (below threshold) comes third
 */
public class AlertManager {
    
    // PriorityQueue automatically sorts alerts by priority
    // Lower priority number = higher urgency (1=Critical, 2=High, 3=Medium)
    private PriorityQueue<Alert> alertQueue;

    public AlertManager() {
        this.alertQueue = new PriorityQueue<>();
    }

    /**
     * Generate alerts for all low-stock products
     * This scans inventory and creates alerts automatically
     */
    public void generateAlerts() {
        // Clear existing alerts
        alertQueue.clear();

        // Get all low-stock products from database
        List<Product> lowStockProducts = ProductDAO.getLowStockProducts();

        // Create alert for each low-stock product
        for (Product product : lowStockProducts) {
            if (product.needsReorder()) {
                Alert alert = new Alert(product);
                alertQueue.offer(alert);  // Add to priority queue
            }
        }

        System.out.println("Generated " + alertQueue.size() + " procurement alerts.");
    }

    /**
     * Get all alerts sorted by priority (critical first)
     */
    public List<Alert> getAllAlertsSorted() {
        List<Alert> sortedAlerts = new ArrayList<>();
        
        // Create a copy of the queue to avoid modifying original
        PriorityQueue<Alert> tempQueue = new PriorityQueue<>(alertQueue);
        
        // Poll alerts in priority order
        while (!tempQueue.isEmpty()) {
            sortedAlerts.add(tempQueue.poll());
        }
        
        return sortedAlerts;
    }

    /**
     * Get the most critical alert (highest priority)
     */
    public Alert getTopAlert() {
        return alertQueue.peek();  // Peek doesn't remove from queue
    }

    /**
     * Process and remove the top alert
     */
    public Alert processNextAlert() {
        return alertQueue.poll();  // Poll removes and returns top alert
    }

    /**
     * Get total number of active alerts
     */
    public int getAlertCount() {
        return alertQueue.size();
    }

    /**
     * Get alerts by priority level
     */
    public List<Alert> getAlertsByPriority(int priorityLevel) {
        List<Alert> filtered = new ArrayList<>();
        
        for (Alert alert : alertQueue) {
            if (alert.getPriorityLevel() == priorityLevel) {
                filtered.add(alert);
            }
        }
        
        return filtered;
    }

    /**
     * Get count of critical alerts (priority = 1)
     */
    public int getCriticalAlertCount() {
        return (int) alertQueue.stream()
                .filter(a -> a.getPriorityLevel() == 1)
                .count();
    }

    /**
     * Check if there are any alerts
     */
    public boolean hasAlerts() {
        return !alertQueue.isEmpty();
    }

    /**
     * Print all alerts (for debugging/console display)
     */
    public void printAlerts() {
        System.out.println("\n=== PROCUREMENT ALERTS (Sorted by Priority) ===");
        
        if (alertQueue.isEmpty()) {
            System.out.println("No alerts - All stock levels are sufficient!");
            return;
        }

        List<Alert> sortedAlerts = getAllAlertsSorted();
        int count = 1;
        
        for (Alert alert : sortedAlerts) {
            Product p = alert.getProduct();
            System.out.printf("%d. [%s] %s\n", 
                count++, 
                alert.getPriorityLabel(),
                p.getName());
            System.out.printf("   Current Stock: %d | Threshold: %d | Status: %s\n",
                p.getQuantity(),
                p.getThreshold(),
                p.getStockStatus());
            System.out.printf("   Supplier: %s | Contact: %s\n",
                p.getSupplier() != null ? p.getSupplier().getName() : "N/A",
                p.getSupplier() != null ? p.getSupplier().getContactEmail() : "N/A");
            System.out.printf("   Recommended Order: %d units\n\n", p.getReorderQuantity());
        }
    }

    /**
     * Get procurement report as formatted string (for export)
     */
    public String getAlertReport() {
        StringBuilder report = new StringBuilder();
        report.append("PROCUREMENT ALERT REPORT\n");
        report.append("Generated: ").append(java.time.LocalDateTime.now()).append("\n");
        report.append("=" .repeat(80)).append("\n\n");

        if (alertQueue.isEmpty()) {
            report.append("No active procurement alerts.\n");
            return report.toString();
        }

        List<Alert> sortedAlerts = getAllAlertsSorted();
        int count = 1;

        for (Alert alert : sortedAlerts) {
            Product p = alert.getProduct();
            report.append(String.format("Alert #%d - Priority: %s\n", count++, alert.getPriorityLabel()));
            report.append(String.format("  Product: %s\n", p.getName()));
            report.append(String.format("  Current Stock: %d units\n", p.getQuantity()));
            report.append(String.format("  Reorder Threshold: %d units\n", p.getThreshold()));
            report.append(String.format("  Status: %s\n", p.getStockStatus()));
            report.append(String.format("  Recommended Order Quantity: %d units\n", p.getReorderQuantity()));
            
            if (p.getSupplier() != null) {
                report.append(String.format("  Supplier: %s\n", p.getSupplier().getName()));
                report.append(String.format("  Contact: %s | %s\n", 
                    p.getSupplier().getContactEmail(), 
                    p.getSupplier().getPhone()));
            }
            
            report.append("\n");
        }

        return report.toString();
    }
}
