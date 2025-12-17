package com.autopartsstore.dao;

import com.autopartsstore.model.Order;
import com.autopartsstore.model.OrderDetail;
import com.autopartsstore.model.Part;
import com.autopartsstore.model.Customer;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

/**
 * Data Access Object для работы с заказами
 */
public class OrderDAO {

    /**
     * Получить все заказы
     */
    public List<Order> getAllOrders() {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.*, c.full_name, c.phone " +
                "FROM orders o " +
                "LEFT JOIN customers c ON o.customer_id = c.customer_id " +
                "ORDER BY o.order_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Order order = mapResultSetToOrder(rs);
                order.setCustomerName(rs.getString("full_name"));
                order.setCustomerPhone(rs.getString("phone"));
                orders.add(order);
            }

            System.out.println("✅ Получено заказов: " + orders.size());

        } catch (SQLException e) {
            System.err.println("❌ Ошибка получения заказов: " + e.getMessage());
            e.printStackTrace();
        }

        return orders;
    }

    /**
     * Получить заказ по ID
     */
    public Order getOrderById(int orderId) {
        String sql = "SELECT o.*, c.full_name, c.phone " +
                "FROM orders o " +
                "LEFT JOIN customers c ON o.customer_id = c.customer_id " +
                "WHERE o.order_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, orderId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Order order = mapResultSetToOrder(rs);
                    order.setCustomerName(rs.getString("full_name"));
                    order.setCustomerPhone(rs.getString("phone"));

                    // Загружаем детали заказа
                    order.setOrderDetails(getOrderDetails(orderId));

                    return order;
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Ошибка получения заказа: " + e.getMessage());
        }

        return null;
    }

    /**
     * Получить детали заказа
     */
    public List<OrderDetail> getOrderDetails(int orderId) {
        List<OrderDetail> details = new ArrayList<>();
        String sql = "SELECT od.*, p.name as part_name, p.sku as part_sku " +
                "FROM order_details od " +
                "LEFT JOIN parts p ON od.part_id = p.part_id " +
                "WHERE od.order_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, orderId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    OrderDetail detail = new OrderDetail();
                    detail.setOrderDetailId(rs.getInt("order_detail_id"));
                    detail.setOrderId(rs.getInt("order_id"));
                    detail.setPartId(rs.getInt("part_id"));
                    detail.setQuantity(rs.getInt("quantity"));
                    detail.setUnitPrice(rs.getBigDecimal("unit_price"));
                    detail.setSubtotal(rs.getBigDecimal("subtotal"));
                    detail.setPartName(rs.getString("part_name"));
                    detail.setPartSku(rs.getString("part_sku"));

                    details.add(detail);
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Ошибка получения деталей заказа: " + e.getMessage());
        }

        return details;
    }

    /**
     * Создать новый заказ
     */
    public int createOrder(Order order, List<OrderDetail> orderDetails) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Начинаем транзакцию

            // 1. Создаем заказ
            String orderSql = "INSERT INTO orders (customer_id, total_amount, status, notes) " +
                    "VALUES (?, ?, ?, ?)";

            int orderId = 0;

            try (PreparedStatement orderStmt = conn.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {
                orderStmt.setInt(1, order.getCustomerId());
                orderStmt.setBigDecimal(2, order.getTotalAmount());
                orderStmt.setString(3, order.getStatus());
                orderStmt.setString(4, order.getNotes());

                orderStmt.executeUpdate();

                // Получаем ID созданного заказа
                try (ResultSet generatedKeys = orderStmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        orderId = generatedKeys.getInt(1);
                        order.setOrderId(orderId);
                    }
                }
            }

            if (orderId == 0) {
                throw new SQLException("Не удалось создать заказ, ID не получен");
            }

            // 2. Добавляем детали заказа
            String detailSql = "INSERT INTO order_details (order_id, part_id, quantity, unit_price, subtotal) " +
                    "VALUES (?, ?, ?, ?, ?)";

            try (PreparedStatement detailStmt = conn.prepareStatement(detailSql)) {
                for (OrderDetail detail : orderDetails) {
                    detailStmt.setInt(1, orderId);
                    detailStmt.setInt(2, detail.getPartId());
                    detailStmt.setInt(3, detail.getQuantity());
                    detailStmt.setBigDecimal(4, detail.getUnitPrice());
                    detailStmt.setBigDecimal(5, detail.getSubtotal());

                    detailStmt.addBatch();
                }

                detailStmt.executeBatch();
            }

            // 3. Обновляем количество запчастей на складе
            updateStockQuantities(orderDetails, conn);

            // Коммитим транзакцию
            conn.commit();

            System.out.println("✅ Заказ создан: ID " + orderId + ", сумма: " + order.getTotalAmount());
            return orderId;

        } catch (SQLException e) {
            // Откатываем транзакцию при ошибке
            if (conn != null) {
                try {
                    conn.rollback();
                    System.err.println("❌ Транзакция откачена: " + e.getMessage());
                } catch (SQLException rollbackEx) {
                    System.err.println("❌ Ошибка отката: " + rollbackEx.getMessage());
                }
            }
            System.err.println("❌ Ошибка создания заказа: " + e.getMessage());
            return 0;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    System.err.println("❌ Ошибка закрытия соединения: " + e.getMessage());
                }
            }
        }
    }

    /**
     * Обновить статус заказа
     */
    public boolean updateOrderStatus(int orderId, String status) {
        String sql = "UPDATE orders SET status = ? WHERE order_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status);
            pstmt.setInt(2, orderId);

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("✅ Статус заказа " + orderId + " обновлен: " + status);
                return true;
            } else {
                System.out.println("⚠️ Заказ с ID " + orderId + " не найден");
                return false;
            }

        } catch (SQLException e) {
            System.err.println("❌ Ошибка обновления статуса: " + e.getMessage());
            return false;
        }
    }

    /**
     * Удалить заказ
     */
    public boolean deleteOrder(int orderId) {
        // Удаление каскадное благодаря FOREIGN KEY CASCADE
        String sql = "DELETE FROM orders WHERE order_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, orderId);
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("✅ Заказ с ID " + orderId + " удален");
                return true;
            } else {
                System.out.println("⚠️ Заказ с ID " + orderId + " не найден");
                return false;
            }

        } catch (SQLException e) {
            System.err.println("❌ Ошибка удаления заказа: " + e.getMessage());
            return false;
        }
    }

    /**
     * Получить заказы по статусу
     */
    public List<Order> getOrdersByStatus(String status) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.*, c.full_name, c.phone " +
                "FROM orders o " +
                "LEFT JOIN customers c ON o.customer_id = c.customer_id " +
                "WHERE o.status = ? " +
                "ORDER BY o.order_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Order order = mapResultSetToOrder(rs);
                    order.setCustomerName(rs.getString("full_name"));
                    order.setCustomerPhone(rs.getString("phone"));
                    orders.add(order);
                }
            }

            System.out.println("✅ Найдено заказов со статусом '" + status + "': " + orders.size());

        } catch (SQLException e) {
            System.err.println("❌ Ошибка получения заказов по статусу: " + e.getMessage());
        }

        return orders;
    }

    /**
     * Получить заказы клиента
     */
    public List<Order> getOrdersByCustomer(int customerId) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.*, c.full_name, c.phone " +
                "FROM orders o " +
                "LEFT JOIN customers c ON o.customer_id = c.customer_id " +
                "WHERE o.customer_id = ? " +
                "ORDER BY o.order_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Order order = mapResultSetToOrder(rs);
                    order.setCustomerName(rs.getString("full_name"));
                    order.setCustomerPhone(rs.getString("phone"));
                    orders.add(order);
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Ошибка получения заказов клиента: " + e.getMessage());
        }

        return orders;
    }

    /**
     * Получить заказы за период
     */
    public List<Order> getOrdersByPeriod(java.sql.Date startDate, java.sql.Date endDate) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.*, c.full_name, c.phone " +
                "FROM orders o " +
                "LEFT JOIN customers c ON o.customer_id = c.customer_id " +
                "WHERE o.order_date BETWEEN ? AND ? " +
                "ORDER BY o.order_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDate(1, startDate);
            pstmt.setDate(2, endDate);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Order order = mapResultSetToOrder(rs);
                    order.setCustomerName(rs.getString("full_name"));
                    order.setCustomerPhone(rs.getString("phone"));
                    orders.add(order);
                }
            }

            System.out.println("✅ Найдено заказов за период: " + orders.size());

        } catch (SQLException e) {
            System.err.println("❌ Ошибка получения заказов за период: " + e.getMessage());
        }

        return orders;
    }

    /**
     * Обновить количество запчастей на складе
     */
    private void updateStockQuantities(List<OrderDetail> orderDetails, Connection conn) throws SQLException {
        String sql = "UPDATE parts SET quantity_in_stock = quantity_in_stock - ? WHERE part_id = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (OrderDetail detail : orderDetails) {
                pstmt.setInt(1, detail.getQuantity());
                pstmt.setInt(2, detail.getPartId());
                pstmt.addBatch();
            }

            int[] results = pstmt.executeBatch();
            System.out.println("✅ Обновлено " + results.length + " позиций на складе");
        }
    }

    /**
     * Получить статистику по заказам
     */
    public String getOrdersStatistics() {
        StringBuilder stats = new StringBuilder();

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            // Общее количество заказов
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as total FROM orders");
            if (rs.next()) {
                stats.append("Всего заказов: ").append(rs.getInt("total")).append("\n");
            }

            // Заказы по статусам
            rs = stmt.executeQuery(
                    "SELECT status, COUNT(*) as count, SUM(total_amount) as total " +
                            "FROM orders GROUP BY status ORDER BY status"
            );

            stats.append("\nПо статусам:\n");
            BigDecimal totalRevenue = BigDecimal.ZERO;

            while (rs.next()) {
                String status = rs.getString("status");
                int count = rs.getInt("count");
                BigDecimal total = rs.getBigDecimal("total");

                if (total != null) {
                    totalRevenue = totalRevenue.add(total);
                }

                stats.append("  ").append(getStatusRu(status))
                        .append(": ").append(count)
                        .append(" заказов")
                        .append(total != null ? String.format(" (%.2f руб.)", total) : "")
                        .append("\n");
            }

            // Общая выручка
            stats.append("\nОбщая выручка: ").append(String.format("%.2f", totalRevenue)).append(" руб.\n");

            // Средний чек
            rs = stmt.executeQuery("SELECT AVG(total_amount) as avg_check FROM orders");
            if (rs.next()) {
                double avg = rs.getDouble("avg_check");
                if (!rs.wasNull()) {
                    stats.append("Средний чек: ").append(String.format("%.2f", avg)).append(" руб.\n");
                }
            }

            // Заказы сегодня
            rs = stmt.executeQuery(
                    "SELECT COUNT(*) as today_orders, SUM(total_amount) as today_total " +
                            "FROM orders WHERE DATE(order_date) = CURDATE()"
            );
            if (rs.next()) {
                int todayCount = rs.getInt("today_orders");
                BigDecimal todayTotal = rs.getBigDecimal("today_total");

                stats.append("\nСегодня: ").append(todayCount).append(" заказов");
                if (todayTotal != null) {
                    stats.append(" на ").append(String.format("%.2f", todayTotal)).append(" руб.");
                }
                stats.append("\n");
            }

            // Самый дорогой заказ
            rs = stmt.executeQuery(
                    "SELECT o.order_id, o.total_amount, c.full_name " +
                            "FROM orders o " +
                            "LEFT JOIN customers c ON o.customer_id = c.customer_id " +
                            "ORDER BY o.total_amount DESC LIMIT 1"
            );
            if (rs.next()) {
                stats.append("Самый дорогой заказ: #").append(rs.getInt("order_id"))
                        .append(" - ").append(String.format("%.2f", rs.getBigDecimal("total_amount")))
                        .append(" руб. (").append(rs.getString("full_name")).append(")\n");
            }

        } catch (SQLException e) {
            stats.append("Ошибка получения статистики: ").append(e.getMessage());
        }

        return stats.toString();
    }

    /**
     * Получить топ клиентов по сумме заказов
     */
    public List<Customer> getTopCustomers() {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT c.*, COUNT(o.order_id) as order_count, SUM(o.total_amount) as total_spent " +
                "FROM customers c " +
                "LEFT JOIN orders o ON c.customer_id = o.customer_id " +
                "GROUP BY c.customer_id " +
                "HAVING order_count > 0 " +
                "ORDER BY total_spent DESC LIMIT 10";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Customer customer = new Customer();
                customer.setCustomerId(rs.getInt("customer_id"));
                customer.setFullName(rs.getString("full_name"));
                customer.setPhone(rs.getString("phone"));
                customer.setEmail(rs.getString("email"));
                customer.setAddress(rs.getString("address"));
                customer.setDiscount(rs.getBigDecimal("discount"));
                customer.setTotalOrders(rs.getInt("order_count"));
                customer.setTotalSpent(rs.getBigDecimal("total_spent"));

                customers.add(customer);
            }

            System.out.println("✅ Найдено топ клиентов: " + customers.size());

        } catch (SQLException e) {
            System.err.println("❌ Ошибка получения топ клиентов: " + e.getMessage());
        }

        return customers;
    }

    // =========== ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ ===========

    /**
     * Преобразовать ResultSet в объект Order
     */
    private Order mapResultSetToOrder(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setOrderId(rs.getInt("order_id"));
        order.setCustomerId(rs.getInt("customer_id"));
        order.setOrderDate(rs.getTimestamp("order_date"));
        order.setTotalAmount(rs.getBigDecimal("total_amount"));
        order.setStatus(rs.getString("status"));
        order.setNotes(rs.getString("notes"));
        return order;
    }

    /**
     * Получить статус на русском
     */
    private String getStatusRu(String status) {
        switch (status.toLowerCase()) {
            case "pending": return "Ожидает";
            case "processing": return "В обработке";
            case "completed": return "Завершен";
            case "cancelled": return "Отменен";
            default: return status;
        }
    }

    /**
     * Тестовый метод
     */
    public static void main(String[] args) {
        System.out.println("=== ТЕСТ OrderDAO ===\n");

        OrderDAO orderDAO = new OrderDAO();

        // 1. Получить все заказы
        System.out.println("1. Получение всех заказов:");
        List<Order> orders = orderDAO.getAllOrders();
        System.out.println("   Найдено: " + orders.size() + " заказов");

        // 2. Статистика
        System.out.println("\n2. Статистика по заказам:");
        System.out.println(orderDAO.getOrdersStatistics());

        // 3. Заказы по статусу
        System.out.println("\n3. Заказы со статусом 'pending':");
        List<Order> pendingOrders = orderDAO.getOrdersByStatus("pending");
        System.out.println("   Найдено: " + pendingOrders.size() + " заказов");

        // 4. Топ клиенты
        System.out.println("\n4. Топ клиенты:");
        List<Customer> topCustomers = orderDAO.getTopCustomers();
        System.out.println("   Найдено: " + topCustomers.size() + " клиентов");

        System.out.println("\n=== ТЕСТ ЗАВЕРШЕН ===");
    }
}