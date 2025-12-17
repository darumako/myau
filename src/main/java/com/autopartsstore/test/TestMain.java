package com.autopartsstore.test;

import com.autopartsstore.dao.DatabaseConnection;
import com.autopartsstore.dao.DatabaseInitializer;
import com.autopartsstore.dao.PartDAO;
import com.autopartsstore.model.Part;

import javax.swing.*;

public class TestMain {
    public static void main(String[] args) {
        System.out.println("=== ТЕСТОВЫЙ ЗАПУСК СИСТЕМЫ ===\n");

        // Тест подключения
        System.out.println("1. Тестируем подключение к БД...");
        DatabaseConnection.testConnection();

        // Инициализация БД
        System.out.println("\n2. Инициализируем базу данных...");
        DatabaseInitializer.initializeDatabase();

        // Проверяем данные
        System.out.println("\n3. Проверяем данные в базе...");
        checkDatabaseData();

        // Запускаем GUI
        System.out.println("\n4. Запускаем графический интерфейс...");
        startGUI();
    }

    private static void checkDatabaseData() {
        PartDAO partDAO = new PartDAO();
        var parts = partDAO.getAllParts();

        if (parts.isEmpty()) {
            System.out.println("   ❌ В базе нет запчастей!");
            System.out.println("   Попробуйте:");
            System.out.println("   1. Запустить DatabaseInitializer с параметром --reset");
            System.out.println("   2. Запустить TestMain снова");
        } else {
            System.out.println("   ✅ Найдено запчастей: " + parts.size());
            System.out.println("\n   Примеры запчастей:");
            for (int i = 0; i < Math.min(3, parts.size()); i++) {
                Part part = parts.get(i);
                System.out.println("   - " + part.getName() + " (" + part.getSku() + ") - " +
                        part.getSellingPrice() + " руб.");
            }
        }
    }

    private static void startGUI() {
        SwingUtilities.invokeLater(() -> {
            try {
                // Проверяем, есть ли класс MainFrame
                Class.forName("com.autopartsstore.gui.MainFrame");

                com.autopartsstore.gui.MainFrame frame = new com.autopartsstore.gui.MainFrame();
                frame.setVisible(true);
                System.out.println("   ✅ GUI запущен успешно!");

            } catch (ClassNotFoundException e) {
                System.err.println("   ❌ Класс MainFrame не найден!");
                System.out.println("   Создайте файл MainFrame.java в пакете com.autopartsstore.gui");
                showSimpleWindow();
            } catch (Exception e) {
                System.err.println("   ❌ Ошибка запуска GUI: " + e.getMessage());
                showSimpleWindow();
            }
        });
    }

    private static void showSimpleWindow() {
        JFrame frame = new JFrame("Магазин автозапчастей");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(500, 300);

        JTextArea textArea = new JTextArea();
        textArea.setText("СИСТЕМА УПРАВЛЕНИЯ АВТОЗАПЧАСТЯМИ\n\n" +
                "Статус: База данных подключена\n" +
                "Для полного интерфейса:\n" +
                "1. Создайте класс MainFrame.java\n" +
                "2. Поместите его в пакет com.autopartsstore.gui\n" +
                "3. Запустите снова");
        textArea.setEditable(false);

        frame.add(new JScrollPane(textArea));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}