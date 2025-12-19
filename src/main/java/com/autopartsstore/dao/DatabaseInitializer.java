package com.autopartsstore.dao;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DatabaseInitializer {

    public static void initializeDatabase() {
        System.out.println("=== ИНИЦИАЛИЗАЦИЯ БАЗЫ ДАННЫХ (UTF-8) ===");

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            // Устанавливаем кодировку UTF-8 для сессии
            setUtf8Encoding(stmt);

            // Создаем таблицы
            createTables(stmt);

            // Проверяем данные
            checkAndInsertTestData(stmt);

            // Создаем индексы
            createIndexes(stmt);

            // Проверяем кодировку
            verifyEncoding(stmt);

            System.out.println("\n🎉 БАЗА ДАННЫХ ГОТОВА К РАБОТЕ! (UTF-8)");
            System.out.println("==========================================");

        } catch (Exception e) {
            System.err.println("❌ Ошибка инициализации: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void setUtf8Encoding(Statement stmt) throws SQLException {
        System.out.println("1. Установка кодировки UTF-8...");
        stmt.execute("SET NAMES 'utf8mb4'");
        stmt.execute("SET CHARACTER SET utf8mb4");
        stmt.execute("SET character_set_client = 'utf8mb4'");
        stmt.execute("SET character_set_connection = 'utf8mb4'");
        stmt.execute("SET character_set_results = 'utf8mb4'");
        stmt.execute("SET collation_connection = 'utf8mb4_unicode_ci'");
        System.out.println("   ✅ Кодировка установлена: utf8mb4");
    }

    private static void createTables(Statement stmt) throws SQLException {
        System.out.println("\n2. Создание таблиц...");

        // 1. Таблица suppliers
        System.out.println("   Создаем таблицу suppliers...");
        String createSuppliers = "CREATE TABLE IF NOT EXISTS suppliers (" +
                "supplier_id INT PRIMARY KEY AUTO_INCREMENT," +
                "name VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL," +
                "contact_person VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci," +
                "phone VARCHAR(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci," +
                "email VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci," +
                "address TEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci";
        stmt.executeUpdate(createSuppliers);
        System.out.println("   ✅ Таблица suppliers создана");

        // 2. Таблица categories
        System.out.println("   Создаем таблицу categories...");
        String createCategories = "CREATE TABLE IF NOT EXISTS categories (" +
                "category_id INT PRIMARY KEY AUTO_INCREMENT," +
                "name VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL," +
                "description TEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci";
        stmt.executeUpdate(createCategories);
        System.out.println("   ✅ Таблица categories создана");

        // 3. Таблица customers (КРИТИЧЕСКИ ВАЖНАЯ!)
        System.out.println("   Создаем таблицу customers (UTF-8)...");
        String createCustomers = "CREATE TABLE IF NOT EXISTS customers (" +
                "customer_id INT PRIMARY KEY AUTO_INCREMENT," +
                "full_name VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL," +
                "phone VARCHAR(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci," +
                "email VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci," +
                "address TEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci," +
                "discount DECIMAL(5,2) DEFAULT 0," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci";
        stmt.executeUpdate(createCustomers);
        System.out.println("   ✅ Таблица customers создана (UTF-8)");

        // 4. Таблица parts
        System.out.println("   Создаем таблицу parts...");
        String createParts = "CREATE TABLE IF NOT EXISTS parts (" +
                "part_id INT PRIMARY KEY AUTO_INCREMENT," +
                "sku VARCHAR(50) UNIQUE NOT NULL," +
                "name VARCHAR(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL," +
                "description TEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci," +
                "category_id INT," +
                "supplier_id INT," +
                "purchase_price DECIMAL(10,2)," +
                "selling_price DECIMAL(10,2)," +
                "quantity_in_stock INT DEFAULT 0," +
                "min_stock_level INT DEFAULT 5," +
                "location_in_store VARCHAR(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "FOREIGN KEY (category_id) REFERENCES categories(category_id) ON DELETE SET NULL," +
                "FOREIGN KEY (supplier_id) REFERENCES suppliers(supplier_id) ON DELETE SET NULL" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci";
        stmt.executeUpdate(createParts);
        System.out.println("   ✅ Таблица parts создана");

        // 5. Таблица orders
        System.out.println("   Создаем таблицу orders...");
        String createOrders = "CREATE TABLE IF NOT EXISTS orders (" +
                "order_id INT PRIMARY KEY AUTO_INCREMENT," +
                "customer_id INT," +
                "order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "total_amount DECIMAL(10,2)," +
                "status VARCHAR(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT 'pending'," +
                "notes TEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci," +
                "FOREIGN KEY (customer_id) REFERENCES customers(customer_id) ON DELETE CASCADE" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci";
        stmt.executeUpdate(createOrders);
        System.out.println("   ✅ Таблица orders создана");

        // 6. Таблица order_details
        System.out.println("   Создаем таблицу order_details...");
        String createOrderDetails = "CREATE TABLE IF NOT EXISTS order_details (" +
                "order_detail_id INT PRIMARY KEY AUTO_INCREMENT," +
                "order_id INT," +
                "part_id INT," +
                "quantity INT NOT NULL," +
                "unit_price DECIMAL(10,2)," +
                "subtotal DECIMAL(10,2)," +
                "FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE," +
                "FOREIGN KEY (part_id) REFERENCES parts(part_id) ON DELETE CASCADE" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci";
        stmt.executeUpdate(createOrderDetails);
        System.out.println("   ✅ Таблица order_details создана");

        // 7. Таблица sales
        System.out.println("   Создаем таблицу sales...");
        String createSales = "CREATE TABLE IF NOT EXISTS sales (" +
                "sale_id INT PRIMARY KEY AUTO_INCREMENT," +
                "order_id INT UNIQUE," +
                "sale_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "payment_method ENUM('cash', 'card', 'transfer') DEFAULT 'cash'," +
                "amount_paid DECIMAL(10,2)," +
                "change_amount DECIMAL(10,2)," +
                "FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci";
        stmt.executeUpdate(createSales);
        System.out.println("   ✅ Таблица sales создана");
    }

    private static void checkAndInsertTestData(Statement stmt) throws SQLException {
        System.out.println("\n3. Проверка и добавление тестовых данных...");

        // Проверяем, есть ли данные
        String[] tables = {"suppliers", "categories", "customers", "parts"};
        boolean needsData = false;

        for (String table : tables) {
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as count FROM " + table);
            rs.next();
            int count = rs.getInt("count");
            System.out.println("   " + table + ": " + count + " записей");
            if (count == 0) needsData = true;
            rs.close();
        }

        if (needsData) {
            System.out.println("\n   Добавляем тестовые данные...");
            insertTestData(stmt);
        } else {
            System.out.println("\n   ✅ Данные уже есть в базе");
        }
    }

    private static void insertTestData(Statement stmt) {
        try {
            // 1. Поставщики
            System.out.println("   Добавляем поставщиков...");
            stmt.executeUpdate("INSERT INTO suppliers (name, contact_person, phone, email, address) VALUES " +
                    "('АвтоДетали Поставка', 'Иван Иванов', '+79991234567', 'info@autoparts.ru', 'Москва, ул. Промышленная, 15')," +
                    "('КарТек Компоненты', 'Мария Сидорова', '+79997654321', 'sales@cartech.ru', 'Санкт-Петербург, пр. Технический, 42')," +
                    "('МотоМастер Лтд.', 'Алексей Козлов', '+79995556677', 'order@motomaster.ru', 'Казань, ул. Автозаводская, 8')");

            // 2. Категории
            System.out.println("   Добавляем категории...");
            stmt.executeUpdate("INSERT INTO categories (name, description) VALUES " +
                    "('Тормозная система', 'Тормозные колодки, диски, суппорты')," +
                    "('Двигатель', 'Фильтры, прокладки, ремни')," +
                    "('Электрика', 'Аккумуляторы, генераторы, провода')," +
                    "('Подвеска', 'Амортизаторы, пружины, рычаги')," +
                    "('Кузовные детали', 'Фары, бампера, стекла')");

            // 3. Клиенты (важные тестовые данные на русском)
            System.out.println("   Добавляем клиентов...");
            stmt.executeUpdate("INSERT INTO customers (full_name, phone, email, address, discount) VALUES " +
                    "('Сергей Николаев', '+79031234567', 'sergey@mail.ru', 'Москва, ул. Ленина, 45', 5.00)," +
                    "('Ольга Васнецова', '+79049876543', 'olga@gmail.com', 'Москва, пр. Мира, 12', 3.00)," +
                    "('Алексей Петров', '+79051112233', 'alex@yandex.ru', 'Москва, ул. Пушкина, 10', 0.00)," +
                    "('Мария Соколова', '+79062223344', 'maria@mail.ru', 'Москва, ул. Тверская, 25', 7.50)," +
                    "('Дмитрий Иванов', '+79073334455', 'dmitry@gmail.com', 'Москва, ул. Арбат, 15', 10.00)");

            // 4. Запчасти
            System.out.println("   Добавляем запчасти...");
            stmt.executeUpdate("INSERT INTO parts (sku, name, description, category_id, supplier_id, " +
                    "purchase_price, selling_price, quantity_in_stock, min_stock_level, location_in_store) VALUES " +
                    "('BR001', 'Тормозные колодки Brembo', 'Передние колодки для VW Golf', 1, 1, 1500.00, 2500.00, 10, 5, 'A1')," +
                    "('OF002', 'Масляный фильтр Bosch', 'Фильтр масляный для Toyota Camry', 2, 2, 300.00, 600.00, 25, 10, 'B3')," +
                    "('BT003', 'Аккумулятор Varta', 'Аккумулятор 60Ah для большинства авто', 3, 1, 4000.00, 6500.00, 5, 3, 'C2')," +
                    "('SP004', 'Амортизатор Sachs', 'Амортизатор задний для Ford Focus', 4, 3, 2500.00, 4000.00, 8, 4, 'D4')," +
                    "('HL005', 'Фара передняя левая', 'Фара для Renault Logan', 5, 2, 1500.00, 2800.00, 3, 2, 'E1')");

            System.out.println("   ✅ Тестовые данные добавлены (UTF-8)");

        } catch (SQLException e) {
            System.err.println("   ❌ Ошибка добавления тестовых данных: " + e.getMessage());
        }
    }

    private static void createIndexes(Statement stmt) {
        System.out.println("\n4. Создание индексов...");

        String[] indexes = {
                // Для customers
                "CREATE INDEX IF NOT EXISTS idx_customers_name ON customers(full_name)",
                "CREATE INDEX IF NOT EXISTS idx_customers_phone ON customers(phone)",
                "CREATE INDEX IF NOT EXISTS idx_customers_email ON customers(email)",

                // Для parts
                "CREATE INDEX IF NOT EXISTS idx_parts_sku ON parts(sku)",
                "CREATE INDEX IF NOT EXISTS idx_parts_name ON parts(name)",
                "CREATE INDEX IF NOT EXISTS idx_parts_category ON parts(category_id)",
                "CREATE INDEX IF NOT EXISTS idx_parts_supplier ON parts(supplier_id)",

                // Для orders
                "CREATE INDEX IF NOT EXISTS idx_orders_customer ON orders(customer_id)",
                "CREATE INDEX IF NOT EXISTS idx_orders_date ON orders(order_date)",
                "CREATE INDEX IF NOT EXISTS idx_orders_status ON orders(status)"
        };

        int created = 0;
        for (String sql : indexes) {
            try {
                stmt.executeUpdate(sql);
                created++;
            } catch (Exception e) {
                // Индекс уже существует
            }
        }

        System.out.println("   ✅ Создано индексов: " + created);
    }

    private static void verifyEncoding(Statement stmt) throws SQLException {
        System.out.println("\n5. Проверка кодировки...");

        // Проверяем кодировку таблицы customers
        ResultSet rs = stmt.executeQuery(
                "SELECT TABLE_COLLATION " +
                        "FROM INFORMATION_SCHEMA.TABLES " +
                        "WHERE TABLE_SCHEMA = 'auto_parts_store' AND TABLE_NAME = 'customers'"
        );

        if (rs.next()) {
            String collation = rs.getString("TABLE_COLLATION");
            System.out.println("   Кодировка таблицы customers: " + collation);

            if (collation != null && collation.toLowerCase().contains("utf8mb4")) {
                System.out.println("   ✅ Таблица customers в правильной кодировке");
            } else {
                System.err.println("   ❌ ВНИМАНИЕ: Таблица customers не в UTF-8!");
                System.err.println("   Запустите --force-recreate для исправления");
            }
        }

        // Тестовый запрос русских данных
        rs = stmt.executeQuery("SELECT full_name FROM customers WHERE full_name LIKE '%Сергей%'");
        if (rs.next()) {
            String name = rs.getString(1);
            System.out.println("   Тестовый запрос: " + name);

            if (name.contains("?")) {
                System.err.println("   ❌ ОШИБКА: Обнаружены '?' вместо русских букв!");
            } else if (name.contains("Сергей")) {
                System.out.println("   ✅ Русские символы читаются правильно");
            }
        }
    }

    /**
     * Полная пересоздание базы данных с UTF-8
     */
    public static void forceRecreateDatabase() {
        System.out.println("=== ПЕРЕСОЗДАНИЕ БАЗЫ ДАННЫХ С UTF-8 ===");
        System.out.println("⚠️  Все данные будут удалены!");

        System.out.print("Продолжить? (yes/no): ");
        try {
            java.util.Scanner scanner = new java.util.Scanner(System.in, "UTF-8");
            String input = scanner.nextLine().trim();

            if (!input.equalsIgnoreCase("yes") && !input.equalsIgnoreCase("y")) {
                System.out.println("❌ Отменено пользователем");
                return;
            }
        } catch (Exception e) {
            System.out.println("⚠️  Ошибка чтения ввода. Продолжаем...");
        }

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            // Удаляем все таблицы (в правильном порядке)
            System.out.println("\n1. Удаление существующих таблиц...");
            String[] tables = {"sales", "order_details", "orders", "parts", "customers", "categories", "suppliers"};

            for (String table : tables) {
                try {
                    stmt.execute("DROP TABLE IF EXISTS " + table);
                    System.out.println("   Удалена: " + table);
                } catch (Exception e) {
                    // Игнорируем
                }
            }

            // Теперь создаем таблицы заново
            System.out.println("\n2. Создание таблиц с UTF-8...");
            createTables(stmt);

            // Добавляем тестовые данные
            System.out.println("\n3. Добавление тестовых данных...");
            insertTestData(stmt);

            System.out.println("\n✅ База данных полностью пересоздана с UTF-8!");

        } catch (Exception e) {
            System.err.println("❌ Ошибка пересоздания: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Проверить структуру базы данных
     */
    public static void checkDatabaseStructure() {
        System.out.println("=== ПРОВЕРКА СТРУКТУРЫ БАЗЫ ДАННЫХ ===");

        String[] expectedTables = {
                "suppliers", "categories", "customers", "parts",
                "orders", "order_details", "sales"
        };

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            System.out.println("Таблицы в базе данных:");
            boolean allOk = true;

            for (String table : expectedTables) {
                try {
                    ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as count FROM " + table);
                    if (rs.next()) {
                        int count = rs.getInt("count");
                        System.out.println("   ✅ " + table + ": существует (" + count + " записей)");
                    }
                    rs.close();
                } catch (Exception e) {
                    System.out.println("   ❌ " + table + ": НЕ СУЩЕСТВУЕТ");
                    allOk = false;
                }
            }

            if (allOk) {
                System.out.println("\n✅ Все таблицы существуют");
            } else {
                System.out.println("\n⚠️  Некоторые таблицы отсутствуют");
                System.out.println("Запустите initializeDatabase() для создания");
            }

            // Проверяем кодировку
            verifyEncoding(stmt);

        } catch (Exception e) {
            System.err.println("❌ Ошибка проверки структуры: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Сбросить базу данных (удалить все)
     */
    public static void resetDatabase() {
        System.out.println("=== СБРОС БАЗЫ ДАННЫХ ===");
        System.out.println("⚠️  ВНИМАНИЕ: Все данные будут удалены!");

        System.out.print("Вы уверены? (yes/no): ");
        try {
            java.util.Scanner scanner = new java.util.Scanner(System.in, "UTF-8");
            if (!scanner.nextLine().trim().equalsIgnoreCase("yes")) {
                System.out.println("❌ Отменено");
                return;
            }
        } catch (Exception e) {
            System.out.println("⚠️  Ошибка чтения. Отмена.");
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            String[] dropTables = {
                    "DROP TABLE IF EXISTS sales",
                    "DROP TABLE IF EXISTS order_details",
                    "DROP TABLE IF EXISTS orders",
                    "DROP TABLE IF EXISTS parts",
                    "DROP TABLE IF EXISTS customers",
                    "DROP TABLE IF EXISTS categories",
                    "DROP TABLE IF EXISTS suppliers"
            };

            for (String sql : dropTables) {
                try {
                    stmt.executeUpdate(sql);
                } catch (Exception e) {
                    // Игнорируем
                }
            }

            System.out.println("✅ Все таблицы удалены");

        } catch (Exception e) {
            System.err.println("❌ Ошибка сброса: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            String command = args[0].toLowerCase();

            switch (command) {
                case "--reset":
                    resetDatabase();
                    break;
                case "--check":
                    checkDatabaseStructure();
                    break;
                case "--force-recreate":
                    forceRecreateDatabase();
                    break;
                case "--help":
                    showHelp();
                    break;
                default:
                    System.out.println("Неизвестная команда: " + command);
                    showHelp();
            }
        } else {
            // По умолчанию инициализируем базу
            initializeDatabase();
        }
    }

    private static void showHelp() {
        System.out.println("Использование: DatabaseInitializer [команда]");
        System.out.println("Команды:");
        System.out.println("  (без команды)        - Инициализировать базу данных");
        System.out.println("  --reset              - Сбросить базу данных (удалить все)");
        System.out.println("  --check              - Проверить структуру базы");
        System.out.println("  --force-recreate     - Пересоздать базу с UTF-8 (решает проблему с ???)");
        System.out.println("  --help               - Показать эту справку");
    }
}