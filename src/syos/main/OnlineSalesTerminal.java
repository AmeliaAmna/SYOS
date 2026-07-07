package syos.main;

import java.util.Scanner;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;
import syos.model.User;
import syos.model.Item;
import syos.model.BillItem; 
import syos.data.ItemDAO;
import syos.data.SaleDAO; 
import syos.data.UserDAO;

public class OnlineSalesTerminal {

    // Simulating a User Database 
    private static Map<String, User> registeredUsers = new HashMap<>();
    // Simulating "Web Inventory" 
    private static Map<String, Integer> webInventory = new HashMap<>();
    
    private Scanner scanner; 
    private User currentUser;

    public OnlineSalesTerminal(Scanner scanner) {
        this.scanner = scanner; 
        
        if (registeredUsers.isEmpty()) {
            registeredUsers.put("admin", new User("admin", "123"));
            registeredUsers.put("ame", new User("ame", "123")); 
            
            webInventory.put("S01", 100);
            webInventory.put("M01", 50);
            webInventory.put("R01", 100);
            webInventory.put("C01", 50);
        }
    }

    public void start() {
        while (true) {
            System.out.println("\n=== ONLINE SALES PORTAL ===");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("0. Back to Main Menu");
            System.out.print("Select option: ");

            if (scanner.hasNextInt()) {
                int choice = scanner.nextInt();

                if (choice == 0) return; 
                if (choice == 1) login();
                if (choice == 2) register();
            } else {
                scanner.next(); 
            }
        }
    }

//    private void register() {
//        System.out.print("Enter New Username: ");
//        String user = scanner.next();
//        System.out.print("Enter New Password: ");
//        String pass = scanner.next();
//        
//        registeredUsers.put(user, new User(user, pass));
//        System.out.println(">> Registration Successful! Please Login.");
//    }remove
    
    private void register() {
        System.out.print("Enter New Username: ");
        String user = scanner.next();
        System.out.print("Enter New Password: ");
        String pass = scanner.next();
        
        UserDAO userDao = new UserDAO();
        if (userDao.registerUser(user, pass)) {
            System.out.println(">> Registration Successful! Please Login.");
        } else {
            System.out.println(">> Registration Failed.");
        }
    }



//    private void login() {
//        System.out.print("Username: ");
//        String user = scanner.next();
//        System.out.print("Password: ");
//        String pass = scanner.next();
//
//        if (registeredUsers.containsKey(user) && registeredUsers.get(user).checkPassword(pass)) {
//            this.currentUser = registeredUsers.get(user);
//            System.out.println(">> Login Successful!");
//            showShoppingCart();
//        } else {
//            System.out.println(">> Error: Invalid Credentials!");
//        }
//    }remove
    
    private void login() {
        System.out.print("Username: ");
        String user = scanner.next();
        System.out.print("Password: ");
        String pass = scanner.next();

        UserDAO userDao = new UserDAO();
        if (userDao.loginUser(user, pass)) {
            this.currentUser = new User(user, pass);
            System.out.println(">> Login Successful!");
            showShoppingCart();
        } else {
            System.out.println(">> Error: Invalid Credentials!");
        }
    }


