import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class BillingSystem {
    private Product[] products;
    private ArrayList<Customer> customers;
    private Scanner scanner;

    public BillingSystem() {
        // Load from SQLite database instead of CSV files
        this.customers = SQLiteDatabase.loadCustomers();
        
        // Convert ArrayList to Array for products
        ArrayList<Product> productList = SQLiteDatabase.loadProducts();
        this.products = productList.toArray(new Product[0]);
        
        this.scanner = new Scanner(System.in);
    }

    // Customer Management
    public void addCustomer() {
        System.out.print("Enter customer name: ");
        String name = scanner.nextLine();
        
        String phone;
        do {
            System.out.print("Enter phone number (10 digits): ");
            phone = scanner.nextLine();
            if (!Customer.isValidPhoneNumber(phone)) {
                System.out.println("Invalid phone number! Please enter exactly 10 digits.");
            }
        } while (!Customer.isValidPhoneNumber(phone));

        Customer customer = new Customer(name, phone);
        customers.add(customer);
        SQLiteDatabase.saveCustomer(customer);
        System.out.println("Customer added successfully!");
    }

    public void showCustomers() {
        System.out.println("\n=== CUSTOMERS ===");
        if (customers.isEmpty()) {
            System.out.println("No customers found.");
            return;
        }
        for (int i = 0; i < customers.size(); i++) {
            Customer c = customers.get(i);
            System.out.println((i+1) + ". " + c.getName() + " - Phone: " + c.getPhoneNumber());
        }
    }

    // Product Management
    public void addProduct() {
        System.out.print("Enter product name: ");
        String name = scanner.nextLine();
        
        System.out.print("Enter price: ");
        double price = scanner.nextDouble();
        
        System.out.print("Enter quantity: ");
        int quantity = scanner.nextInt();
        scanner.nextLine(); // consume newline

        // Resize array to add new product
        Product[] newProducts = Arrays.copyOf(products, products.length + 1);
        newProducts[products.length] = new Product(name, price, quantity);
        products = newProducts;
        
        // Save to SQLite database
        SQLiteDatabase.saveProduct(newProducts[products.length - 1]);
        System.out.println("Product added successfully!");
    }

    // NEW METHOD: Update Product
    public void updateProduct() {
        if (products.length == 0) {
            System.out.println("No products available to update!");
            return;
        }
        
        showProducts();
        System.out.print("Select product to update (enter number): ");
        int index = scanner.nextInt() - 1;
        scanner.nextLine(); // consume newline
        
        if (index < 0 || index >= products.length) {
            System.out.println("Invalid selection!");
            return;
        }
        
        Product productToUpdate = products[index];
        
        System.out.print("Enter new product name (" + productToUpdate.getName() + "): ");
        String newName = scanner.nextLine();
        if (newName.isEmpty()) {
            newName = productToUpdate.getName();
        }
        
        System.out.print("Enter new price (" + productToUpdate.getPrice() + "): ");
        String priceInput = scanner.nextLine();
        double newPrice = priceInput.isEmpty() ? productToUpdate.getPrice() : Double.parseDouble(priceInput);
        
        System.out.print("Enter new quantity (" + productToUpdate.getQuantity() + "): ");
        String qtyInput = scanner.nextLine();
        int newQuantity = qtyInput.isEmpty() ? productToUpdate.getQuantity() : Integer.parseInt(qtyInput);
        
        // Update in database
        boolean success = SQLiteDatabase.updateProduct(productToUpdate.getName(), newName, newPrice, newQuantity);
        
        if (success) {
            System.out.println("Product updated successfully!");
            // Reload products
            ArrayList<Product> productList = SQLiteDatabase.loadProducts();
            this.products = productList.toArray(new Product[0]);
        } else {
            System.out.println("Failed to update product!");
        }
    }

    public void showProducts() {
        System.out.println("\n=== PRODUCTS ===");
        if (products.length == 0) {
            System.out.println("No products found.");
            return;
        }
        for (int i = 0; i < products.length; i++) {
            Product p = products[i];
            System.out.println((i+1) + ". " + p.getName() + " - ₹" + p.getPrice() + " - Qty: " + p.getQuantity());
        }
    }

    // Search products (like dropdown)
    public Product[] searchProducts(String query) {
        ArrayList<Product> result = new ArrayList<>();
        for (Product product : products) {
            if (product != null && product.getName().toLowerCase().contains(query.toLowerCase())) {
                result.add(product);
            }
        }
        return result.toArray(new Product[0]);
    }

    // Billing with GST - FIXED VERSION
    public void generateBill() {
        if (customers.isEmpty() || products.length == 0) {
            System.out.println("No customers or products available!");
            return;
        }

        showCustomers();
        
        // FIXED: Better input handling for customer selection
        int custIndex = -1;
        while (custIndex < 0 || custIndex >= customers.size()) {
            System.out.print("Select customer (enter number from the list): ");
            
            // Check if input is a valid integer
            if (scanner.hasNextInt()) {
                custIndex = scanner.nextInt() - 1;
                scanner.nextLine(); // consume newline
                
                if (custIndex < 0 || custIndex >= customers.size()) {
                    System.out.println("Invalid customer selection! Please enter a number between 1 and " + customers.size());
                    custIndex = -1; // Reset to continue loop
                }
            } else {
                // If input is not a number (like phone number), show error and clear input
                String invalidInput = scanner.nextLine();
                System.out.println("Invalid input '" + invalidInput + "'! Please enter a number from the customer list.");
                System.out.println("Available customers:");
                showCustomers();
            }
        }

        Customer selectedCustomer = customers.get(custIndex);
        HashMap<Product, Integer> cart = new HashMap<>();
        double total = 0;

        while (true) {
            System.out.print("Search product (or 'done' to finish): ");
            String search = scanner.nextLine();
            
            if (search.equalsIgnoreCase("done")) break;

            Product[] searchResults = searchProducts(search);
            if (searchResults.length == 0) {
                System.out.println("No products found!");
                continue;
            }

            System.out.println("Search Results:");
            for (int i = 0; i < searchResults.length; i++) {
                Product p = searchResults[i];
                System.out.println((i+1) + ". " + p.getName() + " - ₹" + p.getPrice() + " - Available: " + p.getQuantity());
            }

            
            int prodIndex = -1;
            while (prodIndex < 0 || prodIndex >= searchResults.length) {
                System.out.print("Select product (enter number): ");
                
                if (scanner.hasNextInt()) {
                    prodIndex = scanner.nextInt() - 1;
                    scanner.nextLine(); // consume newline
                    
                    if (prodIndex < 0 || prodIndex >= searchResults.length) {
                        System.out.println("Invalid product selection! Please enter a number between 1 and " + searchResults.length);
                        prodIndex = -1;
                    }
                } else {
                    String invalidInput = scanner.nextLine();
                    System.out.println("Invalid input '" + invalidInput + "'! Please enter a number.");
                    System.out.println("Available products:");
                    for (int i = 0; i < searchResults.length; i++) {
                        Product p = searchResults[i];
                        System.out.println((i+1) + ". " + p.getName() + " - ₹" + p.getPrice() + " - Available: " + p.getQuantity());
                    }
                }
            }

            Product selectedProduct = searchResults[prodIndex];
            
            
            int qty = -1;
            while (qty <= 0 || qty > selectedProduct.getQuantity()) {
                System.out.print("Enter quantity: ");
                
                if (scanner.hasNextInt()) {
                    qty = scanner.nextInt();
                    scanner.nextLine(); // consume newline
                    
                    if (qty <= 0) {
                        System.out.println("Quantity must be greater than 0!");
                    } else if (qty > selectedProduct.getQuantity()) {
                        System.out.println("Insufficient quantity! Available: " + selectedProduct.getQuantity());
                    }
                } else {
                    String invalidInput = scanner.nextLine();
                    System.out.println("Invalid input '" + invalidInput + "'! Please enter a valid number.");
                }
            }

            cart.put(selectedProduct, qty);
            total += selectedProduct.getPrice() * qty;
            
            
            selectedProduct.setQuantity(selectedProduct.getQuantity() - qty);
            SQLiteDatabase.updateProductQuantity(selectedProduct.getName(), selectedProduct.getQuantity());
        }

       
        double gst = total * 0.18;
        double finalTotal = total + gst;

        
        System.out.println("\n=== BILL ===");
        System.out.println("Customer: " + selectedCustomer.getName());
        System.out.println("Phone: " + selectedCustomer.getPhoneNumber());
        System.out.println("\nItems:");
        for (Map.Entry<Product, Integer> entry : cart.entrySet()) {
            Product p = entry.getKey();
            int qty = entry.getValue();
            System.out.println(p.getName() + " x " + qty + " = ₹" + (p.getPrice() * qty));
        }
        System.out.println("\nSubtotal: ₹" + String.format("%.2f", total));
        System.out.println("GST (18%): ₹" + String.format("%.2f", gst));
        System.out.println("Total: ₹" + String.format("%.2f", finalTotal));
        System.out.println("=====================");

        
        if (!cart.isEmpty()) {
            SQLiteDatabase.saveBill(selectedCustomer.getName(), selectedCustomer.getPhoneNumber(), 
                                   total, gst, finalTotal, cart);
        }
    }

    // Main menu method with Update Product option
    public static void showMainMenu() {
        BillingSystem billingSystem = new BillingSystem();
        Scanner scanner = new Scanner(System.in);
        
        while (true) {
            System.out.println("\n=== MAIN MENU ===");
            System.out.println("1. Add Customer");
            System.out.println("2. Show Customers");
            System.out.println("3. Add Product");
            System.out.println("4. Update Product"); // NEW OPTION
            System.out.println("5. Show Products");
            System.out.println("6. Generate Bill");
            System.out.println("7. Logout");
            System.out.print("Choose option: ");
            
            int choice = scanner.nextInt();
            scanner.nextLine();
            
            switch (choice) {
                case 1:
                    billingSystem.addCustomer();
                    break;
                case 2:
                    billingSystem.showCustomers();
                    break;
                case 3:
                    billingSystem.addProduct();
                    break;
                case 4: // NEW CASE FOR UPDATE PRODUCT
                    billingSystem.updateProduct();
                    break;
                case 5:
                    billingSystem.showProducts();
                    break;
                case 6:
                    billingSystem.generateBill();
                    break;
                case 7:
                    System.out.println("Logged out successfully!");
                    scanner.close();
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }
}