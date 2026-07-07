package syos.data;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    
    
    private static final String URL = "jdbc:mysql://localhost:3306/db_syos"; 
    private static final String USER = "root";
    private static final String PASSWORD = ""; 

    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            System.out.println("ERROR: MySQL Driver JAR is missing!");
            return null;
        } catch (SQLException e) {
            System.out.println("ERROR: XAMPP is not running or Database name is wrong!");
            return null;
        }
    }
}