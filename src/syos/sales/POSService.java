package syos.sales;

import syos.model.BillItem;
import syos.model.Item;
import syos.model.StockBatch;
import syos.inventory.InventoryService;
import syos.data.ItemDAO;
import syos.data.SaleDAO;
import syos.main.SyosApplication; // Needed to access saleHistory
import java.time.LocalDate;
import java.util.Scanner;
import java.util.List;

public class POSService {

    private Scanner scanner;
    private InventoryService inventory;
    private BillingService billing;
    private ItemDAO itemDao;

    public POSService(Scanner scanner) {
        this.scanner = scanner;
        this.inventory = InventoryService.getInstance();
        this.billing = new BillingService();
        this.itemDao = new ItemDAO();
    }

    public void startNewBill() {
        Sale currentSale = new Sale();
        currentSale.setTransactionType("COUNTER");
        boolean billingLoop = true;

        while (billingLoop) {
            System.out.println("\n╔════════════════════════════════════════════════════════════╗");
            System.out.println("║                    CURRENT BILL                            ║");
            System.out.println("║      Date: " + LocalDate.now() + "                              ║");
            System.out.println("╠════════════════════════════════════════════════════════════╣");

            List<BillItem> items = currentSale.getItems();
            if (items.isEmpty()) {
                System.out.println("║  (No items added yet)                                      ║");
            } else {
                int idx = 1;
                for (BillItem bi : items) {
                    String name = bi.getItem().getName();
                    if (name.length() > 20) name = name.substring(0, 20);
                    System.out.printf("║  %-3d %-25s %-4d %10.2f %10.2f   ║%n",
                            idx++, name, bi.getQuantity(), bi.getItem().getPrice(), bi.getTotalPrice());
                }
            }
            System.out.println("╚════════════════════════════════════════════════════════════╝");
            System.out.println("Total: " + currentSale.getTotalAmount());
            System.out.println("1.Add  2.Remove  3.Discount  4.Checkout  0.Cancel");
            System.out.print("Action: ");

            if (scanner.hasNextInt()) {
                int action = scanner.nextInt();

                // ADD ITEM 
                if (action == 1) {
                    System.out.print("Item Code: ");
                    String code = scanner.next();
                    System.out.print("Qty: ");
                    int qty = scanner.nextInt();

                    Item dbItem = itemDao.getItemFromDB(code);

                    if (!dbItem.isNull()) {
                        int totalAvailable = inventory.getTotalStock(code);

                        if (totalAvailable >= qty) {
                            inventory.reduceStockFEFO(code, qty);

                            if (dbItem.getDiscountPercentage() > 0) {
                                System.out.println(">> [PROMO] Applied Database Discount: " + dbItem.getDiscountPercentage() + "%");
                            }

                            currentSale.addItem(new BillItem(dbItem, qty));
                        } else {
                            System.out.println(">> Error: Out of Stock! Only " + totalAvailable + " available.");
                        }
                    } else {
                        System.out.println(">> Error: Item Not Found in DB!");
                    }
                }
                // REMOVE ITEM 
                else if (action == 2) {
                    System.out.print("Line #: ");
                    currentSale.removeItem(scanner.nextInt() - 1);
                }
                //  DISCOUNT
                else if (action == 3) {
                    System.out.print("Discount Amount: ");
                    currentSale.setDiscount(scanner.nextDouble());
                }
                // CHECKOUT
                else if (action == 4) {
                    if (!items.isEmpty()) {
                        System.out.print("Cash Tendered: ");
                        double cash = scanner.nextDouble();
                        if (billing.processPayment(currentSale, cash, new CashPaymentStrategy())) {
                            
                            new SaleDAO().saveSaleToDB(currentSale);
                            SyosApplication.saleHistory.add(currentSale); 
                            currentSale.printReceipt();
                            
                            billingLoop = false;
                        }
                    } else {
                        System.out.println(">> Cart is empty!");
                    }
                }
                // CANCEL
                else if (action == 0) {
                    billingLoop = false;
                }
            } else {
                scanner.next(); 
            }
        }
    }
}