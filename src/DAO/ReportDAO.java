package DAO;

import connection.DBConnection;
import java.sql.*;
import java.time.LocalDate;

public class ReportDAO {

    //doanhthu von loinhuan
    public ResultSet getRevenueReport(int month, int year) throws SQLException {

        String sql = """
            SELECT
                IFNULL(SUM(sd.quantity * sd.unit_price), 0) AS revenue,
                IFNULL(SUM(sd.quantity * p.purchase_price), 0) AS cost,
                IFNULL(SUM(sd.quantity * sd.unit_price), 0)
                  - IFNULL(SUM(sd.quantity * p.purchase_price), 0) AS profit,
                COUNT(DISTINCT s.sale_id) AS total_orders,
                IFNULL(SUM(s.used_points), 0) AS used_points,
                IFNULL(SUM(s.earned_points), 0) AS earned_points
            FROM sales s
            JOIN sale_details sd ON s.sale_id = sd.sale_id
            JOIN products p ON sd.product_id = p.product_id
            WHERE YEAR(s.sale_date) = ?
              AND MONTH(s.sale_date) = ?
        """;

        Connection c = DBConnection.getConnection();
        PreparedStatement ps = c.prepareStatement(sql);
        ps.setInt(1, year);
        ps.setInt(2, month);

        return ps.executeQuery();
    }

    //doanhthutheongay
    public ResultSet getDailyRevenue(int month, int year) throws SQLException {

        String sql = """
            SELECT
                DATE(s.sale_date) AS day,
                SUM(sd.quantity * sd.unit_price) AS revenue
            FROM sales s
            JOIN sale_details sd ON s.sale_id = sd.sale_id
            WHERE YEAR(s.sale_date) = ?
              AND MONTH(s.sale_date) = ?
            GROUP BY DATE(s.sale_date)
            ORDER BY day
        """;

        Connection c = DBConnection.getConnection();
        PreparedStatement ps = c.prepareStatement(sql);
        ps.setInt(1, year);
        ps.setInt(2, month);

        return ps.executeQuery();
    }

    //SPbanchay
    public ResultSet getBestSellingProducts(int month, int year, int limit)
            throws SQLException {

        String sql = """
            SELECT
                p.product_name,
                SUM(sd.quantity) AS total_sold,
                SUM(sd.quantity * sd.unit_price) AS revenue
            FROM sale_details sd
            JOIN sales s ON sd.sale_id = s.sale_id
            JOIN products p ON sd.product_id = p.product_id
            WHERE YEAR(s.sale_date) = ?
              AND MONTH(s.sale_date) = ?
            GROUP BY p.product_id, p.product_name
            ORDER BY total_sold DESC
            LIMIT ?
        """;

        Connection c = DBConnection.getConnection();
        PreparedStatement ps = c.prepareStatement(sql);
        ps.setInt(1, year);
        ps.setInt(2, month);
        ps.setInt(3, limit);

        return ps.executeQuery();
    }

    //ss thang trc
    public ResultSet compareMonthRevenue(int month, int year)
            throws SQLException {

        int prevMonth = month - 1;
        int prevYear = year;

        if (prevMonth == 0) {
            prevMonth = 12;
            prevYear--;
        }

        String sql = """
            SELECT label, revenue FROM (
                SELECT
                    'Tháng này' AS label,
                    IFNULL(SUM(sd.quantity * sd.unit_price),0) AS revenue
                FROM sales s
                JOIN sale_details sd ON s.sale_id = sd.sale_id
                WHERE YEAR(s.sale_date)=?
                  AND MONTH(s.sale_date)=?

                UNION ALL

                SELECT
                    'Tháng trước' AS label,
                    IFNULL(SUM(sd.quantity * sd.unit_price),0) AS revenue
                FROM sales s
                JOIN sale_details sd ON s.sale_id = sd.sale_id
                WHERE YEAR(s.sale_date)=?
                  AND MONTH(s.sale_date)=?
            ) t
        """;

        Connection c = DBConnection.getConnection();
        PreparedStatement ps = c.prepareStatement(sql);
        ps.setInt(1, year);
        ps.setInt(2, month);
        ps.setInt(3, prevYear);
        ps.setInt(4, prevMonth);

        return ps.executeQuery();
    }

    //thanghientai
    public int getCurrentMonth() {
        return LocalDate.now().getMonthValue();
    }

    public int getCurrentYear() {
        return LocalDate.now().getYear();
    }
}
