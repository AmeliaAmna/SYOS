package syos.inventory;

public class LowStockLogger implements StockObserver {
    @Override
    public void onLowStock(String itemName, int currentQty) {
        System.out.println("\n[⚠ ALERT] LOW STOCK WARNING: " + itemName + " is down to " + currentQty + " units!");
    }
}