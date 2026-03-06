package DAO;

import config.AppConfig;
import connection.DBConnection;
import model.InventoryItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InventoryDAO {
	
	//nhapkho
    public boolean saveInventory(int productId, int quantity) {

        String checkSql = """
            SELECT inventory_id FROM inventory
            WHERE product_id = ? AND warehouse_id = ?
        """;

        String insertSql = """
            INSERT INTO inventory(product_id, warehouse_id, quantity)
            VALUES (?, ?, ?)
        """;

        String updateSql = """
            UPDATE inventory
            SET quantity = quantity + ?
            WHERE product_id = ? AND warehouse_id = ?
        """;

        String logSql = """
            INSERT INTO stock_transactions(product_id, warehouse_id, quantity, transaction_type)
            VALUES (?, ?, ?, 'IN')
        """;

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            boolean exists;

            // ktra tontai
            try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
                ps.setInt(1, productId);
                ps.setInt(2, AppConfig.DEFAULT_WAREHOUSE_ID);
                ResultSet rs = ps.executeQuery();
                exists = rs.next();
            }

            // them or update
            if (exists) {
                try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                    ps.setInt(1, quantity);
                    ps.setInt(2, productId);
                    ps.setInt(3, AppConfig.DEFAULT_WAREHOUSE_ID);
                    ps.executeUpdate();
                }
            } else {
                try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                    ps.setInt(1, productId);
                    ps.setInt(2, AppConfig.DEFAULT_WAREHOUSE_ID);
                    ps.setInt(3, quantity);
                    ps.executeUpdate();
                }
            }

            // 3️⃣ ghi log
            try (PreparedStatement ps = conn.prepareStatement(logSql)) {
                ps.setInt(1, productId);
                ps.setInt(2, AppConfig.DEFAULT_WAREHOUSE_ID);
                ps.setInt(3, quantity);
                ps.executeUpdate();
            }

            conn.commit();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    //xoa
    public boolean deleteInventory(int productId) {
        String sql = """
            DELETE FROM inventory
            WHERE product_id=? AND warehouse_id=?
        """;

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, productId);
            ps.setInt(2, AppConfig.DEFAULT_WAREHOUSE_ID);
            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    //dstonkho
    public List<InventoryItem> getAll() {
        List<InventoryItem> list = new ArrayList<>();

        String sql = """
            SELECT p.product_id, p.product_name, i.quantity
            FROM products p
            LEFT JOIN inventory i
                ON p.product_id = i.product_id
               AND i.warehouse_id = ?
        """;

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, AppConfig.DEFAULT_WAREHOUSE_ID);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                InventoryItem it = new InventoryItem();
                it.setProductId(rs.getInt("product_id"));
                it.setProductName(rs.getString("product_name"));
                it.setQuantity(rs.getInt("quantity")); // null → 0
                list.add(it);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
 //laytonkho
    public int getQuantity(int productId) {

        String sql = """
            SELECT quantity FROM inventory
            WHERE product_id = ? AND warehouse_id = 1
        """;

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, productId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt("quantity");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }
    //xuatkho
    public boolean exportInventory(int productId, int qty) {

        String checkSql = "SELECT quantity FROM inventory WHERE product_id=? AND warehouse_id=1";
        String updateSql = "UPDATE inventory SET quantity = quantity - ? WHERE product_id=? AND warehouse_id=1";

        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);

            int currentQty = 0;
            try (PreparedStatement ps = c.prepareStatement(checkSql)) {
                ps.setInt(1, productId);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()) return false;
                currentQty = rs.getInt("quantity");
            }

            if (currentQty < qty) return false;

            try (PreparedStatement ps = c.prepareStatement(updateSql)) {
                ps.setInt(1, qty);
                ps.setInt(2, productId);
                ps.executeUpdate();
            }

            c.commit();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }



}
