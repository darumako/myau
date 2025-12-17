package com.autopartsstore.dao;

import com.autopartsstore.model.Supplier;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object для работы с поставщиками
 * Реализует CRUD операции для таблицы suppliers
 */
public class SupplierDAO {

    /**
     * Получить всех поставщиков из базы данных
     * @return список объектов Supplier
     */
    public List<Supplier> getAllSuppliers() {
        List<Supplier> suppliers = new ArrayList<>();
        String sql = "SELECT * FROM suppliers ORDER BY name";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Supplier supplier = mapResultSetToSupplier(rs);
                suppliers.add(supplier);
            }

            System.out.println("✅ Получено поставщиков: " + suppliers.size());

        } catch (SQLException e) {
            System.err.println("❌ Ошибка получения поставщиков: " + e.getMessage());
            e.printStackTrace();
        }

        return suppliers;
    }

    /**
     * Получить поставщика по ID
     * @param supplierId ID поставщика
     * @return объект Supplier или null если не найден
     */
    public Supplier getSupplierById(int supplierId) {
        String sql = "SELECT * FROM suppliers WHERE supplier_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, supplierId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToSupplier(rs);
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Ошибка получения поставщика по ID: " + e.getMessage());
        }

        return null;
    }

    /**
     * Найти поставщиков по имени или контактному лицу
     * @param keyword ключевое слово для поиска
     * @return список найденных поставщиков
     */
    public List<Supplier> searchSuppliers(String keyword) {
        List<Supplier> suppliers = new ArrayList<>();
        String sql = "SELECT * FROM suppliers WHERE name LIKE ? OR contact_person LIKE ? OR email LIKE ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    suppliers.add(mapResultSetToSupplier(rs));
                }
            }

            System.out.println("✅ Найдено поставщиков по запросу '" + keyword + "': " + suppliers.size());

        } catch (SQLException e) {
            System.err.println("❌ Ошибка поиска поставщиков: " + e.getMessage());
        }

        return suppliers;
    }

    /**
     * Добавить нового поставщика в базу данных
     * @param supplier объект Supplier для добавления
     * @return true если успешно, false если ошибка
     */
    public boolean addSupplier(Supplier supplier) {
        String sql = "INSERT INTO suppliers (name, contact_person, phone, email, address) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            setSupplierParameters(pstmt, supplier);
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                // Получаем сгенерированный ID
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        supplier.setSupplierId(generatedKeys.getInt(1));
                        System.out.println("✅ Поставщик добавлен с ID: " + supplier.getSupplierId());
                    }
                }
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Ошибка добавления поставщика: " + e.getMessage());
            if (e.getMessage().contains("Duplicate entry")) {
                System.err.println("Поставщик с таким именем уже существует!");
            }
        }

        return false;
    }

    /**
     * Обновить данные поставщика
     * @param supplier объект Supplier с обновленными данными
     * @return true если успешно, false если ошибка
     */
    public boolean updateSupplier(Supplier supplier) {
        String sql = "UPDATE suppliers SET name = ?, contact_person = ?, phone = ?, " +
                "email = ?, address = ? WHERE supplier_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            setSupplierParameters(pstmt, supplier);
            pstmt.setInt(6, supplier.getSupplierId());

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("✅ Поставщик обновлен: ID " + supplier.getSupplierId());
                return true;
            } else {
                System.out.println("⚠️ Поставщик с ID " + supplier.getSupplierId() + " не найден");
                return false;
            }

        } catch (SQLException e) {
            System.err.println("❌ Ошибка обновления поставщика: " + e.getMessage());
            return false;
        }
    }

    /**
     * Удалить поставщика по ID
     * @param supplierId ID поставщика для удаления
     * @return true если успешно, false если ошибка
     */
    public boolean deleteSupplier(int supplierId) {
        // Проверяем, есть ли связанные запчасти
        if (hasRelatedParts(supplierId)) {
            System.err.println("❌ Нельзя удалить поставщика: есть связанные запчасти");
            return false;
        }

        String sql = "DELETE FROM suppliers WHERE supplier_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, supplierId);
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("✅ Поставщик с ID " + supplierId + " удален");
                return true;
            } else {
                System.out.println("⚠️ Поставщик с ID " + supplierId + " не найден");
                return false;
            }

        } catch (SQLException e) {
            System.err.println("❌ Ошибка удаления поставщика: " + e.getMessage());

            // Проверяем конкретные ошибки
            if (e.getMessage().contains("foreign key constraint")) {
                System.err.println("Есть связанные данные в других таблицах");
            }

            return false;
        }
    }

    /**
     * Проверить, есть ли связанные запчасти у поставщика
     * @param supplierId ID поставщика
     * @return true если есть связанные запчасти, false если нет
     */
    private boolean hasRelatedParts(int supplierId) {
        String sql = "SELECT COUNT(*) as count FROM parts WHERE supplier_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, supplierId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                int count = rs.getInt("count");
                if (count > 0) {
                    System.out.println("⚠️ У поставщика ID " + supplierId + " есть " + count + " связанных запчастей");
                    return true;
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Ошибка проверки связанных запчастей: " + e.getMessage());
        }

        return false;
    }

    /**
     * Получить количество поставщиков в базе
     * @return количество поставщиков
     */
    public int getSuppliersCount() {
        String sql = "SELECT COUNT(*) as count FROM suppliers";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt("count");
            }

        } catch (SQLException e) {
            System.err.println("❌ Ошибка получения количества поставщиков: " + e.getMessage());
        }

        return 0;
    }

    /**
     * Получить поставщиков с низким количеством связанных запчастей
     * @return список поставщиков с количеством запчастей < 5
     */
    public List<Supplier> getSuppliersWithLowPartsCount() {
        List<Supplier> suppliers = new ArrayList<>();
        String sql = "SELECT s.*, COUNT(p.part_id) as parts_count " +
                "FROM suppliers s " +
                "LEFT JOIN parts p ON s.supplier_id = p.supplier_id " +
                "GROUP BY s.supplier_id " +
                "HAVING parts_count < 5 OR parts_count IS NULL " +
                "ORDER BY parts_count";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Supplier supplier = mapResultSetToSupplier(rs);
                supplier.setPartsCount(rs.getInt("parts_count")); // нужно добавить поле в модель
                suppliers.add(supplier);
            }

            System.out.println("✅ Поставщиков с малым количеством запчастей: " + suppliers.size());

        } catch (SQLException e) {
            System.err.println("❌ Ошибка получения поставщиков с малым количеством запчастей: " + e.getMessage());
        }

        return suppliers;
    }

    /**
     * Проверить, существует ли поставщик с таким email
     * @param email email для проверки
     * @return true если существует, false если нет
     */
    public boolean supplierExistsByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }

        String sql = "SELECT COUNT(*) as count FROM suppliers WHERE email = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email.trim());
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("count") > 0;
            }

        } catch (SQLException e) {
            System.err.println("❌ Ошибка проверки email: " + e.getMessage());
        }

        return false;
    }

    /**
     * Получить статистику по поставщикам
     * @return строка со статистикой
     */
    public String getSuppliersStatistics() {
        StringBuilder stats = new StringBuilder();

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            // Общее количество
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as total FROM suppliers");
            if (rs.next()) {
                stats.append("Всего поставщиков: ").append(rs.getInt("total")).append("\n");
            }

            // Поставщики с email
            rs = stmt.executeQuery("SELECT COUNT(*) as with_email FROM suppliers WHERE email IS NOT NULL AND email != ''");
            if (rs.next()) {
                stats.append("С указанным email: ").append(rs.getInt("with_email")).append("\n");
            }

            // Поставщики с телефоном
            rs = stmt.executeQuery("SELECT COUNT(*) as with_phone FROM suppliers WHERE phone IS NOT NULL AND phone != ''");
            if (rs.next()) {
                stats.append("С указанным телефоном: ").append(rs.getInt("with_phone")).append("\n");
            }

            // Последние добавленные
            rs = stmt.executeQuery("SELECT name, created_at FROM suppliers ORDER BY created_at DESC LIMIT 3");
            stats.append("\nПоследние добавленные:\n");
            while (rs.next()) {
                stats.append(" - ").append(rs.getString("name")).append(" (").append(rs.getTimestamp("created_at")).append(")\n");
            }

        } catch (SQLException e) {
            stats.append("Ошибка получения статистики: ").append(e.getMessage());
        }

        return stats.toString();
    }

    /**
     * Получить поставщиков с возможностью пагинации
     * @param limit максимальное количество записей
     * @param offset смещение (для пагинации)
     * @return список поставщиков
     */
    public List<Supplier> getSuppliersPaginated(int limit, int offset) {
        List<Supplier> suppliers = new ArrayList<>();
        String sql = "SELECT * FROM suppliers ORDER BY name LIMIT ? OFFSET ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, limit);
            pstmt.setInt(2, offset);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    suppliers.add(mapResultSetToSupplier(rs));
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Ошибка получения поставщиков с пагинацией: " + e.getMessage());
        }

        return suppliers;
    }

    // =========== ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ ===========

    /**
     * Преобразовать ResultSet в объект Supplier
     */
    private Supplier mapResultSetToSupplier(ResultSet rs) throws SQLException {
        Supplier supplier = new Supplier();
        supplier.setSupplierId(rs.getInt("supplier_id"));
        supplier.setName(rs.getString("name"));
        supplier.setContactPerson(rs.getString("contact_person"));
        supplier.setPhone(rs.getString("phone"));
        supplier.setEmail(rs.getString("email"));
        supplier.setAddress(rs.getString("address"));

        // Дополнительные поля если есть
        try {
            supplier.setCreatedAt(rs.getTimestamp("created_at"));
        } catch (SQLException e) {
            // Поле может отсутствовать
        }

        return supplier;
    }

    /**
     * Установить параметры в PreparedStatement для Supplier
     */
    private void setSupplierParameters(PreparedStatement pstmt, Supplier supplier) throws SQLException {
        pstmt.setString(1, supplier.getName());

        if (supplier.getContactPerson() != null && !supplier.getContactPerson().isEmpty()) {
            pstmt.setString(2, supplier.getContactPerson());
        } else {
            pstmt.setNull(2, Types.VARCHAR);
        }

        if (supplier.getPhone() != null && !supplier.getPhone().isEmpty()) {
            pstmt.setString(3, supplier.getPhone());
        } else {
            pstmt.setNull(3, Types.VARCHAR);
        }

        if (supplier.getEmail() != null && !supplier.getEmail().isEmpty()) {
            pstmt.setString(4, supplier.getEmail());
        } else {
            pstmt.setNull(4, Types.VARCHAR);
        }

        if (supplier.getAddress() != null && !supplier.getAddress().isEmpty()) {
            pstmt.setString(5, supplier.getAddress());
        } else {
            pstmt.setNull(5, Types.VARCHAR);
        }
    }

    /**
     * Тестовый метод для проверки работы DAO
     */
    public static void main(String[] args) {
        System.out.println("=== ТЕСТ SupplierDAO ===");

        SupplierDAO supplierDAO = new SupplierDAO();

        // 1. Получить всех поставщиков
        System.out.println("\n1. Получение всех поставщиков:");
        List<Supplier> suppliers = supplierDAO.getAllSuppliers();
        System.out.println("   Найдено: " + suppliers.size() + " поставщиков");

        // 2. Добавить тестового поставщика
        System.out.println("\n2. Добавление тестового поставщика:");
        Supplier testSupplier = new Supplier(
                "Тестовый Поставщик " + System.currentTimeMillis(),
                "Иван Тестов",
                "+79990001122",
                "test@example.com",
                "Тестовый адрес"
        );

        boolean added = supplierDAO.addSupplier(testSupplier);
        System.out.println("   Результат: " + (added ? "Успешно" : "Ошибка"));

        if (added && testSupplier.getSupplierId() > 0) {
            // 3. Получить поставщика по ID
            System.out.println("\n3. Получение поставщика по ID " + testSupplier.getSupplierId() + ":");
            Supplier found = supplierDAO.getSupplierById(testSupplier.getSupplierId());
            System.out.println("   Найден: " + (found != null ? found.getName() : "Нет"));

            // 4. Обновить поставщика
            if (found != null) {
                System.out.println("\n4. Обновление поставщика:");
                found.setContactPerson("Петр Обновленный");
                boolean updated = supplierDAO.updateSupplier(found);
                System.out.println("   Результат: " + (updated ? "Успешно" : "Ошибка"));

                // 5. Поиск поставщиков
                System.out.println("\n5. Поиск поставщиков по 'Тест':");
                List<Supplier> searchResults = supplierDAO.searchSuppliers("Тест");
                System.out.println("   Найдено: " + searchResults.size() + " поставщиков");

                // 6. Удалить тестового поставщика
                System.out.println("\n6. Удаление тестового поставщика:");
                boolean deleted = supplierDAO.deleteSupplier(testSupplier.getSupplierId());
                System.out.println("   Результат: " + (deleted ? "Успешно" : "Ошибка"));
            }
        }

        // 7. Статистика
        System.out.println("\n7. Статистика по поставщикам:");
        System.out.println(supplierDAO.getSuppliersStatistics());

        System.out.println("\n=== ТЕСТ ЗАВЕРШЕН ===");
    }
}