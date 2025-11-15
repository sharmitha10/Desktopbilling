import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class UpdateProductFrame extends JFrame {
    private JComboBox<Product> productComboBox;
    private JTextField nameField;
    private JTextField priceField;
    private JTextField quantityField;
    private JButton updateBtn, cancelBtn;
    private ArrayList<Product> allProducts;

    public UpdateProductFrame() {
        setTitle("Update Product");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setResizable(false);
        
        initializeComponents();
        setVisible(true);
    }
    
    private void initializeComponents() {
        JPanel mainPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Product selection
        mainPanel.add(new JLabel("Select Product:"));
        
        // Load products from database
        allProducts = SQLiteDatabase.loadProducts();
        productComboBox = new JComboBox<>(allProducts.toArray(new Product[0]));
        productComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Product) {
                    Product p = (Product) value;
                    setText(p.getName() + " - ₹" + p.getPrice() + " - Qty: " + p.getQuantity());
                }
                return this;
            }
        });
        
        // When product is selected, populate the fields
        productComboBox.addActionListener(e -> populateFields());
        mainPanel.add(productComboBox);
        
        // Product details fields
        mainPanel.add(new JLabel("Product Name:"));
        nameField = new JTextField();
        mainPanel.add(nameField);
        
        mainPanel.add(new JLabel("Price:"));
        priceField = new JTextField();
        mainPanel.add(priceField);
        
        mainPanel.add(new JLabel("Quantity:"));
        quantityField = new JTextField();
        mainPanel.add(quantityField);
        
        // Buttons
        updateBtn = new JButton("Update");
        cancelBtn = new JButton("Cancel");
        
        updateBtn.addActionListener(e -> updateProduct());
        cancelBtn.addActionListener(e -> dispose());
        
        mainPanel.add(updateBtn);
        mainPanel.add(cancelBtn);
        
        add(mainPanel);
        
        // Populate fields with first product initially
        if (!allProducts.isEmpty()) {
            populateFields();
        }
    }
    
    private void populateFields() {
        Product selectedProduct = (Product) productComboBox.getSelectedItem();
        if (selectedProduct != null) {
            nameField.setText(selectedProduct.getName());
            priceField.setText(String.valueOf(selectedProduct.getPrice()));
            quantityField.setText(String.valueOf(selectedProduct.getQuantity()));
        }
    }
    
    private void updateProduct() {
        try {
            Product selectedProduct = (Product) productComboBox.getSelectedItem();
            if (selectedProduct == null) {
                JOptionPane.showMessageDialog(this, "Please select a product to update!");
                return;
            }
            
            String newName = nameField.getText().trim();
            double newPrice = Double.parseDouble(priceField.getText().trim());
            int newQuantity = Integer.parseInt(quantityField.getText().trim());
            
            if (newName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter product name!");
                return;
            }
            
            if (newPrice < 0 || newQuantity < 0) {
                JOptionPane.showMessageDialog(this, "Price and quantity cannot be negative!");
                return;
            }
            
            // Update the product in database
            boolean success = SQLiteDatabase.updateProduct(selectedProduct.getName(), newName, newPrice, newQuantity);
            
            if (success) {
                JOptionPane.showMessageDialog(this, "Product updated successfully!");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update product!");
            }
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers for price and quantity!");
        }
    }
}