# Smart Supply Procurement Optimizer

**A Java-based procurement management system with intelligent alert prioritization**

Developed by: Alok Kulkarni  
Project Type: Mini Project using Java (MPJ)  
Domain: Supply Chain / Procurement Management

---

## 📋 Project Overview

The Smart Supply Procurement Optimizer is a desktop application designed to help small and medium-sized businesses make intelligent, data-driven procurement decisions. The system features automated procurement alerts using a **PriorityQueue** data structure that automatically ranks reorder urgency.

### Key Features

✅ **Multi-role authentication** (Admin/Staff)  
✅ **Product catalog management** with categories and suppliers  
✅ **Intelligent procurement alerts** using PriorityQueue (Critical → High → Medium)  
✅ **Sales tracking** and inventory consumption  
✅ **CSV import/export** for bulk operations and reporting  
✅ **MySQL database** persistence via JDBC  
✅ **Real-time stock status monitoring** (Sufficient/Low/Out of Stock)  
✅ **Automated reorder quantity calculations**

---

## 🏗️ Architecture & Design

### Technologies Used

- **Language:** Java 17
- **Database:** MySQL 8.0+
- **Database Connectivity:** JDBC (MySQL Connector/J)
- **Build System:** IntelliJ IDEA Project
- **File I/O:** BufferedReader/BufferedWriter for CSV operations

### Core Java Concepts Demonstrated

1. **Object-Oriented Programming (OOP)**
   - Encapsulation (private fields, getters/setters)
   - Inheritance and Polymorphism
   - Interfaces (Comparable for Alert class)
   - Abstraction

2. **Data Structures**
   - **PriorityQueue** - Automatic alert prioritization
   - **ArrayList** - Dynamic collections
   - **HashMap** - Fast lookups (in DAO layer)

3. **Design Patterns**
   - **Singleton Pattern** - DatabaseConnection
   - **DAO Pattern** - Data Access Objects
   - **MVC Pattern** - Model-View-Controller separation

4. **Advanced Features**
   - JDBC database operations
   - File I/O (CSV import/export)
   - Exception handling
   - Multi-threading ready architecture

---

## 📁 Project Structure

```
ProcurementOptimizer/
├── src/
│   ├── models/              # Domain models
│   │   ├── Product.java
│   │   ├── Category.java
│   │   ├── Supplier.java
│   │   ├── Sale.java
│   │   ├── Alert.java
│   │   └── User.java
│   ├── database/            # Database layer
│   │   ├── DatabaseConnection.java
│   │   ├── ProductDAO.java
│   │   ├── CategoryDAO.java
│   │   └── SupplierDAO.java
│   ├── utils/               # Utility classes
│   │   ├── AlertManager.java    (⭐ PriorityQueue implementation)
│   │   └── CSVHandler.java      (File I/O)
│   └── Main.java            # Console application
├── database/
│   └── schema.sql           # Database setup script
└── README.md
```

---

## 🚀 Setup Instructions

### Prerequisites

1. **Java JDK 17** or higher installed
2. **MySQL 8.0+** installed and running
3. **IntelliJ IDEA** (recommended) or any Java IDE
4. **MySQL Connector/J** JDBC driver

### Step 1: Database Setup

1. Open MySQL Workbench or command line client
2. Run the database setup script:

```bash
mysql -u root -p < database/schema.sql
```

Or manually:
- Open `database/schema.sql` in MySQL Workbench
- Execute the entire script
- Verify that `procurement_db` database is created with sample data

### Step 2: Add MySQL Connector to Project

**Option A: Using IntelliJ IDEA**
1. Right-click project → Open Module Settings
2. Go to Libraries → Click "+" → Java
3. Download MySQL Connector/J from: https://dev.mysql.com/downloads/connector/j/
4. Extract and select `mysql-connector-java-x.x.x.jar`
5. Click OK

**Option B: Manual Download**
1. Download from: https://dev.mysql.com/downloads/connector/j/
2. Place `.jar` file in project `lib/` folder
3. Add to classpath in your IDE

### Step 3: Configure Database Connection

Open `src/database/DatabaseConnection.java` and verify/update:

```java
private static final String URL = "jdbc:mysql://localhost:3306/procurement_db";
private static final String USER = "root";
private static final String PASSWORD = "root";  // ← Change to your MySQL password
```

### Step 4: Build and Run

**Using IntelliJ:**
1. Open project folder in IntelliJ
2. Wait for indexing to complete
3. Right-click `src/Main.java` → Run 'Main.main()'

**Using Command Line:**
```bash
cd ProcurementOptimizer/src
javac -cp ".;path/to/mysql-connector.jar" Main.java
java -cp ".;path/to/mysql-connector.jar" Main
```

---

## 💻 Usage Guide

### Console Application Features

When you run `Main.java`, you'll see a menu-driven interface:

```
┌─────────────────────────────────────────────┐
│           MAIN MENU                         │
├─────────────────────────────────────────────┤
│ 1. View All Products                        │
│ 2. Add New Product                          │
│ 3. View Procurement Alerts (PriorityQueue)  │
│ 4. View Low Stock Products                  │
│ 5. Export Data to CSV                       │
│ 6. View Statistics                          │
│ 7. Test PriorityQueue Feature               │
│ 0. Exit                                     │
└─────────────────────────────────────────────┘
```

