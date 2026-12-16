package com.logistics.ui;

import com.logistics.entity.Courier;
import com.logistics.entity.Package;
import com.logistics.service.CourierService;
import com.logistics.service.DeliveryAttemptService;
import com.logistics.service.PackageService;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AssignPanel extends JPanel {

    private final PackageService packageService = new PackageService();
    private final CourierService courierService = new CourierService();
    private final DeliveryAttemptService attemptService = new DeliveryAttemptService();

    private final JTextField dateField = new JTextField(LocalDate.now().toString(), 10);
    private final JComboBox<String> packageBox = new JComboBox<>();
    private final JComboBox<String> courierBox = new JComboBox<>();

    public AssignPanel() {
        setLayout(new BorderLayout());
        add(buildForm(), BorderLayout.NORTH);
        add(new JLabel("  提示：下拉框只显示「待分配 / 已退回」的包裹和「在职」的配送员",
                SwingConstants.LEFT), BorderLayout.CENTER);
        refresh();
    }

    private JPanel buildForm() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.add(new JLabel("业务日期"));
        panel.add(dateField);
        panel.add(new JLabel("包裹"));
        panel.add(packageBox);
        panel.add(new JLabel("配送员"));
        panel.add(courierBox);

        JButton assignBtn = new JButton("分配");
        assignBtn.addActionListener(e -> assign());
        JButton refreshBtn = new JButton("刷新");
        refreshBtn.addActionListener(e -> refresh());

        panel.add(assignBtn);
        panel.add(refreshBtn);
        return panel;
    }

    private void assign() {
        try {
            String packageCode = ((String) packageBox.getSelectedItem()).split("-")[0];
            String courierCode = ((String) courierBox.getSelectedItem()).split("-")[0];
            String date = dateField.getText().trim();
            String time = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            attemptService.assign(packageCode, courierCode, date, time);
            refresh();
            JOptionPane.showMessageDialog(this, "分配成功");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "提示", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void refresh() {
        packageBox.removeAllItems();
        for (Package p : packageService.listAssignable()) {
            packageBox.addItem(p.getCode() + "-" + p.getStatus().getLabel());
        }
        courierBox.removeAllItems();
        for (Courier c : courierService.listActive()) {
            courierBox.addItem(c.getCode() + "-" + c.getName());
        }
    }
}
