import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;

public class SQLiteDatabase {
    private static final String DB_URL = "jdbc:sqlite:billing_system.db";
    
    
    static {
        try {
            Class.forName("org.sqlite.JDBC");
            System.out.println("SQLite JDBC driver loaded successfully!");
        } catch (ClassNotFoundException e) {
            System.out.println("Failed to load SQLite JDBC driver: " + e.getMessage());
            System.exit(1);
        }
    }
    
   
    public static void initializeDatabase() {
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            
            System.out.println("Connected to SQLite database successfully!");
            
          
            String createUsersTable = "CREATE TABLE IF NOT EXISTS users (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "username TEXT UNIQUE NOT NULL, " +
                    "password TEXT NOT NULL)";
            stmt.execute(createUsersTable);
            
           
            String createCustomersTable = "CREATE TABLE IF NOT EXISTS customers (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT NOT NULL, " +
                    "phone_number TEXT UNIQUE NOT NULL)";
            stmt.execute(createCustomersTable);
            
            
            String createProductsTable = "CREATE TABLE IF NOT EXISTS products (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT NOT NULL, " +
                    "price REAL NOT NULL, " +
                    "quantity INTEGER NOT NULL)";
            stmt.execute(createProductsTable);
            
            
            String createBillsTable = "CREATE TABLE IF NOT EXISTS bills (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "customer_name TEXT NOT NULL, " +
                    "customer_phone TEXT NOT NULL, " +
                    "total_amount REAL, " +
                    "gst_amount REAL, " +
                    "final_amount REAL, " +
                    "bill_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";
            stmt.execute(createBillsTable);
            
            
            String createBillItemsTable = "CREATE TABLE IF NOT EXISTS bill_items (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "bill_id INTEGER, " +
                    "product_name TEXT NOT NULL, " +
                    "quantity INTEGER, " +
                    "price REAL, " +
                    "FOREIGN KEY (bill_id) REFERENCES bills(id))";
            stmt.execute(createBillItemsTable);
            
            System.out.println("All tables created successfully!");
            
        } catch (SQLException e) {
            System.out.println("Error initializing database: " + e.getMessage());
        }
    }
    
   
    public static boolean saveUser(String username, String password) {
        String sql = "INSERT INTO users(username, password) VALUES(?, ?)";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.executeUpdate();
            return true;
            
        } catch (SQLException e) {
            System.out.println("Error saving user: " + e.getMessage());
            return false;
        }
    }
    
    public static HashMap<String, String> loadUsers() {
        HashMap<String, String> users = new HashMap<>();
        String sql = "SELECT username, password FROM users";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                users.put(rs.getString("username"), rs.getString("password"));
            }
            
        } catch (SQLException e) {
            System.out.println("Error loading users: " + e.getMessage());
        }
        return users;
    }
    
    
    public static boolean saveCustomer(Customer customer) {
        String sql = "INSERT INTO customers(name, phone_number) VALUES(?, ?)";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, customer.getName());
            pstmt.setString(2, customer.getPhoneNumber());
            pstmt.executeUpdate();
            return true;
            
        } catch (SQLException e) {
            System.out.println("Error saving customer: " + e.getMessage());
            return false;
        }
    }
    
    public static ArrayList<Customer> loadCustomers() {
        ArrayList<Customer> customers = new ArrayList<>();
        String sql = "SELECT name, phone_number FROM customers";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                customers.add(new Customer(
                    rs.getString("name"),
                    rs.getString("phone_number")
                ));
            }
            
        } catch (SQLException e) {
            System.out.println("Error loading customers: " + e.getMessage());
        }
        return customers;
    }
    
    
    public static boolean saveProduct(Product product) {
        String sql = "INSERT INTO products(name, price, quantity) VALUES(?, ?, ?)";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, product.getName());
            pstmt.setDouble(2, product.getPrice());
            pstmt.setInt(3, product.getQuantity());
            pstmt.executeUpdate();
            return true;
            
        } catch (SQLException e) {
            System.out.println("Error saving product: " + e.getMessage());
            return false;
        }
    }
    
    public static ArrayList<Product> loadProducts() {
        ArrayList<Product> products = new ArrayList<>();
        String sql = "SELECT name, price, quantity FROM products";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                products.add(new Product(
                    rs.getString("name"),
                    rs.getDouble("price"),
                    rs.getInt("quantity")
                ));
            }
            
        } catch (SQLException e) {
            System.out.println("Error loading products: " + e.getMessage());
        }
        return products;
    }
    
   
    public static boolean updateProductQuantity(String productName, int newQuantity) {
        String sql = "UPDATE products SET quantity = ? WHERE name = ?";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, newQuantity);
            pstmt.setString(2, productName);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.out.println("Error updating product quantity: " + e.getMessage());
            return false;
        }
    }
    
    // NEW METHOD: Update product details
    public static boolean updateProduct(String oldName, String newName, double newPrice, int newQuantity) {
        String sql = "UPDATE products SET name = ?, price = ?, quantity = ? WHERE name = ?";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, newName);
            pstmt.setDouble(2, newPrice);
            pstmt.setInt(3, newQuantity);
            pstmt.setString(4, oldName);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.out.println("Error updating product: " + e.getMessage());
            return false;
        }
    }
    
    
    public static boolean saveBill(String customerName, String customerPhone, 
                                  double total, double gst, double finalTotal,
                                  HashMap<Product, Integer> cart) {
        String sql = "INSERT INTO bills(customer_name, customer_phone, total_amount, gst_amount, final_amount) VALUES(?, ?, ?, ?, ?)";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, customerName);
            pstmt.setString(2, customerPhone);
            pstmt.setDouble(3, total);
            pstmt.setDouble(4, gst);
            pstmt.setDouble(5, finalTotal);
            pstmt.executeUpdate();
            
            
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                int billId = rs.getInt(1);
                saveBillItems(billId, cart);
            }
            
            System.out.println("Bill saved to database successfully!");
            return true;
            
        } catch (SQLException e) {
            System.out.println("Error saving bill: " + e.getMessage());
            return false;
        }
    }
    
    
    private static void saveBillItems(int billId, HashMap<Product, Integer> cart) {
        String sql = "INSERT INTO bill_items(bill_id, product_name, quantity, price) VALUES(?, ?, ?, ?)";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            for (HashMap.Entry<Product, Integer> entry : cart.entrySet()) {
                Product product = entry.getKey();
                int quantity = entry.getValue();
                
                pstmt.setInt(1, billId);
                pstmt.setString(2, product.getName());
                pstmt.setInt(3, quantity);
                pstmt.setDouble(4, product.getPrice());
                pstmt.addBatch();
            }
            
            pstmt.executeBatch();
            
        } catch (SQLException e) {
            System.out.println("Error saving bill items: " + e.getMessage());
        }
    }
}