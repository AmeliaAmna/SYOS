package syos.reports;

import syos.inventory.InventoryService;
import syos.model.StockBatch;
import java.util.List;

public class StockReport implements SyosReport {
    @Override
    public void generate() {
        System.out.println("\n--- CURRENT STOCK BATCH DETAILS ---");
        System.out.printf("%-10s %-20s %-10s %-15s\n", "CODE", "NAME", "QTY", "EXPIRY");
        System.out.println("------------------------------------------------------------");
        
        InventoryService inv = InventoryService.getInstance();
        List<StockBatch> batches = inv.getAllBatches(); 

        if (batches.isEmpty()) {
            System.out.println("(Inventory is empty)");
        } else {
            for (StockBatch b : batches) {
                if (b.getQuantity() > 0) {
                    System.out.printf("%-10s %-20s %-10d %-15s\n", 
                        b.getItem().getCode(), 
                        b.getItem().getName(), 
                        b.getQuantity(), 
                        b.getExpiryDate());
                }
            }
        }
    }
}