package syos.reports;

import java.util.Scanner;

public class ReportService {

    public void showReportMenu(Scanner scanner) {
        boolean inMenu = true;
        while (inMenu) {
            System.out.println("\n╔═══════════════════════════════════════════╗");
            System.out.println("║            REPORTS DASHBOARD              ║");
            System.out.println("╠═══════════════════════════════════════════╣");
            System.out.println("║  1. Total Daily Sales                     ║");
            System.out.println("║  2. Reshelving Report                     ║");
            System.out.println("║  3. Reorder Levels (< 50)                 ║");
            System.out.println("║  4. Stock Report (Batch Details)          ║");
            System.out.println("║  5. Bill Transaction History              ║");
            System.out.println("║  0. Back to Main Menu                     ║");
            System.out.println("╚═══════════════════════════════════════════╝");
            System.out.print(">> Select Report: ");

            if (scanner.hasNextInt()) {
                int choice = scanner.nextInt();
                if (choice == 0) {
                    inMenu = false;
                } else {
                    // FACTORY PATTERN 
                    SyosReport report = ReportFactory.getReport(choice);
                    
                    if (report != null) {
                        report.generate(); // To Run the report
                    } else {
                        System.out.println(">> Invalid Option");
                    }
                }
            } else { scanner.next(); }
        }
    }
}