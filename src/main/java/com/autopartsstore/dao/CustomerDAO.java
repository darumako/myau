package com.autopartsstore.dao;

import com.autopartsstore.model.Customer;
import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

/**
 * Data Access Object для работы с клиентами (с поддержкой UTF-8)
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
            e.printStackTrace();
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
            e.printStackTrace();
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
             PreparedStatement pstmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            setCustomerParameters(pstmt, customer);
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                // Получаем сгенерированный ID
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        customer.setCustomerId(generatedKeys.getInt(1));
                        System.out.println("✅ Клиент добавлен с ID: " + customer.getCustomerId());
                        System.out.println("✅ Данные клиента: " + customer.getFullName());
                    }
                }
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Ошибка добавления клиента: " + e.getMessage());
            e.printStackTrace();

            if (e.getMessage().contains("Duplicate entry")) {
                System.err.println("❌ Клиент с таким телефоном или email уже существует!");
            } else if (e.getMessage().contains("cannot be null")) {
                System.err.println("❌ Обязательные поля не заполнены!");
            } else if (e.getMessage().contains("Data truncation")) {
                System.err.println("❌ Слишком длинные данные!");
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
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Удалить клиента по ID (ИСПРАВЛЕННЫЙ МЕТОД)
     */
    public boolean deleteCustomer(int customerId) {
        // Проверяем, есть ли связанные заказы (отдельное соединение)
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
            e.printStackTrace();

            if (e.getMessage().contains("foreign key constraint")) {
                System.err.println("❌ Есть связанные данные в таблице заказов");
            }

            return false;
        }
    }

    /**
     * Проверить, есть ли связанные заказы у клиента (ИСПРАВЛЕННЫЙ МЕТОД)
     * Используем try-with-resources для автоматического закрытия ResultSet
     */
    public boolean hasRelatedOrders(int customerId) {
        String sql = "SELECT COUNT(*) as count FROM orders WHERE customer_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int count = rs.getInt("count");
                    if (count > 0) {
                        System.out.println("⚠️ У клиента ID " + customerId + " есть " + count + " связанных заказов");
                        return true;
                    }
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Ошибка проверки связанных заказов: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Показать детали связанных заказов (ИСПРАВЛЕННЫЙ МЕТОД)
     */
    public String getOrderDetails(int customerId) {
        StringBuilder details = new StringBuilder();
        String sql = "SELECT o.order_id, o.order_date, o.total_amount, o.status, " +
                "COUNT(od.id) as items_count " +  // ИЗМЕНИЛ: od.order_detail_id → od.id
                "FROM orders o " +
                "LEFT JOIN order_details od ON o.order_id = od.order_id " +
                "WHERE o.customer_id = ? " +
                "GROUP BY o.order_id " +
                "ORDER BY o.order_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);

            try (ResultSet rs = pstmt.executeQuery()) {
                int orderCount = 0;
                while (rs.next()) {
                    orderCount++;
                    details.append("Заказ #").append(rs.getInt("order_id"))
                            .append(" от ").append(rs.getTimestamp("order_date"))
                            .append(" на сумму ").append(rs.getBigDecimal("total_amount"))
                            .append(", статус: ").append(rs.getString("status"))
                            .append(", позиций: ").append(rs.getInt("items_count"))
                            .append("\n");
                }

                if (orderCount > 0) {
                    details.append("\nВсего заказов: ").append(orderCount);
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Ошибка получения деталей заказов: " + e.getMessage());
            return "Ошибка получения деталей заказов";
        }

        return details.toString();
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
            e.printStackTrace();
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
            e.printStackTrace();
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
            e.printStackTrace();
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
            e.printStackTrace();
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

            // Клиенты с заказами
            rs = stmt.executeQuery("SELECT COUNT(DISTINCT customer_id) as with_orders FROM orders");
            if (rs.next()) {
                stats.append("Совершали заказы: ").append(rs.getInt("with_orders")).append("\n");
            }

        } catch (SQLException e) {
            stats.append("Ошибка получения статистики: ").append(e.getMessage());
            e.printStackTrace();
        }

        return stats.toString();
    }

    // =========== СТАТИСТИЧЕСКИЕ МЕТОДЫ ===========

    /**
     * Получить историю заказов клиента с деталями
     */
    public List<Map<String, Object>> getCustomerOrderHistory(int customerId) {
        List<Map<String, Object>> orderHistory = new ArrayList<>();
        String sql = "SELECT o.order_id, o.order_date, o.total_amount, o.status, o.notes, " +
                "COUNT(od.id) as items_count, " +  // ИЗМЕНИЛ: od.order_detail_id → od.id
                "GROUP_CONCAT(DISTINCT CONCAT(p.name, ' (', od.quantity, ' шт.)') SEPARATOR ', ') as parts_list " +
                "FROM orders o " +
                "LEFT JOIN order_details od ON o.order_id = od.order_id " +
                "LEFT JOIN parts p ON od.part_id = p.part_id " +
                "WHERE o.customer_id = ? " +
                "GROUP BY o.order_id, o.order_date, o.total_amount, o.status, o.notes " +
                "ORDER BY o.order_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> order = new HashMap<>();
                    order.put("order_id", rs.getInt("order_id"));
                    order.put("order_date", rs.getTimestamp("order_date"));
                    order.put("total_amount", rs.getBigDecimal("total_amount"));
                    order.put("status", rs.getString("status"));
                    order.put("notes", rs.getString("notes"));
                    order.put("items_count", rs.getInt("items_count"));
                    order.put("parts_list", rs.getString("parts_list"));

                    orderHistory.add(order);
                }
            }

            System.out.println("✅ Получена история " + orderHistory.size() + " заказов для клиента ID " + customerId);

        } catch (SQLException e) {
            System.err.println("❌ Ошибка получения истории заказов: " + e.getMessage());
            e.printStackTrace();
        }
        return orderHistory;
    }

    /**
     * Получить топ клиентов по объему покупок
     */
    public List<Map<String, Object>> getTopCustomersByPurchase(int limit) {
        List<Map<String, Object>> topCustomers = new ArrayList<>();
        String sql = "SELECT c.customer_id, c.full_name, c.phone, c.email, c.discount, " +
                "COUNT(o.order_id) as order_count, " +
                "SUM(o.total_amount) as total_spent, " +
                "AVG(o.total_amount) as avg_order_value, " +
                "MAX(o.order_date) as last_order_date " +
                "FROM customers c " +
                "LEFT JOIN orders o ON c.customer_id = o.customer_id " +
                "GROUP BY c.customer_id, c.full_name, c.phone, c.email, c.discount " +
                "HAVING total_spent IS NOT NULL " +
                "ORDER BY total_spent DESC " +
                "LIMIT ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, limit);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> customerStats = new HashMap<>();
                    customerStats.put("customer_id", rs.getInt("customer_id"));
                    customerStats.put("full_name", rs.getString("full_name"));
                    customerStats.put("phone", rs.getString("phone"));
                    customerStats.put("email", rs.getString("email"));
                    customerStats.put("discount", rs.getBigDecimal("discount"));
                    customerStats.put("order_count", rs.getInt("order_count"));
                    customerStats.put("total_spent", rs.getBigDecimal("total_spent"));
                    customerStats.put("avg_order_value", rs.getBigDecimal("avg_order_value"));
                    customerStats.put("last_order_date", rs.getTimestamp("last_order_date"));

                    topCustomers.add(customerStats);
                }
            }

            System.out.println("✅ Получено топ " + topCustomers.size() + " клиентов");

        } catch (SQLException e) {
            System.err.println("❌ Ошибка получения топ клиентов: " + e.getMessage());
            e.printStackTrace();
        }
        return topCustomers;
    }

    /**
     * Получить общую сумму покупок клиента
     */
    public BigDecimal getCustomerTotalSpent(int customerId) {
        String sql = "SELECT SUM(total_amount) as total_spent FROM orders WHERE customer_id = ? AND status = 'completed'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    BigDecimal spent = rs.getBigDecimal("total_spent");
                    return spent != null ? spent : BigDecimal.ZERO;
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Ошибка получения общей суммы покупок: " + e.getMessage());
            e.printStackTrace();
        }
        return BigDecimal.ZERO;
    }

    /**
     * Получить средний чек клиента
     */
    public BigDecimal getCustomerAverageOrderValue(int customerId) {
        String sql = "SELECT AVG(total_amount) as avg_order_value FROM orders WHERE customer_id = ? AND status = 'completed'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    BigDecimal avg = rs.getBigDecimal("avg_order_value");
                    return avg != null ? avg : BigDecimal.ZERO;
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Ошибка получения среднего чека: " + e.getMessage());
            e.printStackTrace();
        }
        return BigDecimal.ZERO;
    }

    /**
     * Получить частоту заказов клиента (дней между заказами)
     */
    public BigDecimal getCustomerOrderFrequency(int customerId) {
        String sql = "SELECT " +
                "CASE WHEN COUNT(*) > 1 " +
                "THEN DATEDIFF(MAX(order_date), MIN(order_date)) / (COUNT(*) - 1) " +
                "ELSE NULL END as frequency " +
                "FROM orders WHERE customer_id = ? AND status = 'completed'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    BigDecimal frequency = rs.getBigDecimal("frequency");
                    return frequency != null ? frequency : BigDecimal.ZERO;
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Ошибка получения частоты заказов: " + e.getMessage());
            e.printStackTrace();
        }
        return BigDecimal.ZERO;
    }

    /**
     * Получить клиентов с наибольшим количеством заказов
     */
    public List<Map<String, Object>> getTopCustomersByOrderCount(int limit) {
        List<Map<String, Object>> topCustomers = new ArrayList<>();
        String sql = "SELECT c.customer_id, c.full_name, c.phone, COUNT(o.order_id) as order_count, " +
                "SUM(o.total_amount) as total_spent, MAX(o.order_date) as last_order_date " +
                "FROM customers c " +
                "LEFT JOIN orders o ON c.customer_id = o.customer_id " +
                "GROUP BY c.customer_id, c.full_name, c.phone " +
                "HAVING order_count > 0 " +
                "ORDER BY order_count DESC " +
                "LIMIT ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, limit);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> customerStats = new HashMap<>();
                    customerStats.put("customer_id", rs.getInt("customer_id"));
                    customerStats.put("full_name", rs.getString("full_name"));
                    customerStats.put("phone", rs.getString("phone"));
                    customerStats.put("order_count", rs.getInt("order_count"));
                    customerStats.put("total_spent", rs.getBigDecimal("total_spent"));
                    customerStats.put("last_order_date", rs.getTimestamp("last_order_date"));

                    topCustomers.add(customerStats);
                }
            }

            System.out.println("✅ Получено топ " + topCustomers.size() + " клиентов по количеству заказов");

        } catch (SQLException e) {
            System.err.println("❌ Ошибка получения клиентов по количеству заказов: " + e.getMessage());
            e.printStackTrace();
        }
        return topCustomers;
    }

    /**
     * Получить клиентов, которые давно не делали заказы
     */
    public List<Map<String, Object>> getInactiveCustomers(int daysThreshold) {
        List<Map<String, Object>> inactiveCustomers = new ArrayList<>();
        String sql = "SELECT c.customer_id, c.full_name, c.phone, c.email, " +
                "MAX(o.order_date) as last_order_date, " +
                "COUNT(o.order_id) as total_orders, " +
                "SUM(o.total_amount) as total_spent " +
                "FROM customers c " +
                "LEFT JOIN orders o ON c.customer_id = o.customer_id " +
                "GROUP BY c.customer_id, c.full_name, c.phone, c.email " +
                "HAVING last_order_date IS NULL OR DATEDIFF(NOW(), last_order_date) > ? " +
                "ORDER BY last_order_date ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, daysThreshold);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> customerInfo = new HashMap<>();
                    customerInfo.put("customer_id", rs.getInt("customer_id"));
                    customerInfo.put("full_name", rs.getString("full_name"));
                    customerInfo.put("phone", rs.getString("phone"));
                    customerInfo.put("email", rs.getString("email"));
                    customerInfo.put("last_order_date", rs.getTimestamp("last_order_date"));
                    customerInfo.put("total_orders", rs.getInt("total_orders"));
                    customerInfo.put("total_spent", rs.getBigDecimal("total_spent"));

                    inactiveCustomers.add(customerInfo);
                }
            }

            System.out.println("✅ Найдено " + inactiveCustomers.size() + " неактивных клиентов (более " + daysThreshold + " дней)");

        } catch (SQLException e) {
            System.err.println("❌ Ошибка получения неактивных клиентов: " + e.getMessage());
            e.printStackTrace();
        }
        return inactiveCustomers;
    }

    /**
     * Получить новых клиентов за период
     */
    public List<Map<String, Object>> getNewCustomers(int days) {
        List<Map<String, Object>> newCustomers = new ArrayList<>();
        String sql = "SELECT c.*, " +
                "COUNT(o.order_id) as order_count, " +
                "SUM(o.total_amount) as total_spent " +
                "FROM customers c " +
                "LEFT JOIN orders o ON c.customer_id = o.customer_id " +
                "WHERE c.created_at >= DATE_SUB(NOW(), INTERVAL ? DAY) " +
                "GROUP BY c.customer_id, c.full_name, c.phone, c.email, c.address, c.discount, c.created_at " +
                "ORDER BY c.created_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, days);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> customerInfo = new HashMap<>();
                    customerInfo.put("customer_id", rs.getInt("customer_id"));
                    customerInfo.put("full_name", rs.getString("full_name"));
                    customerInfo.put("phone", rs.getString("phone"));
                    customerInfo.put("email", rs.getString("email"));
                    customerInfo.put("address", rs.getString("address"));
                    customerInfo.put("discount", rs.getBigDecimal("discount"));
                    customerInfo.put("created_at", rs.getTimestamp("created_at"));
                    customerInfo.put("order_count", rs.getInt("order_count"));
                    customerInfo.put("total_spent", rs.getBigDecimal("total_spent"));

                    newCustomers.add(customerInfo);
                }
            }

            System.out.println("✅ Найдено " + newCustomers.size() + " новых клиентов за последние " + days + " дней");

        } catch (SQLException e) {
            System.err.println("❌ Ошибка получения новых клиентов: " + e.getMessage());
            e.printStackTrace();
        }
        return newCustomers;
    }

    /**
     * Получить детальную статистику по клиенту
     */
    public Map<String, Object> getCustomerDetailedStatistics(int customerId) {
        Map<String, Object> stats = new HashMap<>();

        String sql = "SELECT " +
                "c.customer_id, c.full_name, c.phone, c.email, c.discount, " +
                "COUNT(o.order_id) as order_count, " +
                "SUM(o.total_amount) as total_spent, " +
                "AVG(o.total_amount) as avg_order_value, " +
                "MIN(o.order_date) as first_order_date, " +
                "MAX(o.order_date) as last_order_date, " +
                "COUNT(CASE WHEN o.status = 'completed' THEN 1 END) as completed_orders, " +
                "COUNT(CASE WHEN o.status = 'pending' THEN 1 END) as pending_orders " +
                "FROM customers c " +
                "LEFT JOIN orders o ON c.customer_id = o.customer_id " +
                "WHERE c.customer_id = ? " +
                "GROUP BY c.customer_id, c.full_name, c.phone, c.email, c.discount";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    stats.put("customer_id", rs.getInt("customer_id"));
                    stats.put("full_name", rs.getString("full_name"));
                    stats.put("phone", rs.getString("phone"));
                    stats.put("email", rs.getString("email"));
                    stats.put("discount", rs.getBigDecimal("discount"));
                    stats.put("order_count", rs.getInt("order_count"));
                    stats.put("total_spent", rs.getBigDecimal("total_spent"));
                    stats.put("avg_order_value", rs.getBigDecimal("avg_order_value"));
                    stats.put("first_order_date", rs.getTimestamp("first_order_date"));
                    stats.put("last_order_date", rs.getTimestamp("last_order_date"));
                    stats.put("completed_orders", rs.getInt("completed_orders"));
                    stats.put("pending_orders", rs.getInt("pending_orders"));

                    // Добавляем частоту заказов
                    stats.put("order_frequency", getCustomerOrderFrequency(customerId));

                    // Добавляем историю заказов
                    stats.put("order_history", getCustomerOrderHistory(customerId));
                }
            }

            System.out.println("✅ Получена детальная статистика для клиента ID " + customerId);

        } catch (SQLException e) {
            System.err.println("❌ Ошибка получения детальной статистики: " + e.getMessage());
            e.printStackTrace();
        }
        return stats;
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
     * Получить информацию о клиенте и его заказах
     */
    public String getCustomerInfoWithOrders(int customerId) {
        StringBuilder info = new StringBuilder();

        Customer customer = getCustomerById(customerId);
        if (customer == null) {
            return "Клиент не найден";
        }

        info.append("=== ИНФОРМАЦИЯ О КЛИЕНТЕ ===\n");
        info.append("ID: ").append(customer.getCustomerId()).append("\n");
        info.append("ФИО: ").append(customer.getFullName()).append("\n");
        info.append("Телефон: ").append(customer.getPhone()).append("\n");
        info.append("Email: ").append(customer.getEmail()).append("\n");
        info.append("Адрес: ").append(customer.getAddress()).append("\n");
        info.append("Скидка: ").append(customer.getDiscount()).append("%\n");
        info.append("Зарегистрирован: ").append(customer.getCreatedAt()).append("\n\n");

        // Получаем детальную статистику
        Map<String, Object> stats = getCustomerDetailedStatistics(customerId);

        info.append("=== СТАТИСТИКА ЗАКАЗОВ ===\n");
        info.append("Всего заказов: ").append(stats.get("order_count")).append("\n");
        info.append("Завершено: ").append(stats.get("completed_orders")).append("\n");
        info.append("В обработке: ").append(stats.get("pending_orders")).append("\n");
        info.append("Общая сумма заказов: ").append(stats.get("total_spent")).append(" руб.\n");
        info.append("Средний чек: ").append(stats.get("avg_order_value")).append(" руб.\n");

        if (stats.get("first_order_date") != null) {
            info.append("Первый заказ: ").append(stats.get("first_order_date")).append("\n");
        }

        if (stats.get("last_order_date") != null) {
            info.append("Последний заказ: ").append(stats.get("last_order_date")).append("\n");
        }

        BigDecimal frequency = (BigDecimal) stats.get("order_frequency");
        if (frequency != null && frequency.compareTo(BigDecimal.ZERO) > 0) {
            info.append("Средняя частота заказов: ").append(String.format("%.1f", frequency)).append(" дней\n");
        }

        // Показываем предупреждение, если есть заказы
        Integer orderCount = (Integer) stats.get("order_count");
        if (orderCount != null && orderCount > 0) {
            info.append("\n⚠️ У клиента есть ").append(orderCount).append(" заказ(ов)\n");
            info.append("Редактирование данных доступно, удаление невозможно.\n");
        }

        return info.toString();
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

            // 4. Тестирование статистических методов
            System.out.println("\n4. Тестирование статистических методов:");

            // 4.1 Топ клиентов по покупкам
            List<Map<String, Object>> topCustomers = customerDAO.getTopCustomersByPurchase(5);
            System.out.println("   Топ 5 клиентов по покупкам: " + topCustomers.size());

            // 4.2 История заказов клиента
            List<Map<String, Object>> orderHistory = customerDAO.getCustomerOrderHistory(testCustomer.getCustomerId());
            System.out.println("   История заказов клиента: " + orderHistory.size() + " заказ(ов)");

            // 4.3 Детальная статистика
            Map<String, Object> detailedStats = customerDAO.getCustomerDetailedStatistics(testCustomer.getCustomerId());
            System.out.println("   Детальная статистика получена: " + detailedStats.size() + " показателей");

            // 4.4 Неактивные клиенты
            List<Map<String, Object>> inactiveCustomers = customerDAO.getInactiveCustomers(30);
            System.out.println("   Неактивные клиенты (более 30 дней): " + inactiveCustomers.size());

            // 4.5 Новые клиенты
            List<Map<String, Object>> newCustomers = customerDAO.getNewCustomers(7);
            System.out.println("   Новые клиенты (за 7 дней): " + newCustomers.size());

            // 5. Удалить тестового клиента
            System.out.println("\n5. Удаление тестового клиента:");
            boolean deleted = customerDAO.deleteCustomer(testCustomer.getCustomerId());
            System.out.println("   Результат: " + (deleted ? "Успешно" : "Ошибка"));
        }

        // 6. Общая статистика
        System.out.println("\n6. Общая статистика по клиентам:");
        System.out.println(customerDAO.getCustomersStatistics());

        System.out.println("\n=== ТЕСТ ЗАВЕРШЕН ===");
    }
}