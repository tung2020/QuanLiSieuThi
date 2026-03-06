package view;

import DAO.CustomerDAO;
import DAO.InventoryDAO;
import DAO.ProductDAO;
import DAO.SaleDAO;

import model.Product;

import javax.swing.*;
import javax.swing.event.CellEditorListener;
import javax.swing.event.ChangeEvent;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;

public class POSPanel extends JPanel {

    private JTextField txtSearch, txtQty, txtTotal;
    private JTable table;
    private DefaultTableModel model;
    private WarehousePanel warehousePanel;
    private SaleHistoryPanel saleHistoryPanel;
    
    private JTextField txtPhone, txtUsePoint;
    private JCheckBox chkUsePoint;
    private JLabel lblPoint;
    private final CustomerDAO customerDAO = new CustomerDAO();

    private final ProductDAO productDAO = new ProductDAO();
    private final InventoryDAO inventoryDAO = new InventoryDAO();
    private final SaleDAO saleDAO = new SaleDAO();
    private int oldQty = 0;

    public POSPanel(WarehousePanel warehousePanel,SaleHistoryPanel saleHistoryPanel) {
        this.warehousePanel = warehousePanel;
        this.saleHistoryPanel = saleHistoryPanel;
        setLayout(new BorderLayout(10,10));
        setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        initTop();
        initTable();
        initBottom();
    }

