package models;

import java.time.LocalDateTime;

/**
 * Sale Model - Represents a sales transaction
 */
public class Sale {
    private int saleId;
    private Product product;
    private int quantitySold;
    private LocalDateTime saleDate;
    private String staffName;

    // Constructor for creating new sales
    public Sale(Product product, int quantitySold, String staffName) {
        this.product = product;
        this.quantitySold = quantitySold;
        this.saleDate = LocalDateTime.now();
        this.staffName = staffName;
    }

    // Constructor for loading from database
    public Sale(int saleId, Product product, int quantitySold, LocalDateTime saleDate, String staffName) {
        this.saleId = saleId;
        this.product = product;
        this.quantitySold = quantitySold;
        this.saleDate = saleDate;
        this.staffName = staffName;
    }

    public double getTotalAmount() {
        return product.getPrice() * quantitySold;
    }

    // Getters and Setters
    public int getSaleId() {
        return saleId;
    }

    public void setSaleId(int saleId) {
        this.saleId = saleId;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public int getQuantitySold() {
        return quantitySold;
    }

    public void setQuantitySold(int quantitySold) {
        this.quantitySold = quantitySold;
    }

    public LocalDateTime getSaleDate() {
        return saleDate;
    }

    public void setSaleDate(LocalDateTime saleDate) {
        this.saleDate = saleDate;
    }

    public String getStaffName() {
        return staffName;
    }

    public void setStaffName(String staffName) {
        this.staffName = staffName;
    }

    @Override
    public String toString() {
        return "Sale{" +
                "id=" + saleId +
                ", product=" + product.getName() +
                ", qty=" + quantitySold +
                ", total=₹" + getTotalAmount() +
                ", date=" + saleDate +
                '}';
    }
}
