package view;

import DAO.CategoryDAO;
import model.Category;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CategoryPanel extends JPanel {

    private JTextField txtName, txtSearch;
    private JTable table;
    private DefaultTableModel model;
    private CategoryDAO dao = new CategoryDAO();
    private ProductPanel productPanel;
    

    public CategoryPanel(ProductPanel productPanel) {
        this.productPanel = productPanel;

        setLayout(new BorderLayout(10,10));
        setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        initTop();
        initTable();
        refreshData();
    }

    private void initTop() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT,10,5));

        txtName = new JTextField(15);
        txtSearch = new JTextField(15);

        JButton btnAdd = new JButton("Thêm");
        JButton btnEdit = new JButton("Sửa");
        JButton btnDelete = new JButton("Xóa");
        JButton btnSearch = new JButton("Tìm");
        JButton btnRefresh = new JButton("Làm mới");

        top.add(new JLabel("Tên danh mục"));
        top.add(txtName);
        top.add(btnAdd);
        top.add(btnEdit);
        top.add(btnDelete);

        top.add(new JLabel("Tìm kiếm"));
        top.add(txtSearch);
        top.add(btnSearch);
        top.add(btnRefresh);

        add(top, BorderLayout.NORTH);

        btnAdd.addActionListener(e -> add());
        btnEdit.addActionListener(e -> edit());
        btnDelete.addActionListener(e -> delete());
        btnSearch.addActionListener(e -> search());
        btnRefresh.addActionListener(e -> refreshData());
    }

    /* ================= TABLE ================= */
    private void initTable() {
        model = new DefaultTableModel(
                new String[]{"ID", "Tên danh mục"}, 0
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

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                txtName.setText(model.getValueAt(row,1).toString());
            }
        });
    }

    private void refreshData() {
        model.setRowCount(0);
        List<Category> list = dao.getAll();
        for (Category c : list) {
            model.addRow(new Object[]{
                    c.getCategoryId(),
                    c.getCategoryName()
            });
        }
        clearForm();
    }

    private void search() {
        model.setRowCount(0);
        List<Category> list = dao.search(txtSearch.getText());
        for (Category c : list) {
            model.addRow(new Object[]{
                    c.getCategoryId(),
                    c.getCategoryName()
            });
        }
    }

    private void add() {
        if (txtName.getText().isEmpty()) return;

        Category c = new Category();
        c.setCategoryName(txtName.getText());

        if (dao.insert(c)) {
        	refreshData();
        	productPanel.refreshCategoryProduct();
        }
    }

    private void edit() {
        int row = table.getSelectedRow();
        if (row < 0) return;

        Category c = new Category();
        c.setCategoryId((int) model.getValueAt(row,0));
        c.setCategoryName(txtName.getText());

        if (dao.update(c)) {
        	refreshData(); 
        	productPanel.refreshCategoryProduct();
        }
    }

    private void delete() {
        int row = table.getSelectedRow();
        if (row < 0) return;

        int id = (int) model.getValueAt(row,0);
        if (dao.delete(id)) {
        	refreshData();
        	 productPanel.refreshCategoryProduct();
        }
    }

    private void clearForm() {
        txtName.setText("");
        txtSearch.setText("");
        table.clearSelection();
    }
}
