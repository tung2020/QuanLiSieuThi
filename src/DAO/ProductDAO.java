package DAO;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import connection.DBConnection;
import model.Product;

public class ProductDAO {

    //them
    public boolean insert(Product p) {
        String sql = """
            INSERT INTO products
            (product_name, barcode, purchase_price, sale_price, category_id)
            VALUES (?, ?, ?, ?, ?)
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getProductName());
            ps.setString(2, p.getBarcode());
            ps.setDouble(3, p.getPurchasePrice());
            ps.setDouble(4, p.getSalePrice());
            ps.setInt(5, p.getCategoryId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    //sua
    public boolean update(Product p) {
        String sql = """
            UPDATE products
            SET product_name=?, barcode=?, purchase_price=?, sale_price=?, category_id=?
            WHERE product_id=?
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getProductName());
            ps.setString(2, p.getBarcode());
            ps.setDouble(3, p.getPurchasePrice());
            ps.setDouble(4, p.getSalePrice());
            ps.setInt(5, p.getCategoryId());
            ps.setInt(6, p.getProductId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    //xoa
    public boolean delete(int id) {
        String sql = "DELETE FROM products WHERE product_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    //layhet
   
    public List<Product> getAll() {
        List<Product> list = new ArrayList<>();

        String sql = """
            SELECT 
                p.product_id,
                p.product_name,
                p.barcode,
                p.purchase_price,
                p.sale_price,
                p.category_id,
                c.category_name,
                COALESCE(pr.discount_percent, 0) AS discount_percent
            FROM products p
            JOIN categories c 
                ON p.category_id = c.category_id
            LEFT JOIN promotion_products pp 
                ON p.product_id = pp.product_id
            LEFT JOIN promotions pr 
                ON pp.promotion_id = pr.promotion_id
                AND CURDATE() BETWEEN pr.start_date AND pr.end_date
            GROUP BY p.product_id
        """;

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Product p = new Product();

                p.setProductId(rs.getInt("product_id"));
                p.setProductName(rs.getString("product_name"));
                p.setBarcode(rs.getString("barcode"));
                p.setPurchasePrice(rs.getDouble("purchase_price"));
                p.setSalePrice(rs.getDouble("sale_price"));
                p.setCategoryId(rs.getInt("category_id"));
                p.setCategoryName(rs.getString("category_name"));

                int discount = rs.getInt("discount_percent");
                p.setDiscountPercent(discount);

                // ⭐ QUAN TRỌNG: FINAL PRICE LUÔN CÓ
                double finalPrice;
                if (discount > 0) {
                    finalPrice = p.getSalePrice() * (100 - discount) / 100.0;
                } else {
                    finalPrice = p.getSalePrice();
                }
                p.setFinalPrice(finalPrice);

                list.add(p);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    
    public List<Product> getAllProducts() {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT product_id, product_name FROM products";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Product p = new Product();
                p.setProductId(rs.getInt("product_id"));
                p.setProductName(rs.getString("product_name"));
                list.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    public Product findByBarcode(String barcode) {
        String sql = """
            SELECT 
                p.product_id,
                p.product_name,
                p.barcode,
                p.sale_price,
                pr.discount_percent
            FROM products p
            LEFT JOIN promotion_products pp 
                ON p.product_id = pp.product_id
            LEFT JOIN promotions pr 
                ON pp.promotion_id = pr.promotion_id
                AND CURDATE() BETWEEN pr.start_date AND pr.end_date
            WHERE p.barcode = ?
            LIMIT 1
        """;

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, barcode);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Product p = new Product();
                p.setProductId(rs.getInt("product_id"));
                p.setProductName(rs.getString("product_name"));
                p.setBarcode(rs.getString("barcode"));

                double salePrice = rs.getDouble("sale_price");
                p.setSalePrice(salePrice);

                int discount = rs.getInt("discount_percent");
                if (!rs.wasNull()) {
                    p.setDiscountPercent(discount);
                    p.setFinalPrice(salePrice * (100 - discount) / 100);
                } else {
                    p.setDiscountPercent(null);
                    p.setFinalPrice(salePrice); 
                }

                return p;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

 // timf theo ten
    public Product findByName(String name) {
        String sql = """
            SELECT 
                p.product_id,
                p.product_name,
                p.barcode,
                p.sale_price,
                pr.discount_percent
            FROM products p
            LEFT JOIN promotion_products pp 
                ON p.product_id = pp.product_id
            LEFT JOIN promotions pr 
                ON pp.promotion_id = pr.promotion_id
                AND CURDATE() BETWEEN pr.start_date AND pr.end_date
            WHERE p.product_name LIKE ?
            LIMIT 2
        """;

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, "%" + name + "%");
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Product p = new Product();
                p.setProductId(rs.getInt("product_id"));
                p.setProductName(rs.getString("product_name"));
                p.setBarcode(rs.getString("barcode"));

                double salePrice = rs.getDouble("sale_price");
                p.setSalePrice(salePrice);

                int discount = rs.getInt("discount_percent");
                if (!rs.wasNull()) {
                    p.setDiscountPercent(discount);
                    p.setFinalPrice(salePrice * (100 - discount) / 100);
                } else {
                    p.setDiscountPercent(null);
                    p.setFinalPrice(salePrice);
                }

                return p;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
