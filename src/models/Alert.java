package models;

import java.time.LocalDateTime;

/**
 * Alert Model - Represents a procurement alert
 * Implements Comparable for PriorityQueue ordering
 */
public class Alert implements Comparable<Alert> {
    private int alertId;
    private Product product;
    private int priorityLevel;  // 1=Critical, 2=High, 3=Medium
    private String status;      // ACTIVE, RESOLVED
    private LocalDateTime createdAt;

    // Constructor for creating new alerts
    public Alert(Product product) {
        this.product = product;
        this.priorityLevel = calculatePriority();
        this.status = "ACTIVE";
        this.createdAt = LocalDateTime.now();
    }

    // Constructor for loading from database
    public Alert(int alertId, Product product, int priorityLevel, String status, LocalDateTime createdAt) {
        this.alertId = alertId;
        this.product = product;
        this.priorityLevel = priorityLevel;
        this.status = status;
        this.createdAt = createdAt;
    }

    // Calculate priority based on stock level
    private int calculatePriority() {
        int quantity = product.getQuantity();
        int threshold = product.getThreshold();

        if (quantity == 0) {
            return 1;  // Critical - out of stock
        } else if (quantity <= threshold / 2) {
            return 2;  // High - very low stock
        } else {
            return 3;  // Medium - below threshold
        }
    }

    public String getPriorityLabel() {
        switch (priorityLevel) {
            case 1: return "CRITICAL";
            case 2: return "HIGH";
            case 3: return "MEDIUM";
            default: return "LOW";
        }
    }

    // Implement Comparable for PriorityQueue
    // Lower priority number = higher urgency = comes first
    @Override
    public int compareTo(Alert other) {
        return Integer.compare(this.priorityLevel, other.priorityLevel);
    }

    // Getters and Setters
    public int getAlertId() {
        return alertId;
    }

    public void setAlertId(int alertId) {
        this.alertId = alertId;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public int getPriorityLevel() {
        return priorityLevel;
    }

    public void setPriorityLevel(int priorityLevel) {
        this.priorityLevel = priorityLevel;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Alert{" +
                "product=" + product.getName() +
                ", priority=" + getPriorityLabel() +
                ", status=" + status +
                ", stock=" + product.getQuantity() +
                '}';
    }
}
