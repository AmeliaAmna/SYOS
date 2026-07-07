package syos.model;

public class ItemBuilder {
    private String code;
    private String name;
    private double price;
    private double discount = 0.0; 

    
    public ItemBuilder setCode(String code) {
        this.code = code;
        return this; 
    }

    public ItemBuilder setName(String name) {
        this.name = name;
        return this;
    }

    public ItemBuilder setPrice(double price) {
        this.price = price;
        return this;
    }

    public ItemBuilder withDiscount(double discount) {
        this.discount = discount;
        return this;
    }


    public Item build() {
        Item item = new Item(code, name, price);
        item.setDiscountPercentage(discount);
        return item;
    }
}