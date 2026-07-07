package syos.reports;
import syos.main.SyosApplication;
import syos.model.BillItem;
import syos.sales.Sale;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class DailySalesReport implements SyosReport {
    public void generate() {
        System.out.println("\n--- DAILY SALES REPORT ---");
        System.out.printf("%-10s %-20s %-5s %-10s\n", "CODE", "NAME", "QTY", "REVENUE");
        System.out.println("-------------------------------------------------");
        
        LocalDate today = LocalDate.now();
        double grandTotal = 0;
        Map<String, Integer> qtyMap = new HashMap<>();
        Map<String, Double> revMap = new HashMap<>();
        Map<String, String> nameMap = new HashMap<>();

        for (Sale s : SyosApplication.saleHistory) {
            if (s.getDate().toLocalDate().equals(today)) { 
                for (BillItem bi : s.getItems()) {
                    String code = bi.getItem().getCode();
                    nameMap.put(code, bi.getItem().getName());
                    qtyMap.put(code, qtyMap.getOrDefault(code, 0) + bi.getQuantity());
                    revMap.put(code, revMap.getOrDefault(code, 0.0) + bi.getTotalPrice());
                    grandTotal += bi.getTotalPrice();
                }
            }
        }
        
        for (String code : qtyMap.keySet()) {
            System.out.printf("%-10s %-20s %-5d %10.2f\n", code, nameMap.get(code), qtyMap.get(code), revMap.get(code));
        }
        System.out.println("-------------------------------------------------");
        System.out.printf("TOTAL REVENUE: %10.2f\n", grandTotal);
    }
}