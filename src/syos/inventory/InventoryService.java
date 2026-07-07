package syos.inventory;

import syos.model.StockBatch;
import syos.model.Item;
import syos.data.DBConnection;
import syos.data.ItemDAO;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class InventoryService {

    private static InventoryService instance;
    
    private List<StockBatch> shelves = new ArrayList<>(); 
    
    // List of Observers 
    private List<StockObserver> observers = new ArrayList<>();

    private InventoryService() {
        observers.add(new LowStockLogger());
    }

    public static synchronized InventoryService getInstance() {
        if (instance == null) {
            instance = new InventoryService();
        }
        return instance;
    }

    public void addObserver(StockObserver o) {
        if (observers == null) observers = new ArrayList<>();
        observers.add(o);
    }

    // LOAD STOCK FROM DATABASE 
    public void loadStockFromDB() {
        shelves.clear(); 
        Connection conn = DBConnection.getConnection();
        ItemDAO itemDAO = new ItemDAO(); 
        
        if (conn != null) {
            try {
                System.out.println(">> [DB] Loading Inventory from 'stock_batches'...");
                String query = "SELECT * FROM stock_batches WHERE quantity > 0";
                PreparedStatement stmt = conn.prepareStatement(query);
                ResultSet rs = stmt.executeQuery();
                
                while (rs.next()) {
                	int batchId = rs.getInt("batch_id");
                    String code = rs.getString("item_code");
                    int qty = rs.getInt("quantity");
                    Date exp = rs.getDate("expiry_date");
                    Timestamp received = rs.getTimestamp("received_date");

                    Item item = itemDAO.getItemFromDB(code);
                    
                    if (!item.isNull()) {
                        StockBatch batch = new StockBatch(item, qty, exp.toLocalDate());
                        batch.setBatchId(batchId);
                        if (received != null) {
                            batch.setPurchaseDate(received.toLocalDateTime().toLocalDate());
                        }
                        shelves.add(batch);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    //  ADD STOCK 
    public void addStock(StockBatch batch) {
        shelves.add(batch);
        
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            try {
                String query = "INSERT INTO stock_batches (item_code, quantity, expiry_date) VALUES (?, ?, ?)";
//                PreparedStatement stmt = conn.prepareStatement(query); Remove 
                PreparedStatement stmt = conn.prepareStatement(query, java.sql.Statement.RETURN_GENERATED_KEYS);
                stmt.setString(1, batch.getItem().getCode());
                stmt.setInt(2, batch.getQuantity());
                stmt.setDate(3, java.sql.Date.valueOf(batch.getExpiryDate()));
                stmt.executeUpdate();
                
                ResultSet keys = stmt.getGeneratedKeys();
                if (keys.next()) {
                    batch.setBatchId(keys.getInt(1));
                }
                
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // FEFO
    public StockBatch findBatchForSale(String itemCode) {
        List<StockBatch> availableBatches = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (StockBatch batch : shelves) {
            if (batch.getItem().getCode().equals(itemCode) 
                && batch.getQuantity() > 0
                && !batch.getExpiryDate().isBefore(today)) { 
                availableBatches.add(batch);
            }
        }

        if (availableBatches.isEmpty()) return null;
        availableBatches.sort(Comparator.comparing(StockBatch::getExpiryDate));
        return availableBatches.get(0);
    }
    
    // GET TOTAL STOCK
    public int getTotalStock(String itemCode) {
        int total = 0;
        LocalDate today = LocalDate.now();
        
        for (StockBatch batch : shelves) {
            if (batch.getItem().getCode().equals(itemCode) 
                && batch.getQuantity() > 0
                
                && !batch.getExpiryDate().isBefore(today)) {
                total += batch.getQuantity();
            }
        }
        return total;
    }
    
    // REDUCE STOCK FEFO 
    public boolean reduceStockFEFO(String itemCode, int qty) {
        List<StockBatch> availableBatches = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (StockBatch batch : shelves) {
            if (batch.getItem().getCode().equals(itemCode) 
                && batch.getQuantity() > 0
                && !batch.getExpiryDate().isBefore(today)) {
                availableBatches.add(batch);
            }
        }

        // Sort by expiry Date (Oldest First)
        availableBatches.sort(Comparator.comparing(StockBatch::getExpiryDate));

        Connection conn = DBConnection.getConnection();
        int remaining = qty;
        
        for (StockBatch batch : availableBatches) {
            if (remaining <= 0) break;
            
            int take = Math.min(batch.getQuantity(), remaining);
            batch.reduceStock(take); 
            remaining -= take;

            if (conn != null) {
                try {
                	// Use batch_id for exact targeting instead of item_code + expiry_date
                    String sql = "UPDATE stock_batches SET quantity = ? WHERE batch_id = ?";
                    PreparedStatement stmt = conn.prepareStatement(sql);
                    stmt.setInt(1, batch.getQuantity());
//                    stmt.setString(2, itemCode);
//                    stmt.setDate(3, java.sql.Date.valueOf(batch.getExpiryDate()));
                    stmt.setInt(2, batch.getBatchId());
                    stmt.executeUpdate();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        
        //Checking stock
        checkAndNotifyLowStock(itemCode);
        return remaining == 0; 
    }

    public void checkAndNotifyLowStock(String itemCode) {
        int totalStock = getTotalStock(itemCode);
        String itemName = "";
        
        for (StockBatch b : shelves) {
            if (b.getItem().getCode().equals(itemCode)) {
                itemName = b.getItem().getName();
                break;
            }
        }
        
        //Warn if stock drops below 10
        if (totalStock < 10) {
            notifyObservers(itemName, totalStock);
        }
    }
    
    private void notifyObservers(String item, int qty) {
        if (observers != null) {
            for (StockObserver obs : observers) {
                obs.onLowStock(item, qty);
            }
        }
    }

    public List<StockBatch> getAllBatches() {
        return shelves;
    }
}