package syos.tests;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import syos.model.BillItem;
import syos.model.Item;
import syos.model.StockBatch;
import syos.model.User;
import java.time.LocalDate;

public class ModelTest {

    // ITEM TESTS
    @Test
    public void testItemCreation() {
        Item item = new Item("T01", "Test", 10.0);
        assertEquals("T01", item.getCode());
        assertEquals("Test", item.getName());
        assertEquals(10.0, item.getPrice());
    }

    @Test
    public void testItemSetters() {
        Item item = new Item("T01", "Test", 10.0);
        item.setName("NewName");
        item.setPrice(20.0);
        assertEquals("NewName", item.getName());
        assertEquals(20.0, item.getPrice());
    }

    // BILL ITEM TESTS 
    @Test
    public void testBillItemTotal() {
        BillItem bi = new BillItem(new Item("X", "X", 100.0), 5);
        assertEquals(500.0, bi.getTotalPrice());
    }

    @Test
    public void testBillItemZeroQty() {
        BillItem bi = new BillItem(new Item("X", "X", 100.0), 0);
        assertEquals(0.0, bi.getTotalPrice());
    }

    @Test
    public void testBillItemNegativeQty() {
        BillItem bi = new BillItem(new Item("X", "X", 100.0), -1);
        assertEquals(-100.0, bi.getTotalPrice(), "Math should work even if logic forbids it");
    }

    // USER TESTS 
    @Test
    public void testUserPasswordSuccess() {
        User u = new User("admin", "123");
        assertTrue(u.checkPassword("123"));
    }

    @Test
    public void testUserPasswordFail() {
        User u = new User("admin", "123");
        assertFalse(u.checkPassword("wrong"));
    }

    @Test
    public void testUserPasswordCaseSensitive() {
        User u = new User("admin", "pass");
        assertFalse(u.checkPassword("PASS"));
    }

    // STOCK BATCH TESTS 
    @Test
    public void testStockBatchExpiry() {
        LocalDate date = LocalDate.of(2025, 1, 1);
        StockBatch batch = new StockBatch(new Item("A", "A", 1.0), 10, date);
        assertEquals(date, batch.getExpiryDate());
    }
}