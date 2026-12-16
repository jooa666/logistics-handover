package com.logistics.ui;

import com.logistics.dao.CourierDao;
import com.logistics.dao.DeliveryAttemptDao;
import com.logistics.entity.Courier;
import com.logistics.entity.DeliveryAttempt;
import com.logistics.entity.FailCategory;
import com.logistics.service.DeliveryAttemptService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DeliveryPanel extends JPanel {

    private final DeliveryAttemptService service = new DeliveryAttemptService();
    private final DeliveryAttemptDao attemptDao = new DeliveryAttemptDao();
    private final CourierDao courierDao = new CourierDao();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"任务编号", "包裹", "配送员", "阶段", "失败分类", "失败原因"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(tableModel);

    public DeliveryPanel() {
        setLayout(new BorderLayout());
        add(buildButtons(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        refresh();
    }

    private JPanel buildButtons() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton pickupBtn = new JButton("领取确认");
        pickupBtn.addActionListener(e -> pickup());
        JButton signBtn = new JButton("登记签收");
        signBtn.addActionListener(e -> sign());
        JButton failBtn = new JButton("登记失败");
        failBtn.addActionListener(e -> fail());
        JButton returnBtn = new JButton("退回交接");
        returnBtn.addActionListener(e -> returnHandover());
        JButton refreshBtn = new JButton("刷新");
        refreshBtn.addActionListener(e -> refresh());

        panel.add(pickupBtn);
        panel.add(signBtn);
        panel.add(failBtn);
        panel.add(returnBtn);
        panel.add(refreshBtn);
        return panel;
    }

    private String selectedCode() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "请先在表格里选中一行");
            return null;
        }
        return (String) tableModel.getValueAt(row, 0);
    }

    private void pickup() {
        String code = selectedCode();
        if (code == null) return;
        try {
            service.pickup(code, now());
            refresh();
            JOptionPane.showMessageDialog(this, "领取成功");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "提示", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void sign() {
        String code = selectedCode();
        if (code == null) return;
        try {
            service.sign(code);
            refresh();
            JOptionPane.showMessageDialog(this, "签收成功");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "提示", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void fail() {
        String code = selectedCode();
        if (code == null) return;

        JComboBox<FailCategory> categoryBox = new JComboBox<>(FailCategory.values());
        categoryBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof FailCategory) {
                    setText(((FailCategory) value).getLabel());
                }
                return this;
            }
        });

        JTextField reasonField = new JTextField(15);
        JPanel panel = new JPanel(new GridLayout(0, 1));
        panel.add(new JLabel("失败原因分类"));
        panel.add(categoryBox);
        panel.add(new JLabel("失败说明"));
        panel.add(reasonField);

        int ok = JOptionPane.showConfirmDialog(this, panel, "登记失败",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) return;

        try {
            FailCategory category = (FailCategory) categoryBox.getSelectedItem();
            service.fail(code, category, reasonField.getText().trim());
            refresh();
            JOptionPane.showMessageDialog(this, "已登记失败");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "提示", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void returnHandover() {
        String code = selectedCode();
        if (code == null) return;
        try {
            service.returnHandover(code, now());
            refresh();
            JOptionPane.showMessageDialog(this, "退回成功");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "提示", JOptionPane.WARNING_MESSAGE);
        }
    }

    private String now() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    private void refresh() {
        tableModel.setRowCount(0);
        for (DeliveryAttempt a : attemptDao.findUnfinished()) {
            String stage;
            if (a.getPickupTime() == null) stage = "待领取";
            else if (a.getResult() == null) stage = "待登记结果";
            else stage = "待退回";
            Courier c = courierDao.findByCode(a.getCourierCode());
            String courierName = c == null ? a.getCourierCode() : c.getName();
            String categoryLabel = "";
            if (a.getFailCategory() != null) {
                for (FailCategory fc : FailCategory.values()) {
                    if (fc.name().equals(a.getFailCategory())) {
                        categoryLabel = fc.getLabel();
                        break;
                    }
                }
            }
            tableModel.addRow(new Object[]{a.getCode(), a.getPackageCode(),
                    courierName, stage, categoryLabel,
                    a.getFailReason() == null ? "" : a.getFailReason()});
        }
    }
}
