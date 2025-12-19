//package com.autopartsstore;

import com.autopartsstore.dao.DatabaseConnection;
import com.autopartsstore.dao.DatabaseInitializer;
import com.autopartsstore.dao.PartDAO;
import com.autopartsstore.model.Part;

import java.math.BigDecimal;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== СИСТЕМА УПРАВЛЕНИЯ АВТОЗАПЧАСТЯМИ ===\n");

        // 1. Тест подключения
        DatabaseConnection.testConnection();

        // 2. Инициализация БД
        DatabaseInitializer.initializeDatabase();

        // 3. Тест работы с запчастями
        testParts();

        System.out.println("\n✅ Система готова к работе!");
        System.out.println("Следующий шаг: создание графического интерфейса");
    }

    private static void testParts() {
        System.out.println("\n=== Тест работы с запчастями ===");

        PartDAO partDAO = new PartDAO();

        // Получить все запчасти
        var parts = partDAO.getAllParts();
        System.out.println("Всего запчастей в БД: " + parts.size());

        // Добавить новую запчасть
        Part newPart = new Part(
                "TEST-001",
                "Тестовая запчасть",
                "Описание тестовой запчасти",
                1, 1,
                new BigDecimal("1000.00"),
                new BigDecimal("1500.00"),
                10, 5,
                "TEST-1"
        );

        if (partDAO.addPart(newPart)) {
            System.out.println("Тестовая запчасть добавлена");
        }

        // Поиск запчастей
        var searchResults = partDAO.searchParts("фильтр");
        System.out.println("Найдено по 'фильтр': " + searchResults.size());
    }
}