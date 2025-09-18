/*
Simple Console Billing System in Java
Single-file implementation: BillingSystem.java

Features:
- Product catalog (sample products pre-loaded)
- Add products to cart by product ID and quantity
- Remove items from cart
- View cart
- Checkout: calculates subtotal, tax, optional discount, grand total
- Generates a text invoice saved to ./invoices/invoice_<timestamp>.txt

How to compile & run:
1. Save as BillingSystem.java
2. Compile:    javac BillingSystem.java
3. Run:        java BillingSystem
*/

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

class Product {
    private final String id;
    private final String name;
    private double price;

    public Product(String id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    @Override
    public String toString() {
        return String.format("%s - %s : %.2f", id, name, price);
    }
}

class Catalog {
    private final Map<String, Product> products = new HashMap<>();

    public Catalog() {
        initializeSampleProducts();
    }

    private void initializeSampleProducts() {
        addProduct(new Product("P001", "Apple (1 kg)", 120.00));
        addProduct(new Product("P002", "Milk (1 L)", 55.00));
        addProduct(new Product("P003", "Bread (1 pc)", 30.00));
        addProduct(new Product("P004", "Eggs (12 pcs)", 90.00));
        addProduct(new Product("P005", "Rice (5 kg)", 420.00));
    }

    public void addProduct(Product p) {
        products.put(p.getId(), p);
    }

    public Product getProduct(String id) {
        return products.get(id);
    }

    public List<Product> listProducts() {
        return new ArrayList<>(products.values());
    }
}

class CartItem {
    private final Product product;
    private int quantity;

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int q) { this.quantity = q; }
    public double getTotal() { return product.getPrice() * quantity; }
}

class Cart {
    private final Map<String, CartItem> items = new HashMap<>();

    public void add(Product p, int qty) {
        if (qty <= 0) return;
        CartItem ci = items.get(p.getId());
        if (ci == null) items.put(p.getId(), new CartItem(p, qty));
        else ci.setQuantity(ci.getQuantity() + qty);
    }

    public void remove(String productId) {
        items.remove(productId);
    }

    public List<CartItem> listItems() {
        return new ArrayList<>(items.values());
    }

    public double subTotal() {
        return items.values().stream().mapToDouble(CartItem::getTotal).sum();
    }

    public boolean isEmpty() { return items.isEmpty(); }

    public void clear() { items.clear(); }
}

class Invoice {
    private final List<CartItem> items;
    private final double subTotal;
    private final double taxPercent;
    private final double discountPercent;
    private final LocalDateTime timestamp;

    public Invoice(List<CartItem> items, double subTotal, double taxPercent, double discountPercent) {
        this.items = items;
        this.subTotal = subTotal;
        this.taxPercent = taxPercent;
        this.discountPercent = discountPercent;
        this.timestamp = LocalDateTime.now();
    }

    public double getTaxAmount() { return subTotal * (taxPercent / 100.0); }
    public double getDiscountAmount() { return subTotal * (discountPercent / 100.0); }
    public double getGrandTotal() { return subTotal + getTaxAmount() - getDiscountAmount(); }

    public String render() {
        DecimalFormat df = new DecimalFormat("0.00");
        StringBuilder sb = new StringBuilder();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        sb.append("===== Simple Billing Invoice =====\n");
        sb.append("Date: ").append(timestamp.format(dtf)).append('\n');
        sb.append("-------------------------------\n");
        sb.append(String.format("%-6s %-20s %5s %10s\n", "ID", "Name", "Qty", "Total"));
        sb.append("-------------------------------\n");
        for (CartItem ci : items) {
            sb.append(String.format("%-6s %-20s %5d %10s\n",
                    ci.getProduct().getId(), ci.getProduct().getName(), ci.getQuantity(), df.format(ci.getTotal())));
        }
        sb.append("-------------------------------\n");
        sb.append(String.format("Subtotal: %s\n", df.format(subTotal)));
        sb.append(String.format("Tax (%.2f%%): %s\n", taxPercent, df.format(getTaxAmount())));
        sb.append(String.format("Discount (%.2f%%): -%s\n", discountPercent, df.format(getDiscountAmount())));
        sb.append(String.format("Grand Total: %s\n", df.format(getGrandTotal())));
        sb.append("===============================\n");
        return sb.toString();
    }

