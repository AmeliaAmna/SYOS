package syos.reports;

import syos.main.SyosApplication;
import syos.sales.Sale;
import java.time.format.DateTimeFormatter;

public class TransactionReport implements SyosReport {
    @Override
    public void generate() {
        System.out.println("\n--- TRANSACTION HISTORY (Bill Report) ---");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        System.out.printf("%-8s %-20s %-10s %-10s\n", "ID", "DATE", "TYPE", "TOTAL");
        System.out.println("-------------------------------------------------------");

        for (Sale s : SyosApplication.saleHistory) {
             String dateStr = (s.getDate() != null) ? s.getDate().format(formatter) : "N/A";
             
             System.out.printf("%-8d %-20s %-10s %10.2f\n", 
                 s.getBillId(), 
                 dateStr, 
                 s.getTransactionType(), 
                 s.getTotalAmount());
        }
        System.out.println("-------------------------------------------------------");
    }
}