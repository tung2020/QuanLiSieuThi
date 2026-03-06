package view;

import DAO.SupplierDAO;
import model.Supplier;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class SupplierPanel extends JPanel {

    private JTable tblSupplier;
    private DefaultTableModel model;

    private JTextField txtName, txtPhone, txtAddress;

    private SupplierDAO supplierDAO = new SupplierDAO();

    public SupplierPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        add(createFormPanel(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        add(createButtonPanel(), BorderLayout.SOUTH);

        loadTable();
    }

    //form
    private JPanel createFormPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridy = 0;

        // Tên NCC
        gbc.gridx = 0;
        p.add(new JLabel("Tên NCC"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        txtName = new JTextField(15);
        p.add(txtName, gbc);

        // SĐT
        gbc.gridx = 2;
        gbc.weightx = 0;
        p.add(new JLabel("SĐT"), gbc);

        gbc.gridx = 3;
        gbc.weightx = 1;
        txtPhone = new JTextField(12);
        p.add(txtPhone, gbc);

        // Địa chỉ
        gbc.gridx = 4;
        gbc.weightx = 0;
        p.add(new JLabel("Địa chỉ"), gbc);

        gbc.gridx = 5;
        gbc.weightx = 2;
        txtAddress = new JTextField(20);
        p.add(txtAddress, gbc);

        return p;
    }

    //table
    private JScrollPane createTablePanel() {
        model = new DefaultTableModel(
                new String[]{"ID", "Tên NCC", "SĐT", "Địa chỉ"}, 0
        ) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        tblSupplier = new JTable(model);
        tblSupplier.setRowHeight(28);
        tblSupplier.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        //anID
        tblSupplier.getColumnModel().getColumn(0).setMinWidth(0);
        tblSupplier.getColumnModel().getColumn(0).setMaxWidth(0);
        tblSupplier.getColumnModel().getColumn(0).setWidth(0);

        //click đổ dữ liệu vào text
        tblSupplier.getSelectionModel().addListSelectionListener(e -> {
            int row = tblSupplier.getSelectedRow();
            if (row >= 0) {
                txtName.setText(tblSupplier.getValueAt(row, 1).toString());
                txtPhone.setText(tblSupplier.getValueAt(row, 2).toString());
                txtAddress.setText(tblSupplier.getValueAt(row, 3).toString());
            }
        });

        return new JScrollPane(tblSupplier);
    }

    //nut
    private JPanel createButtonPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));

        JButton btnAdd = new JButton("Thêm");
        JButton btnUpdate = new JButton("Sửa");
        JButton btnDelete = new JButton("Xóa");
        JButton btnClear = new JButton("Làm mới");

        btnAdd.addActionListener(e -> addSupplier());
        btnUpdate.addActionListener(e -> updateSupplier());
        btnDelete.addActionListener(e -> deleteSupplier());
        btnClear.addActionListener(e -> clearForm());

        p.add(btnAdd);
        p.add(btnUpdate);
        p.add(btnDelete);
        p.add(btnClear);

        return p;
    }

    //load
    private void loadTable() {
        model.setRowCount(0);
        List<Supplier> list = supplierDAO.getAll();

        for (Supplier s : list) {
            model.addRow(new Object[]{
                    s.getSupplierId(),
                    s.getSupplierName(),
                    s.getPhone(),
                    s.getAddress()
            });
        }
    }

    //hanhdong
    private void addSupplier() {
        if (!validateForm()) return;

        Supplier s = new Supplier();
        s.setSupplierName(txtName.getText());
        s.setPhone(txtPhone.getText());
        s.setAddress(txtAddress.getText());

        if (supplierDAO.insert(s)) {
            JOptionPane.showMessageDialog(this, "Thêm NCC thành công");
            loadTable();
            clearForm();
        }
    }

    private void updateSupplier() {
        int row = tblSupplier.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Chọn NCC cần sửa");
            return;
        }

        if (!validateForm()) return;

        Supplier s = new Supplier();
        s.setSupplierId((int) tblSupplier.getValueAt(row, 0));
        s.setSupplierName(txtName.getText());
        s.setPhone(txtPhone.getText());
        s.setAddress(txtAddress.getText());

       
        if (supplierDAO.update(s)) {
            JOptionPane.showMessageDialog(this, "Cập nhật thành công");
            loadTable();
        }
    }

    private void deleteSupplier() {
        int row = tblSupplier.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Chọn NCC cần xóa");
            return;
        }

        int id = (int) tblSupplier.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(
                this, "Xóa nhà cung cấp này?",
                "Xác nhận", JOptionPane.YES_NO_OPTION
        ) == JOptionPane.YES_OPTION) {

            if (supplierDAO.delete(id)) {
                JOptionPane.showMessageDialog(this, "Đã xóa");
                loadTable();
                clearForm();
            }
        }
    }

    private void clearForm() {
        txtName.setText("");
        txtPhone.setText("");
        txtAddress.setText("");
        tblSupplier.clearSelection();
    }

    private boolean validateForm() {
        if (txtName.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tên NCC không được trống");
            return false;
        }
        return true;
    }
}
