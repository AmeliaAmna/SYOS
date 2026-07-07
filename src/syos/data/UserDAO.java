package syos.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UserDAO {

    // Save a new user to the online_users table
    public boolean registerUser(String username, String password) {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;

        try {
            // Check if username already exists
            String checkQuery = "SELECT username FROM online_users WHERE username = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkQuery);
            checkStmt.setString(1, username);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                System.out.println(">> Error: Username already taken!");
                return false;
            }

            // Insert new user
            String insertQuery = "INSERT INTO online_users (username, password) VALUES (?, ?)";
            PreparedStatement insertStmt = conn.prepareStatement(insertQuery);
            insertStmt.setString(1, username);
            insertStmt.setString(2, password);
            insertStmt.executeUpdate();

            System.out.println(">> [DB] User registered successfully!");
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Check login credentials against the online_users table
    public boolean loginUser(String username, String password) {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;

        try {
            String query = "SELECT * FROM online_users WHERE username = ? AND password = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();

            return rs.next(); // true if a matching row was found
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
