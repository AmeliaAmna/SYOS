package syos.controller;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.concurrent.Callable;
import syos.data.DBConnection;
import syos.util.ConcurrencyManager;

public class RestockServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");

        Callable<String> restockTask = () -> {
            try (Connection conn = DBConnection.getConnection()) {
                if ("newProduct".equals(action)) {
                    // Creates a brand new item!
                    String sql = "INSERT INTO items (code, name, price, discount_percentage) VALUES (?, ?, ?, 0)";
                    PreparedStatement ps = conn.prepareStatement(sql);
                    ps.setString(1, req.getParameter("code"));
                    ps.setString(2, req.getParameter("name"));
                    ps.setDouble(3, Double.parseDouble(req.getParameter("price")));
                    ps.executeUpdate();
                } else if ("addBatch".equals(action)) {
                    // Adds a new stock batch!
                    String sql = "INSERT INTO stock_batches (item_code, quantity, expiry_date, received_date) VALUES (?, ?, ?, NOW())";
                    PreparedStatement ps = conn.prepareStatement(sql);
                    ps.setString(1, req.getParameter("code"));
                    ps.setInt(2, Integer.parseInt(req.getParameter("qty")));
                    ps.setString(3, req.getParameter("expiry"));
                    ps.executeUpdate();
                }
                return "{\"status\":\"success\"}";
            } catch (Exception e) {
                e.printStackTrace();
                return "{\"status\":\"error\", \"message\":\"DB Error\"}";
            }
        };

        try {
            String result = ConcurrencyManager.submitTask(restockTask).get();
            resp.getWriter().write(result);
        } catch (Exception e) {
            resp.getWriter().write("{\"status\":\"error\"}");
        }
    }
}