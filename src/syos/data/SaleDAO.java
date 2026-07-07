package syos.data;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import syos.sales.Sale;
import syos.model.BillItem;
import syos.model.Item;

public class SaleDAO {

    public void saveSaleToDB(Sale sale) {
        Connection conn = DBConnection.getConnection(); 
        if (conn == null) return;

        String sqlBill = "INSERT INTO bills (date_time, total_amount, transaction_type) VALUES (?, ?, ?)";
        String sqlItem = "INSERT INTO bill_items (bill_id, item_code, quantity, price_at_sale) VALUES (?, ?, ?, ?)";

        try {
            PreparedStatement pstmt = conn.prepareStatement(sqlBill, Statement.RETURN_GENERATED_KEYS);
            pstmt.setTimestamp(1, java.sql.Timestamp.valueOf(sale.getDate()));
            pstmt.setDouble(2, sale.getTotalAmount());
            pstmt.setString(3, sale.getTransactionType());
            
            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int realId = generatedKeys.getInt(1);
                        sale.setBillId(realId); 
                        
                        PreparedStatement itemStmt = conn.prepareStatement(sqlItem);
                        for (BillItem bi : sale.getItems()) {
                            itemStmt.setInt(1, realId);
                            itemStmt.setString(2, bi.getItem().getCode());
                            itemStmt.setInt(3, bi.getQuantity());
                            itemStmt.setDouble(4, bi.getItem().getPrice());
                            itemStmt.executeUpdate(); 
                        }
                        System.out.println(">> [DB SUCCESS] Transaction saved to MySQL Database!");
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println(">> [DB ERROR] Could not save sale: " + e.getMessage());
        }
    }

    public List<Sale> loadSalesFromDB() {
        List<Sale> history = new ArrayList<>();
        Connection conn = DBConnection.getConnection(); 
        if (conn == null) return history;

        String query = "SELECT * FROM bills"; 

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Sale s = new Sale();
                s.setBillId(rs.getInt("bill_id"));
                s.setTransactionType(rs.getString("transaction_type"));
                
                Timestamp ts = rs.getTimestamp("date_time");
                if (ts != null) s.setDate(ts.toLocalDateTime());

                List<BillItem> loadedItems = loadItemsForBill(s.getBillId());
                for (BillItem bi : loadedItems) s.addItem(bi);
                
                history.add(s);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return history;
    }

    private List<BillItem> loadItemsForBill(int billId) {
        List<BillItem> items = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        ItemDAO itemDAO = new ItemDAO(); // Need this to lookup names!
        
        if (conn != null) {
            try {
                String query = "SELECT * FROM bill_items WHERE bill_id = ?";
                PreparedStatement stmt = conn.prepareStatement(query);
                stmt.setInt(1, billId);
                ResultSet rs = stmt.executeQuery();
                
                while (rs.next()) {
                    String code = rs.getString("item_code");
                    double price = rs.getDouble("price_at_sale");
                    int qty = rs.getInt("quantity");
                    

                    Item dbItem = itemDAO.getItemFromDB(code);
                    String realName = dbItem.isNull() ? "Unknown Item" : dbItem.getName();


                    Item item = new Item(code, realName, price);
                    
                    BillItem bi = new BillItem(item, qty);
                    items.add(bi);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return items;
    }
}