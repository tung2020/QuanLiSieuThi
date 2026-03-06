package DAO;

import connection.DBConnection;
import model.Promotion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PromotionDAO {

    /* ===== LẤY TẤT CẢ KHUYẾN MÃI ===== */
    public List<Promotion> getAll() {
        List<Promotion> list = new ArrayList<>();

        String sql = """
            SELECT pr.promotion_id, pr.promotion_name, pr.discount_percent,
                   pr.start_date, pr.end_date,
                   p.product_id, p.product_name
            FROM promotions pr
            JOIN promotion_products pp ON pr.promotion_id = pp.promotion_id
            JOIN products p ON pp.product_id = p.product_id
        """;

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Promotion pr = new Promotion();
                pr.setPromotionId(rs.getInt("promotion_id"));
                pr.setPromotionName(rs.getString("promotion_name"));
                pr.setDiscountPercent(rs.getInt("discount_percent"));
                pr.setStartDate(rs.getDate("start_date"));
                pr.setEndDate(rs.getDate("end_date"));
                pr.setProductId(rs.getInt("product_id"));
                pr.setProductName(rs.getString("product_name"));
                list.add(pr);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    /* ===== THÊM ===== */
    public boolean insert(Promotion p, int productId) {
        String promoSql = """
            INSERT INTO promotions(promotion_name, discount_percent, start_date, end_date)
            VALUES (?, ?, ?, ?)
        """;

        String linkSql = """
            INSERT INTO promotion_products(promotion_id, product_id)
            VALUES (?, ?)
        """;

        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);

            int promoId;
            try (PreparedStatement ps = c.prepareStatement(promoSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, p.getPromotionName());
                ps.setInt(2, p.getDiscountPercent());
                ps.setDate(3, (Date) p.getStartDate());
                ps.setDate(4, (Date) p.getEndDate());
                ps.executeUpdate();

                ResultSet rs = ps.getGeneratedKeys();
                rs.next();
                promoId = rs.getInt(1);
            }

            try (PreparedStatement ps = c.prepareStatement(linkSql)) {
                ps.setInt(1, promoId);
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

    /* ===== SỬA ===== */
    public boolean update(Promotion p, int productId) {
        String promoSql = """
            UPDATE promotions
            SET promotion_name=?, discount_percent=?, start_date=?, end_date=?
            WHERE promotion_id=?
        """;

        String delSql = "DELETE FROM promotion_products WHERE promotion_id=?";
        String linkSql = "INSERT INTO promotion_products VALUES (?, ?)";

        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);

            try (PreparedStatement ps = c.prepareStatement(promoSql)) {
                ps.setString(1, p.getPromotionName());
                ps.setInt(2, p.getDiscountPercent());
                ps.setDate(3, (Date) p.getStartDate());
                ps.setDate(4, (Date) p.getEndDate());
                ps.setInt(5, p.getPromotionId());
                ps.executeUpdate();
            }

            try (PreparedStatement ps = c.prepareStatement(delSql)) {
                ps.setInt(1, p.getPromotionId());
                ps.executeUpdate();
            }

            try (PreparedStatement ps = c.prepareStatement(linkSql)) {
                ps.setInt(1, p.getPromotionId());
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

    public boolean delete(int id) {
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);

            c.prepareStatement("DELETE FROM promotion_products WHERE promotion_id=" + id).executeUpdate();
            c.prepareStatement("DELETE FROM promotions WHERE promotion_id=" + id).executeUpdate();

            c.commit();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}
