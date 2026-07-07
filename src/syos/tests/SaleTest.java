package syos.tests;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import syos.model.BillItem;
import syos.model.Item;
import syos.sales.Sale;

public class SaleTest {

    @Test
    public void testEmptySaleTotal() {
        Sale sale = new Sale();
        assertEquals(0.0, sale.getTotalAmount());
    }

    @Test
    public void testAddSingleItem() {
        Sale sale = new Sale();
        sale.addItem(new BillItem(new Item("A", "A", 50.0), 1));
        assertEquals(50.0, sale.getTotalAmount());
    }

    @Test
    public void testAddMultipleItems() {
        Sale sale = new Sale();
        sale.addItem(new BillItem(new Item("A", "A", 10.0), 2)); // 20
        sale.addItem(new BillItem(new Item("B", "B", 30.0), 1)); // 30
        assertEquals(50.0, sale.getTotalAmount());
    }

    @Test
    public void testRemoveItemFirst() {
        Sale sale = new Sale();
        sale.addItem(new BillItem(new Item("A", "A", 10.0), 1));
        sale.addItem(new BillItem(new Item("B", "B", 20.0), 1));
        sale.removeItem(0);
        assertEquals(20.0, sale.getTotalAmount());
    }

    @Test
    public void testRemoveItemLast() {
        Sale sale = new Sale();
        sale.addItem(new BillItem(new Item("A", "A", 10.0), 1));
        sale.addItem(new BillItem(new Item("B", "B", 20.0), 1));
        sale.removeItem(1);
        assertEquals(10.0, sale.getTotalAmount());
    }

    @Test
    public void testRemoveInvalidIndex() {
        Sale sale = new Sale();
        sale.addItem(new BillItem(new Item("A", "A", 10.0), 1));
        sale.removeItem(99); // Should not crash
        assertEquals(10.0, sale.getTotalAmount());
    }

    @Test
    public void testRemoveNegativeIndex() {
        Sale sale = new Sale();
        sale.addItem(new BillItem(new Item("A", "A", 10.0), 1));
        sale.removeItem(-1); // Should not crash
        assertEquals(10.0, sale.getTotalAmount());
    }

    @Test
    public void testDiscountPartial() {
        Sale sale = new Sale();
        sale.addItem(new BillItem(new Item("A", "A", 100.0), 1));
        sale.setDiscount(20.0);
        assertEquals(80.0, sale.getTotalAmount());
    }

    @Test
    public void testDiscountFull() {
        Sale sale = new Sale();
        sale.addItem(new BillItem(new Item("A", "A", 100.0), 1));
        sale.setDiscount(100.0);
        assertEquals(0.0, sale.getTotalAmount());
    }

    @Test
    public void testDiscountOver() {
        Sale sale = new Sale();
        sale.addItem(new BillItem(new Item("A", "A", 100.0), 1));
        sale.setDiscount(150.0);
        assertEquals(-50.0, sale.getTotalAmount(), "System allows negative total (Store credit scenario)");
    }
}