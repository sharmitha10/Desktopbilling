import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        // Initialize SQLite database (creates tables automatically)
        SQLiteDatabase.initializeDatabase();
        
        Scanner scanner = new Scanner(System.in);
        User.loadUsers();
        
        // Authentication
        while (true) {
            System.out.println("=== DESKTOP BILLING SYSTEM ===");
            System.out.println("1. Login");
            System.out.println("2. Signup");
            System.out.println("3. Exit");
            System.out.print("Choose option: ");
            
            int choice = scanner.nextInt();
            scanner.nextLine();
            
            switch (choice) {
                case 1:
                    System.out.print("Username: ");
                    String loginUser = scanner.nextLine();
                    System.out.print("Password: ");
                    String loginPass = scanner.nextLine();
                    
                    if (User.login(loginUser, loginPass)) {
                        System.out.println("Login successful!");
                        showMainMenu(scanner);
                    } else {
                        System.out.println("Invalid credentials!");
                    }
                    break;
                    
                case 2:
                    System.out.print("Choose username: ");
                    String signupUser = scanner.nextLine();
                    System.out.print("Choose password: ");
                    String signupPass = scanner.nextLine();
                    
                    if (User.signup(signupUser, signupPass)) {
                        System.out.println("Signup successful! Please login.");
                    } else {
                        System.out.println("Username already exists!");
                    }
                    break;
                    
                case 3:
                    System.out.println("Thank you for using Desktop Billing System!");
                    scanner.close();
                    return;
                    
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }
    
    private static void showMainMenu(Scanner scanner) {
        BillingSystem billingSystem = new BillingSystem();
        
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
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }
}