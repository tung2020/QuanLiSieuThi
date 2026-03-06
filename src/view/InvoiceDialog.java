package view;

import DAO.SaleDAO;

import javax.swing.*;
import java.awt.*;
import java.sql.ResultSet;

public class InvoiceDialog extends JDialog {

    private final SaleDAO saleDAO = new SaleDAO();

    public InvoiceDialog(Window parent, int saleId) {
        super(parent, "HÓA ĐƠN", ModalityType.APPLICATION_MODAL);
        setSize(450, 400);
        setLocationRelativeTo(parent);

        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 13));

        add(new JScrollPane(area), BorderLayout.CENTER);

        loadInvoice(area, saleId);
    }

    private void loadInvoice(JTextArea area, int saleId) {
        try {
            ResultSet rs = saleDAO.getSaleDetail(saleId);

            StringBuilder bill = new StringBuilder();
            bill.append("========== HÓA ĐƠN ==========\n");

            double totalAfter = 0;
            int usedPoint = 0;
            int earnedPoint = 0;

            boolean first = true;

            while (rs.next()) {
                if (first) {
                    bill.append("Ngày: ").append(rs.getTimestamp("sale_date")).append("\n\n");
                    bill.append("Sản phẩm:\n");
                    first = false;
                }

                bill.append("- ")
                    .append(rs.getString("product_name"))
                    .append(" | SL: ").append(rs.getInt("quantity"))
                    .append(" | Giá: ").append((int) rs.getDouble("unit_price"))
                    .append(" | TT: ").append((int) rs.getDouble("amount"))
                    .append("\n");

                totalAfter = rs.getDouble("total_amount");
                usedPoint = rs.getInt("used_points");
                earnedPoint = rs.getInt("earned_points");
            }

            bill.append("\n-----------------------------\n");
            bill.append("Tổng gốc:        ").append((int) (totalAfter + usedPoint)).append("\n");
            bill.append("Điểm đã trừ:     ").append(usedPoint).append("\n");
            bill.append("Giá sau trừ:     ").append((int) totalAfter).append("\n");
            bill.append("Điểm được cộng:  ").append(earnedPoint).append("\n");
            bill.append("================================");

            area.setText(bill.toString());

        } catch (Exception e) {
            e.printStackTrace();
            area.setText("❌ Lỗi tải hóa đơn");
        }
    }
}