    private void showShoppingCart() {
        boolean browsing = true;
        
        List<BillItem> cartItems = new ArrayList<>();

        while (browsing) {
            double cartTotal = 0;
            for(BillItem bi : cartItems) cartTotal += bi.getTotalPrice();

            // --- THE LIVE UI ---
            System.out.println("\n╔════════════════════════════════════════════════════════════╗");
            System.out.println("║               ONLINE SHOPPING CART                         ║");
            System.out.println("║      User: " + String.format("%-40s", currentUser.getUsername()) + "║");
            System.out.println("╠════════════════════════════════════════════════════════════╣");
            System.out.println("║  #   Item                      Qty      Price      Total   ║");
            System.out.println("║────────────────────────────────────────────────────────────║");
            
            if (cartItems.isEmpty()) {
                System.out.println("║  (Cart is empty)                                           ║");
            } else {
                int idx = 1;
                for (BillItem bi : cartItems) {
                    String name = bi.getItem().getName();
                    if (name.length() > 20) name = name.substring(0, 20);
                    
                    System.out.printf("║  %-3d %-25s %-4d %10.2f %10.2f   ║%n", 
                        idx++, name, bi.getQuantity(), bi.getItem().getPrice(), bi.getTotalPrice());
                }
            }

            System.out.println("╠════════════════════════════════════════════════════════════╣");
            System.out.printf("║  TOTAL:                                        %10.2f  ║%n", cartTotal);
            System.out.println("╚════════════════════════════════════════════════════════════╝");
            
            System.out.println("┌─────────────────────────────┐");
            System.out.println("│ 1. Add Item                 │");
            System.out.println("│ 2. Remove Item              │");
            System.out.println("│ 3. Browse Items             │");
            System.out.println("│ 4. Checkout                 │");
            System.out.println("│ 0. Logout                   │");
            System.out.println("└─────────────────────────────┘");
            System.out.print("Select: ");
            
            if (scanner.hasNextInt()) {
                int choice = scanner.nextInt();

                if (choice == 0) { currentUser = null; browsing = false; }
                
                else if (choice == 3) {
                    ItemDAO dao = new ItemDAO();
                    System.out.println("\n--- WEB INVENTORY ---");
                    for (Item i : dao.getAllItems()) {
                        int stock = webInventory.getOrDefault(i.getCode(), 0);
                        System.out.println(i.getCode() + " : " + i.getName() + " (" + i.getPrice() + ") [Web Stock: " + stock + "]");
                    }
                }
                
                else if (choice == 1) {
                    System.out.print("Enter Item Code: ");
                    String code = scanner.next();
                    
                    int available = webInventory.getOrDefault(code, 0);
                    
                    if (available > 0) {
                        ItemDAO dao = new ItemDAO();
                        Item item = dao.getItemFromDB(code);
                        if (!item.isNull()) { 
                            System.out.print("Enter Quantity: ");
                            if (scanner.hasNextInt()) {
                                int qty = scanner.nextInt();
                                
                                if (qty <= available) {
                                    cartItems.add(new BillItem(item, qty));
                                    System.out.println(">> Added " + qty + "x " + item.getName());
                                } else {
                                    System.out.println(">> Error: Only " + available + " units left in Web Warehouse.");
                                }
                            } else {
                                System.out.println(">> Invalid Quantity.");
                                scanner.next();
                            }
                            
                        } else {
                            System.out.println(">> Invalid Code");
                        }
                    } else {
                        System.out.println(">> Error: Out of Stock in Web Warehouse!");
                    }
                }
                
                else if (choice == 2) {
                    if (cartItems.isEmpty()) {
                        System.out.println(">> Cart is empty!");
                    } else {
                        System.out.print("Enter Line # to remove: ");
                        if (scanner.hasNextInt()) {
                            int removeIdx = scanner.nextInt();
                            if (removeIdx > 0 && removeIdx <= cartItems.size()) {
                                BillItem removed = cartItems.remove(removeIdx - 1);
                                System.out.println(">> Removed: " + removed.getItem().getName());
                            } else {
                                System.out.println(">> Invalid number.");
                            }
                        } else {
                            scanner.next(); 
                        }
                    }
                }
                
                else if (choice == 4) {
                    if (!cartItems.isEmpty()) {
                        System.out.println(">> Processing Online Payment...");
                        
                        syos.sales.Sale onlineSale = new syos.sales.Sale();
                        onlineSale.setTransactionType("ONLINE"); 
                        
                        for (BillItem bi : cartItems) {
                            String code = bi.getItem().getCode();
                            int current = webInventory.get(code);
                            
                            // Deduct from Web Inventory
                            webInventory.put(code, current - bi.getQuantity());
                            
                            onlineSale.addItem(bi);
                        }
                        
                        onlineSale.setPayment(onlineSale.getTotalAmount()); 
                        
                        // Save to Database 
                        SaleDAO dao = new SaleDAO();
                        dao.saveSaleToDB(onlineSale); 
                        SyosApplication.saleHistory.add(onlineSale); 
                        
                        System.out.println(">> Order Placed & Saved to Database!");
                        onlineSale.printReceipt();
                        
                        cartItems.clear(); 
                    } else {
                        System.out.println(">> Cart is empty!");
                    }
                }
            } else {
                scanner.next(); 
            }
        }
    }
}