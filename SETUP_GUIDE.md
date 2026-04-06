# QUICK SETUP GUIDE
## Smart Supply Procurement Optimizer

Follow these steps to get your project running in 10 minutes!

---

## Step 1: Set Up MySQL Database (3 minutes)

### Option A: Using MySQL Workbench (Recommended)
1. Open MySQL Workbench
2. Connect to your local MySQL server (usually `localhost:3306`)
3. Click "File" → "Open SQL Script"
4. Navigate to `database/schema.sql` in your project folder
5. Click the lightning bolt icon (⚡) to execute
6. You should see: "Database setup complete!"

### Option B: Using Command Line
```bash
mysql -u root -p
# Enter your MySQL password when prompted
```

Then in MySQL:
```sql
source /path/to/ProcurementOptimizer/database/schema.sql
```

### Verify Database Created
```sql
USE procurement_db;
SHOW TABLES;
SELECT COUNT(*) FROM products;  -- Should show 8 sample products
```

---

## Step 2: Configure Database Password (1 minute)

1. Open `src/database/DatabaseConnection.java`
2. Find line 11:
```java
private static final String PASSWORD = "root";
```
3. Change `"root"` to YOUR MySQL password
4. Save the file

**Common MySQL passwords:**
- `root` (default on many installations)
- `password`
- `admin`
- Empty string `""` (no password)

---

## Step 3: Add MySQL Connector to IntelliJ (3 minutes)

### Download MySQL Connector
1. Go to: https://dev.mysql.com/downloads/connector/j/
2. Click "Select Operating System" → Choose "Platform Independent"
3. Download the ZIP archive (not the installer)
4. Extract the ZIP file
5. Find the `.jar` file (e.g., `mysql-connector-java-8.0.33.jar`)

### Add to IntelliJ Project
1. In IntelliJ, right-click your project name
2. Select "Open Module Settings" (or press F4)
3. Go to "Libraries" in left panel
4. Click the "+" button → "Java"
5. Navigate to the extracted MySQL Connector JAR file
6. Select it and click "OK"
7. Click "Apply" and "OK"

**Verify:** You should see `mysql-connector-java-x.x.x.jar` under "External Libraries" in your project view.

---

## Step 4: Import Project into IntelliJ (2 minutes)

1. Open IntelliJ IDEA
2. Click "Open" (or File → Open)
3. Navigate to your `ProcurementOptimizer` folder
4. Select the **entire folder** and click "OK"
5. Wait for IntelliJ to index the project (progress bar at bottom)

---

## Step 5: Run the Application (1 minute)

1. In IntelliJ's Project view (left panel), expand:
   ```
   ProcurementOptimizer → src → Main.java
   ```

2. Right-click `Main.java`

3. Select "Run 'Main.main()'"

4. You should see in the console:
   ```
   ╔════════════════════════════════════════════════════════════╗
   ║   SMART SUPPLY PROCUREMENT OPTIMIZER - Console Edition    ║
   ╚════════════════════════════════════════════════════════════╝

   ✓ Database connected successfully!
   ```

5. The main menu will appear. You're ready to go!

---

## Common Issues & Solutions

### Issue 1: "Cannot resolve symbol 'models'"
**Cause:** Project not properly imported  
**Fix:** Right-click `src` folder → "Mark Directory as" → "Sources Root"

### Issue 2: "Class not found: com.mysql.cj.jdbc.Driver"
**Cause:** MySQL Connector JAR not in classpath  
**Fix:** Repeat Step 3 to add MySQL Connector JAR

### Issue 3: "Access denied for user 'root'@'localhost'"
**Cause:** Wrong password in DatabaseConnection.java  
**Fix:** Update password in Step 2

### Issue 4: "Unknown database 'procurement_db'"
**Cause:** SQL script not executed  
**Fix:** Repeat Step 1 to run schema.sql

### Issue 5: Console output is messy/unreadable
**Fix:** In IntelliJ, go to Settings → Editor → Console, uncheck "Use console font instead of default"

---

## Testing the Key Features

Once running, try these menu options:

### 1. View All Products (Option 1)
Should show 8 sample products with stock levels

### 2. View Procurement Alerts (Option 3)
Should show 2-3 alerts for low-stock products, sorted by priority

### 3. Test PriorityQueue Feature (Option 7)
Demonstrates automatic priority sorting - **this is the key feature!**

### 4. Export Data (Option 5)
Exports CSV files to your Desktop

### 5. View Statistics (Option 6)
Shows inventory overview and stock distribution

---

## Presentation Tips

When demonstrating your project:

1. **Start with Option 6 (Statistics)** - Shows overall system status
2. **Then Option 1 (View Products)** - Shows product catalog
3. **Then Option 3 (Procurement Alerts)** - **Main feature - PriorityQueue!**
4. **Then Option 7 (Test PriorityQueue)** - Proves automatic sorting works
5. **Finally Option 5 (Export)** - Shows CSV file I/O

### Explain These Key Points:
- ✅ Uses **PriorityQueue** for automatic alert prioritization
- ✅ Implements **JDBC** for MySQL database connectivity
- ✅ Demonstrates **OOP** (classes, encapsulation, inheritance)
- ✅ Uses **File I/O** for CSV import/export
- ✅ Follows **DAO design pattern** for database operations
- ✅ Implements **business logic** (stock status, reorder calculations)

---

## Project File Locations

After setup, your files will be at:

- **Source code:** `ProcurementOptimizer/src/`
- **Database script:** `ProcurementOptimizer/database/schema.sql`
- **Exported CSVs:** Your Desktop folder
- **Documentation:** `ProcurementOptimizer/README.md`

---

## Need Help?

1. Check the main README.md for detailed documentation
2. Review console error messages - they're usually descriptive
3. Verify each setup step was completed
4. Make sure MySQL is running (test with MySQL Workbench)

---

**You're all set!** 🎉

The project is production-ready with:
- ✅ Working database with sample data
- ✅ Full CRUD operations
- ✅ Intelligent alert system with PriorityQueue
- ✅ CSV export functionality
- ✅ Clean, well-commented code
- ✅ Professional console interface

Good luck with your presentation! 🚀
