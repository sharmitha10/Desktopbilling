import javax.swing.*;
import java.util.Scanner;  // Add this import

public class Main {
    public static void main(String[] args) {
        // Initialize SQLite database (creates tables automatically)
        SQLiteDatabase.initializeDatabase();
        User.loadUsers();
        
        // Use SwingUtilities to make it thread-safe
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new LoginFrame();
            }
        });
    }
    
    // Keep your existing console main menu method
    public static void showMainMenu() {
        BillingSystem billingSystem = new BillingSystem();
        Scanner scanner = new Scanner(System.in);
        
        while (true) {
            System.out.println("\n=== MAIN MENU ===");
            System.out.println("1. Add Customer");
            System.out.println("2. Show Customers");
            System.out.println("3. Add Product");
            System.out.println("4. Show Products");
            System.out.println("5. Generate Bill");
            System.out.println("6. Logout");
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
                case 4:
                    billingSystem.showProducts();
                    break;
                case 5:
                    billingSystem.generateBill();
                    break;
                case 6:
                    System.out.println("Logged out successfully!");
                    scanner.close();
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }
}