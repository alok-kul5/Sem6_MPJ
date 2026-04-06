package database;

import models.Product;
import models.Category;
import models.Supplier;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ProductDAO - Data Access Object for Product CRUD operations
 */
public class ProductDAO {

    /**
     * Get all products with their category and supplier information
     */
    public static List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        String query = "SELECT p.*, c.category_name, s.name as supplier_name, " +
                      "s.contact_email, s.phone " +
                      "FROM products p " +
                      "LEFT JOIN categories c ON p.category_id = c.category_id " +
                      "LEFT JOIN suppliers s ON p.supplier_id = s.supplier_id " +
                      "ORDER BY p.name";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                // Build Category object
                Category category = null;
                if (rs.getInt("category_id") > 0) {
                    category = new Category(
                        rs.getInt("category_id"),
                        rs.getString("category_name")
                    );
                }

                // Build Supplier object
                Supplier supplier = null;
                if (rs.getInt("supplier_id") > 0) {
                    supplier = new Supplier(
                        rs.getInt("supplier_id"),
                        rs.getString("supplier_name"),
                        rs.getString("contact_email"),
                        rs.getString("phone")
                    );
                }

                // Build Product object
                Product product = new Product(
                    rs.getInt("product_id"),
                    rs.getString("name"),
                    rs.getDouble("price"),
                    rs.getInt("quantity"),
                    rs.getInt("threshold"),
                    category,
                    supplier
                );

                products.add(product);
            }

        } catch (SQLException e) {
            System.err.println("Error fetching products: " + e.getMessage());
            e.printStackTrace();
        }

        return products;
    }

    /**
     * Get product by ID
     */
    public static Product getProductById(int productId) {
        String query = "SELECT p.*, c.category_name, s.name as supplier_name, " +
                      "s.contact_email, s.phone " +
                      "FROM products p " +
                      "LEFT JOIN categories c ON p.category_id = c.category_id " +
                      "LEFT JOIN suppliers s ON p.supplier_id = s.supplier_id " +
                      "WHERE p.product_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, productId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Category category = null;
                if (rs.getInt("category_id") > 0) {
                    category = new Category(
                        rs.getInt("category_id"),
                        rs.getString("category_name")
                    );
                }

                Supplier supplier = null;
                if (rs.getInt("supplier_id") > 0) {
                    supplier = new Supplier(
                        rs.getInt("supplier_id"),
                        rs.getString("supplier_name"),
                        rs.getString("contact_email"),
                        rs.getString("phone")
                    );
                }

                return new Product(
                    rs.getInt("product_id"),
                    rs.getString("name"),
                    rs.getDouble("price"),
                    rs.getInt("quantity"),
                    rs.getInt("threshold"),
                    category,
                    supplier
                );
            }

        } catch (SQLException e) {
            System.err.println("Error fetching product: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Add new product
     */
    public static boolean addProduct(Product product) {
        String query = "INSERT INTO products (name, price, quantity, threshold, category_id, supplier_id) " +
                      "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, product.getName());
            pstmt.setDouble(2, product.getPrice());
            pstmt.setInt(3, product.getQuantity());
            pstmt.setInt(4, product.getThreshold());
            pstmt.setInt(5, product.getCategory() != null ? product.getCategory().getCategoryId() : 0);
            pstmt.setInt(6, product.getSupplier() != null ? product.getSupplier().getSupplierId() : 0);

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    product.setProductId(rs.getInt(1));
                }
                return true;
            }

        } catch (SQLException e) {
            System.err.println("Error adding product: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Update existing product
     */
    public static boolean updateProduct(Product product) {
        String query = "UPDATE products SET name = ?, price = ?, quantity = ?, threshold = ?, " +
                      "category_id = ?, supplier_id = ? WHERE product_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, product.getName());
            pstmt.setDouble(2, product.getPrice());
            pstmt.setInt(3, product.getQuantity());
            pstmt.setInt(4, product.getThreshold());
            pstmt.setInt(5, product.getCategory() != null ? product.getCategory().getCategoryId() : 0);
            pstmt.setInt(6, product.getSupplier() != null ? product.getSupplier().getSupplierId() : 0);
            pstmt.setInt(7, product.getProductId());

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error updating product: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Delete product
     */
    public static boolean deleteProduct(int productId) {
        String query = "DELETE FROM products WHERE product_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, productId);
            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error deleting product: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Get low stock products (quantity <= threshold)
     */
    public static List<Product> getLowStockProducts() {
        List<Product> products = new ArrayList<>();
        String query = "SELECT p.*, c.category_name, s.name as supplier_name, " +
                      "s.contact_email, s.phone " +
                      "FROM products p " +
                      "LEFT JOIN categories c ON p.category_id = c.category_id " +
                      "LEFT JOIN suppliers s ON p.supplier_id = s.supplier_id " +
                      "WHERE p.quantity <= p.threshold " +
                      "ORDER BY p.quantity ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Category category = null;
                if (rs.getInt("category_id") > 0) {
                    category = new Category(
                        rs.getInt("category_id"),
                        rs.getString("category_name")
                    );
                }

                Supplier supplier = null;
                if (rs.getInt("supplier_id") > 0) {
                    supplier = new Supplier(
                        rs.getInt("supplier_id"),
                        rs.getString("supplier_name"),
                        rs.getString("contact_email"),
                        rs.getString("phone")
                    );
                }

                Product product = new Product(
                    rs.getInt("product_id"),
                    rs.getString("name"),
                    rs.getDouble("price"),
                    rs.getInt("quantity"),
                    rs.getInt("threshold"),
                    category,
                    supplier
                );

                products.add(product);
            }

        } catch (SQLException e) {
            System.err.println("Error fetching low stock products: " + e.getMessage());
            e.printStackTrace();
        }

        return products;
    }
}
