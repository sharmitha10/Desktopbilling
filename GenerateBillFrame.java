import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.io.FileOutputStream;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

public class GenerateBillFrame extends JFrame {
    private JComboBox<Customer> customerComboBox;
    private JList<Product> productList;
    private DefaultListModel<Product> productListModel;
    private JTextArea billArea;
    private JButton addProductBtn, generateBillBtn, clearBtn;
    private JSpinner quantitySpinner;
    private JTextField searchField;

    private ArrayList<Product> selectedProducts = new ArrayList<>();
    private ArrayList<Integer> quantities = new ArrayList<>();
    private ArrayList<Product> allProducts; // Store all products for filtering

    public GenerateBillFrame() {
        setTitle("Generate Bill");
        setSize(800, 600);
        setLocationRelativeTo(null);

        initializeComponents();
        setVisible(true);
    }

    private void initializeComponents() {
        // Main panel with border layout
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Top panel - Customer selection
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Select Customer:"));

        // Load customers from database
        ArrayList<Customer> customers = SQLiteDatabase.loadCustomers();
        customerComboBox = new JComboBox<>(customers.toArray(new Customer[0]));
        customerComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
                    boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Customer) {
                    Customer c = (Customer) value;
                    setText(c.getName() + " - " + c.getPhoneNumber());
                }
                return this;
            }
        });
        topPanel.add(customerComboBox);

        // Center panel - Product selection
        JPanel centerPanel = new JPanel(new BorderLayout());

        // Product list
        JPanel productPanel = new JPanel(new BorderLayout());
        productPanel.add(new JLabel("Available Products:"), BorderLayout.NORTH);

        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search:"));
        searchField = new JTextField(15);
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                filterProducts();
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                filterProducts();
            }

            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                filterProducts();
            }
        });
        searchPanel.add(searchField);

        // Clear search button
        JButton clearSearchBtn = new JButton("Clear");
        clearSearchBtn.addActionListener(e -> {
            searchField.setText("");
            filterProducts();
        });
        searchPanel.add(clearSearchBtn);

        productPanel.add(searchPanel, BorderLayout.NORTH);

        // Load products from database
        allProducts = SQLiteDatabase.loadProducts();
        productListModel = new DefaultListModel<>();
        updateProductListModel(allProducts); // Initially show all available products

        productList = new JList<>(productListModel);
        productList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        productList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
                    boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Product) {
                    Product p = (Product) value;
                    setText(p.getName() + " - ₹" + p.getPrice() + " - Available: " + p.getQuantity());
                }
                return this;
            }
        });

        JScrollPane productScroll = new JScrollPane(productList);
        productPanel.add(productScroll, BorderLayout.CENTER);

        // Quantity and add button panel
        JPanel quantityPanel = new JPanel(new FlowLayout());
        quantityPanel.add(new JLabel("Quantity:"));

        SpinnerNumberModel spinnerModel = new SpinnerNumberModel(1, 1, 100, 1);
        quantitySpinner = new JSpinner(spinnerModel);
        quantityPanel.add(quantitySpinner);

        addProductBtn = new JButton("Add to Bill");
        addProductBtn.addActionListener(e -> addProductToBill());
        quantityPanel.add(addProductBtn);

        productPanel.add(quantityPanel, BorderLayout.SOUTH);
        centerPanel.add(productPanel, BorderLayout.CENTER);

        // Right panel - Bill preview
        JPanel billPanel = new JPanel(new BorderLayout());
        billPanel.add(new JLabel("Bill Preview:"), BorderLayout.NORTH);

        billArea = new JTextArea(15, 30);
        billArea.setEditable(false);
        billArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane billScroll = new JScrollPane(billArea);
        billPanel.add(billScroll, BorderLayout.CENTER);

        centerPanel.add(billPanel, BorderLayout.EAST);

        // Bottom panel - Action buttons
        JPanel bottomPanel = new JPanel(new FlowLayout());
        generateBillBtn = new JButton("Generate Final Bill");
        generateBillBtn.addActionListener(e -> generateFinalBill());

        clearBtn = new JButton("Clear Bill");
        clearBtn.addActionListener(e -> clearBill());

        bottomPanel.add(generateBillBtn);
        bottomPanel.add(clearBtn);

        // Add all panels to main panel
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // Update bill preview
        updateBillPreview();
    }

    private void filterProducts() {
        String searchText = searchField.getText().trim().toLowerCase();

        if (searchText.isEmpty()) {
            // Show all available products if search is empty
            updateProductListModel(allProducts);
        } else {
            // Filter products that start with the search text
            ArrayList<Product> filteredProducts = new ArrayList<>();
            for (Product product : allProducts) {
                if (product.getName().toLowerCase().startsWith(searchText) && product.getQuantity() > 0) {
                    filteredProducts.add(product);
                }
            }
            updateProductListModel(filteredProducts);
        }
    }

    private void updateProductListModel(ArrayList<Product> products) {
        productListModel.clear();
        for (Product product : products) {
            if (product.getQuantity() > 0) {
                productListModel.addElement(product);
            }
        }
    }

    private void addProductToBill() {
        Product selectedProduct = productList.getSelectedValue();
        if (selectedProduct == null) {
            JOptionPane.showMessageDialog(this, "Please select a product first!");
            return;
        }

        int quantity = (int) quantitySpinner.getValue();

        // Check if enough quantity is available
        if (quantity > selectedProduct.getQuantity()) {
            JOptionPane.showMessageDialog(this,
                    "Insufficient quantity! Available: " + selectedProduct.getQuantity());
            return;
        }

        // Add to selected products
        selectedProducts.add(selectedProduct);
        quantities.add(quantity);

        // Update bill preview
        updateBillPreview();

        JOptionPane.showMessageDialog(this,
                "Added " + quantity + " x " + selectedProduct.getName() + " to bill");
    }

    private void updateBillPreview() {
        StringBuilder billText = new StringBuilder();
        billText.append("=== BILL PREVIEW ===\n\n");

        if (selectedProducts.isEmpty()) {
            billText.append("No items added yet.\n");
        } else {
            double subtotal = 0;

            for (int i = 0; i < selectedProducts.size(); i++) {
                Product product = selectedProducts.get(i);
                int quantity = quantities.get(i);
                double itemTotal = product.getPrice() * quantity;
                subtotal += itemTotal;

                billText.append(String.format("%s x %d = ₹%.2f\n",
                        product.getName(), quantity, itemTotal));
            }

            double gst = subtotal * 0.18;
            double total = subtotal + gst;

            billText.append("\n");
            billText.append(String.format("Subtotal: ₹%.2f\n", subtotal));
            billText.append(String.format("GST (18%%): ₹%.2f\n", gst));
            billText.append(String.format("Total: ₹%.2f\n", total));
        }

        billArea.setText(billText.toString());
    }

    // NEW METHOD: Generate Bill using simple text format
    private boolean generatePDFBill(Customer customer, double subtotal, double gst, double total) {
        try {
            // Create bills directory if it doesn't exist
            java.io.File billsDir = new java.io.File("bills");
            if (!billsDir.exists()) {
                billsDir.mkdir();
            }

            // Generate filename with timestamp
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String fileName = "bills/Bill_" + customer.getName() + "_" + timestamp + ".txt";

            // Create and write to text file
            PrintWriter writer = new PrintWriter(new FileOutputStream(fileName));

            // Write bill header
            writer.println("=========================================");
            writer.println("               BILBLITZ");
            writer.println("=========================================");
            writer.println("Desktop Billing System");
            writer.println("Phone: +91-XXXXXXXXXX");
            writer.println("Email: info@billingsystem.com");
            writer.println();

            // Bill details
            writer.println("Bill Date: " + new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date()));
            writer.println("Bill No: " + timestamp);
            writer.println();

            // Customer details
            writer.println("Customer Details:");
            writer.println("Name: " + customer.getName());
            writer.println("Phone: " + customer.getPhoneNumber());
            writer.println();

            // Items header
            writer.println("=========================================");
            writer.println("Product Name         Qty   Price    Total");
            writer.println("=========================================");

            // Items
            for (int i = 0; i < selectedProducts.size(); i++) {
                Product product = selectedProducts.get(i);
                int quantity = quantities.get(i);
                double itemTotal = product.getPrice() * quantity;

                writer.printf("%-20s %3d   ₹%6.2f  ₹%7.2f%n",
                        product.getName(), quantity, product.getPrice(), itemTotal);
            }

            writer.println("=========================================");
            writer.println();

            // Totals
            writer.printf("Subtotal: ₹%.2f%n", subtotal);
            writer.printf("GST (18%%): ₹%.2f%n", gst);
            writer.println("-----------------------------------------");
            writer.printf("TOTAL AMOUNT: ₹%.2f%n", total);
            writer.println("-----------------------------------------");
            writer.println();
            writer.println("Thank you !");
            writer.println("=========================================");

            writer.close();

            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void generateFinalBill() {
        if (selectedProducts.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please add some products to the bill first!");
            return;
        }

        Customer selectedCustomer = (Customer) customerComboBox.getSelectedItem();
        if (selectedCustomer == null) {
            JOptionPane.showMessageDialog(this, "Please select a customer!");
            return;
        }

        // Calculate totals
        double subtotal = 0;
        for (int i = 0; i < selectedProducts.size(); i++) {
            Product product = selectedProducts.get(i);
            int quantity = quantities.get(i);
            subtotal += product.getPrice() * quantity;
        }

        double gst = subtotal * 0.18;
        double total = subtotal + gst;

        // Create cart for database saving
        HashMap<Product, Integer> cart = new HashMap<>();
        for (int i = 0; i < selectedProducts.size(); i++) {
            cart.put(selectedProducts.get(i), quantities.get(i));
        }

        // Save to database
        SQLiteDatabase.saveBill(selectedCustomer.getName(), selectedCustomer.getPhoneNumber(),
                subtotal, gst, total, cart);

        // Generate PDF bill
        boolean pdfGenerated = generatePDFBill(selectedCustomer, subtotal, gst, total);

        // Update product quantities in database
        for (int i = 0; i < selectedProducts.size(); i++) {
            Product product = selectedProducts.get(i);
            int quantity = quantities.get(i);
            int newQuantity = product.getQuantity() - quantity;
            SQLiteDatabase.updateProductQuantity(product.getName(), newQuantity);
        }

        // Update the local product list
        allProducts = SQLiteDatabase.loadProducts();
        filterProducts(); // Refresh the displayed products

        // Show success message with PDF info
        String message = "Bill generated successfully!\n\n" +
                "Customer: " + selectedCustomer.getName() + "\n" +
                "Total Amount: ₹" + String.format("%.2f", total) + "\n\n" +
                "Bill saved to database.";

        if (pdfGenerated) {
            message += "\n\nBill receipt has been generated in the 'bills' folder!";
        } else {
            message += "\n\nReceipt generation failed, but bill was saved to database.";
        }

        JOptionPane.showMessageDialog(this, message);

        // Clear and close
        clearBill();
        dispose();
    }

    private void clearBill() {
        selectedProducts.clear();
        quantities.clear();
        updateBillPreview();
    }
}