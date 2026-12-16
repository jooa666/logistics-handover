package com.logistics.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DBUtil {
    private static final String DB_URL = "jdbc:sqlite:logistics.db";
    private static boolean initialized = false;

    public static void init() {
        if (initialized) return;
        try {
            Class.forName("org.sqlite.JDBC");
            try (Connection conn = DriverManager.getConnection(DB_URL);
                 Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS courier (" +
                                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                                "code TEXT NOT NULL UNIQUE," +
                                "name TEXT NOT NULL," +
                                "phone TEXT," +
                                "daily_limit INTEGER NOT NULL DEFAULT 20," +
                                "status TEXT NOT NULL DEFAULT 'ACTIVE')");
                stmt.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS package (" +
                                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                                "code TEXT NOT NULL UNIQUE," +
                                "tracking_no TEXT NOT NULL UNIQUE," +
                                "receiver_name TEXT," +
                                "address TEXT," +
                                "phone TEXT," +
                                "status TEXT NOT NULL DEFAULT 'WAIT_ASSIGN')");
                stmt.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS delivery_attempt (" +
                                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                                "code TEXT NOT NULL UNIQUE," +
                                "package_code TEXT NOT NULL," +
                                "courier_code TEXT NOT NULL," +
                                "assign_date TEXT," +
                                "assign_time TEXT," +
                                "pickup_time TEXT," +
                                "result TEXT," +
                                "fail_reason TEXT," +
                                "return_time TEXT)");
            }
            initialized = true;
        } catch (Exception e) {
            throw new RuntimeException("数据库初始化失败", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        init();
        return DriverManager.getConnection(DB_URL);
    }
}
