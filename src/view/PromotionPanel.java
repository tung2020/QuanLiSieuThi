package view;

import DAO.ProductDAO;
import DAO.PromotionDAO;
import model.Product;
import model.Promotion;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class PromotionPanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;

    private JTextField txtName, txtDiscount, txtFrom, txtTo;
    private JComboBox<Product> cboProduct;

    private final ProductDAO productDAO = new ProductDAO();
    private final PromotionDAO promotionDAO = new PromotionDAO();

    private final SimpleDateFormat sdf = new SimpleDateFormat("d/M/yyyy");

    public PromotionPanel() {
        setLayout(new BorderLayout(10,10));
        setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        sdf.setLenient(false);

        initTop();
        initTable();
        loadProducts();
        loadData();
    }

    //form
    private void initTop() {
        JPanel form = new JPanel(new GridLayout(2, 5, 10, 5));

        txtName = new JTextField();
        cboProduct = new JComboBox<>();
        txtDiscount = new JTextField();
        txtFrom = new JTextField();
        txtTo = new JTextField();

        form.add(new JLabel("Tên KM"));
        form.add(new JLabel("Sản phẩm"));
        form.add(new JLabel("Giảm %"));
        form.add(new JLabel("Từ ngày"));
        form.add(new JLabel("Đến ngày"));

        form.add(txtName);
        form.add(cboProduct);
        form.add(txtDiscount);
        form.add(txtFrom);
        form.add(txtTo);

        JButton btnAdd = new JButton("➕ Thêm");
        JButton btnUpdate = new JButton("✏️ Sửa");
        JButton btnDelete = new JButton("🗑 Xóa");
        JButton btnRefresh = new JButton("🔄 Làm mới");

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(btnAdd);
        buttons.add(btnUpdate);
        buttons.add(btnDelete);
        buttons.add(btnRefresh);

        add(form, BorderLayout.NORTH);
        add(buttons, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> addPromotion());
        btnUpdate.addActionListener(e -> updatePromotion());
        btnDelete.addActionListener(e -> deletePromotion());
        btnRefresh.addActionListener(e -> clearForm());
    }

    //table
    private void initTable() {
        model = new DefaultTableModel(
            new String[]{"ID", "Tên KM", "Sản phẩm", "Giảm %", "Từ ngày", "Đến ngày"}, 0
        ) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(model);
        table.setRowHeight(25);
        
        table.setRowSelectionAllowed(true);
        table.setColumnSelectionAllowed(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);

        table.getSelectionModel().addListSelectionListener(e -> fillForm());

        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    //laod
    private void loadProducts() {
        cboProduct.removeAllItems();
        for (Product p : productDAO.getAll()) {
            cboProduct.addItem(p);
        }
    }

    private void loadData() {
        model.setRowCount(0);

        for (Promotion p : promotionDAO.getAll()) {
            model.addRow(new Object[]{
                p.getPromotionId(),
                p.getPromotionName(),
                p.getProductName(),               
                p.getDiscountPercent(),
                sdf.format(p.getStartDate()),
                sdf.format(p.getEndDate())
            });
        }
    }

    //form du lieu
    private Promotion getFormData() {
        try {
            Promotion p = new Promotion();
            p.setPromotionName(txtName.getText().trim());
            p.setDiscountPercent(Integer.parseInt(txtDiscount.getText().trim()));

            Date from = sdf.parse(txtFrom.getText().trim());
            Date to   = sdf.parse(txtTo.getText().trim());

            p.setStartDate(new java.sql.Date(from.getTime()));
            p.setEndDate(new java.sql.Date(to.getTime()));

            return p;

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                this,
                "Dữ liệu không hợp lệ!\nNgày phải dạng d/M/yyyy (VD: 1/1/2025)"
            );
            throw new RuntimeException();
        }
    }

   //hanhdong
    private void addPromotion() {
        Promotion p = getFormData();
        Product prod = (Product) cboProduct.getSelectedItem();

        if (promotionDAO.insert(p, prod.getProductId())) {
            loadData();
            clearForm();
         
        }
    }

    private void updatePromotion() {
        int row = table.getSelectedRow();
        if (row < 0) return;

        Promotion p = getFormData();
        p.setPromotionId((int) model.getValueAt(row, 0));

        Product prod = (Product) cboProduct.getSelectedItem();

        if (promotionDAO.update(p, prod.getProductId())) {
            loadData();
            clearForm();

        }
    }

    private void deletePromotion() {
        int row = table.getSelectedRow();
        if (row < 0) return;

        int id = (int) model.getValueAt(row, 0);

        if (promotionDAO.delete(id)) {
            loadData();
            clearForm();

        }
    }

    private void fillForm() {
        int row = table.getSelectedRow();
        if (row < 0) return;

        txtName.setText(model.getValueAt(row, 1).toString());
        cboProduct.setSelectedItem(model.getValueAt(row, 2));
        txtDiscount.setText(model.getValueAt(row, 3).toString());
        txtFrom.setText(model.getValueAt(row, 4).toString());
        txtTo.setText(model.getValueAt(row, 5).toString());
    }

    private void clearForm() {
        txtName.setText("");
        txtDiscount.setText("");
        txtFrom.setText("");
        txtTo.setText("");
        table.clearSelection();
    }
}
