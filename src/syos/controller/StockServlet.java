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

public class StockServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        Callable<String> stockTask = () -> {
            StringBuilder json = new StringBuilder();
            json.append("[");

            try (Connection conn = DBConnection.getConnection()) {
                String sql = "SELECT i.code, i.name, i.price, COALESCE(SUM(s.quantity), 0) as total_qty " +
                             "FROM items i " +
                             "LEFT JOIN stock_batches s ON i.code = s.item_code " +
                             "GROUP BY i.code, i.name, i.price";

                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery();

                boolean first = true;
                while (rs.next()) {
                    if (!first) json.append(",");
                    json.append("{")
                        .append("\"code\":\"").append(rs.getString("code")).append("\",")
                        .append("\"name\":\"").append(rs.getString("name")).append("\",")
                        .append("\"price\":").append(rs.getDouble("price")).append(",")
                        .append("\"qty\":").append(rs.getInt("total_qty"))
                        .append("}");
                    first = false;
                }
                json.append("]");
            } catch (Exception e) {
                e.printStackTrace();
                return "[]";
            }
            return json.toString();
        };

        try {
            String result = ConcurrencyManager.submitTask(stockTask).get();
            resp.getWriter().write(result);
        } catch (Exception e) {
            resp.getWriter().write("[]");
        }
    }
}