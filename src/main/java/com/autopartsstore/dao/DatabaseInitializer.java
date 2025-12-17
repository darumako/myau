package com.autopartsstore.dao;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;

public class DatabaseInitializer {

    public static void initializeDatabase() {
        System.out.println("=== ИНИЦИАЛИЗАЦИЯ БАЗЫ ДАННЫХ ===");

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            // 1. Создаем таблицу suppliers (если не существует)
            System.out.println("1. Проверка/создание таблицы suppliers...");
            String createSuppliers = "CREATE TABLE IF NOT EXISTS suppliers (" +
                    "supplier_id INT PRIMARY KEY AUTO_INCREMENT," +
                    "name VARCHAR(100) NOT NULL," +
                    "contact_person VARCHAR(100)," +
                    "phone VARCHAR(20)," +
                    "email VARCHAR(100)," +
                    "address TEXT," +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci";
            stmt.executeUpdate(createSuppliers);
            System.out.println("   ✅ Таблица suppliers готова");

            // 2. Создаем таблицу categories
            System.out.println("2. Проверка/создание таблицы categories...");
            String createCategories = "CREATE TABLE IF NOT EXISTS categories (" +
                    "category_id INT PRIMARY KEY AUTO_INCREMENT," +
                    "name VARCHAR(100) NOT NULL," +
                    "description TEXT" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci";
            stmt.executeUpdate(createCategories);
            System.out.println("   ✅ Таблица categories готова");

            // 3. Создаем таблицу customers
            System.out.println("3. Проверка/создание таблицы customers...");
            String createCustomers = "CREATE TABLE IF NOT EXISTS customers (" +
                    "customer_id INT PRIMARY KEY AUTO_INCREMENT," +
                    "full_name VARCHAR(100) NOT NULL," +
                    "phone VARCHAR(20)," +
                    "email VARCHAR(100)," +
                    "address TEXT," +
                    "discount DECIMAL(5,2) DEFAULT 0," +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci";
            stmt.executeUpdate(createCustomers);
            System.out.println("   ✅ Таблица customers готова");

            // 4. Создаем таблицу parts
            System.out.println("4. Проверка/создание таблицы parts...");
            String createParts = "CREATE TABLE IF NOT EXISTS parts (" +
                    "part_id INT PRIMARY KEY AUTO_INCREMENT," +
                    "sku VARCHAR(50) UNIQUE NOT NULL," +
                    "name VARCHAR(200) NOT NULL," +
                    "description TEXT," +
                    "category_id INT," +
                    "supplier_id INT," +
                    "purchase_price DECIMAL(10,2)," +
                    "selling_price DECIMAL(10,2)," +
                    "quantity_in_stock INT DEFAULT 0," +
                    "min_stock_level INT DEFAULT 5," +
                    "location_in_store VARCHAR(50)," +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "FOREIGN KEY (category_id) REFERENCES categories(category_id) ON DELETE SET NULL," +
                    "FOREIGN KEY (supplier_id) REFERENCES suppliers(supplier_id) ON DELETE SET NULL" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci";
            stmt.executeUpdate(createParts);
            System.out.println("   ✅ Таблица parts готова");

            // 5. Создаем таблицу orders (ЗАКАЗЫ)
            System.out.println("5. Проверка/создание таблицы orders...");
            String createOrders = "CREATE TABLE IF NOT EXISTS orders (" +
                    "order_id INT PRIMARY KEY AUTO_INCREMENT," +
                    "customer_id INT," +
                    "order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "total_amount DECIMAL(10,2)," +
                    "status VARCHAR(20) DEFAULT 'pending'," +
                    "notes TEXT," +
                    "FOREIGN KEY (customer_id) REFERENCES customers(customer_id) ON DELETE CASCADE" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci";
            stmt.executeUpdate(createOrders);
            System.out.println("   ✅ Таблица orders готова");

            // 6. Создаем таблицу order_details (ДЕТАЛИ ЗАКАЗА)
            System.out.println("6. Проверка/создание таблицы order_details...");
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
            System.out.println("   ✅ Таблица order_details готова");

            // 7. Создаем таблицу sales (ПРОДАЖИ)
            System.out.println("7. Проверка/создание таблицы sales...");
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
            System.out.println("   ✅ Таблица sales готова");

            // 8. Проверяем, есть ли данные в таблицах
            System.out.println("\n8. Проверка данных в таблицах...");

            // Проверяем suppliers
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as count FROM suppliers");
            rs.next();
            int supplierCount = rs.getInt("count");
            System.out.println("   suppliers: " + supplierCount + " записей");

            // Проверяем categories
            rs = stmt.executeQuery("SELECT COUNT(*) as count FROM categories");
            rs.next();
            int categoryCount = rs.getInt("count");
            System.out.println("   categories: " + categoryCount + " записей");

            // Проверяем customers
            rs = stmt.executeQuery("SELECT COUNT(*) as count FROM customers");
            rs.next();
            int customersCount = rs.getInt("count");
            System.out.println("   customers: " + customersCount + " записей");

            // Проверяем parts
            rs = stmt.executeQuery("SELECT COUNT(*) as count FROM parts");
            rs.next();
            int partsCount = rs.getInt("count");
            System.out.println("   parts: " + partsCount + " записей");

            // Проверяем orders
            rs = stmt.executeQuery("SELECT COUNT(*) as count FROM orders");
            rs.next();
            int ordersCount = rs.getInt("count");
            System.out.println("   orders: " + ordersCount + " записей");

            // 9. Добавляем тестовые данные, если таблицы пустые
            if (supplierCount == 0 || categoryCount == 0 || customersCount == 0 || partsCount == 0) {
                System.out.println("\n9. Добавление тестовых данных...");
                insertTestData(stmt);
            } else {
                System.out.println("\n✅ Данные уже есть в базе. Пропускаем добавление тестовых.");
            }

            // 10. Создаем индексы для улучшения производительности
            System.out.println("\n10. Создание индексов...");
            createIndexes(stmt);

            System.out.println("\n🎉 БАЗА ДАННЫХ ГОТОВА К РАБОТЕ!");
            System.out.println("=================================");

        } catch (Exception e) {
            System.err.println("❌ Ошибка инициализации: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void insertTestData(Statement stmt) throws Exception {
        try {
            // 1. Поставщики
            System.out.println("   Добавляем поставщиков...");
            stmt.executeUpdate("INSERT INTO suppliers (name, contact_person, phone, email, address) VALUES " +
                    "('AutoParts Supply', 'Иван Иванов', '+79991234567', 'info@autoparts.ru', 'Москва, ул. Промышленная, 15')," +
                    "('CarTech Components', 'Мария Сидорова', '+79997654321', 'sales@cartech.ru', 'Санкт-Петербург, пр. Технический, 42')," +
                    "('MotoMaster Ltd.', 'Алексей Козлов', '+79995556677', 'order@motomaster.ru', 'Казань, ул. Автозаводская, 8')");
            System.out.println("   ✅ Поставщики добавлены");

            // 2. Категории
            System.out.println("   Добавляем категории...");
            stmt.executeUpdate("INSERT INTO categories (name, description) VALUES " +
                    "('Тормозная система', 'Тормозные колодки, диски, суппорты')," +
                    "('Двигатель', 'Фильтры, прокладки, ремни')," +
                    "('Электрика', 'Аккумуляторы, генераторы, провода')," +
                    "('Подвеска', 'Амортизаторы, пружины, рычаги')," +
                    "('Кузовные детали', 'Фары, бампера, стекла')");
            System.out.println("   ✅ Категории добавлены");

            // 3. Клиенты
            System.out.println("   Добавляем клиентов...");
            stmt.executeUpdate("INSERT INTO customers (full_name, phone, email, address, discount) VALUES " +
                    "('Сергей Николаев', '+79031234567', 'sergey@mail.ru', 'Москва, ул. Ленина, 45', 5.00)," +
                    "('Ольга Васнецова', '+79049876543', 'olga@gmail.com', 'Москва, пр. Мира, 12', 3.00)," +
                    "('Алексей Петров', '+79051112233', 'alex@yandex.ru', 'Москва, ул. Пушкина, 10', 0.00)," +
                    "('Мария Соколова', '+79062223344', 'maria@mail.ru', 'Москва, ул. Тверская, 25', 7.50)," +
                    "('Дмитрий Иванов', '+79073334455', 'dmitry@gmail.com', 'Москва, ул. Арбат, 15', 10.00)");
            System.out.println("   ✅ Клиенты добавлены");

            // 4. Запчасти
            System.out.println("   Добавляем запчасти...");
            stmt.executeUpdate("INSERT INTO parts (sku, name, description, category_id, supplier_id, " +
                    "purchase_price, selling_price, quantity_in_stock, min_stock_level, location_in_store) VALUES " +
                    "('BR001', 'Тормозные колодки Brembo', 'Передние колодки для VW Golf', 1, 1, 1500.00, 2500.00, 10, 5, 'A1')," +
                    "('OF002', 'Масляный фильтр Bosch', 'Фильтр масляный для Toyota Camry', 2, 2, 300.00, 600.00, 25, 10, 'B3')," +
                    "('BT003', 'Аккумулятор Varta', 'Аккумулятор 60Ah для большинства авто', 3, 1, 4000.00, 6500.00, 5, 3, 'C2')," +
                    "('SP004', 'Амортизатор Sachs', 'Амортизатор задний для Ford Focus', 4, 3, 2500.00, 4000.00, 8, 4, 'D4')," +
                    "('HL005', 'Фара передняя левая', 'Фара для Renault Logan', 5, 2, 1500.00, 2800.00, 3, 2, 'E1')," +
                    "('BR006', 'Тормозные диски', 'Диски передние для Lada Vesta', 1, 1, 2000.00, 3500.00, 6, 3, 'A2')," +
                    "('OF007', 'Воздушный фильтр', 'Фильтр воздушный для KIA Rio', 2, 2, 400.00, 800.00, 15, 8, 'B4')," +
                    "('BT008', 'Свечи зажигания NGK', 'Свечи для бензиновых двигателей', 3, 3, 200.00, 400.00, 30, 15, 'C3')," +
                    "('SP009', 'Сайлентблок', 'Сайлентблок передний для Hyundai Solaris', 4, 1, 800.00, 1500.00, 12, 6, 'D5')," +
                    "('HL010', 'Бампер передний', 'Бампер для Skoda Octavia', 5, 2, 3500.00, 6000.00, 2, 1, 'E2')");
            System.out.println("   ✅ Запчасти добавлены");

            // 5. Тестовые заказы (опционально)
            System.out.println("   Добавляем тестовые заказы...");
            try {
                stmt.executeUpdate("INSERT INTO orders (customer_id, total_amount, status, notes) VALUES " +
                        "(1, 6500.00, 'completed', 'Срочный заказ')," +
                        "(2, 2800.00, 'processing', 'Предоплата 50%')," +
                        "(3, 4000.00, 'pending', 'Самовывоз')");

                stmt.executeUpdate("INSERT INTO order_details (order_id, part_id, quantity, unit_price, subtotal) VALUES " +
                        "(1, 3, 1, 6500.00, 6500.00)," +  // Аккумулятор
                        "(2, 5, 1, 2800.00, 2800.00)," +  // Фара
                        "(3, 4, 1, 4000.00, 4000.00)");   // Амортизатор

                stmt.executeUpdate("INSERT INTO sales (order_id, payment_method, amount_paid, change_amount) VALUES " +
                        "(1, 'card', 6500.00, 0.00)");

                System.out.println("   ✅ Тестовые заказы добавлены");

            } catch (Exception e) {
                System.out.println("   ⚠️ Не удалось добавить тестовые заказы: " + e.getMessage());
            }

            System.out.println("\n✅ Тестовые данные успешно добавлены!");

        } catch (Exception e) {
            System.err.println("   ❌ Ошибка добавления тестовых данных: " + e.getMessage());
            // Продолжаем выполнение даже при ошибке
        }
    }

    private static void createIndexes(Statement stmt) {
        String[] indexes = {
                "CREATE INDEX IF NOT EXISTS idx_parts_sku ON parts(sku)",
                "CREATE INDEX IF NOT EXISTS idx_parts_name ON parts(name)",
                "CREATE INDEX IF NOT EXISTS idx_parts_category ON parts(category_id)",
                "CREATE INDEX IF NOT EXISTS idx_parts_supplier ON parts(supplier_id)",

                "CREATE INDEX IF NOT EXISTS idx_customers_name ON customers(full_name)",
                "CREATE INDEX IF NOT EXISTS idx_customers_phone ON customers(phone)",
                "CREATE INDEX IF NOT EXISTS idx_customers_email ON customers(email)",

                "CREATE INDEX IF NOT EXISTS idx_suppliers_name ON suppliers(name)",

                "CREATE INDEX IF NOT EXISTS idx_orders_customer ON orders(customer_id)",
                "CREATE INDEX IF NOT EXISTS idx_orders_date ON orders(order_date)",
                "CREATE INDEX IF NOT EXISTS idx_orders_status ON orders(status)",

                "CREATE INDEX IF NOT EXISTS idx_order_details_order ON order_details(order_id)",
                "CREATE INDEX IF NOT EXISTS idx_order_details_part ON order_details(part_id)",

                "CREATE INDEX IF NOT EXISTS idx_sales_order ON sales(order_id)"
        };

        for (String sql : indexes) {
            try {
                stmt.executeUpdate(sql);
                System.out.println("   ✅ Индекс создан: " + sql.substring(0, Math.min(50, sql.length())) + "...");
            } catch (Exception e) {
                // Игнорируем ошибки если индекс уже существует
            }
        }
    }

    /**
     * Сбросить базу данных (удалить все таблицы)
     * ВНИМАНИЕ: Удаляет все данные!
     */
    public static void resetDatabase() {
        System.out.println("=== СБРОС БАЗЫ ДАННЫХ ===");
        System.out.println("⚠️  ВНИМАНИЕ: Все данные будут удалены!");

        // Подтверждение через консоль (без GUI)
        System.out.print("Вы уверены, что хотите удалить все данные? (yes/no): ");
        try {
            java.util.Scanner scanner = new java.util.Scanner(System.in);
            String confirm = scanner.nextLine().trim().toLowerCase();

            if (!confirm.equals("yes") && !confirm.equals("y")) {
                System.out.println("❌ Сброс отменен");
                return;
            }
        } catch (Exception e) {
            System.out.println("⚠️  Не удалось прочитать подтверждение. Отмена.");
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            // Удаляем таблицы в правильном порядке (из-за foreign keys)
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
                    System.out.println("✅ Таблица удалена: " + sql.substring(13));
                } catch (Exception e) {
                    // Игнорируем ошибки
                }
            }

            System.out.println("\n✅ Все таблицы удалены!");
            System.out.println("\nЗапустите initializeDatabase() для создания новой структуры.");

        } catch (Exception e) {
            System.err.println("❌ Ошибка сброса: " + e.getMessage());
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

            System.out.println("Проверяем наличие таблиц:");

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
                }
            }

            // Проверяем foreign keys
            System.out.println("\nПроверяем связи между таблицами:");
            checkForeignKey(stmt, "parts", "category_id", "categories", "category_id");
            checkForeignKey(stmt, "parts", "supplier_id", "suppliers", "supplier_id");
            checkForeignKey(stmt, "orders", "customer_id", "customers", "customer_id");
            checkForeignKey(stmt, "order_details", "order_id", "orders", "order_id");
            checkForeignKey(stmt, "order_details", "part_id", "parts", "part_id");
            checkForeignKey(stmt, "sales", "order_id", "orders", "order_id");

        } catch (Exception e) {
            System.err.println("❌ Ошибка проверки структуры: " + e.getMessage());
        }
    }

    private static void checkForeignKey(Statement stmt, String table, String column,
                                        String refTable, String refColumn) {
        try {
            String sql = String.format(
                    "SELECT COUNT(*) as count FROM %s WHERE %s IS NOT NULL " +
                            "AND %s NOT IN (SELECT %s FROM %s)",
                    table, column, column, refColumn, refTable
            );

            ResultSet rs = stmt.executeQuery(sql);
            if (rs.next() && rs.getInt("count") == 0) {
                System.out.println("   ✅ " + table + "." + column + " → " + refTable + "." + refColumn);
            } else {
                System.out.println("   ⚠️  " + table + "." + column + " → " + refTable + "." + refColumn +
                        " (есть некорректные ссылки)");
            }
            rs.close();
        } catch (Exception e) {
            System.out.println("   ❌ " + table + "." + column + " → " + refTable + "." + refColumn +
                    " (ошибка проверки)");
        }
    }

    /**
     * Создать резервную копию базы данных
     */
    public static void createBackup() {
        System.out.println("=== СОЗДАНИЕ РЕЗЕРВНОЙ КОПИИ ===");

        String backupFile = "auto_parts_backup_" +
                new java.text.SimpleDateFormat("yyyyMMdd_HHmmss").format(new java.util.Date()) + ".sql";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            java.io.FileWriter writer = new java.io.FileWriter(backupFile);

            // Сохраняем структуру таблиц
            writer.write("-- Резервная копия базы данных auto_parts_store\n");
            writer.write("-- Создана: " + new java.util.Date() + "\n\n");

            String[] tables = {"suppliers", "categories", "customers", "parts", "orders", "order_details", "sales"};

            for (String table : tables) {
                writer.write("\n-- Таблица: " + table + "\n");

                // Получаем данные
                ResultSet rs = stmt.executeQuery("SELECT * FROM " + table);
                java.sql.ResultSetMetaData metaData = rs.getMetaData();
                int columnCount = metaData.getColumnCount();

                // Генерируем INSERT команды
                while (rs.next()) {
                    writer.write("INSERT INTO " + table + " VALUES (");
                    for (int i = 1; i <= columnCount; i++) {
                        String value = rs.getString(i);
                        if (value == null) {
                            writer.write("NULL");
                        } else {
                            writer.write("'" + value.replace("'", "''") + "'");
                        }
                        if (i < columnCount) writer.write(", ");
                    }
                    writer.write(");\n");
                }
                rs.close();
            }

            writer.close();
            System.out.println("✅ Резервная копия создана: " + backupFile);

        } catch (Exception e) {
            System.err.println("❌ Ошибка создания резервной копии: " + e.getMessage());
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
                case "--backup":
                    createBackup();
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
        System.out.println("  (без команды)  - Инициализировать базу данных");
        System.out.println("  --reset        - Сбросить базу данных (удалить все)");
        System.out.println("  --check        - Проверить структуру базы");
        System.out.println("  --backup       - Создать резервную копию");
        System.out.println("  --help         - Показать эту справку");
    }
}