package syos.main;

import syos.facade.SyosFacade;
import syos.model.Item;
import syos.model.StockBatch;
import syos.inventory.InventoryService;
import syos.sales.POSService; 
import syos.sales.Sale;
import syos.data.ItemDAO;
import java.time.LocalDate;
import java.util.Scanner;
import java.util.List;
import java.util.ArrayList;

public class SyosApplication {
    
    public static List<Sale> saleHistory = new ArrayList<>();

    public static void main(String[] args) {
        
        
        SyosFacade facade = new SyosFacade();
        Scanner scanner = facade.getScanner();
        InventoryService inventory = InventoryService.getInstance();
        
        
        POSService posService = new POSService(scanner);

        // getting items from DB
        ItemDAO itemDao = new ItemDAO();
        inventory.loadStockFromDB();
        
        List<Item> databaseItems = itemDao.getAllItems(); 
        if (databaseItems.isEmpty()) {
            System.out.println(">> WARNING: DB Empty! Add items to MySQL.");
        } else {
//            System.out.println(">> [SYSTEM] Loading " + databaseItems.size() + " items...");
//            for (Item dbItem : databaseItems) {
//                
//                inventory.addStock(new StockBatch(dbItem, 50, LocalDate.of(2028, 1, 1)));
//            }remove
        	System.out.println(">> [SYSTEM] Loaded " + databaseItems.size() + " items from database.");
        }

        // MAIN MENU 
        while (true) {
            System.out.println("\n╔═══════════════════════════════════════════╗");
            System.out.println("║    SYOS - SYNEX OUTLET STORE SYSTEM       ║");
            System.out.println("╠═══════════════════════════════════════════╣");
            System.out.println("║  1. Point of Sale (New Bill)              ║");
            System.out.println("║  2. Generate Reports                      ║");
            System.out.println("║  3. View All Items (Database)             ║");
            System.out.println("║  4. Online Sales                          ║");
            System.out.println("║  5. Admin: Restock Inventory              ║");
            System.out.println("║  0. Exit System                           ║");
            System.out.println("╚═══════════════════════════════════════════╝");
            System.out.print(">> Select Option: ");
            
            if (scanner.hasNextInt()) {
                int choice = scanner.nextInt();

                if (choice == 0) {
                    System.out.println("System Shutting Down...");
                    break;
                }
                
                // POS 
                else if (choice == 1) {
                    posService.startNewBill(); 
                }
                
                // REPORTS 
                else if (choice == 2) facade.handleReports();

                // VIEW items
                else if (choice == 3) {
                    System.out.println("\n--- DATABASE ITEMS ---");
                    for (Item i : itemDao.getAllItems()) {
                        System.out.println(i.getCode() + ": " + i.getName() + " - " + i.getPrice());
                    }
                }

                // --- OPTION 4: ONLINE SALES ---
                else if (choice == 4) facade.handleOnlineSales();

                // ADMIN RESTOCK 
                else if (choice == 5) {
                    System.out.println("\n--- RESTOCK INVENTORY ---");
                    System.out.print("Item Code: ");
                    String code = scanner.next();
                    Item i = itemDao.getItemFromDB(code);
                    
                    if (!i.isNull()) {
                        System.out.print("Qty to Add: "); 
                        
                        // Check if input is a number
                        if (scanner.hasNextInt()) {
                            int q = scanner.nextInt();
                            
                            System.out.print("Expiry (YYYY-MM-DD): ");
                            String dateStr = scanner.next();
                            
                            // Try-Catch to prevent crash on bad date format
                            try {
                                LocalDate expiryDate = LocalDate.parse(dateStr);
                                inventory.addStock(new StockBatch(i, q, expiryDate));
                                System.out.println(">> Success! Added " + q + " " + i.getName() + " expiring on " + expiryDate);
                            } catch (Exception e) {
                                System.out.println(">> Error: Invalid Date Format! Please use YYYY-MM-DD.");
                            }
                            
                        } else {
                            System.out.println(">> Error: Quantity must be a number!");
                            scanner.next(); 
                        }

                    } else {
                        System.out.println(">> Error: Code not found in DB.");
                    }
                }
            } else {
                scanner.next(); 
            }
        }
    }
}