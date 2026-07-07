package syos.sales;

public class BillingService {

    public boolean processPayment(Sale sale, double amountGiven, PaymentStrategy strategy) {
        
        // Check if amount is correct
        if (amountGiven >= sale.getTotalAmount()) {
            
            // USE THE STRATEGY to pay
            if (strategy.pay(sale.getTotalAmount())) {
                sale.setPayment(amountGiven);
                return true;
            }
        }
        
        System.out.println("!!! ERROR: Insufficient Funds or Payment Failed !!!");
        return false;
    }
}