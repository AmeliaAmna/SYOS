package syos.inventory;

public interface StockObserver {
    void onLowStock(String itemName, int currentQty);
}