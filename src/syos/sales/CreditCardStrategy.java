package syos.sales;

public class CreditCardStrategy implements PaymentStrategy {
    
    private String cardNumber;

    public CreditCardStrategy(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    @Override
    public boolean pay(double amount) {
        System.out.println(">> Connecting to Bank for Card: " + cardNumber);
        System.out.println(">> Authorized Payment of: " + amount);
        return true;
    }
}