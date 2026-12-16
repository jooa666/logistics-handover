package com.logistics.ui;

import javax.swing.JTabbedPane;
import javax.swing.JFrame;

public class MainFrame extends JFrame {
    public MainFrame() {
        setTitle("物流配送交接管理系统");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("配送员管理", new CourierPanel());
        tabs.addTab("包裹管理", new PackagePanel());
        tabs.addTab("任务分配", new AssignPanel());
        tabs.addTab("配送操作", new DeliveryPanel());
        tabs.addTab("统计查询", new StatsPanel());
        setContentPane(tabs);
    }
}
