package syos.reports;
import syos.main.SyosApplication;
import syos.model.BillItem;
import syos.sales.Sale;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class ReshelvingReport implements SyosReport {
    public void generate() {
        System.out.println("\n--- RESHELVING REPORT ---");
        System.out.printf("%-10s %-20s %-10s\n", "CODE", "NAME", "QTY SOLD");
        
        Map<String, Integer> shelfSold = new HashMap<>();
        Map<String, String> names = new HashMap<>();

        for (Sale s : SyosApplication.saleHistory) {
            if ("COUNTER".equalsIgnoreCase(s.getTransactionType()) && 
                s.getDate().toLocalDate().equals(LocalDate.now())) {
                for (BillItem bi : s.getItems()) {
                    String code = bi.getItem().getCode();
                    names.put(code, bi.getItem().getName());
                    shelfSold.put(code, shelfSold.getOrDefault(code, 0) + bi.getQuantity());
                }
            }
        }
        for (String code : shelfSold.keySet()) {
            System.out.printf("%-10s %-20s %-10d\n", code, names.get(code), shelfSold.get(code));
        }
    }
}