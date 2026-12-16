package com.logistics.ui;

import com.logistics.entity.Courier;
import com.logistics.service.CourierService;
import com.logistics.service.DeliveryAttemptService;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class StatsPanel extends JPanel {

    private final DeliveryAttemptService attemptService = new DeliveryAttemptService();
    private final CourierService courierService = new CourierService();

    private final JTextField dateField = new JTextField(LocalDate.now().toString(), 10);
    private final JComboBox<String> courierBox = new JComboBox<>();
    private final JTextArea resultArea = new JTextArea(12, 40);

    public StatsPanel() {
        setLayout(new BorderLayout());
        add(buildForm(), BorderLayout.NORTH);
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        add(new JScrollPane(resultArea), BorderLayout.CENTER);
        refresh();
    }

    private JPanel buildForm() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.add(new JLabel("配送员"));
        panel.add(courierBox);
        panel.add(new JLabel("日期"));
        panel.add(dateField);

        JButton statsBtn = new JButton("统计");
        statsBtn.addActionListener(e -> stats());
        JButton refreshBtn = new JButton("刷新");
        refreshBtn.addActionListener(e -> refresh());

        panel.add(statsBtn);
        panel.add(refreshBtn);
        return panel;
    }

    private void stats() {
        try {
            if (courierBox.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this, "没有配送员，请先在配送员管理里新增配送员");
                return;
            }
            String courierCode = ((String) courierBox.getSelectedItem()).split("-")[0];
            String date = dateField.getText().trim();
            resultArea.setText(attemptService.statsByCourierAndDate(courierCode, date));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "提示", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void refresh() {
        courierBox.removeAllItems();
        for (Courier c : courierService.listAll()) {
            courierBox.addItem(c.getCode() + "-" + c.getName());
        }
    }
}
