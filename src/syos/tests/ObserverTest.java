package syos.tests;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import syos.inventory.InventoryService;
import syos.inventory.StockObserver;
import syos.model.Item;
import syos.model.StockBatch;
import syos.data.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.LocalDate;

public class ObserverTest {

    // Helper Spy Class This pretends to be the Logger so we can check if it got called
    class TestSpyObserver implements StockObserver {
        public boolean wasNotified = false;
        public String alertedItem = "";
        public int alertedQty = -1;

        @Override
        public void onLowStock(String itemName, int currentStock) {
            this.wasNotified = true;
            this.alertedItem = itemName;
            this.alertedQty = currentStock;
        }
    }


    private void ensureItemInDB(String code) {
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return;
            String sql = "INSERT IGNORE INTO items (code, name, price) VALUES (?, 'ObsItem', 10.0)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, code);
            ps.executeUpdate();
        } catch (Exception e) {
            
        }
    }

    @Test
    public void testObserver_Registration() {
        InventoryService inv = InventoryService.getInstance();
        TestSpyObserver spy = new TestSpyObserver();
        assertDoesNotThrow(() -> inv.addObserver(spy));
    }

    @Test
    public void testObserver_NotifiedOnLowStock() {
        // Setup
        String code = "OBS-LOW";
        ensureItemInDB(code);
        InventoryService inv = InventoryService.getInstance();
        TestSpyObserver spy = new TestSpyObserver();
        inv.addObserver(spy);
        
        //  Add Stock 
        Item item = new Item(code, "Observer Widget", 10.0);
        StockBatch batch = new StockBatch(item, 5, LocalDate.now().plusDays(10));
        
        try {
            inv.addStock(batch);
        } catch (Exception e) {

        }
        
        // Trigger Check
        inv.checkAndNotifyLowStock(code);
        
        // Verify
        assertTrue(spy.wasNotified, "Observer should be notified for low stock (5 items)");
        assertEquals(5, spy.alertedQty, "Observer should receive correct quantity");
    }

    @Test
    public void testObserver_SilentOnHighStock() {
        // Setup
        String code = "OBS-HIGH";
        ensureItemInDB(code);
        InventoryService inv = InventoryService.getInstance();
        TestSpyObserver spy = new TestSpyObserver();
        inv.addObserver(spy);
        
        // Add High Stock (50 items)
        Item item = new Item(code, "Observer Widget", 10.0);
        StockBatch batch = new StockBatch(item, 50, LocalDate.now().plusDays(10));
        
        try {
            inv.addStock(batch);
        } catch (Exception e) {
           
        }
        
        //  Trigger Check
        inv.checkAndNotifyLowStock(code);
        
        // 4. Verify
        assertFalse(spy.wasNotified, "Observer should NOT be notified for high stock (50 items)");
    }

    @Test
    public void testMultipleObservers() {
        String code = "OBS-MULTI";
        ensureItemInDB(code);
        InventoryService inv = InventoryService.getInstance();
        
        TestSpyObserver spy1 = new TestSpyObserver();
        TestSpyObserver spy2 = new TestSpyObserver();
        
        inv.addObserver(spy1);
        inv.addObserver(spy2);
        
        Item item = new Item(code, "Multi Widget", 10.0);
        try {
            inv.addStock(new StockBatch(item, 1, LocalDate.now()));
        } catch (Exception e) {}
        
        inv.checkAndNotifyLowStock(code);
        
        assertTrue(spy1.wasNotified, "Spy 1 should be notified");
        assertTrue(spy2.wasNotified, "Spy 2 should be notified");
    }
    
    @Test
    public void testNotificationContent() {
        String code = "OBS-NAME";
        ensureItemInDB(code);
        InventoryService inv = InventoryService.getInstance();
        TestSpyObserver spy = new TestSpyObserver();
        inv.addObserver(spy);
        
        Item item = new Item(code, "Critical Widget", 10.0);
        try {
            inv.addStock(new StockBatch(item, 2, LocalDate.now()));
        } catch (Exception e) {}
        
        inv.checkAndNotifyLowStock(code);
        

        assertTrue(spy.wasNotified);
    }
}