package com.autopartsstore.dao;

import com.autopartsstore.model.Customer;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

/**
 * Data Access Object для работы с клиентами
 */
public class CustomerDAO {

    /**
     * Получить всех клиентов
     */
    public List<Customer> getAllCustomers() {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT * FROM customers ORDER BY full_name";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                customers.add(mapResultSetToCustomer(rs));
            }

            System.out.println("✅ Получено клиентов: " + customers.size());

        } catch (SQLException e) {
            System.err.println("❌ Ошибка получения клиентов: " + e.getMessage());
            e.printStackTrace();
        }

        return customers;
    }

    /**
     * Получить клиента по ID
     */
    public Customer getCustomerById(int customerId) {
        String sql = "SELECT * FROM customers WHERE customer_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToCustomer(rs);
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Ошибка получения клиента: " + e.getMessage());
        }

        return null;
    }

    /**
     * Найти клиентов по имени, телефону или email
     */
    public List<Customer> searchCustomers(String keyword) {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT * FROM customers WHERE " +
                "full_name LIKE ? OR phone LIKE ? OR email LIKE ? " +
                "ORDER BY full_name";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    customers.add(mapResultSetToCustomer(rs));
                }
            }

            System.out.println("✅ Найдено клиентов по запросу '" + keyword + "': " + customers.size());

        } catch (SQLException e) {
            System.err.println("❌ Ошибка поиска клиентов: " + e.getMessage());
        }

        return customers;
    }

    /**
     * Добавить нового клиента
     */
    public boolean addCustomer(Customer customer) {
        String sql = "INSERT INTO customers (full_name, phone, email, address, discount) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            setCustomerParameters(pstmt, customer);
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                // Получаем сгенерированный ID
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        customer.setCustomerId(generatedKeys.getInt(1));
                        System.out.println("✅ Клиент добавлен с ID: " + customer.getCustomerId());
                    }
                }
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Ошибка добавления клиента: " + e.getMessage());
            if (e.getMessage().contains("Duplicate entry")) {
                System.err.println("Клиент с таким телефоном или email уже существует!");
            }
        }

        return false;
    }

    /**
     * Обновить данные клиента
     */
    public boolean updateCustomer(Customer customer) {
        String sql = "UPDATE customers SET full_name = ?, phone = ?, email = ?, " +
                "address = ?, discount = ? WHERE customer_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            setCustomerParameters(pstmt, customer);
            pstmt.setInt(6, customer.getCustomerId());

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("✅ Клиент обновлен: ID " + customer.getCustomerId());
                return true;
            } else {
                System.out.println("⚠️ Клиент с ID " + customer.getCustomerId() + " не найден");
                return false;
            }

        } catch (SQLException e) {
            System.err.println("❌ Ошибка обновления клиента: " + e.getMessage());
            return false;
        }
    }

    /**
     * Удалить клиента по ID
     */
    public boolean deleteCustomer(int customerId) {
        // Проверяем, есть ли связанные заказы
        if (hasRelatedOrders(customerId)) {
            System.err.println("❌ Нельзя удалить клиента: есть связанные заказы");
            return false;
        }

        String sql = "DELETE FROM customers WHERE customer_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("✅ Клиент с ID " + customerId + " удален");
                return true;
            } else {
                System.out.println("⚠️ Клиент с ID " + customerId + " не найден");
                return false;
            }

        } catch (SQLException e) {
            System.err.println("❌ Ошибка удаления клиента: " + e.getMessage());

            if (e.getMessage().contains("foreign key constraint")) {
                System.err.println("Есть связанные данные в таблице заказов");
            }

            return false;
        }
    }

    /**
     * Проверить, есть ли связанные заказы у клиента
     */
    private boolean hasRelatedOrders(int customerId) {
        String sql = "SELECT COUNT(*) as count FROM orders WHERE customer_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                int count = rs.getInt("count");
                if (count > 0) {
                    System.out.println("⚠️ У клиента ID " + customerId + " есть " + count + " связанных заказов");
                    return true;
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Ошибка проверки связанных заказов: " + e.getMessage());
        }

        return false;
    }

    /**
     * Получить количество клиентов
     */
    public int getCustomersCount() {
        String sql = "SELECT COUNT(*) as count FROM customers";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt("count");
            }

        } catch (SQLException e) {
            System.err.println("❌ Ошибка получения количества клиентов: " + e.getMessage());
        }

        return 0;
    }

    /**
     * Получить клиентов с самой большой скидкой
     */
    public List<Customer> getTopCustomersByDiscount() {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT * FROM customers WHERE discount > 0 ORDER BY discount DESC LIMIT 10";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                customers.add(mapResultSetToCustomer(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Ошибка получения топ клиентов: " + e.getMessage());
        }

        return customers;
    }

    /**
     * Получить клиентов по статусу VIP
     */
    public List<Customer> getVipCustomers() {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT c.*, COUNT(o.order_id) as order_count " +
                "FROM customers c " +
                "LEFT JOIN orders o ON c.customer_id = o.customer_id " +
                "GROUP BY c.customer_id " +
                "HAVING order_count > 5 OR c.discount >= 10 " +
                "ORDER BY order_count DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Customer customer = mapResultSetToCustomer(rs);
                customer.setTotalOrders(rs.getInt("order_count"));
                customers.add(customer);
            }

            System.out.println("✅ Найдено VIP клиентов: " + customers.size());

        } catch (SQLException e) {
            System.err.println("❌ Ошибка получения VIP клиентов: " + e.getMessage());
        }

        return customers;
    }

    /**
     * Обновить скидку клиента
     */
    public boolean updateCustomerDiscount(int customerId, BigDecimal discount) {
        String sql = "UPDATE customers SET discount = ? WHERE customer_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setBigDecimal(1, discount);
            pstmt.setInt(2, customerId);

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("✅ Скидка клиента ID " + customerId + " обновлена: " + discount + "%");
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Ошибка обновления скидки: " + e.getMessage());
        }

        return false;
    }

    /**
     * Получить статистику по клиентам
     */
    public String getCustomersStatistics() {
        StringBuilder stats = new StringBuilder();

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            // Общее количество
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as total FROM customers");
            if (rs.next()) {
                stats.append("Всего клиентов: ").append(rs.getInt("total")).append("\n");
            }

            // Клиенты со скидкой
            rs = stmt.executeQuery("SELECT COUNT(*) as with_discount FROM customers WHERE discount > 0");
            if (rs.next()) {
                stats.append("Со скидкой: ").append(rs.getInt("with_discount")).append("\n");
            }

            // Средняя скидка
            rs = stmt.executeQuery("SELECT AVG(discount) as avg_discount FROM customers WHERE discount > 0");
            if (rs.next()) {
                double avg = rs.getDouble("avg_discount");
                if (!rs.wasNull()) {
                    stats.append("Средняя скидка: ").append(String.format("%.2f", avg)).append("%\n");
                }
            }

            // Максимальная скидка
            rs = stmt.executeQuery("SELECT MAX(discount) as max_discount FROM customers");
            if (rs.next()) {
                double max = rs.getDouble("max_discount");
                if (!rs.wasNull()) {
                    stats.append("Максимальная скидка: ").append(String.format("%.2f", max)).append("%\n");
                }
            }

            // Клиенты с email
            rs = stmt.executeQuery("SELECT COUNT(*) as with_email FROM customers WHERE email IS NOT NULL AND email != ''");
            if (rs.next()) {
                stats.append("С указанным email: ").append(rs.getInt("with_email")).append("\n");
            }

            // Клиенты за последний месяц
            rs = stmt.executeQuery("SELECT COUNT(*) as recent FROM customers WHERE created_at >= DATE_SUB(NOW(), INTERVAL 30 DAY)");
            if (rs.next()) {
                stats.append("Зарегистрировались за последний месяц: ").append(rs.getInt("recent")).append("\n");
            }

        } catch (SQLException e) {
            stats.append("Ошибка получения статистики: ").append(e.getMessage());
        }

        return stats.toString();
    }

    // =========== ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ ===========

    /**
     * Преобразовать ResultSet в объект Customer
     */
    private Customer mapResultSetToCustomer(ResultSet rs) throws SQLException {
        Customer customer = new Customer();
        customer.setCustomerId(rs.getInt("customer_id"));
        customer.setFullName(rs.getString("full_name"));
        customer.setPhone(rs.getString("phone"));
        customer.setEmail(rs.getString("email"));
        customer.setAddress(rs.getString("address"));

        BigDecimal discount = rs.getBigDecimal("discount");
        customer.setDiscount(discount != null ? discount : BigDecimal.ZERO);

        try {
            customer.setCreatedAt(rs.getTimestamp("created_at"));
        } catch (SQLException e) {
            // Поле может отсутствовать
        }

        return customer;
    }

    /**
     * Установить параметры в PreparedStatement для Customer
     */
    private void setCustomerParameters(PreparedStatement pstmt, Customer customer) throws SQLException {
        pstmt.setString(1, customer.getFullName());

        if (customer.getPhone() != null && !customer.getPhone().isEmpty()) {
            pstmt.setString(2, customer.getPhone());
        } else {
            pstmt.setNull(2, Types.VARCHAR);
        }

        if (customer.getEmail() != null && !customer.getEmail().isEmpty()) {
            pstmt.setString(3, customer.getEmail());
        } else {
            pstmt.setNull(3, Types.VARCHAR);
        }

        if (customer.getAddress() != null && !customer.getAddress().isEmpty()) {
            pstmt.setString(4, customer.getAddress());
        } else {
            pstmt.setNull(4, Types.VARCHAR);
        }

        pstmt.setBigDecimal(5, customer.getDiscount());
    }

    /**
     * Тестовый метод для проверки работы DAO
     */
    public static void main(String[] args) {
        System.out.println("=== ТЕСТ CustomerDAO ===\n");

        CustomerDAO customerDAO = new CustomerDAO();

        // 1. Получить всех клиентов
        System.out.println("1. Получение всех клиентов:");
        List<Customer> customers = customerDAO.getAllCustomers();
        System.out.println("   Найдено: " + customers.size() + " клиентов");

        // 2. Добавить тестового клиента
        System.out.println("\n2. Добавление тестового клиента:");
        Customer testCustomer = new Customer(
                "Тестовый Клиент " + System.currentTimeMillis(),
                "+79998887766",
                "test.customer@example.com",
                "Тестовый адрес клиента",
                new BigDecimal("5.00")
        );

        boolean added = customerDAO.addCustomer(testCustomer);
        System.out.println("   Результат: " + (added ? "Успешно" : "Ошибка"));

        if (added && testCustomer.getCustomerId() > 0) {
            // 3. Получить клиента по ID
            System.out.println("\n3. Получение клиента по ID " + testCustomer.getCustomerId() + ":");
            Customer found = customerDAO.getCustomerById(testCustomer.getCustomerId());
            System.out.println("   Найден: " + (found != null ? found.getFullName() : "Нет"));

            // 4. Обновить клиента
            if (found != null) {
                System.out.println("\n4. Обновление клиента:");
                found.setDiscount(new BigDecimal("7.50"));
                boolean updated = customerDAO.updateCustomer(found);
                System.out.println("   Результат: " + (updated ? "Успешно" : "Ошибка"));

                // 5. Поиск клиентов
                System.out.println("\n5. Поиск клиентов по 'Тест':");
                List<Customer> searchResults = customerDAO.searchCustomers("Тест");
                System.out.println("   Найдено: " + searchResults.size() + " клиентов");

                // 6. VIP клиенты
                System.out.println("\n6. Получение VIP клиентов:");
                List<Customer> vipCustomers = customerDAO.getVipCustomers();
                System.out.println("   Найдено VIP: " + vipCustomers.size() + " клиентов");

                // 7. Удалить тестового клиента
                System.out.println("\n7. Удаление тестового клиента:");
                boolean deleted = customerDAO.deleteCustomer(testCustomer.getCustomerId());
                System.out.println("   Результат: " + (deleted ? "Успешно" : "Ошибка"));
            }
        }

        // 8. Статистика
        System.out.println("\n8. Статистика по клиентам:");
        System.out.println(customerDAO.getCustomersStatistics());

        System.out.println("\n=== ТЕСТ ЗАВЕРШЕН ===");
    }
}