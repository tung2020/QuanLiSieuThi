package view;

import DAO.CustomerDAO;
import model.Customer;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CustomerPanel extends JPanel {

    private JTextField txtId, txtName, txtPhone;
    private JTable table;
    private DefaultTableModel model;

    private CustomerDAO customerDAO = new CustomerDAO();

    public CustomerPanel() {
        setLayout(new BorderLayout(10,10));
        setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        initForm();
        initTable();
        loadData();
    }

    //form
    private void initForm() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT,10,5));

        txtId = new JTextField(5);
        txtId.setEditable(false);

        txtName = new JTextField(12);
        txtPhone = new JTextField(10);

        JButton btnAdd = new JButton("➕ Thêm");
        JButton btnUpdate = new JButton("✏ Sửa");
        JButton btnDelete = new JButton("🗑 Xóa");
        JButton btnRefresh = new JButton("🔄 Làm mới");
        top.add(new JLabel("Tên:"));
        top.add(txtName);
        top.add(new JLabel("SĐT:"));
        top.add(txtPhone);

        top.add(btnAdd);
        top.add(btnUpdate);
        top.add(btnDelete);
        top.add(btnRefresh);

        btnAdd.addActionListener(e -> addCustomer());
        btnUpdate.addActionListener(e -> updateCustomer());
        btnDelete.addActionListener(e -> deleteCustomer());
        btnRefresh.addActionListener(e -> clearForm());

        add(top, BorderLayout.NORTH);
    }

    //table
    private void initTable() {
        model = new DefaultTableModel(
                new String[]{"ID", "Tên", "SĐT", "Điểm"}, 0
        ) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(25);

        // chọn dòng → đổ dữ liệu
        table.getSelectionModel().addListSelectionListener(e -> fillForm());

        add(new JScrollPane(table), BorderLayout.CENTER);
     // Ẩn cột ID
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setWidth(0);

    }

    //taidulieu
    private void loadData() {
        model.setRowCount(0);
        List<Customer> list = customerDAO.getAll();
        for (Customer c : list) {
            model.addRow(new Object[]{
                    c.getCustomerId(),
                    c.getCustomerName(),
                    c.getPhone(),
                    c.getPoints()
            });
        }
    }

    //themKH

    private void addCustomer() {
        if (txtName.getText().isEmpty()) return;

        Customer c = new Customer();
        c.setCustomerName(txtName.getText());
        c.setPhone(txtPhone.getText());

        customerDAO.add(c);
        loadData();
        clearForm();
    }

    private void updateCustomer() {
        if (txtId.getText().isEmpty()) return;

        Customer c = new Customer();
        c.setCustomerId(Integer.parseInt(txtId.getText()));
        c.setCustomerName(txtName.getText());
        c.setPhone(txtPhone.getText());

        customerDAO.update(c);
        loadData();
        clearForm();
    }

    private void deleteCustomer() {
        if (txtId.getText().isEmpty()) return;

        int confirm = JOptionPane.showConfirmDialog(
                this, "Xóa khách hàng này?", "Xác nhận",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) return;

        customerDAO.delete(Integer.parseInt(txtId.getText()));
        loadData();
        clearForm();
    }

    private void fillForm() {
        int r = table.getSelectedRow();
        if (r >= 0) {
            txtId.setText(model.getValueAt(r,0).toString());
            txtName.setText(model.getValueAt(r,1).toString());
            txtPhone.setText(model.getValueAt(r,2).toString());
        }
    }

    private void clearForm() {
        txtId.setText("");
        txtName.setText("");
        txtPhone.setText("");
        table.clearSelection();
        loadData();
    }
}
