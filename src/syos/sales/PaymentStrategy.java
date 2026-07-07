package syos.sales;

public interface PaymentStrategy {
    boolean pay(double amount);
}