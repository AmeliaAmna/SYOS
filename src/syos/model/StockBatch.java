package syos.model;

import java.time.LocalDate;

public class StockBatch {
	private int batchId;  
    private Item item;
    private int quantity;
    private LocalDate expiryDate;
    private LocalDate purchaseDate; 

    public StockBatch(Item item, int quantity, LocalDate expiryDate) {
        this.item = item;
        this.quantity = quantity;
        this.expiryDate = expiryDate;
        this.purchaseDate = LocalDate.now(); 
    }

//    public LocalDate getPurchaseDate() { 
//        return purchaseDate; 
//    }
//    
//    public void setPurchaseDate(LocalDate date) { 
//        this.purchaseDate = date; 
//    }Remove
    
    //Batch ID (for DB updates) 
    public int getBatchId() { return batchId; }
    public void setBatchId(int batchId) { this.batchId = batchId; }
    
    //Purchase Date ---
    public LocalDate getPurchaseDate() { return purchaseDate; }
    public void setPurchaseDate(LocalDate date) { this.purchaseDate = date; }

    public Item getItem() { return item; }
    
    public int getQuantity() { return quantity; }
    
    // Helper to reduce quantity
    public void reduceStock(int amount) {
        this.quantity -= amount;
    }
    
    // Sometimes needed if you want to set exact quantity
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public LocalDate getExpiryDate() { return expiryDate; }
}