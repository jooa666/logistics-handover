package com.logistics;

import com.logistics.ui.MainFrame;
import com.logistics.util.DBUtil;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        DBUtil.init();
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
