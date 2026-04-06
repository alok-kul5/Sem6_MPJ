package database;

import models.Supplier;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * SupplierDAO - Data Access Object for Supplier CRUD operations
 */
public class SupplierDAO {

    /**
     * Get all suppliers from database
     */
    public static List<Supplier> getAllSuppliers() {
        List<Supplier> suppliers = new ArrayList<>();
        String query = "SELECT * FROM suppliers ORDER BY name";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Supplier supplier = new Supplier(
                    rs.getInt("supplier_id"),
                    rs.getString("name"),
                    rs.getString("contact_email"),
                    rs.getString("phone")
                );
                suppliers.add(supplier);
            }

        } catch (SQLException e) {
            System.err.println("Error fetching suppliers: " + e.getMessage());
            e.printStackTrace();
        }

        return suppliers;
    }

    /**
     * Get supplier by ID
     */
    public static Supplier getSupplierById(int supplierId) {
        String query = "SELECT * FROM suppliers WHERE supplier_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, supplierId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return new Supplier(
                    rs.getInt("supplier_id"),
                    rs.getString("name"),
                    rs.getString("contact_email"),
                    rs.getString("phone")
                );
            }

        } catch (SQLException e) {
            System.err.println("Error fetching supplier: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Add new supplier
     */
    public static boolean addSupplier(Supplier supplier) {
        String query = "INSERT INTO suppliers (name, contact_email, phone) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, supplier.getName());
            pstmt.setString(2, supplier.getContactEmail());
            pstmt.setString(3, supplier.getPhone());

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    supplier.setSupplierId(rs.getInt(1));
                }
                return true;
            }

        } catch (SQLException e) {
            System.err.println("Error adding supplier: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Update existing supplier
     */
    public static boolean updateSupplier(Supplier supplier) {
        String query = "UPDATE suppliers SET name = ?, contact_email = ?, phone = ? WHERE supplier_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, supplier.getName());
            pstmt.setString(2, supplier.getContactEmail());
            pstmt.setString(3, supplier.getPhone());
            pstmt.setInt(4, supplier.getSupplierId());

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error updating supplier: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Delete supplier
     */
    public static boolean deleteSupplier(int supplierId) {
        String query = "DELETE FROM suppliers WHERE supplier_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, supplierId);
            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error deleting supplier: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }
}
