package com.logistics.ui;

import com.logistics.entity.Package;
import com.logistics.entity.ReviewStatus;
import com.logistics.service.PackageService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class PackagePanel extends JPanel {

    private final PackageService service = new PackageService();

    private final JTextField codeField = new JTextField(10);
    private final JTextField trackingField = new JTextField(10);
    private final JTextField receiverField = new JTextField(10);
    private final JTextField addressField = new JTextField(15);
    private final JTextField phoneField = new JTextField(10);

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"编号", "运单号", "收件人", "地址", "电话", "状态", "配送员", "核查"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(tableModel);

    public PackagePanel() {
        setLayout(new BorderLayout());
        add(buildForm(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        refresh();
    }

    private JPanel buildForm() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.add(new JLabel("编号"));
        panel.add(codeField);
        panel.add(new JLabel("运单号"));
        panel.add(trackingField);
        panel.add(new JLabel("收件人"));
        panel.add(receiverField);
        panel.add(new JLabel("地址"));
        panel.add(addressField);
        panel.add(new JLabel("电话"));
        panel.add(phoneField);

        JButton addBtn = new JButton("新增");
        addBtn.addActionListener(e -> addPackage());
        JButton resolveBtn = new JButton("解除核查");
        resolveBtn.addActionListener(e -> resolveReview());
        JButton refreshBtn = new JButton("刷新");
        refreshBtn.addActionListener(e -> refresh());

        panel.add(addBtn);
        panel.add(resolveBtn);
        panel.add(refreshBtn);
        return panel;
    }

    private void addPackage() {
        try {
            Package p = new Package(codeField.getText().trim(),
                    trackingField.getText().trim(),
                    receiverField.getText().trim(),
                    addressField.getText().trim(),
                    phoneField.getText().trim());
            service.addPackage(p);
            refresh();
            JOptionPane.showMessageDialog(this, "新增成功");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "提示", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void resolveReview() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "请先选中一个处于核查中的包裹");
            return;
        }
        String code = (String) tableModel.getValueAt(row, 0);
        try {
            service.resolveReview(code);
            refresh();
            JOptionPane.showMessageDialog(this, "已解除人工核查");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "提示", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void refresh() {
        tableModel.setRowCount(0);
        for (Package p : service.listAll()) {
            String review = p.getReviewStatus() == ReviewStatus.PENDING ? "待核查" : "";
            tableModel.addRow(new Object[]{p.getCode(), p.getTrackingNo(),
                    p.getReceiverName(), p.getAddress(), p.getPhone(),
                    p.getStatus().getLabel(), service.currentCourierName(p.getCode()), review});
        }
    }
}
