package syos.controller;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.concurrent.Callable;
import syos.data.DBConnection;
import syos.util.ConcurrencyManager;

public class ReportServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("text/html");
        resp.setCharacterEncoding("UTF-8");

        String type = req.getParameter("type");
        String timeframe = req.getParameter("timeframe");
        String date = req.getParameter("date");
        String month = req.getParameter("month");
        String filter = req.getParameter("filter");

        Callable<String> reportTask = () -> {
            StringBuilder html = new StringBuilder();

            try (Connection conn = DBConnection.getConnection()) {

                // SQL DATE BUILDER 
                String dateSql = "";
                if ("day".equals(timeframe) && date != null && !date.isEmpty()) {
                    dateSql = " AND DATE(b.date_time) = ? ";
                } else if ("month".equals(timeframe) && month != null && !month.isEmpty()) {
                    dateSql = " AND DATE_FORMAT(b.date_time, '%Y-%m') = ? ";
                }

                // SQL FILTER 
                String channelSql = "";
                if ("counter".equals(filter)) channelSql = " AND b.transaction_type = 'COUNTER' ";
                if ("online".equals(filter)) channelSql = " AND b.transaction_type = 'ONLINE' ";

                // DAILY / MONTHLY SALES SUMMARY
                if ("daily".equals(type)) {
                    html.append("<h4 style='color:#2c3e50; margin-top:0;'>Sales Revenue Summary</h4>");
                    html.append("<table><tr><th>Code</th><th>Product Name</th><th>Qty Sold</th><th>Total Revenue (Rs)</th></tr>");

                    String sql = "SELECT i.code, i.name, SUM(bi.quantity) as qty, SUM(bi.price_at_sale * bi.quantity) as rev " +
                                 "FROM bills b JOIN bill_items bi ON b.bill_id = bi.bill_id " +
                                 "JOIN items i ON bi.item_code = i.code " +
                                 "WHERE 1=1 " + dateSql + channelSql +
                                 "GROUP BY i.code, i.name";

                    PreparedStatement ps = conn.prepareStatement(sql);
                    if (!dateSql.isEmpty()) ps.setString(1, "day".equals(timeframe) ? date : month);

                    ResultSet rs = ps.executeQuery();
                    double totalRev = 0;
                    boolean hasData = false;

                    while (rs.next()) {
                        hasData = true;
                        html.append("<tr><td>").append(rs.getString("code")).append("</td>")
                            .append("<td><b>").append(rs.getString("name")).append("</b></td>")
                            .append("<td>").append(rs.getInt("qty")).append("</td>")
                            .append("<td>").append(String.format("%.2f", rs.getDouble("rev"))).append("</td></tr>");
                        totalRev += rs.getDouble("rev");
                    }

                    if(!hasData) html.append("<tr><td colspan='4' style='text-align:center;'>No sales data found for this period.</td></tr>");
                    html.append("</table>");
                    html.append("<h3 style='text-align:right; color:#27ae60;'>GRAND TOTAL: Rs ").append(String.format("%.2f", totalRev)).append("</h3>");
                }

                // TRANSACTION HISTORY
                else if ("bills".equals(type)) {
                    html.append("<h4 style='color:#2c3e50; margin-top:0;'>Transaction History</h4>");
                    html.append("<table><tr><th>Bill ID</th><th>Date & Time</th><th>Channel</th><th>Total Amount (Rs)</th></tr>");

                    String sql = "SELECT bill_id, date_time, transaction_type, total_amount " +
                                 "FROM bills b WHERE 1=1 " + dateSql + channelSql +
                                 "ORDER BY date_time DESC";

                    PreparedStatement ps = conn.prepareStatement(sql);
                    if (!dateSql.isEmpty()) ps.setString(1, "day".equals(timeframe) ? date : month);

                    ResultSet rs = ps.executeQuery();
                    boolean hasData = false;

                    while (rs.next()) {
                        hasData = true;
                        html.append("<tr><td>#").append(rs.getInt("bill_id")).append("</td>")
                            .append("<td>").append(rs.getString("date_time")).append("</td>")
                            .append("<td>").append(rs.getString("transaction_type")).append("</td>")
                            .append("<td><b>").append(String.format("%.2f", rs.getDouble("total_amount"))).append("</b></td></tr>");
                    }
                    if(!hasData) html.append("<tr><td colspan='4' style='text-align:center;'>No transactions found.</td></tr>");
                    html.append("</table>");
                }

                // RESHELVING NEEDS
                else if ("reshelving".equals(type)) {
                    html.append("<h4 style='color:#e67e22; margin-top:0;'>Reshelving Needs (Counter Only)</h4>");
                    html.append("<table><tr><th>Code</th><th>Product Name</th><th>Units to Reshelf</th></tr>");

                    String sql = "SELECT i.code, i.name, SUM(bi.quantity) as qty " +
                                 "FROM bills b JOIN bill_items bi ON b.bill_id = bi.bill_id " +
                                 "JOIN items i ON bi.item_code = i.code " +
                                 "WHERE b.transaction_type = 'COUNTER' " + dateSql +
                                 "GROUP BY i.code, i.name";

                    PreparedStatement ps = conn.prepareStatement(sql);
                    if (!dateSql.isEmpty()) ps.setString(1, "day".equals(timeframe) ? date : month);

                    ResultSet rs = ps.executeQuery();
                    boolean hasData = false;
                    while (rs.next()) {
                        hasData = true;
                        html.append("<tr><td>").append(rs.getString("code")).append("</td>")
                            .append("<td><b>").append(rs.getString("name")).append("</b></td>")
                            .append("<td>").append(rs.getInt("qty")).append("</td></tr>");
                    }
                    if(!hasData) html.append("<tr><td colspan='3' style='text-align:center;'>No items need reshelving today.</td></tr>");
                    html.append("</table>");
                }

                // REORDER LEVEL
                else if ("reorder".equals(type)) {
                    html.append("<h4 style='color:#e74c3c; margin-top:0;'>CRITICAL: Reorder Level Alerts</h4>");
                    html.append("<table><tr><th>Code</th><th>Product Name</th><th>Current Stock</th></tr>");

                    String sql = "SELECT i.code, i.name, COALESCE(SUM(s.quantity), 0) as qty " +
                                 "FROM items i LEFT JOIN stock_batches s ON i.code = s.item_code " +
                                 "GROUP BY i.code, i.name HAVING qty < 50";

                    PreparedStatement ps = conn.prepareStatement(sql);
                    ResultSet rs = ps.executeQuery();

                    while (rs.next()) {
                        html.append("<tr><td>").append(rs.getString("code")).append("</td>")
                            .append("<td><b>").append(rs.getString("name")).append("</b></td>")
                            .append("<td style='color:red; font-weight:bold;'>").append(rs.getInt("qty")).append("</td></tr>");
                    }
                    html.append("</table>");
                }

                // BATCH STOCK AUDIT
                else if ("stock".equals(type)) {
                    html.append("<h4 style='color:#2980b9; margin-top:0;'>Batch Stock Audit</h4>");
                    html.append("<table><tr><th>Batch #</th><th>Item</th><th>Qty Left</th><th>Expiry Date</th></tr>");

                    String sql = "SELECT s.batch_id, i.name, s.quantity, s.expiry_date " +
                                 "FROM stock_batches s JOIN items i ON s.item_code = i.code " +
                                 "WHERE s.quantity > 0 ORDER BY s.expiry_date ASC";

                    PreparedStatement ps = conn.prepareStatement(sql);
                    ResultSet rs = ps.executeQuery();

                    while (rs.next()) {
                        html.append("<tr><td>#").append(rs.getInt("batch_id")).append("</td>")
                            .append("<td><b>").append(rs.getString("name")).append("</b></td>")
                            .append("<td>").append(rs.getInt("quantity")).append("</td>")
                            .append("<td>").append(rs.getString("expiry_date")).append("</td></tr>");
                    }
                    html.append("</table>");
                }

            } catch (Exception e) {
                e.printStackTrace();
                return "<p style='color:red;'>Database Error: " + e.getMessage() + "</p>";
            }
            return html.toString();
        };

        try {
            String result = ConcurrencyManager.submitTask(reportTask).get();
            resp.getWriter().write(result);
        } catch (Exception e) {
            resp.getWriter().write("<p style='color:red;'>Server Error</p>");
        }
    }
}