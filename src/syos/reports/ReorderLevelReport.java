package syos.reports;
import syos.data.ItemDAO;
import syos.inventory.InventoryService;
import syos.model.Item;
import syos.model.StockBatch;
import java.util.List;

public class ReorderLevelReport implements SyosReport {
    public void generate() {
        System.out.println("\n--- REORDER LEVEL REPORT (< 50) ---");
        InventoryService inv = InventoryService.getInstance();
        ItemDAO dao = new ItemDAO();
        List<Item> allItems = dao.getAllItems(); 

        for (Item item : allItems) {
            int totalQty = 0;
            // Uses your Inventory helper to count total stock
            for (StockBatch b : inv.getAllBatches()) {
                if (b.getItem().getCode().equals(item.getCode())) {
                    totalQty += b.getQuantity();
                }
            }
            if (totalQty < 50) {
                System.out.printf("WARNING: %-20s (Code: %s) - Current Stock: %d\n", item.getName(), item.getCode(), totalQty);
            }
        }
    }
}