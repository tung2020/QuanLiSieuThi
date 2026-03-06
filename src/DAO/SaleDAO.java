package DAO;

import connection.DBConnection;
import java.sql.*;

public class SaleDAO {

    //hoadon
	public int createSale(
	        Integer customerId,
	        Integer employeeId,
	        double totalAmount,
	        int usedPoints,
	        int earnedPoints
	) throws SQLException {

	    String sql = """
	        INSERT INTO sales(
	            customer_id,
	            employee_id,
	            total_amount,
	            used_points,
	            earned_points,
	            payment_method,
	            sale_date
	        )
	        VALUES (?, ?, ?, ?, ?, 'CASH', NOW())
	    """;

	    try (Connection c = DBConnection.getConnection();
	         PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

	        if (customerId == null) ps.setNull(1, Types.INTEGER);
	        else ps.setInt(1, customerId);

	        if (employeeId == null) ps.setNull(2, Types.INTEGER);
	        else ps.setInt(2, employeeId);

	        ps.setDouble(3, totalAmount);
	        ps.setInt(4, usedPoints);
	        ps.setInt(5, earnedPoints);

	        ps.executeUpdate();

	        ResultSet rs = ps.getGeneratedKeys();
	        if (rs.next()) {
	            return rs.getInt(1);
	        }
	    }

	    throw new SQLException("Không tạo được hóa đơn");
	}

    /* =========================
       CHI TIẾT HÓA ĐƠN
       ========================= */
    public void addSaleDetail(int saleId, int productId, int qty, double unitPrice)
            throws SQLException {

        String sql = """
            INSERT INTO sale_details(sale_id, product_id, quantity, unit_price)
            VALUES (?,?,?,?)
        """;

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, saleId);
            ps.setInt(2, productId);
            ps.setInt(3, qty);
            ps.setDouble(4, unitPrice);
            ps.executeUpdate();
        }
    }
    public ResultSet getAllSales() throws SQLException {
        String sql = """
            SELECT s.sale_id,
                   s.sale_date,
                   s.total_amount,
                   s.used_points,
                   s.earned_points,
                   c.phone,
                   c.customer_name
            FROM sales s
            LEFT JOIN customers c ON s.customer_id = c.customer_id
            ORDER BY s.sale_date DESC
        """;

        Connection c = DBConnection.getConnection();
        PreparedStatement ps = c.prepareStatement(sql);
        return ps.executeQuery();
    }
    public ResultSet getSalesByDate(java.util.Date date) throws SQLException {

        String sql = """
            SELECT s.sale_id,
                   s.sale_date,
                   s.total_amount,
                   s.used_points,
                   s.earned_points,
                   c.phone,
                   c.customer_name
            FROM sales s
            LEFT JOIN customers c ON s.customer_id = c.customer_id
            WHERE DATE(s.sale_date) = ?
            ORDER BY s.sale_date DESC
        """;

        Connection c = DBConnection.getConnection();
        PreparedStatement ps = c.prepareStatement(sql);

        ps.setDate(1, new java.sql.Date(date.getTime()));

        return ps.executeQuery();
    }



    public ResultSet getSalesByExactDate(java.util.Date date) throws SQLException {

        // reset về 00:00:00
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.setTime(date);
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0);
        cal.set(java.util.Calendar.MINUTE, 0);
        cal.set(java.util.Calendar.SECOND, 0);
        cal.set(java.util.Calendar.MILLISECOND, 0);

        Timestamp start = new Timestamp(cal.getTimeInMillis());

        cal.add(java.util.Calendar.DATE, 1);
        Timestamp end = new Timestamp(cal.getTimeInMillis());

        String sql = """
            SELECT s.sale_id,
                   s.sale_date,
                   s.total_amount,
                   s.used_points,
                   s.earned_points,
                   c.phone,
                   c.customer_name
            FROM sales s
            LEFT JOIN customers c ON s.customer_id = c.customer_id
            WHERE s.sale_date >= ?
              AND s.sale_date < ?
            ORDER BY s.sale_date DESC
        """;

        Connection c = DBConnection.getConnection();
        PreparedStatement ps = c.prepareStatement(sql);

        ps.setTimestamp(1, start);
        ps.setTimestamp(2, end);

        return ps.executeQuery();
    }	
    public ResultSet getSalesByMonth(int month, int year) throws SQLException {

        String sql = """
            SELECT s.sale_id,
                   s.sale_date,
                   s.total_amount,
                   s.used_points,
                   s.earned_points,
                   c.phone,
                   c.customer_name
            FROM sales s
            LEFT JOIN customers c ON s.customer_id = c.customer_id
            WHERE MONTH(s.sale_date) = ?
              AND YEAR(s.sale_date) = ?
            ORDER BY s.sale_date DESC
        """;

        Connection c = DBConnection.getConnection();
        PreparedStatement ps = c.prepareStatement(sql);
        ps.setInt(1, month);
        ps.setInt(2, year);

        return ps.executeQuery();
    }
    public ResultSet getSaleDetail(int saleId) throws SQLException {
        String sql = """
            SELECT p.product_name,
                   sd.quantity,
                   sd.unit_price,
                   (sd.quantity * sd.unit_price) AS amount,
                   s.total_amount,
                   s.used_points,
                   s.earned_points,
                   s.sale_date
            FROM sale_details sd
            JOIN products p ON sd.product_id = p.product_id
            JOIN sales s ON sd.sale_id = s.sale_id
            WHERE s.sale_id = ?
        """;

        Connection c = DBConnection.getConnection();
        PreparedStatement ps = c.prepareStatement(sql);
        ps.setInt(1, saleId);
        return ps.executeQuery();
    }

}
