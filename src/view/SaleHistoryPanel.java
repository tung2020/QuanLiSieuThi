package view;

import DAO.SaleDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.ResultSet;
import java.util.Date;

public class SaleHistoryPanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;
    private final SaleDAO saleDAO = new SaleDAO();

    private JSpinner spDate;
    private JComboBox<Integer> cbMonth;
    private JComboBox<Integer> cbYear;

    public SaleHistoryPanel() {
        setLayout(new BorderLayout(10,10));
        setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        
        JLabel title = new JLabel("LỊCH SỬ GIAO DỊCH", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 18));

 
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));

        spDate = new JSpinner(new SpinnerDateModel());
        spDate.setEditor(new JSpinner.DateEditor(spDate, "yyyy-MM-dd"));

        cbMonth = new JComboBox<>();
        for (int i = 1; i <= 12; i++) cbMonth.addItem(i);

        cbYear = new JComboBox<>();
        int currentYear = java.time.Year.now().getValue();
        for (int y = currentYear - 5; y <= currentYear + 1; y++) cbYear.addItem(y);

        JButton btnFindDate = new JButton("Tìm theo ngày");
        JButton btnFindMonth = new JButton("Lọc theo tháng");
        JButton btnAll = new JButton("Tất cả");

        filter.add(new JLabel("Ngày:"));
        filter.add(spDate);
        filter.add(btnFindDate);

        filter.add(new JLabel("Tháng:"));
        filter.add(cbMonth);
        filter.add(new JLabel("Năm:"));
        filter.add(cbYear);
        filter.add(btnFindMonth);

        filter.add(btnAll);

        JPanel north = new JPanel(new BorderLayout());
        north.add(title, BorderLayout.NORTH);
        north.add(filter, BorderLayout.CENTER);

        /* ===== TABLE ===== */
        model = new DefaultTableModel(
                new String[]{
                        "Mã HĐ",
                        "Ngày",
                        "SĐT KH",
                        "Họ tên",
                        "Tổng gốc",
                        "Điểm trừ",
                        "Thực thu",
                        "Điểm cộng"
                }, 0
        ) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(25);

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = table.getSelectedRow();
                    if (row < 0) return;

                    int saleId = (int) model.getValueAt(row, 0);
                    new InvoiceDialog(
                            SwingUtilities.getWindowAncestor(SaleHistoryPanel.this),
                            saleId
                    ).setVisible(true);
                }
            }
        });

        add(north, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        //sukien
        btnFindDate.addActionListener(e -> loadByDate());
        btnFindMonth.addActionListener(e -> loadByMonth());
        btnAll.addActionListener(e -> loadAll());

        loadAll();
    }

    private void loadAll() {
        loadResult(() -> saleDAO.getAllSales());
    }

    private void loadByDate() {
        Date d = (Date) spDate.getValue();
        loadResult(() -> saleDAO.getSalesByExactDate(
                new java.sql.Date(d.getTime())
        ));
    }

    private void loadByMonth() {
        int month = (int) cbMonth.getSelectedItem();
        int year = (int) cbYear.getSelectedItem();
        loadResult(() -> saleDAO.getSalesByMonth(month, year));
    }

    private void loadResult(ResultProvider provider) {
        model.setRowCount(0);
        try {
            ResultSet rs = provider.get();
            while (rs.next()) {
                double total = rs.getDouble("total_amount");
                int used = rs.getInt("used_points");

                model.addRow(new Object[]{
                        rs.getInt("sale_id"),
                        rs.getTimestamp("sale_date"),
                        rs.getString("phone"),
                        rs.getString("customer_name"),
                        total + used,
                        used,
                        total,
                        rs.getInt("earned_points")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi tải dữ liệu");
        }
    }

    public void reloadData() {
        loadAll();
    }

    private interface ResultProvider {
        ResultSet get() throws Exception;
    }
}
