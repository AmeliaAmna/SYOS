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

public class LoginServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");

        String user = req.getParameter("user");
        String pass = req.getParameter("pass");

        if ("admin".equals(user) && "admin123".equals(pass)) {
            resp.getWriter().write("{\"status\": \"success\", \"redirectUrl\": \"/dashboard.html\"}");
            return;
        }

        
        Callable<String> loginTask = () -> {
            try (Connection conn = DBConnection.getConnection()) {
                String sql = "SELECT * FROM online_users WHERE username=? AND password=?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, user);
                ps.setString(2, pass);

                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    return "{\"status\": \"success\", \"redirectUrl\": \"/onlinestore.html\"}";
                } else {
                    return "{\"status\": \"error\"}";
                }
            } catch (Exception e) {
                return "{\"status\": \"error\", \"message\": \"DB Error\"}";
            }
        };

        try {
            String result = ConcurrencyManager.submitTask(loginTask).get();
            resp.getWriter().write(result);
        } catch (Exception e) {
            resp.getWriter().write("{\"status\": \"error\"}");
        }
    }
}