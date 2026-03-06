package view;

import javax.swing.*;
import java.awt.*;

public class MainTabbedFrame extends JFrame {

    public MainTabbedFrame() {
        setTitle("HỆ THỐNG QUẢN LÝ SIÊU THỊ");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        //slogan
        JLabel lblTitle = new JLabel("ỨNG DỤNG QUẢN LÝ SIÊU THỊ", JLabel.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);

        JPanel header = new JPanel(new BorderLayout());
        header.setPreferredSize(new Dimension(1000, 60));
        header.setBackground(new Color(0, 123, 255));
        header.add(lblTitle, BorderLayout.CENTER);

        //tab
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.PLAIN, 14));

        addTabSafe(tabbedPane, "Hàng hóa", () -> createHangHoaPanel());
        WarehousePanel warehousePanel = new WarehousePanel();
        SaleHistoryPanel saleHistoryPanel = new SaleHistoryPanel();
        addTabSafe(tabbedPane, "Kho", () -> warehousePanel);
        
        addTabSafe(tabbedPane, "Bán hàng", () -> new POSPanel(warehousePanel,saleHistoryPanel));
        addTabSafe(tabbedPane, "Khách hàng", () -> new CustomerPanel());
        addTabSafe(tabbedPane, "Khuyến Mãi", () -> new PromotionPanel());
        addTabSafe(tabbedPane, "Nhà cung cấp", () -> new SupplierPanel());
        addTabSafe(tabbedPane, "Báo cáo", () -> createBaoCaoPanel(saleHistoryPanel));

        add(header, BorderLayout.NORTH);	
        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createHangHoaPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JTabbedPane hangHoaTabs = new JTabbedPane();
        hangHoaTabs.setFont(new Font("Arial", Font.PLAIN, 14));

        ProductPanel productPanel = new ProductPanel();

        CategoryPanel categoryPanel = new CategoryPanel(productPanel);

        addTabSafe(hangHoaTabs, "Sản phẩm", () -> productPanel);
        addTabSafe(hangHoaTabs, "Danh mục", () -> categoryPanel);

        panel.add(hangHoaTabs, BorderLayout.CENTER);
        return panel;
    }
    private JPanel createBaoCaoPanel(SaleHistoryPanel saleHistoryPanel) {
        JPanel panel = new JPanel(new BorderLayout());

        JTabbedPane BaoCaoTabs = new JTabbedPane();
        BaoCaoTabs.setFont(new Font("Arial", Font.PLAIN, 14));

        ReportPanel reportPanel = new ReportPanel();

        addTabSafe(BaoCaoTabs, "Lợi nhuận", () -> reportPanel);
        addTabSafe(BaoCaoTabs, "Lịch sử giao dịch", () -> saleHistoryPanel);

        panel.add(BaoCaoTabs, BorderLayout.CENTER);
        return panel;
    }
    

    private void addTabSafe(JTabbedPane tab, String title, PanelFactory factory) {
        try {
            tab.addTab(title, factory.create());
        } catch (Exception e) {
            e.printStackTrace();
            tab.addTab(title, createErrorPanel(title, e));
        }
    }

    private JPanel createErrorPanel(String name, Exception e) {
        JPanel p = new JPanel(new BorderLayout());
        JTextArea area = new JTextArea(
                "❌ LỖI PANEL: " + name + "\n\n" + e.toString()
        );
        area.setEditable(false);
        area.setForeground(Color.RED);
        p.add(new JScrollPane(area), BorderLayout.CENTER);
        return p;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainTabbedFrame().setVisible(true);
        });
    }
    interface PanelFactory {
        JPanel create();
    }
}
