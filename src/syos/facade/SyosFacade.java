package syos.facade;

import java.util.Scanner;
import syos.inventory.InventoryService;
import syos.sales.BillingService;
import syos.reports.ReportService;
import syos.main.OnlineSalesTerminal;
import syos.data.SaleDAO; // To load data

public class SyosFacade {
    private InventoryService inventory;
    private BillingService billing;
    private ReportService reports;
    private Scanner scanner;

    public SyosFacade() {
        this.inventory = InventoryService.getInstance();
        this.billing = new BillingService();
        this.reports = new ReportService();
        this.scanner = new Scanner(System.in);
        
        // LOAD DATA ON STARTUP 
        SaleDAO dao = new SaleDAO();
        syos.main.SyosApplication.saleHistory = dao.loadSalesFromDB(); 
    }

    public void startPOS() {
        System.out.println(">> Starting POS Terminal...");
    }

    public void handleReports() {
        reports.showReportMenu(scanner);
    }

    public void handleOnlineSales() {
        new OnlineSalesTerminal(scanner).start();
    }
    
    public Scanner getScanner() {
        return scanner;
    }
}