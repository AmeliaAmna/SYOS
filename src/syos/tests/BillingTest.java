package syos.tests;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import syos.sales.BillingService;
import syos.sales.CashPaymentStrategy;
import syos.sales.Sale;
import syos.model.BillItem;
import syos.model.Item;
import java.util.List;

public class BillingTest {

    // BASIC TOTALS
    @Test
    public void testCalculateTotal_Simple() {
        Sale sale = new Sale();
        sale.addItem(new BillItem(new Item("A", "Apple", 10.0), 2)); // 20.0
        assertEquals(20.0, sale.getTotalAmount(), 0.01);
    }

    @Test
    public void testCalculateTotal_MixedItems() {
        Sale sale = new Sale();
        sale.addItem(new BillItem(new Item("A", "Apple", 10.50), 2)); // 21.00
        sale.addItem(new BillItem(new Item("B", "Banana", 5.25), 4)); // 21.00
        assertEquals(42.0, sale.getTotalAmount(), 0.01);
    }

    @Test
    public void testCalculateTotal_EmptyCart() {
        Sale sale = new Sale();
        assertEquals(0.0, sale.getTotalAmount(), 0.01, "Empty cart should be 0.0");
    }

    // PAYMENT LOGIC 
    @Test
    public void testProcessPayment_ExactChange() {
        BillingService service = new BillingService();
        Sale sale = new Sale();
        sale.setPayment(50.0);
        sale.addItem(new BillItem(new Item("X", "X", 50.0), 1));
        
        boolean success = service.processPayment(sale, 50.0, new CashPaymentStrategy());
        assertTrue(success, "Exact change should pass");
    }

    
    @Test
    public void testProcessPayment_Underpayment() {
        BillingService service = new BillingService();
        Sale sale = new Sale();
        sale.addItem(new BillItem(new Item("X", "X", 100.0), 1));
        
        boolean success = service.processPayment(sale, 50.0, new CashPaymentStrategy());
        assertFalse(success, "Underpayment should fail");
    }

    @Test
    public void testProcessPayment_ZeroCash() {
        BillingService service = new BillingService();
        Sale sale = new Sale();
        sale.addItem(new BillItem(new Item("X", "X", 10.0), 1));
        
        boolean success = service.processPayment(sale, 0.0, new CashPaymentStrategy());
        assertFalse(success, "Zero cash should fail");
    }

    @Test
    public void testProcessPayment_NegativeCash() {
        BillingService service = new BillingService();
        Sale sale = new Sale();
        sale.addItem(new BillItem(new Item("X", "X", 10.0), 1));
        
        boolean success = service.processPayment(sale, -50.0, new CashPaymentStrategy());
        assertFalse(success, "Negative cash should fail");
    }


    @Test
    public void testLargeQuantityMath() {
        Sale sale = new Sale();
        sale.addItem(new BillItem(new Item("L", "Large", 10.0), 1000)); 
        assertEquals(10000.0, sale.getTotalAmount(), 0.01);
    }
    
}