package syos.sales;

public class CashPaymentStrategy implements PaymentStrategy {
    
    @Override
    public boolean pay(double amount) {
        System.out.println(">> Processing Cash Payment of: " + amount);
        System.out.println(">> Payment Verified.");
        return true;
    }
}