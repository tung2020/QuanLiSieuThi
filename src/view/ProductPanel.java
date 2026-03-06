package view;

import DAO.CategoryDAO;
import DAO.ProductDAO;
import model.Category;
import model.Product;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.List;

public class ProductPanel extends JPanel {

    private JTextField txtName, txtBarcode, txtPurchase, txtSale;
    private JComboBox<Category> cboCategory;
    private JTable table;
    private DefaultTableModel model;

    private final ProductDAO productDAO = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();


    public ProductPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        initForm();
        initTable();
        refreshData();
    }

    private void initForm() {
        JPanel form = new JPanel(new GridLayout(3, 6, 10, 5));

        txtName = new JTextField();
        txtBarcode = new JTextField();
        txtPurchase = new JTextField();
        txtSale = new JTextField();
        cboCategory = new JComboBox<>();

        JButton btnAdd = new JButton("Thêm");
        JButton btnEdit = new JButton("Sửa");
        JButton btnDelete = new JButton("Xóa");
        JButton btnRefresh = new JButton("Làm mới");

        form.add(new JLabel("Tên SP"));
        form.add(new JLabel("Mã Vạch"));
        form.add(new JLabel("Giá nhập"));
        form.add(new JLabel("Giá bán"));
        form.add(new JLabel("Danh mục"));
        form.add(new JLabel(""));

        form.add(txtName);
        form.add(txtBarcode);
        form.add(txtPurchase);
        form.add(txtSale);
        form.add(cboCategory);
        form.add(btnRefresh);

        form.add(new JLabel(""));
        form.add(new JLabel(""));
        form.add(new JLabel(""));
        form.add(btnAdd);
        form.add(btnEdit);
        form.add(btnDelete);

        add(form, BorderLayout.NORTH);

        btnAdd.addActionListener(e -> addProduct());
        btnEdit.addActionListener(e -> editProduct());
        btnDelete.addActionListener(e -> deleteProduct());
        btnRefresh.addActionListener(e -> refreshData());
    }

    private void initTable() {
        model = new DefaultTableModel(
                new String[]{
                		 "ID", "Tên SP", "Barcode",
                	        "Giá nhập","Giá gốc", "KM(%)", "Giá bán", "Danh mục"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(25);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setWidth(0);

        add(new JScrollPane(table), BorderLayout.CENTER);

        table.getSelectionModel()
                .addListSelectionListener(e -> fillFormFromTable());
    }

    private void loadCategory() {
        cboCategory.removeAllItems();
        for (Category c : categoryDAO.getAll()) {
            cboCategory.addItem(c);
        }
    }

    private void loadData() {
        model.setRowCount(0);
        List<Product> list = productDAO.getAll();

        for (Product p : list) {
            model.addRow(new Object[]{
                    p.getProductId(),
                    p.getProductName(),
                    p.getBarcode(),
                    p.getPurchasePrice(),
                    p.getSalePrice(),
                    p.getDiscountPercent(), 
                    p.getFinalPrice(), 
                    p.getCategoryName()
            });
        }
    }


    private void addProduct() {
        try {
            Product p = getFormData();
            if (productDAO.insert(p)) {
                refreshData();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Dữ liệu không hợp lệ!");
        }
    }

    private void editProduct() {
        int row = table.getSelectedRow();
        if (row < 0) return;

        try {
            Product p = getFormData();
            p.setProductId((int) model.getValueAt(row, 0));
            if (productDAO.update(p)) {
                refreshData();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Dữ liệu không hợp lệ!");
        }
    }

    private void deleteProduct() {
        int row = table.getSelectedRow();
        if (row < 0) return;

        int id = (int) model.getValueAt(row, 0);
        if (productDAO.delete(id)) {
            refreshData();
        }
    }

    private Product getFormData() {
        Product p = new Product();
        p.setProductName(txtName.getText());
        p.setBarcode(txtBarcode.getText());
        p.setPurchasePrice(Double.parseDouble(txtPurchase.getText()));
        p.setSalePrice(Double.parseDouble(txtSale.getText()));

        Category c = (Category) cboCategory.getSelectedItem();
        p.setCategoryId(c.getCategoryId());

        return p;
    }

    private void fillFormFromTable() {
        int row = table.getSelectedRow();
        if (row < 0) return;

        txtName.setText(model.getValueAt(row, 1).toString());
        txtBarcode.setText(model.getValueAt(row, 2).toString());
        txtPurchase.setText(model.getValueAt(row, 3).toString());
        txtSale.setText(model.getValueAt(row, 4).toString());

        // ⭐ CỘT DANH MỤC = 7
        String cateName = model.getValueAt(row, 7).toString();
        for (int i = 0; i < cboCategory.getItemCount(); i++) {
            if (cboCategory.getItemAt(i).getCategoryName().equals(cateName)) {
                cboCategory.setSelectedIndex(i);
                break;
            }
        }
    }



    private void clearForm() {
        txtName.setText("");
        txtBarcode.setText("");
        txtPurchase.setText("");
        txtSale.setText("");
        if (cboCategory.getItemCount() > 0)
            cboCategory.setSelectedIndex(0);
        table.clearSelection();
    }

    private void refreshData() {
        loadCategory();
        loadData();
        clearForm();
    }
    public void refreshCategoryProduct() {
        loadCategory();
        loadData();
        clearForm();
        revalidate();
        repaint();
    }
}
