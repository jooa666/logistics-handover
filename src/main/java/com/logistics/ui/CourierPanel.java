package com.logistics.ui;

import com.logistics.entity.Courier;
import com.logistics.service.CourierService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CourierPanel extends JPanel {
    private final CourierService service = new CourierService();

    private final JTextField codeField = new JTextField(10);
    private final JTextField nameField = new JTextField(10);
    private final JTextField phoneField = new JTextField(10);
    private final JTextField limitField = new JTextField("20", 10);

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"编号", "姓名", "电话", "每日上限", "状态"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public CourierPanel() {
        setLayout(new BorderLayout());
        add(buildForm(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        refresh();
    }

    private JPanel buildForm() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.add(new JLabel("编号"));
        panel.add(codeField);
        panel.add(new JLabel("姓名"));
        panel.add(nameField);
        panel.add(new JLabel("电话"));
        panel.add(phoneField);
        panel.add(new JLabel("每日上限"));
        panel.add(limitField);

        JButton addBtn = new JButton("新增");
        addBtn.addActionListener(e -> addCourier());
        JButton disableBtn = new JButton("停用选中");
        disableBtn.addActionListener(e -> disableSelected());
        JButton refreshBtn = new JButton("刷新");
        refreshBtn.addActionListener(e -> refresh());

        panel.add(addBtn);
        panel.add(disableBtn);
        panel.add(refreshBtn);
        return panel;
    }

    private void addCourier() {
        try {
            int limit = Integer.parseInt(limitField.getText().trim());
            Courier c = new Courier(codeField.getText().trim(),
                    nameField.getText().trim(),
                    phoneField.getText().trim(), limit);
            service.addCourier(c);
            refresh();
            JOptionPane.showMessageDialog(this, "新增成功");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "提示", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void disableSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "请先选中一行");
            return;
        }
        String code = (String) tableModel.getValueAt(row, 0);
        try {
            service.disable(code);
            refresh();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "提示", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void refresh() {
        tableModel.setRowCount(0);
        List<Courier> list = service.listAll();
        for (Courier c : list) {
            tableModel.addRow(new Object[]{c.getCode(), c.getName(),
                    c.getPhone(), c.getDailyLimit(), c.getStatus().getLabel()});
        }
    }
}
