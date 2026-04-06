package models;

/**
 * Category Model - Represents product categories
 */
public class Category {
    private int categoryId;
    private String categoryName;

    // Constructor for creating new categories
    public Category(String categoryName) {
        this.categoryName = categoryName;
    }

    // Constructor for loading from database
    public Category(int categoryId, String categoryName) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
    }

    // Getters and Setters
    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    @Override
    public String toString() {
        return categoryName;  // For ComboBox display
    }
}
