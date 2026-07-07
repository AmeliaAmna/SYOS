package syos.tests;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import syos.sales.BillingService;
import syos.sales.Sale;
import syos.model.BillItem;
import syos.model.Item;
import syos.sales.CashPaymentStrategy;

public class PaymentTest {

    @Test
    public void testExactPayment() {
        BillingService bs = new BillingService();
        Sale s = new Sale();
        s.addItem(new BillItem(new Item("A", "A", 100.0), 1));
        boolean result = bs.processPayment(s, 100.0, new CashPaymentStrategy());
        assertTrue(result);
        assertEquals(0.0, s.getChange());
    }

    @Test
    public void testOverPayment() {
        BillingService bs = new BillingService();
        Sale s = new Sale();
        s.addItem(new BillItem(new Item("A", "A", 80.0), 1));
        bs.processPayment(s, 100.0, new CashPaymentStrategy());
        assertEquals(20.0, s.getChange(), 0.001);
    }

    @Test
    public void testUnderPayment() {
        BillingService bs = new BillingService();
        Sale s = new Sale();
        s.addItem(new BillItem(new Item("A", "A", 100.0), 1));
        boolean result = bs.processPayment(s, 50.0, new CashPaymentStrategy());
        assertFalse(result);
    }
    
    @Test
    public void testZeroPayment() {
        BillingService bs = new BillingService();
        Sale s = new Sale();
        s.addItem(new BillItem(new Item("A", "A", 100.0), 1));
        boolean result = bs.processPayment(s, 0.0, new CashPaymentStrategy());
        assertFalse(result);
    }
}