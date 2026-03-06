package view;

import DAO.ReportDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.Year;

public class ReportPanel extends JPanel {

    private JComboBox<Integer> cbMonth;
    private JComboBox<Integer> cbYear;

    private JTable tblSummary;
    private JTable tblBestSeller;
    private JTable tblCompare;

    private DefaultTableModel summaryModel;
    private DefaultTableModel bestSellerModel;
    private DefaultTableModel compareModel;
    
    private JTextField txtElectric;
    private JTextField txtWater;
    private JTextField txtRent;
    private JTextField txtSalary;
    private JLabel lblNetProfit;

    private final ReportDAO reportDAO = new ReportDAO();

    public ReportPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        add(createFilterPanel(), BorderLayout.NORTH);
        add(createContentPanel(), BorderLayout.CENTER);

        loadReport(); 
    }

    
    private JPanel createFilterPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));

        cbMonth = new JComboBox<>();
        for (int i = 1; i <= 12; i++) cbMonth.addItem(i);

        cbYear = new JComboBox<>();
        int currentYear = Year.now().getValue();
        for (int y = currentYear - 5; y <= currentYear; y++) cbYear.addItem(y);

        //thang mac dinh
        LocalDate now = LocalDate.now();
        cbMonth.setSelectedItem(now.getMonthValue());
        cbYear.setSelectedItem(now.getYear());

        JButton btnView = new JButton("Xem báo cáo");
        btnView.addActionListener(e -> loadReport());

        p.add(new JLabel("Tháng:"));
        p.add(cbMonth);
        p.add(new JLabel("Năm:"));
        p.add(cbYear);
        p.add(btnView);

        return p;
    }

    //ttab
    private JComponent createContentPanel() {
        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab("Tổng quan", createSummaryPanel());
        tabs.addTab("SP bán chạy", createBestSellerPanel());
        tabs.addTab("So sánh tháng", createComparePanel());
        tabs.addTab("Lợi nhuận", createProfitPanel());

        return tabs;
    }

    //doanh thu
    private JPanel createSummaryPanel() {
        JPanel p = new JPanel(new BorderLayout(10,10));

        summaryModel = new DefaultTableModel(
                new String[]{"Thông tin", "Giá trị"}, 0
        ) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        tblSummary = new JTable(summaryModel);
        tblSummary.setRowHeight(28);

        p.add(new JScrollPane(tblSummary), BorderLayout.CENTER);
        return p;
    }

    //SP ban chay
    private JPanel createBestSellerPanel() {
        JPanel p = new JPanel(new BorderLayout(10,10));

        bestSellerModel = new DefaultTableModel(
                new String[]{"Sản phẩm", "Số lượng bán"}, 0
        ) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        tblBestSeller = new JTable(bestSellerModel);
        tblBestSeller.setRowHeight(28);

        p.add(new JScrollPane(tblBestSeller), BorderLayout.CENTER);
        return p;
    }

    //tinhloinhuan
    private JPanel createComparePanel() {
        JPanel p = new JPanel(new BorderLayout(10,10));

        compareModel = new DefaultTableModel(
                new String[]{"Thời gian", "Doanh thu"}, 0
        ) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        tblCompare = new JTable(compareModel);
        tblCompare.setRowHeight(28);

        p.add(new JScrollPane(tblCompare), BorderLayout.CENTER);
        return p;
    }
    private JPanel createProfitPanel() {
        JPanel p = new JPanel(new BorderLayout(10,10));
        JPanel form = new JPanel(new GridLayout(6, 2, 10, 10));

        txtElectric = new JTextField("0");
        txtWater = new JTextField("0");
        txtRent = new JTextField("0");
        txtSalary = new JTextField("0");

        lblNetProfit = new JLabel("0");
        lblNetProfit.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblNetProfit.setForeground(new Color(0, 128, 0));

        JButton btnCalc = new JButton("Tính lợi nhuận");
        btnCalc.addActionListener(e -> calculateNetProfit());

        form.add(new JLabel("Tiền điện:"));
        form.add(txtElectric);

        form.add(new JLabel("Tiền nước:"));
        form.add(txtWater);

        form.add(new JLabel("Tiền mặt bằng:"));
        form.add(txtRent);

        form.add(new JLabel("Lương nhân viên:"));
        form.add(txtSalary);

        form.add(new JLabel("Lợi nhuận ròng:"));
        form.add(lblNetProfit);

        p.add(form, BorderLayout.CENTER);
        p.add(btnCalc, BorderLayout.SOUTH);

        return p;
    }
    private void calculateNetProfit() {
        int month = (int) cbMonth.getSelectedItem();
        int year  = (int) cbYear.getSelectedItem();

        try (ResultSet rs = reportDAO.getRevenueReport(month, year)) {
            if (rs.next()) {
                double revenue = rs.getDouble("revenue");
                double cost = rs.getDouble("cost");

                double electric = parseMoney(txtElectric.getText());
                double water    = parseMoney(txtWater.getText());
                double rent     = parseMoney(txtRent.getText());
                double salary   = parseMoney(txtSalary.getText());

                double netProfit = revenue - cost
                        - electric - water - rent - salary;

                lblNetProfit.setText(String.format("%,.0f", netProfit));
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi tính lợi nhuận");
        }
    }
    private double parseMoney(String s) {
        try {
            return Double.parseDouble(s.trim());
        } catch (Exception e) {
            return 0;
        }
    }


    //loaddata
    private void loadReport() {
        int month = (int) cbMonth.getSelectedItem();
        int year  = (int) cbYear.getSelectedItem();

        loadSummary(month, year);
        loadBestSeller(month, year);
        loadCompare(month, year);
    }

    private void loadSummary(int month, int year) {
        summaryModel.setRowCount(0);

        try (ResultSet rs = reportDAO.getRevenueReport(month, year)) {
            if (rs.next()) {
                double revenue = rs.getDouble("revenue");
                double cost = rs.getDouble("cost");
                double profit = revenue - cost;

                summaryModel.addRow(new Object[]{"Tổng doanh thu", revenue});
                summaryModel.addRow(new Object[]{"Giá vốn", cost});
                summaryModel.addRow(new Object[]{"Lợi nhuận", profit});
                summaryModel.addRow(new Object[]{"Số hóa đơn", rs.getInt("total_orders")});
                summaryModel.addRow(new Object[]{"Điểm đã trừ", rs.getInt("used_points")});
                summaryModel.addRow(new Object[]{"Điểm đã cộng", rs.getInt("earned_points")});
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi tải tổng quan");
        }
    }

    private void loadBestSeller(int month, int year) {
        bestSellerModel.setRowCount(0);

        try (ResultSet rs = reportDAO.getBestSellingProducts(month, year, 10)) {
            while (rs.next()) {
                bestSellerModel.addRow(new Object[]{
                        rs.getString("product_name"),
                        rs.getInt("total_sold")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi tải SP bán chạy");
        }
    }

    private void loadCompare(int month, int year) {
        compareModel.setRowCount(0);

        try (ResultSet rs = reportDAO.compareMonthRevenue(month, year)) {
            while (rs.next()) {
                compareModel.addRow(new Object[]{
                        rs.getString("label"),
                        rs.getDouble("revenue")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi so sánh tháng");
        }
    }
}
