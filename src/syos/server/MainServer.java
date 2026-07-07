package syos.server;

import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;
import syos.controller.RestockServlet;
import java.io.File;
import syos.controller.StockServlet;
import syos.controller.CheckoutServlet;
import syos.controller.LoginServlet;
import syos.controller.ReportServlet;
import syos.controller.RegisterServlet;

public class MainServer {
    public static void main(String[] args) throws Exception {
        Tomcat tomcat = new Tomcat();
        tomcat.setPort(8080);
        tomcat.getConnector(); 
        
        Context ctx = tomcat.addWebapp("", new File("webapp").getAbsolutePath());
        
        
        Tomcat.addServlet(ctx, "StockServlet", new StockServlet());
        ctx.addServletMappingDecoded("/stock", "StockServlet");
        
        Tomcat.addServlet(ctx, "CheckoutServlet", new CheckoutServlet());
        ctx.addServletMappingDecoded("/checkout", "CheckoutServlet");
        
        Tomcat.addServlet(ctx, "ReportServlet", new ReportServlet());
        ctx.addServletMappingDecoded("/report", "ReportServlet");
        
        Tomcat.addServlet(ctx, "LoginServlet", new LoginServlet());
        ctx.addServletMappingDecoded("/login", "LoginServlet");
        
        Tomcat.addServlet(ctx, "RegisterServlet", new RegisterServlet());
        ctx.addServletMappingDecoded("/register", "RegisterServlet");
        
        Tomcat.addServlet(ctx, "RestockServlet", new RestockServlet());
        ctx.addServletMappingDecoded("/restock", "RestockServlet");
        
        System.out.println("Starting Embedded Tomcat server on port 8080...");
        tomcat.start();
        tomcat.getServer().await();
    }
}