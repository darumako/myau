package com.autopartsstore.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    // Критически важные параметры для UTF-8
    private static final String URL = "jdbc:mysql://localhost:3306/auto_parts_store" +
            "?useUnicode=true" +
            "&characterEncoding=UTF-8" +
            "&useSSL=false" +
            "&serverTimezone=UTC" +
            "&allowPublicKeyRetrieval=true" +
            "&characterSetResults=utf8mb4" +
            "&connectionCollation=utf8mb4_unicode_ci";

    private static final String USER = "root";
    private static final String PASSWORD = "1234";

    private static Connection connection = null;

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                // Регистрируем драйвер MySQL
                try {
                    Class.forName("com.mysql.cj.jdbc.Driver");
                } catch (ClassNotFoundException e) {
                    // Для старых версий драйвера
                    Class.forName("com.mysql.jdbc.Driver");
                }

                // Устанавливаем соединение
                connection = DriverManager.getConnection(URL, USER, PASSWORD);

                // ПРИНУДИТЕЛЬНО устанавливаем UTF-8 для соединения
                try (Statement stmt = connection.createStatement()) {
                    stmt.execute("SET NAMES 'utf8mb4'");
                    stmt.execute("SET CHARACTER SET utf8mb4");
                    stmt.execute("SET character_set_client = 'utf8mb4'");
                    stmt.execute("SET character_set_connection = 'utf8mb4'");
                    stmt.execute("SET character_set_results = 'utf8mb4'");
                    stmt.execute("SET collation_connection = 'utf8mb4_unicode_ci'");

                    // Убеждаемся, что используем правильную базу
                    stmt.execute("USE auto_parts_store");
                }

                System.out.println("✅ Подключение к БД установлено (UTF-8 enforced)");
            }
        } catch (ClassNotFoundException e) {
            System.err.println("❌ Драйвер MySQL не найден");
            System.err.println("Добавьте mysql-connector-java.jar в classpath");
            e.printStackTrace();
            throw new RuntimeException("MySQL Driver not found", e);
        } catch (SQLException e) {
            System.err.println("❌ Ошибка подключения к БД");
            System.err.println("URL: " + URL);
            System.err.println("User: " + USER);
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();

            // Попробуем создать базу, если она не существует
            if (e.getMessage().contains("Unknown database")) {
                System.out.println("Попытка создать базу данных...");
                createDatabase();
                return getConnection(); // Рекурсивно пытаемся снова
            }

            throw new RuntimeException("Database connection failed", e);
        }
        return connection;
    }

    private static void createDatabase() {
        // Создаем временное соединение без указания базы данных
        String tempUrl = "jdbc:mysql://localhost:3306" +
                "?useUnicode=true" +
                "&characterEncoding=UTF-8" +
                "&useSSL=false" +
                "&serverTimezone=UTC" +
                "&allowPublicKeyRetrieval=true";

        try (Connection tempConn = DriverManager.getConnection(tempUrl, USER, PASSWORD);
             Statement stmt = tempConn.createStatement()) {

            // Создаем базу данных с UTF-8
            stmt.execute("CREATE DATABASE IF NOT EXISTS auto_parts_store " +
                    "CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
            System.out.println("✅ База данных создана с UTF-8");

            // Устанавливаем кодировку для сессии
            stmt.execute("SET NAMES 'utf8mb4'");

        } catch (SQLException e) {
            System.err.println("❌ Не удалось создать базу данных: " + e.getMessage());
            throw new RuntimeException("Failed to create database", e);
        }
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("✅ Соединение закрыто");
            }
        } catch (SQLException e) {
            System.err.println("❌ Ошибка закрытия соединения: " + e.getMessage());
        }
    }

    public static void testConnection() {
        System.out.println("=== ТЕСТ ПОДКЛЮЧЕНИЯ К БАЗЕ ДАННЫХ ===");
        System.out.println("URL: " + URL);
        System.out.println("User: " + USER);

        try {
            Connection conn = getConnection();
            if (conn != null && !conn.isClosed()) {
                System.out.println("✅ Подключение успешно!");

                // Проверяем кодировку
                try (Statement stmt = conn.createStatement()) {
                    // Проверяем кодировку базы данных
                    var rs = stmt.executeQuery(
                            "SELECT DEFAULT_CHARACTER_SET_NAME, DEFAULT_COLLATION_NAME " +
                                    "FROM INFORMATION_SCHEMA.SCHEMATA " +
                                    "WHERE SCHEMA_NAME = 'auto_parts_store'"
                    );

                    if (rs.next()) {
                        String charset = rs.getString("DEFAULT_CHARACTER_SET_NAME");
                        String collation = rs.getString("DEFAULT_COLLATION_NAME");
                        System.out.println("Кодировка базы: " + charset + " / " + collation);

                        if (!"utf8mb4".equalsIgnoreCase(charset)) {
                            System.err.println("⚠️  ВНИМАНИЕ: База данных не в UTF-8!");
                            System.err.println("Запустите DatabaseInitializer --fix-encoding");
                        }
                    }

                    // Проверяем системные переменные
                    System.out.println("\nПроверка системных переменных:");
                    rs = stmt.executeQuery("SHOW VARIABLES LIKE 'character_set_%'");
                    while (rs.next()) {
                        String varName = rs.getString(1);
                        String varValue = rs.getString(2);
                        System.out.printf("  %-30s = %s%n", varName, varValue);
                    }

                    // Тест русского текста
                    testRussianText(stmt);
                }
            }
        } catch (Exception e) {
            System.err.println("❌ Ошибка тестирования подключения: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void testRussianText(Statement stmt) throws SQLException {
        System.out.println("\n=== ТЕСТ РУССКОГО ТЕКСТА ===");

        try {
            // Создаем временную тестовую таблицу
            stmt.execute("CREATE TEMPORARY TABLE IF NOT EXISTS test_russian (" +
                    "id INT PRIMARY KEY AUTO_INCREMENT, " +
                    "text_field VARCHAR(200)" +
                    ") CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");

            // Вставляем русский текст
            String russianText = "Привет мир! Русский текст: тест äöü ß café";
            stmt.executeUpdate("INSERT INTO test_russian (text_field) VALUES ('" + russianText + "')");

            // Читаем обратно
            var rs = stmt.executeQuery("SELECT text_field FROM test_russian");
            if (rs.next()) {
                String retrievedText = rs.getString(1);
                System.out.println("Отправлено в БД:  " + russianText);
                System.out.println("Получено из БД:  " + retrievedText);

                if (russianText.equals(retrievedText)) {
                    System.out.println("✅ UTF-8 работает отлично!");
                } else {
                    System.err.println("❌ Проблема: текст не совпадает!");
                    System.err.println("Возможна проблема с кодировкой.");
                }
            }

            // Удаляем временную таблицу
            stmt.execute("DROP TEMPORARY TABLE test_russian");

        } catch (SQLException e) {
            System.err.println("Ошибка теста русского текста: " + e.getMessage());
        }
    }

    /**
     * Проверить состояние соединения
     */
    public static String getConnectionStatus() {
        try {
            Connection conn = getConnection();
            if (conn == null) return "Нет соединения";
            if (conn.isClosed()) return "Соединение закрыто";

            try (Statement stmt = conn.createStatement()) {
                var rs = stmt.executeQuery("SELECT 'Соединение активно' as status");
                if (rs.next()) {
                    return rs.getString("status");
                }
            }
            return "Соединение активно";
        } catch (SQLException e) {
            return "Ошибка: " + e.getMessage();
        }
    }
}