    public String filename() {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
        return "invoice_" + timestamp.format(dtf) + ".txt";
    }
}

public class BillingSystem {
    private static final Scanner scanner = new Scanner(System.in);
    private static final Catalog catalog = new Catalog();
    private static final Cart cart = new Cart();
    private static final double DEFAULT_TAX_PERCENT = 5.0; // e.g., 5%

    public static void main(String[] args) {
        System.out.println("Welcome to Simple Java Billing System");
        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> listProducts();
                case "2" -> addToCart();
                case "3" -> removeFromCart();
                case "4" -> viewCart();
                case "5" -> checkout();
                case "0" -> {
                    running = false;
                    System.out.println("Exiting. Goodbye!");
                }
                default -> System.out.println("Unknown option. Try again.");
            }
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("1. List Products");
        System.out.println("2. Add Product to Cart");
        System.out.println("3. Remove Product from Cart");
        System.out.println("4. View Cart");
        System.out.println("5. Checkout");
        System.out.println("0. Exit");
        System.out.print("Enter choice: ");
    }

    private static void listProducts() {
        System.out.println("Available products:");
        for (Product p : catalog.listProducts()) {
            System.out.println(p);
        }
    }

    private static void addToCart() {
        System.out.print("Enter product ID: ");
        String id = scanner.nextLine().trim();
        Product p = catalog.getProduct(id);
        if (p == null) {
            System.out.println("Product not found.");
            return;
        }
        System.out.print("Enter quantity: ");
        try {
            int q = Integer.parseInt(scanner.nextLine().trim());
            if (q <= 0) { System.out.println("Quantity must be positive."); return; }
            cart.add(p, q);
            System.out.println("Added to cart: " + p.getName() + " x" + q);
        } catch (NumberFormatException e) {
            System.out.println("Invalid number.");
        }
    }

    private static void removeFromCart() {
        System.out.print("Enter product ID to remove from cart: ");
        String id = scanner.nextLine().trim();
        cart.remove(id);
        System.out.println("Removed (if present) product id " + id + " from cart.");
    }

    private static void viewCart() {
        if (cart.isEmpty()) { System.out.println("Cart is empty."); return; }
        System.out.println("Current cart:");
        DecimalFormat df = new DecimalFormat("0.00");
        for (CartItem ci : cart.listItems()) {
            System.out.printf("%s - %s x%d = %s\n", ci.getProduct().getId(), ci.getProduct().getName(), ci.getQuantity(), df.format(ci.getTotal()));
        }
        System.out.println("Subtotal: " + df.format(cart.subTotal()));
    }

    private static void checkout() {
        if (cart.isEmpty()) { System.out.println("Cart is empty."); return; }
        System.out.print("Enter tax percent (default " + DEFAULT_TAX_PERCENT + "): ");
        double tax = DEFAULT_TAX_PERCENT;
        String taxStr = scanner.nextLine().trim();
        if (!taxStr.isEmpty()) {
            try { tax = Double.parseDouble(taxStr); }
            catch (NumberFormatException e) { System.out.println("Invalid tax, using default."); }
        }
        System.out.print("Enter discount percent (0 for none): ");
        double discount = 0.0;
        String disStr = scanner.nextLine().trim();
        if (!disStr.isEmpty()) {
            try { discount = Double.parseDouble(disStr); }
            catch (NumberFormatException e) { System.out.println("Invalid discount, using 0."); }
        }

        Invoice invoice = new Invoice(cart.listItems(), cart.subTotal(), tax, discount);
        System.out.println();
        System.out.println(invoice.render());

        System.out.print("Save invoice to file? (y/n): ");
        String save = scanner.nextLine().trim().toLowerCase();
        if (save.equals("y") || save.equals("yes")) saveInvoiceToFile(invoice);

        cart.clear();
        System.out.println("Checkout complete. Cart cleared.");
    }

    private static void saveInvoiceToFile(Invoice invoice) {
        try {
            File dir = new File("invoices");
            if (!dir.exists()) dir.mkdirs();
            File f = new File(dir, invoice.filename());
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(f))) {
                bw.write(invoice.render());
            }
            System.out.println("Invoice saved to " + f.getAbsolutePath());
        } catch (IOException e) {
            System.out.println("Failed to save invoice: " + e.getMessage());
        }
    }
}
