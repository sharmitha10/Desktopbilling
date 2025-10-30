import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;

public class FileHandler {
    // User file operations
    public static void saveUser(String username, String password) {
        try {
            // Create data directory if it doesn't exist
            File dataDir = new File("data");
            if (!dataDir.exists()) {
                dataDir.mkdir();
            }
            
            FileWriter fw = new FileWriter("data/users.csv", true);
            fw.write(username + "," + password + "\n");
            fw.close();
        } catch (IOException e) {
            System.out.println("Error saving user: " + e.getMessage());
        }
    }

    public static HashMap<String, String> loadUsers() {
        HashMap<String, String> users = new HashMap<>();
        try {
            File file = new File("data/users.csv");
            if (!file.exists()) {
                return users; // Return empty HashMap if file doesn't exist
            }
            
            BufferedReader br = new BufferedReader(new FileReader(file));
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 2) {
                    users.put(parts[0], parts[1]);
                }
            }
            br.close();
        } catch (IOException e) {
            System.out.println("No existing users found. Starting fresh.");
        }
        return users;
    }

    // Customer file operations
    public static void saveCustomer(Customer customer) {
        try {
            File dataDir = new File("data");
            if (!dataDir.exists()) {
                dataDir.mkdir();
            }
            
            FileWriter fw = new FileWriter("data/customers.csv", true);
            fw.write(customer.toString() + "\n");
            fw.close();
        } catch (IOException e) {
            System.out.println("Error saving customer: " + e.getMessage());
        }
    }

    public static ArrayList<Customer> loadCustomers() {
        ArrayList<Customer> customers = new ArrayList<>();
        try {
            File file = new File("data/customers.csv");
            if (!file.exists()) {
                return customers;
            }
            
            BufferedReader br = new BufferedReader(new FileReader(file));
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 2) {
                    customers.add(new Customer(parts[0], parts[1]));
                }
            }
            br.close();
        } catch (IOException e) {
            System.out.println("No existing customers found.");
        }
        return customers;
    }

    // Product file operations
    public static void saveProducts(Product[] products) {
        try {
            File dataDir = new File("data");
            if (!dataDir.exists()) {
                dataDir.mkdir();
            }
            
            FileWriter fw = new FileWriter("data/products.csv");
            for (Product product : products) {
                if (product != null) {
                    fw.write(product.toString() + "\n");
                }
            }
            fw.close();
        } catch (IOException e) {
            System.out.println("Error saving products: " + e.getMessage());
        }
    }

    public static Product[] loadProducts() {
        ArrayList<Product> productList = new ArrayList<>();
        try {
            File file = new File("data/products.csv");
            if (!file.exists()) {
                return new Product[0];
            }
            
            BufferedReader br = new BufferedReader(new FileReader(file));
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    productList.add(new Product(parts[0], 
                        Double.parseDouble(parts[1]), 
                        Integer.parseInt(parts[2])));
                }
            }
            br.close();
        } catch (IOException e) {
            System.out.println("No existing products found.");
        }
        return productList.toArray(new Product[0]);
    }
}