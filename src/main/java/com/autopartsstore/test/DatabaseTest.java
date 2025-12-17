package com.autopartsstore.test;

import java.sql.Connection;
import java.sql.DriverManager;

public class DatabaseTest {
    public static void main(String[] args) {
        System.out.println("=== ТЕСТ ПОДКЛЮЧЕНИЯ К MYSQL ===");

        // Пробуем разные пароли
        String[] passwords = {"", "root", "1234", "password"};
        String url = "jdbc:mysql://localhost:3306/mysql?useSSL=false&serverTimezone=UTC";

        for (String password : passwords) {
            System.out.println("\nПробуем пароль: '" + password + "1234");

            try {
                // Подключаемся к системной базе mysql
                Connection conn = DriverManager.getConnection(url, "root", password);

                System.out.println("✅ УСПЕХ! MySQL доступен с паролем: " + password);

                // Создаем нашу базу данных если её нет
                var stmt = conn.createStatement();
                stmt.execute("CREATE DATABASE IF NOT EXISTS auto_parts_store");
                System.out.println("✅ База данных 'auto_parts_store' создана/проверена");

                conn.close();

                // Теперь тестируем подключение к нашей базе
                testOurDatabase(password);
                return;

            } catch (Exception e) {
                System.out.println("❌ Не подошло: " + e.getMessage());
            }
        }

        System.out.println("\n❌ Ни один пароль не сработал!");
        System.out.println("\nЧто делать:");
        System.out.println("1. Откройте MySQL Workbench или командную строку");
        System.out.println("2. Проверьте пароль root пользователя");
        System.out.println("3. Запустите MySQL (Win+R → services.msc)");
    }

    private static void testOurDatabase(String password) {
        System.out.println("\n=== ТЕСТ НАШЕЙ БАЗЫ ДАННЫХ ===");

        try {
            String ourUrl = "jdbc:mysql://localhost:3306/auto_parts_store?useSSL=false&serverTimezone=UTC";
            Connection conn = DriverManager.getConnection(ourUrl, "root", password);

            System.out.println("✅ Подключение к auto_parts_store успешно!");

            // Создаем простую таблицу для теста
            var stmt = conn.createStatement();
            stmt.execute("CREATE TABLE IF NOT EXISTS test_table (id INT PRIMARY KEY, name VARCHAR(50))");
            System.out.println("✅ Тестовая таблица создана");

            stmt.execute("INSERT INTO test_table VALUES (1, 'test')");
            System.out.println("✅ Тестовые данные добавлены");

            var rs = stmt.executeQuery("SELECT * FROM test_table");
            while (rs.next()) {
                System.out.println("✅ Данные из БД: id=" + rs.getInt("id") + ", name=" + rs.getString("name"));
            }

            stmt.execute("DROP TABLE test_table");
            System.out.println("✅ Тестовая таблица удалена");

            conn.close();
            System.out.println("\n🎉 ВСЕ ТЕСТЫ ПРОЙДЕНЫ УСПЕШНО!");
            System.out.println("\nИспользуйте пароль: '" + password + "' в DatabaseConnection.java");

        } catch (Exception e) {
            System.err.println("❌ Ошибка теста нашей БД: " + e.getMessage());
        }
    }
}