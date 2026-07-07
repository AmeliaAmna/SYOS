package syos.tests;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import syos.model.*;
import java.time.LocalDate;

public class BulkValidationTest {


    // ITEM MODEL TESTS
    @Test public void testItemCode() { assertEquals("A", new Item("A", "N", 1.0).getCode()); }
    @Test public void testItemName() { assertEquals("N", new Item("A", "N", 1.0).getName()); }
    @Test public void testItemPrice() { assertEquals(1.0, new Item("A", "N", 1.0).getPrice()); }
//    @Test public void testItemSetCode() { Item i = new Item(""," ",0); i.setCode("B"); assertEquals("B", i.getCode()); }
    @Test public void testItemSetName() { Item i = new Item(""," ",0); i.setName("M"); assertEquals("M", i.getName()); }
    @Test public void testItemSetPrice() { Item i = new Item(""," ",0); i.setPrice(99.0); assertEquals(99.0, i.getPrice()); }
    
    @Test public void testItemNegativePrice() { Item i = new Item("A", "N", -10.0); assertEquals(-10.0, i.getPrice(), "Should allow neg price for returns"); }
    @Test public void testItemZeroPrice() { Item i = new Item("A", "N", 0.0); assertEquals(0.0, i.getPrice()); }
    @Test public void testItemNullCode() { Item i = new Item(null, "N", 1.0); assertNull(i.getCode()); }
    @Test public void testItemNullName() { Item i = new Item("A", null, 1.0); assertNull(i.getName()); }
    @Test public void testItemEmptyCode() { Item i = new Item("", "N", 1.0); assertEquals("", i.getCode()); }
    @Test public void testItemEmptyName() { Item i = new Item("A", "", 1.0); assertEquals("", i.getName()); }
    @Test public void testItemMaxDoublePrice() { Item i = new Item("A", "N", Double.MAX_VALUE); assertEquals(Double.MAX_VALUE, i.getPrice()); }
    @Test public void testItemMinDoublePrice() { Item i = new Item("A", "N", Double.MIN_VALUE); assertEquals(Double.MIN_VALUE, i.getPrice()); }
    @Test public void testItemToString() { Item i = new Item("A","B",1); assertNotNull(i.toString()); }


    // USER MODEL TESTS 
    @Test public void testUserUsername() { assertEquals("u", new User("u", "p").getUsername()); }
    @Test public void testUserPassword() { assertTrue(new User("u", "p").checkPassword("p")); }
    @Test public void testUserWrongPassword() { assertFalse(new User("u", "p").checkPassword("x")); }
    @Test public void testUserNullPassCheck() { assertFalse(new User("u", "p").checkPassword(null)); }
    @Test public void testUserEmptyPassCheck() { assertFalse(new User("u", "p").checkPassword("")); }
    @Test public void testUserCaseSensitive() { assertFalse(new User("u", "pass").checkPassword("PASS")); }
    @Test public void testUserSpacePassword() { assertTrue(new User("u", " ").checkPassword(" ")); }
//    @Test public void testUserSetUsername() { User u = new User("",""); u.setUsername("new"); assertEquals("new", u.getUsername()); }
//    @Test public void testUserSetPassword() { User u = new User("",""); u.setPassword("new"); assertTrue(u.checkPassword("new")); }
    @Test public void testUserToString() { assertNotNull(new User("a","b").toString()); }


    // STOCK BATCH TESTS 
    @Test public void testBatchQty() { assertEquals(10, new StockBatch(new Item("","",0), 10, LocalDate.now()).getQuantity()); }
    @Test public void testBatchDate() { assertNotNull(new StockBatch(new Item("","",0), 10, LocalDate.now()).getExpiryDate()); }
    @Test public void testBatchItem() { assertNotNull(new StockBatch(new Item("","",0), 10, LocalDate.now()).getItem()); }
    @Test public void testBatchReduce() { StockBatch b = new StockBatch(null, 10, null); b.reduceStock(1); assertEquals(9, b.getQuantity()); }
    @Test public void testBatchReduceZero() { StockBatch b = new StockBatch(null, 10, null); b.reduceStock(0); assertEquals(10, b.getQuantity()); }
    @Test public void testBatchReduceMax() { StockBatch b = new StockBatch(null, 10, null); b.reduceStock(10); assertEquals(0, b.getQuantity()); }
    @Test public void testBatchReduceOver() { StockBatch b = new StockBatch(null, 10, null); b.reduceStock(20); assertEquals(-10, b.getQuantity()); }
    @Test public void testBatchFutureDate() { LocalDate d = LocalDate.now().plusYears(1); assertEquals(d, new StockBatch(null,1,d).getExpiryDate()); }
    @Test public void testBatchPastDate() { LocalDate d = LocalDate.now().minusYears(1); assertEquals(d, new StockBatch(null,1,d).getExpiryDate()); }
//    @Test public void testBatchSetQty() { StockBatch b = new StockBatch(null, 0, null); b.setQuantity(50); assertEquals(50, b.getQuantity()); }


    // BILL ITEM TESTS 
    @Test public void testBillItemTotal() { assertEquals(20.0, new BillItem(new Item("","",10.0), 2).getTotalPrice()); }
    @Test public void testBillItemGetItem() { assertNotNull(new BillItem(new Item("","",10.0), 2).getItem()); }
    @Test public void testBillItemGetQty() { assertEquals(5, new BillItem(new Item("","",10.0), 5).getQuantity()); }
    @Test public void testBillItemZeroQty() { assertEquals(0.0, new BillItem(new Item("","",10.0), 0).getTotalPrice()); }
    @Test public void testBillItemNegQty() { assertEquals(-10.0, new BillItem(new Item("","",10.0), -1).getTotalPrice()); }
    @Test public void testBillItemHighQty() { assertEquals(10000.0, new BillItem(new Item("","",10.0), 1000).getTotalPrice()); }
//    @Test public void testBillItemSetQty() { BillItem b = new BillItem(null, 1); b.setQuantity(5); assertEquals(5, b.getQuantity()); }
//    @Test public void testBillItemSetItem() { BillItem b = new BillItem(null, 1); b.setItem(new Item("A","A",1)); assertNotNull(b.getItem()); }
    @Test public void testBillItemToString() { assertNotNull(new BillItem(new Item("A","A",1), 1).toString()); }
    @Test public void testBillItemConstructor() { BillItem b = new BillItem(null, 0); assertNull(b.getItem()); }
}