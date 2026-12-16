package com.logistics.ui;

import com.logistics.entity.Package;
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
            new Object[]{"编号", "运单号", "收件人", "地址", "电话", "状态", "配送员"}, 0) {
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
        JButton refreshBtn = new JButton("刷新");
        refreshBtn.addActionListener(e -> refresh());

        panel.add(addBtn);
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

    private void refresh() {
        tableModel.setRowCount(0);
        for (Package p : service.listAll()) {
            tableModel.addRow(new Object[]{p.getCode(), p.getTrackingNo(),
                    p.getReceiverName(), p.getAddress(), p.getPhone(),
                    p.getStatus().getLabel(), service.currentCourierName(p.getCode())});
        }
    }
}
