package syos.tests;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import syos.inventory.InventoryService;
import syos.model.Item;
import syos.model.StockBatch;
import syos.data.DBConnection; // Needed for the fix
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.LocalDate;

public class InventoryTest {

    private void ensureItemInDB(String code, String name, double price) {
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return;
            String check = "SELECT count(*) FROM items WHERE code = ?";
            PreparedStatement psCheck = conn.prepareStatement(check);
            psCheck.setString(1, code);
            var rs = psCheck.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) return; 

            String sql = "INSERT INTO items (code, name, price) VALUES (?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, code);
            ps.setString(2, name);
            ps.setDouble(3, price);
            ps.executeUpdate();
        } catch (Exception e) {
            System.out.println(">> [TEST SETUP WARNING] " + e.getMessage());
        }
    }

    @Test
    public void testSingletonInstance() {
        InventoryService i1 = InventoryService.getInstance();
        InventoryService i2 = InventoryService.getInstance();
        assertSame(i1, i2, "InventoryService must be a Singleton");
    }


    @Test
    public void testStockReduction() {
        StockBatch batch = new StockBatch(new Item("X", "X", 10.0), 10, LocalDate.now());
        batch.reduceStock(3);
        assertEquals(7, batch.getQuantity());
    }

    @Test
    public void testStockDepletion() {
        ensureItemInDB("OUT", "Out Test Item", 10.0);
        
        InventoryService inv = InventoryService.getInstance();
        Item item = new Item("OUT", "Out Test", 10.0);
        StockBatch batch = new StockBatch(item, 1, LocalDate.now());
        inv.addStock(batch);
        
        batch.reduceStock(1);
        assertEquals(0, batch.getQuantity());
    }

    @Test
    public void testFindNonExistentItem() {
        InventoryService inv = InventoryService.getInstance();
        assertNull(inv.findBatchForSale("GHOST"), "Should return null for items that don't exist");
    }
}