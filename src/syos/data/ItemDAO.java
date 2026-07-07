package syos.data;

import syos.model.Item;
import syos.model.ItemBuilder; // ✅ Import the Builder
import syos.model.NullItem;  
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ItemDAO {

    // Fetch Single Item 
    public Item getItemFromDB(String code) {
        Item item = NullItem.getInstance(); 
        Connection conn = DBConnection.getConnection();
        
        if (conn != null) {
            try {
                String query = "SELECT * FROM items WHERE code = ?";
                PreparedStatement stmt = conn.prepareStatement(query);
                stmt.setString(1, code); 
                
                ResultSet rs = stmt.executeQuery();
                
                if (rs.next()) {
                    double disc = 0.0;
                    try { disc = rs.getDouble("discount_percentage"); } catch (Exception ignore) {}

                    item = new ItemBuilder()
                        .setCode(rs.getString("code"))
                        .setName(rs.getString("name"))
                        .setPrice(rs.getDouble("price"))
                        .withDiscount(disc)
                        .build();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return item;
    }
    
    // Fetch All Items 
    public List<Item> getAllItems() {
        List<Item> items = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        
        if (conn != null) {
            try {
                String query = "SELECT * FROM items"; 
                PreparedStatement stmt = conn.prepareStatement(query);
                ResultSet rs = stmt.executeQuery();
                
                while (rs.next()) {
                    double disc = 0.0;
                    try { disc = rs.getDouble("discount_percentage"); } catch (Exception ignore) {}

                    
                    Item i = new ItemBuilder()
                        .setCode(rs.getString("code"))
                        .setName(rs.getString("name"))
                        .setPrice(rs.getDouble("price"))
                        .withDiscount(disc)
                        .build();
                    
                    items.add(i);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return items;
    }
}