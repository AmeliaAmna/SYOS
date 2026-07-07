package syos.reports;

public class ReportFactory {
    
    
    public static SyosReport getReport(int choice) {
        switch (choice) {
            case 1: return new DailySalesReport();
            case 2: return new ReshelvingReport();
            case 3: return new ReorderLevelReport();
            case 4: return new StockReport();
            case 5: return new TransactionReport();
            default: return null;
        }
    }
}