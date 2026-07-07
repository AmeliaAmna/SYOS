package syos.model;

public class BillItem {
    private Item item;
    private int quantity;

    public BillItem(Item item, int quantity) {
        this.item = item;
        this.quantity = quantity;
    }

    public double getTotalPrice() {
//        return item.getPrice() * quantity;remove
        double discount = item.getDiscountPercentage();
        double priceAfterDiscount = item.getPrice() * (1 - discount / 100.0);
        return priceAfterDiscount * quantity;
    }


    public Item getItem() {
        return item;
    }

    public int getQuantity() {
        return quantity;
    }

    @Override
    public String toString() {
        return String.format("%-20s x%d  : %.2f", item.getName(), quantity, getTotalPrice());
    }
}