### Key Operations

**1. View Procurement Alerts**
- Automatically generates alerts for low-stock products
- Uses **PriorityQueue** to sort by urgency
- Shows: Critical (out of stock) → High (very low) → Medium (below threshold)
- Displays supplier contact info for immediate reordering

**2. Test PriorityQueue Feature**
- Demonstrates automatic priority sorting
- Processes alerts one by one in order of urgency
- Shows recommended reorder quantities

**3. Export Data**
- Products export: All inventory with stock status
- Alerts export: Procurement recommendations with supplier contacts
- Files saved to Desktop as CSV

**4. View Statistics**
- Total products, categories, suppliers
- Total inventory value
- Stock status distribution

---

## 🔑 Key Technical Highlights

### 1. PriorityQueue Implementation (AlertManager.java)

```java
public class Alert implements Comparable<Alert> {
    private int priorityLevel;  // 1=Critical, 2=High, 3=Medium
    
    @Override
    public int compareTo(Alert other) {
        return Integer.compare(this.priorityLevel, other.priorityLevel);
    }
}

// Automatic priority sorting!
PriorityQueue<Alert> alertQueue = new PriorityQueue<>();
alertQueue.offer(mediumAlert);
alertQueue.offer(criticalAlert);
alertQueue.offer(highAlert);

// Poll returns: criticalAlert → highAlert → mediumAlert
```

### 2. JDBC CRUD Operations (ProductDAO.java)

```java
// Demonstrates PreparedStatement, ResultSet, JOIN operations
public static List<Product> getAllProducts() {
    String query = "SELECT p.*, c.category_name, s.name as supplier_name " +
                  "FROM products p " +
                  "LEFT JOIN categories c ON p.category_id = c.category_id " +
                  "LEFT JOIN suppliers s ON p.supplier_id = s.supplier_id";
    // ... execution and object mapping
}
```

### 3. File I/O (CSVHandler.java)

```java
// BufferedWriter for efficient CSV export
public static boolean exportProductsToCSV(String filepath) {
    try (BufferedWriter writer = new BufferedWriter(new FileWriter(filepath))) {
        writer.write("Product ID,Name,Price,Quantity...\n");
        for (Product p : products) {
            writer.write(String.format("%d,%s,%.2f...\n", ...));
        }
    }
}
```

### 4. Business Logic (Product.java)

```java
// Demonstrates encapsulation and business methods
public boolean needsReorder() {
    return quantity <= threshold;
}

public String getStockStatus() {
    if (quantity == 0) return "OUT OF STOCK";
    else if (quantity <= threshold) return "LOW STOCK";
    else return "SUFFICIENT";
}
```

---

## 📊 Database Schema

### ER Diagram Summary

```
categories (1) ──< (M) products (M) >── (1) suppliers
                         │
                         │ (1)
                         │
                         │
                         v (M)
                       sales
                         
products (1) ──< (M) alerts
```

### Key Tables

- **products**: Core inventory data with foreign keys to categories and suppliers
- **categories**: Product categorization
- **suppliers**: Vendor information with contact details
- **sales**: Transaction history
- **alerts**: Active procurement alerts
- **users**: Authentication (Admin/Staff roles)

---

## 🎯 Learning Outcomes

By studying this project, you'll understand:

1. **OOP Principles**: Encapsulation, inheritance, polymorphism, interfaces
2. **Data Structures**: PriorityQueue, ArrayList, HashMap usage
3. **Database Programming**: JDBC connections, PreparedStatements, transactions
4. **File I/O**: CSV reading/writing with BufferedReader/Writer
5. **Design Patterns**: Singleton, DAO, MVC
6. **Exception Handling**: Try-catch blocks, resource management
7. **Business Logic**: Stock management, alert prioritization
8. **Real-world Application**: Solving actual business problems

---

## 🔧 Troubleshooting

### Database Connection Failed
```
✗ Database connection failed!
```
**Solutions:**
1. Check MySQL is running: `mysql --version`
2. Verify database exists: `SHOW DATABASES;` in MySQL
3. Check credentials in `DatabaseConnection.java`
4. Ensure MySQL Connector/J is in classpath

### ClassNotFoundException: com.mysql.cj.jdbc.Driver
```
✗ MySQL JDBC Driver not found!
```
**Solution:** Add MySQL Connector/J JAR to project libraries (see Setup Step 2)

### Port 3306 Already in Use
**Solution:** MySQL is already running. Just verify connection settings.

---

## 📈 Future Enhancements

- JavaFX GUI with charts and dashboards
- Barcode scanner integration
- Email notifications to suppliers
- AI-based demand forecasting
- Multi-warehouse support
- REST API for web/mobile integration

---

## 👨‍💻 Author

**Alok Kulkarni**  
Roll No: 39  
PRN: 1032221275  
Panel: I2  
Department: Computer Engineering  

---

## 📄 License

Educational project for academic purposes.

---

## 🙏 Acknowledgments

- Dr. Sanket Salvi (Faculty Guide)
- Oracle Java Documentation
- MySQL Documentation
- Effective Java by Joshua Bloch
