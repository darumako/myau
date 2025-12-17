package com.autopartsstore.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    // Добавляем параметры кодировки UTF-8
    private static final String URL = "jdbc:mysql://localhost:3306/auto_parts_store" +
            "?useSSL=false" +
            "&serverTimezone=UTC" +
            "&characterEncoding=UTF-8" +
            "&useUnicode=true";
    private static final String USER = "root";
    private static final String PASSWORD = "1234"; // Ваш пароль

    private static Connection connection = null;

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("✅ Подключение к БД установлено");
            }
        } catch (ClassNotFoundException e) {
            System.err.println("❌ Драйвер MySQL не найден");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("❌ Ошибка подключения: " + e.getMessage());
            e.printStackTrace();
        }
        return connection;
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("✅ Соединение закрыто");
            }
        } catch (SQLException e) {
            System.err.println("❌ Ошибка закрытия: " + e.getMessage());
        }
    }

    public static void testConnection() {
        System.out.println("=== Тест подключения ===");
        System.out.println("URL: " + URL);
        System.out.println("User: " + USER);

        Connection conn = getConnection();
        if (conn != null) {
            try {
                System.out.println("✅ Подключение успешно!");
                var metaData = conn.getMetaData();
                System.out.println("База данных: " + metaData.getDatabaseProductName());
                System.out.println("Версия: " + metaData.getDatabaseProductVersion());
            } catch (SQLException e) {
                System.err.println("Ошибка получения метаданных: " + e.getMessage());
            }
        } else {
            System.out.println("❌ Ошибка подключения");
        }
    }
}