    //hangtren
    private void initTop() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT,10,5));

        txtSearch = new JTextField(15);
        txtQty = new JTextField("1",5);
        JButton btnAdd = new JButton("➕ Thêm SP");
       

        top.add(new JLabel("Mã / Tên SP:"));
        top.add(txtSearch);
        top.add(new JLabel("SL:"));
        top.add(txtQty);
        top.add(btnAdd);
        JButton btnRemove = new JButton("❌ Xóa SP");
        top.add(btnRemove);
        btnRemove.addActionListener(e -> removeSelectedProduct());

        btnAdd.addActionListener(e -> addProduct());

        add(top, BorderLayout.NORTH);
    }

    //table
    private void initTable() {
        model = new DefaultTableModel(
                new String[]{"ID","Tên SP","SL","Đơn giá","Thành tiền"},0
        ) {
            public boolean isCellEditable(int r, int c) {
                return c == 2;
            }
        };

        table = new JTable(model);
        table.setRowHeight(25);

        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);

        table.getDefaultEditor(Object.class)
        .addCellEditorListener(new CellEditorListener() {

       @Override
       public void editingStopped(ChangeEvent e) {
           int row = table.getSelectedRow();
           if (row < 0) return;

           try {
               int newQty = Integer.parseInt(model.getValueAt(row, 2).toString());
               if (newQty <= 0) throw new NumberFormatException();

               int productId = (int) model.getValueAt(row, 0);
               int stock = inventoryDAO.getQuantity(productId);

               if (newQty > stock) {
                   JOptionPane.showMessageDialog(
                           POSPanel.this,
                           "Số lượng vượt tồn kho (" + stock + ")",
                           "Lỗi",
                           JOptionPane.ERROR_MESSAGE
                   );
                   model.setValueAt(oldQty, row, 2); // rollback
                   return;
               }

               calculateTotal();

           } catch (Exception ex) {
               model.setValueAt(oldQty, row, 2);
           }
       }

       @Override
       public void editingCanceled(ChangeEvent e) {}
   });

        table.getInputMap(JComponent.WHEN_FOCUSED)
        .put(KeyStroke.getKeyStroke("DELETE"), "deleteRow");
        table.getActionMap().put("deleteRow", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                removeSelectedProduct();
            }
        });
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent e) {
                int row = table.getSelectedRow();
                int col = table.getSelectedColumn();
                if (row >= 0 && col == 2) {
                    oldQty = Integer.parseInt(model.getValueAt(row, 2).toString());
                }
            }
        });
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    //hangduoi
    private void initBottom() {
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT,10,5));

        txtPhone = new JTextField(10);
        lblPoint = new JLabel("Điểm: 0");
        chkUsePoint = new JCheckBox("Dùng điểm");
        txtUsePoint = new JTextField("0",5);

        bottom.add(new JLabel("SĐT:"));
        bottom.add(txtPhone);
        bottom.add(lblPoint);
        bottom.add(chkUsePoint);
        bottom.add(new JLabel("Trừ:"));
        bottom.add(txtUsePoint);
        
        txtPhone.addActionListener(e -> {
            String phone = txtPhone.getText().trim();
            if (phone.isEmpty()) return;

            Integer customerId = customerDAO.findCustomerIdByPhone(phone);
            if (customerId == null) {
                lblPoint.setText("Điểm: 0");
                return;
            }

            int point = customerDAO.getPoints(customerId);
            lblPoint.setText("Điểm: " + point);
        });
        
        txtTotal = new JTextField(12);
        txtTotal.setEditable(false);
        JButton btnPay = new JButton("💰 Thanh toán");


        bottom.add(new JLabel("Tổng tiền:"));
        bottom.add(txtTotal);
        bottom.add(btnPay);

        btnPay.addActionListener(e -> checkout());

        add(bottom, BorderLayout.SOUTH);
    }

    //hanh dong

    private void addProduct() {
        String key = txtSearch.getText().trim();
        if (key.isEmpty()) return;

        int qty;
        try {
            qty = Integer.parseInt(txtQty.getText());
            if (qty <= 0) throw new Exception();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,"Số lượng không hợp lệ");
            return;
        }

        Product p = productDAO.findByBarcode(key);
        if (p == null) {
            p = productDAO.findByName(key);
        }

        if (p == null) {
            JOptionPane.showMessageDialog(this,"Không tìm thấy sản phẩm");
            return;
        }

        int stock = inventoryDAO.getQuantity(p.getProductId());
        if (stock < qty) {
            JOptionPane.showMessageDialog(this,"Không đủ tồn kho");
            return;
        }

        for (int i = 0; i < model.getRowCount(); i++) {
            if ((int) model.getValueAt(i,0) == p.getProductId()) {
                int newQty = (int) model.getValueAt(i,2) + qty;
                model.setValueAt(newQty, i, 2);
                calculateTotal();
                clearInput();
                return;
            }
        }

        double price = p.getFinalPrice();
        model.addRow(new Object[]{
                p.getProductId(),
                p.getProductName(),
                qty,
                price,
                qty * price
        });

        calculateTotal();
        clearInput();
    }

    private void calculateTotal() {
        double total = 0;
        for (int i = 0; i < model.getRowCount(); i++) {
            int qty = Integer.parseInt(model.getValueAt(i,2).toString());
            double price = Double.parseDouble(model.getValueAt(i,3).toString());
            double amount = qty * price;
            model.setValueAt(amount, i, 4);
            total += amount;
        }
        txtTotal.setText(String.format("%.0f", total));
    }

    private void checkout() {
        if (model.getRowCount() == 0) return;

        if (JOptionPane.showConfirmDialog(
                this, "Xác nhận thanh toán?", "Thanh toán",
                JOptionPane.YES_NO_OPTION
        ) != JOptionPane.YES_OPTION) return;

        try {
            //tongtiengoc
            double originalTotal = Double.parseDouble(txtTotal.getText());
            double total = originalTotal;

            String phone = txtPhone.getText().trim();
            Integer customerId = null;

            int usedPoint = 0;
            int earnedPoint = 0;
            int currentPoint = 0;

            //KH
            if (!phone.isEmpty()) {
                customerId = customerDAO.findCustomerIdByPhone(phone);

                if (customerId == null) {
                    customerId = customerDAO.createCustomer(phone);
                }

                currentPoint = customerDAO.getPoints(customerId);

                //trudiem
                if (chkUsePoint.isSelected()) {
                    usedPoint = Integer.parseInt(txtUsePoint.getText());

                    if (usedPoint > currentPoint) {
                        JOptionPane.showMessageDialog(this, "Không đủ điểm");
                        return;
                    }

                    if (usedPoint > total) {
                        usedPoint = (int) total;
                    }

                    total -= usedPoint;
                }

                //so diem dc cong
                earnedPoint = (int) (total * 0.01);
            }

            //tao hoa don
            int saleId = saleDAO.createSale(
                    customerId,   
                    null,         
                    total,        
                    usedPoint,
                    earnedPoint
            );

            //hoadonchitiet
            for (int i = 0; i < model.getRowCount(); i++) {
                int productId = (int) model.getValueAt(i, 0);
                int qty = Integer.parseInt(model.getValueAt(i, 2).toString());
                double price = Double.parseDouble(model.getValueAt(i, 3).toString());

                saleDAO.addSaleDetail(saleId, productId, qty, price);
                inventoryDAO.exportInventory(productId, qty);
            }

            //capnhatdiem
            if (customerId != null) {
                if (usedPoint > 0) {
                    customerDAO.usePoints(customerId, usedPoint);
                }
                if (earnedPoint > 0) {
                    customerDAO.addPoints(customerId, earnedPoint);
                }

                int newPoint = customerDAO.getPoints(customerId);
                lblPoint.setText("Điểm: " + newPoint);
            }

            //thongbao
            StringBuilder bill = new StringBuilder();

            bill.append("=========== HÓA ĐƠN ===========\n");
            bill.append("Sản phẩm:\n");

            for (int i = 0; i < model.getRowCount(); i++) {
                String name = model.getValueAt(i, 1).toString();
                int qty = Integer.parseInt(model.getValueAt(i, 2).toString());
                double price = Double.parseDouble(model.getValueAt(i, 3).toString());

                bill.append("- ")
                    .append(name)
                    .append(" | SL: ").append(qty)
                    .append(" | Giá: ").append((long) price)
                    .append("\n");
            }

            bill.append("\n--------------------------------\n");
            bill.append("Tổng tiền: ").append((long) originalTotal).append("\n");
            bill.append("Điểm đã trừ: ").append(usedPoint).append("\n");
            bill.append("Thành tiền: ").append((long) total).append("\n");
            bill.append("Điểm được cộng: ").append(earnedPoint).append("\n");

            String date = java.time.LocalDateTime.now()
                    .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));

            bill.append("Ngày tạo hóa đơn: ").append(date).append("\n");
            bill.append("================================");

            JOptionPane.showMessageDialog(
                    this,
                    bill.toString(),
                    "HÓA ĐƠN",
                    JOptionPane.PLAIN_MESSAGE
            );

           //reload
            reloadAfterCheckout();
            if (warehousePanel != null) warehousePanel.reloadData();

            txtPhone.setText("");
            txtUsePoint.setText("0");
            chkUsePoint.setSelected(false);
            if(saleHistoryPanel != null) {
            	saleHistoryPanel.reloadData();
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi thanh toán!");
        }
    }

    private void clearInput() {
        txtSearch.setText("");
        txtQty.setText("1");
    }
    private void removeSelectedProduct() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Chọn sản phẩm cần xóa");
            return;
        }

        if (JOptionPane.showConfirmDialog(
                this,
                "Xóa sản phẩm khỏi giỏ?",
                "Xác nhận",
                JOptionPane.YES_NO_OPTION
        ) != JOptionPane.YES_OPTION) return;

        model.removeRow(row);
        calculateTotal();
    }
    private void reloadAfterCheckout() {
        model.setRowCount(0);        
        txtTotal.setText("");        
        txtSearch.setText("");       
        txtQty.setText("1");


        table.repaint();
    }
}
