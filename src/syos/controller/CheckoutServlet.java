package syos.controller;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.concurrent.Callable;
import syos.data.DBConnection;
import syos.util.ConcurrencyManager;

public class CheckoutServlet extends HttpServlet {
    
    private static final Object LOCK = new Object();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String cartData = req.getParameter("cart"); 
        String total = req.getParameter("total");
        String type = req.getParameter("type"); 

        System.out.println("======================================");
        System.out.println("🛒 NEW CHECKOUT STARTED: " + cartData);

        Callable<Integer> checkoutTask = () -> {
            synchronized (LOCK) {
                try (Connection conn = DBConnection.getConnection()) {
                    
                    
                    String sqlBill = "INSERT INTO bills (date_time, total_amount, transaction_type) VALUES (NOW(), ?, ?)";
                    PreparedStatement psBill = conn.prepareStatement(sqlBill, Statement.RETURN_GENERATED_KEYS);
                    psBill.setDouble(1, Double.parseDouble(total));
                    psBill.setString(2, type);
                    psBill.executeUpdate();
                    
                    ResultSet rs = psBill.getGeneratedKeys();
                    int billId = -1;
                    if (rs.next()) billId = rs.getInt(1);

                    if (billId != -1) {
                        System.out.println("✅ Bill saved! ID: " + billId);
                        
                        
                        String[] items = cartData.split(",");
                        for (String item : items) {
                            String[] parts = item.split(":");
                            String code = parts[0].trim(); 
                            int qtyToBuy = Integer.parseInt(parts[1].trim());
                            double price = Double.parseDouble(parts[2].trim());

                            System.out.println("📦 Processing Item: " + code + " | Qty Needed: " + qtyToBuy);

                            
                            String sqlItem = "INSERT INTO bill_items (bill_id, item_code, quantity, price_at_sale) VALUES (?, ?, ?, ?)";
                            PreparedStatement psItem = conn.prepareStatement(sqlItem);
                            psItem.setInt(1, billId);
                            psItem.setString(2, code);
                            psItem.setInt(3, qtyToBuy);
                            psItem.setDouble(4, price);
                            psItem.executeUpdate();

                            
                            int remainingToReduce = qtyToBuy;
                            String selectBatches = "SELECT batch_id, quantity FROM stock_batches WHERE item_code = ? AND quantity > 0 ORDER BY expiry_date ASC";
                            PreparedStatement psSel = conn.prepareStatement(selectBatches);
                            psSel.setString(1, code);
                            ResultSet rsBatches = psSel.executeQuery();

                            boolean foundBatch = false;
                            while (rsBatches.next() && remainingToReduce > 0) {
                                foundBatch = true;
                                int batchId = rsBatches.getInt("batch_id");
                                int batchQty = rsBatches.getInt("quantity");

                                int deductQty = Math.min(batchQty, remainingToReduce);
                                remainingToReduce -= deductQty; 

                                String updateBatch = "UPDATE stock_batches SET quantity = quantity - ? WHERE batch_id = ?";
                                PreparedStatement psUpd = conn.prepareStatement(updateBatch);
                                psUpd.setInt(1, deductQty);
                                psUpd.setInt(2, batchId);
                                psUpd.executeUpdate();
                                
                                System.out.println("🟢 SUCCESS: Reduced " + deductQty + " units from Batch ID: " + batchId);
                            }
                            
                            if (!foundBatch) {
                                System.out.println("❌ ERROR: Could not find any stock batches for item: " + code);
                            }
                        }
                    }
                    return billId; 
                } catch (Exception e) {
                    System.out.println("❌ CRITICAL DATABASE ERROR:");
                    e.printStackTrace();
                    return -1;
                }
            } 
        };

        try {
            int finalBillId = ConcurrencyManager.submitTask(checkoutTask).get();
            if (finalBillId != -1) {
                resp.getWriter().write("{\"status\": \"success\", \"billId\": " + finalBillId + "}");
            } else {
                resp.getWriter().write("{\"status\": \"error\"}");
            }
        } catch (Exception e) {
            resp.getWriter().write("{\"status\": \"error\"}");
        }
    }
}