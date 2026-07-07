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

public class RegisterServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");

        String user = req.getParameter("user");
        String pass = req.getParameter("pass");

        Callable<String> registerTask = () -> {
            try (Connection conn = DBConnection.getConnection()) {
                // checking if already exists
                String checkSql = "SELECT username FROM online_users WHERE username = ?";
                PreparedStatement checkPs = conn.prepareStatement(checkSql);
                checkPs.setString(1, user);
                ResultSet rs = checkPs.executeQuery();

                if (rs.next()) {
                    return "{\"status\": \"error\", \"message\": \"Username already taken!\"}";
                }

                // sdd user 
                String insertSql = "INSERT INTO online_users (username, password) VALUES (?, ?)";
                PreparedStatement insertPs = conn.prepareStatement(insertSql);
                insertPs.setString(1, user);
                insertPs.setString(2, pass);
                insertPs.executeUpdate();

                return "{\"status\": \"success\"}";
            } catch (Exception e) {
                e.printStackTrace();
                return "{\"status\": \"error\", \"message\": \"DB Error\"}";
            }
        };

        try {
            String result = ConcurrencyManager.submitTask(registerTask).get();
            resp.getWriter().write(result);
        } catch (Exception e) {
            resp.getWriter().write("{\"status\": \"error\"}");
        }
    }
}