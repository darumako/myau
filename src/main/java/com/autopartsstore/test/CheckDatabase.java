package com.autopartsstore.test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class CheckDatabase {
    public static void main(String[] args) {
        System.out.println("=== ПРОВЕРКА СОСТОЯНИЯ БАЗЫ ДАННЫХ ===\n");

        String url = "jdbc:mysql://localhost:3306/auto_parts_store?useSSL=false";

        try (Connection conn = DriverManager.getConnection(url, "root", "");
             Statement stmt = conn.createStatement()) {

            System.out.println("1. Подключение к базе... ✅");

            // Проверяем существование таблиц
            String[] tables = {"suppliers", "categories", "parts", "customers"};

            for (String table : tables) {
                try {
                    ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as count FROM " + table);
                    if (rs.next()) {
                        int count = rs.getInt("count");
                        System.out.println("2. Таблица " + table + ": " + count + " записей");
                    }
                    rs.close();
                } catch (Exception e) {
                    System.out.println("2. Таблица " + table + ": ❌ НЕ СУЩЕСТВУЕТ");
                }
            }

            // Проверяем конкретно таблицу parts
            System.out.println("\n3. Детальная проверка таблицы parts:");
            try {
                ResultSet rs = stmt.executeQuery("DESCRIBE parts");
                System.out.println("   Структура таблицы parts:");
                while (rs.next()) {
                    System.out.println("   - " + rs.getString("Field") + " : " + rs.getString("Type"));
                }
                rs.close();

                // Проверяем данные
                rs = stmt.executeQuery("SELECT sku, name, selling_price FROM parts LIMIT 5");
                System.out.println("\n   Данные в таблице parts:");
                int rowCount = 0;
                while (rs.next()) {
                    rowCount++;
                    System.out.println("   - " + rs.getString("sku") + " : " +
                            rs.getString("name") + " - " +
                            rs.getDouble("selling_price") + " руб.");
                }

                if (rowCount == 0) {
                    System.out.println("   ❌ Таблица пустая! Нужно добавить данные.");
                    System.out.println("\n   Запустите этот SQL вручную:");
                    System.out.println("   INSERT INTO parts (sku, name, category_id, supplier_id, selling_price) VALUES");
                    System.out.println("   ('TEST001', 'Тестовая запчасть', 1, 1, 1000.00)");
                }

            } catch (Exception e) {
                System.out.println("   ❌ Ошибка: " + e.getMessage());
            }

        } catch (Exception e) {
            System.err.println("❌ Не удалось подключиться к базе: " + e.getMessage());
        }
    }
}