package syos.sales;

import syos.model.BillItem;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Sale {
    private static int serialCounter = 1; 
    private int billId;
    private LocalDateTime date;
    private List<BillItem> items = new ArrayList<>();
    private double discount = 0.0; 
    private double cashTendered;
    private double change;
    
    private String transactionType = "COUNTER"; 

    public Sale() {
        this.billId = serialCounter++; 
        this.date = LocalDateTime.now();
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }


    public int getBillId() { 
        return billId; 
    }
    
    public void setBillId(int billId) { 
        this.billId = billId; 
    }

    // transaction type
    public void setTransactionType(String type) {
        this.transactionType = type;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public void addItem(BillItem item) {
        items.add(item);
    }

    public List<BillItem> getItems() {
        return items;
    }

    public void removeItem(int index) {
        if (index >= 0 && index < items.size()) {
            items.remove(index);
        }
    }

    public void setDiscount(double discount) {
        this.discount = discount;
    }

    public double getSubTotal() {
        double sum = 0;
        for (BillItem i : items) sum += i.getTotalPrice();
        return sum;
    }

    public double getTotalAmount() { 
        return getSubTotal() - discount; 
    }
    
    public void setPayment(double cash) {
        this.cashTendered = cash;
        this.change = cash - getTotalAmount();
    }

    public double getChange() { return change; }

    public LocalDateTime getDate() { return this.date; }

    public void printReceipt() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String formattedDate = date.format(formatter);

        System.out.println("\n=================================");
        System.out.println("      SYOS " + transactionType + " RECEIPT        ");
        System.out.println("Bill ID: " + billId);
        System.out.println("Date:    " + formattedDate);
        System.out.println("---------------------------------");
        
        for (BillItem item : items) {
            System.out.println(item.toString());
        }
        
        System.out.println("---------------------------------");
        System.out.printf("SUBTOTAL:    %10.2f%n", getSubTotal());
        System.out.printf("DISCOUNT:   -%10.2f%n", discount);
        System.out.printf("TOTAL:       %10.2f%n", getTotalAmount());
        System.out.printf("CASH:        %10.2f%n", cashTendered);
        System.out.printf("CHANGE:      %10.2f%n", change);
        System.out.println("=================================\n");
    }
}