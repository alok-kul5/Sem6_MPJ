package models;

/**
 * Product Model - Represents a product in the inventory system
 * Demonstrates encapsulation, getters/setters, and business logic
 */
public class Product {
    private int productId;
    private String name;
    private double price;
    private int quantity;
    private int threshold;
    private Category category;
    private Supplier supplier;

    // Constructor for creating new products (without ID - database generates it)
    public Product(String name, double price, int quantity, int threshold, Category category, Supplier supplier) {
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.threshold = threshold;
        this.category = category;
        this.supplier = supplier;
    }

    // Constructor for loading from database (with ID)
    public Product(int productId, String name, double price, int quantity, int threshold, Category category, Supplier supplier) {
        this.productId = productId;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.threshold = threshold;
        this.category = category;
        this.supplier = supplier;
    }

    // Business logic methods
    public boolean needsReorder() {
        return quantity <= threshold;
    }

    public String getStockStatus() {
        if (quantity == 0) {
            return "OUT OF STOCK";
        } else if (quantity <= threshold) {
            return "LOW STOCK";
        } else {
            return "SUFFICIENT";
        }
    }

    public int getReorderQuantity() {
        // Suggest ordering up to 2x threshold
        return Math.max(0, (threshold * 2) - quantity);
    }

    // Getters and Setters
    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getThreshold() {
        return threshold;
    }

    public void setThreshold(int threshold) {
        this.threshold = threshold;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public Supplier getSupplier() {
        return supplier;
    }

    public void setSupplier(Supplier supplier) {
        this.supplier = supplier;
    }

    @Override
    public String toString() {
        return "Product{" +
                "id=" + productId +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", quantity=" + quantity +
                ", threshold=" + threshold +
                ", category=" + (category != null ? category.getCategoryName() : "N/A") +
                ", supplier=" + (supplier != null ? supplier.getName() : "N/A") +
                ", status=" + getStockStatus() +
                '}';
    }
}
