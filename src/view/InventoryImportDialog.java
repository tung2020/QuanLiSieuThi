package view;

import DAO.InventoryDAO;
import DAO.ProductDAO;
import model.InventoryItem;
import model.Product;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class InventoryImportDialog extends JDialog {

    private JComboBox<Product> cbProduct;
    private JTextField txtQty;
    private JTable table;
    private DefaultTableModel model;
    private WarehousePanel warehousePanel;

    private final InventoryDAO inventoryDAO = new InventoryDAO();
    private final ProductDAO productDAO = new ProductDAO();

    public InventoryImportDialog(JFrame parent, WarehousePanel warehousePanel) {
        super(parent, "📦 Nhập kho", true);
        this.warehousePanel = warehousePanel;
        setSize(700, 450);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        initForm();
        initTable();
        loadProducts();
        loadInventory();
    }

    private void initForm() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));

        cbProduct = new JComboBox<>();
        cbProduct.setPreferredSize(new Dimension(200, 25));

        txtQty = new JTextField(8);

        JButton btnSave = new JButton("💾 Lưu");
        JButton btnDelete = new JButton("🗑 Xóa");
        JButton btnRefresh = new JButton("🔄 Làm mới");

        panel.add(new JLabel("Sản phẩm:"));
        panel.add(cbProduct);
        panel.add(new JLabel("Số lượng:"));
        panel.add(txtQty);
        panel.add(btnSave);
        panel.add(btnDelete);
        panel.add(btnRefresh);

        btnSave.addActionListener(e -> saveInventory());
        btnDelete.addActionListener(e -> deleteInventory());
        btnRefresh.addActionListener(e -> {
            loadProducts();
            loadInventory();
            clearForm();
        });

        add(panel, BorderLayout.NORTH);
    }

    private void initTable() {
        model = new DefaultTableModel(
                new String[]{"ID", "Sản phẩm", "Tồn kho"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(25);

        // Ẩn cột ID
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);

        table.getSelectionModel().addListSelectionListener(e -> fillForm());

        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    //load
    private void loadProducts() {
        cbProduct.removeAllItems();
        for (Product p : productDAO.getAll()) {
            cbProduct.addItem(p);
        }
    }

    private void loadInventory() {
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

    //hanhdong
    private void saveInventory() {
        Product p = (Product) cbProduct.getSelectedItem();
        if (p == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm");
            return;
        }

        int qty;
        try {
            qty = Integer.parseInt(txtQty.getText());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Số lượng không hợp lệ");
            return;
        }

        inventoryDAO.saveInventory(p.getProductId(), qty);
        loadInventory();
        if (warehousePanel != null) {
            warehousePanel.reloadData();
        }
        clearForm();
    }

    private void deleteInventory() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Chọn dòng cần xóa");
            return;
        }

        int productId = (int) model.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Xóa tồn kho sản phẩm này?",
                "Xác nhận",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            inventoryDAO.deleteInventory(productId);
            if (warehousePanel != null) {
                warehousePanel.reloadData();
            }
            loadInventory();
            clearForm();
        }
    }

    private void fillForm() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            txtQty.setText(model.getValueAt(row, 2).toString());
        }
    }

    private void clearForm() {
        txtQty.setText("");
        table.clearSelection();
    }
}
