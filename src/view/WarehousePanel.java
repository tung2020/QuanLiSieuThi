package view;

import DAO.InventoryDAO;
import model.InventoryItem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class WarehousePanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;
    private InventoryDAO inventoryDAO = new InventoryDAO();

    public WarehousePanel() {
        setLayout(new BorderLayout(10,10));
        setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JButton btnImport = new JButton("📥 Nhập kho");
        JButton btnRefresh = new JButton("🔄 Làm mới");

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(btnImport);
        top.add(btnRefresh);

        model = new DefaultTableModel(
                new String[]{"ID", "Sản phẩm", "Tồn kho"}, 0
        ) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(model);
        table.setRowHeight(25);

        // Ẩn cột ID
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnImport.addActionListener(e -> {
            JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(this);
            new InventoryImportDialog(frame, this).setVisible(true);
        });

        btnRefresh.addActionListener(e -> loadData());

        loadData();
    }

    private void loadData() {
        model.setRowCount(0);
        List<InventoryItem> list = inventoryDAO.getAll();
        for (InventoryItem i : list) {
            model.addRow(new Object[]{
                    i.getProductId(),
                    i.getProductName(),
                    i.getQuantity()
            });
        }
    }
    public void reloadData() {
        loadData();
    }
}
