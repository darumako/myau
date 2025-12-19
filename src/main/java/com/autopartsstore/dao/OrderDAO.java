package com.autopartsstore.dao;

import com.autopartsstore.model.Order;
import com.autopartsstore.model.OrderDetail;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {
    private Connection connection;

    public OrderDAO() {
        try {
            // Укажите ваши параметры подключения
            connection = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/auto_parts_store",
                    "root",  // замените на ваш username
                    "1234"       // замените на ваш password
            );
        } catch (SQLException e) {
            System.err.println("Ошибка подключения к БД: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Метод для получения соединения (добавьте если нужно использовать в других местах)
    public Connection getConnection() {
        return connection;
    }

    public List<Order> getAllOrders() {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders ORDER BY order_date DESC";

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Order order = mapResultSetToOrder(rs);
                orders.add(order);
            }
        } catch (SQLException e) {
            System.err.println("Ошибка получения всех заказов: " + e.getMessage());
            e.printStackTrace();
        }
        return orders;
    }

    public List<Order> getOrdersByStatus(String status) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders WHERE status = ? ORDER BY order_date DESC";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, status);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Order order = mapResultSetToOrder(rs);
                orders.add(order);
            }
        } catch (SQLException e) {
            System.err.println("Ошибка получения заказов по статусу: " + e.getMessage());
            e.printStackTrace();
        }
        return orders;
    }

    public Order getOrderById(int orderId) {
        Order order = null;
        String sql = "SELECT * FROM orders WHERE order_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, orderId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                order = mapResultSetToOrder(rs);
                // Загружаем детали заказа
                order.setOrderDetails(getOrderDetails(orderId));
            }
        } catch (SQLException e) {
            System.err.println("Ошибка получения заказа по ID: " + e.getMessage());
            e.printStackTrace();
        }
        return order;
    }

    public int createOrder(Order order, List<OrderDetail> orderDetails) {
        if (orderDetails == null || orderDetails.isEmpty()) {
            System.err.println("Нельзя создать заказ без деталей");
            return -1;
        }

        String sql = "INSERT INTO orders (customer_id, total_amount, status, notes) VALUES (?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, order.getCustomerId());
            stmt.setBigDecimal(2, order.getTotalAmount());
            stmt.setString(3, order.getStatus());
            stmt.setString(4, order.getNotes());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int orderId = generatedKeys.getInt(1);

                        // Сохраняем детали заказа
                        saveOrderDetails(orderId, orderDetails);

                        // Обновляем количество на складе
                        updateStockQuantities(orderDetails);

                        return orderId;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Ошибка создания заказа: " + e.getMessage());
            e.printStackTrace();
        }
        return -1;
    }

    public boolean updateOrderStatus(int orderId, String status) {
        String sql = "UPDATE orders SET status = ? WHERE order_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, orderId);

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Ошибка обновления статуса заказа: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteOrder(int orderId) {
        // Сначала удаляем детали заказа
        String deleteDetails = "DELETE FROM order_details WHERE order_id = ?";
        String deleteOrder = "DELETE FROM orders WHERE order_id = ?";

        try {
            connection.setAutoCommit(false);

            try (PreparedStatement stmt1 = connection.prepareStatement(deleteDetails);
                 PreparedStatement stmt2 = connection.prepareStatement(deleteOrder)) {

                stmt1.setInt(1, orderId);
                stmt1.executeUpdate();

                stmt2.setInt(1, orderId);
                int affectedRows = stmt2.executeUpdate();

                connection.commit();
                return affectedRows > 0;
            }
        } catch (SQLException e) {
            try {
                connection.rollback();
            } catch (SQLException ex) {
                System.err.println("Ошибка отката транзакции: " + ex.getMessage());
            }
            System.err.println("Ошибка удаления заказа: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                System.err.println("Ошибка установки autoCommit: " + e.getMessage());
            }
        }
        return false;
    }

    public String getOrdersStatistics() {
        StringBuilder stats = new StringBuilder();
        // ЗАМЕНА: убираем text block, используем обычную конкатенацию строк
        String sql = "SELECT " +
                "COUNT(*) as total_orders, " +
                "SUM(total_amount) as total_revenue, " +
                "AVG(total_amount) as avg_order_value, " +
                "MIN(order_date) as first_order_date, " +
                "MAX(order_date) as last_order_date, " +
                "status, " +
                "COUNT(CASE WHEN status = 'pending' THEN 1 END) as pending_count, " +
                "COUNT(CASE WHEN status = 'processing' THEN 1 END) as processing_count, " +
                "COUNT(CASE WHEN status = 'completed' THEN 1 END) as completed_count, " +
                "COUNT(CASE WHEN status = 'cancelled' THEN 1 END) as cancelled_count " +
                "FROM orders " +
                "GROUP BY status";

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            stats.append("=== Статистика по заказам ===\n\n");

            int totalOrders = 0;
            BigDecimal totalRevenue = BigDecimal.ZERO;

            while (rs.next()) {
                String status = rs.getString("status");
                int pendingCount = rs.getInt("pending_count");
                int processingCount = rs.getInt("processing_count");
                int completedCount = rs.getInt("completed_count");
                int cancelledCount = rs.getInt("cancelled_count");

                stats.append("Статус: ").append(status).append("\n");
                stats.append("  Ожидает: ").append(pendingCount).append("\n");
                stats.append("  В обработке: ").append(processingCount).append("\n");
                stats.append("  Завершено: ").append(completedCount).append("\n");
                stats.append("  Отменено: ").append(cancelledCount).append("\n");
                stats.append("-------------------------\n");

                // Собираем общую статистику из первой строки
                if (totalOrders == 0) {
                    totalOrders = rs.getInt("total_orders");
                    totalRevenue = rs.getBigDecimal("total_revenue");
                    BigDecimal avgOrderValue = rs.getBigDecimal("avg_order_value");
                    Date firstOrderDate = rs.getDate("first_order_date");
                    Date lastOrderDate = rs.getDate("last_order_date");

                    stats.append("\nОбщая статистика:\n");
                    stats.append("Всего заказов: ").append(totalOrders).append("\n");
                    stats.append("Общая выручка: ").append(String.format("%.2f", totalRevenue)).append(" руб.\n");
                    stats.append("Средний чек: ").append(String.format("%.2f", avgOrderValue)).append(" руб.\n");
                    if (firstOrderDate != null) {
                        stats.append("Первый заказ: ").append(firstOrderDate).append("\n");
                    }
                    if (lastOrderDate != null) {
                        stats.append("Последний заказ: ").append(lastOrderDate).append("\n");
                    }
                    stats.append("=========================\n\n");
                }
            }

            if (totalOrders == 0) {
                stats.append("Нет данных о заказах\n");
            }

        } catch (SQLException e) {
            stats.append("Ошибка получения статистики: ").append(e.getMessage());
            System.err.println("Ошибка получения статистики: " + e.getMessage());
            e.printStackTrace();
        }
        return stats.toString();
    }

    private List<OrderDetail> getOrderDetails(int orderId) {
        List<OrderDetail> details = new ArrayList<>();
        // Упрощенный запрос без order_detail_id
        String sql = "SELECT " +
                "od.order_id, " +
                "od.part_id, " +
                "od.quantity, " +
                "od.unit_price, " +
                "od.subtotal, " +
                "p.name as part_name, " +
                "p.sku " +
                "FROM order_details od " +
                "JOIN parts p ON od.part_id = p.part_id " +
                "WHERE od.order_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, orderId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                OrderDetail detail = new OrderDetail();

                // Не устанавливаем order_detail_id, оставляем 0
                detail.setOrderId(rs.getInt("order_id"));
                detail.setPartId(rs.getInt("part_id"));
                detail.setQuantity(rs.getInt("quantity"));
                detail.setUnitPrice(rs.getBigDecimal("unit_price"));
                detail.setSubtotal(rs.getBigDecimal("subtotal"));
                detail.setPartName(rs.getString("part_name"));
                detail.setPartSku(rs.getString("sku"));

                details.add(detail);
            }
        } catch (SQLException e) {
            System.err.println("Ошибка получения деталей заказа: " + e.getMessage());
            e.printStackTrace();
        }
        return details;
    }

    private void saveOrderDetails(int orderId, List<OrderDetail> details) throws SQLException {
        String sql = "INSERT INTO order_details (order_id, part_id, quantity, unit_price, subtotal) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            for (OrderDetail detail : details) {
                // Рассчитываем subtotal если не задан
                BigDecimal subtotal = detail.getSubtotal();
                if (subtotal == null) {
                    subtotal = detail.getUnitPrice().multiply(BigDecimal.valueOf(detail.getQuantity()));
                }

                stmt.setInt(1, orderId);
                stmt.setInt(2, detail.getPartId());
                stmt.setInt(3, detail.getQuantity());
                stmt.setBigDecimal(4, detail.getUnitPrice());
                stmt.setBigDecimal(5, subtotal);
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }

    private void updateStockQuantities(List<OrderDetail> details) throws SQLException {
        String sql = "UPDATE parts SET quantity_in_stock = quantity_in_stock - ? WHERE part_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            for (OrderDetail detail : details) {
                stmt.setInt(1, detail.getQuantity());
                stmt.setInt(2, detail.getPartId());
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }

    private Order mapResultSetToOrder(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setOrderId(rs.getInt("order_id"));
        order.setCustomerId(rs.getInt("customer_id"));
        order.setOrderDate(rs.getDate("order_date"));
        order.setTotalAmount(rs.getBigDecimal("total_amount"));
        order.setStatus(rs.getString("status"));
        order.setNotes(rs.getString("notes"));
        return order;
    }

    // Метод для закрытия соединения (добавьте в главный класс при завершении приложения)
    public void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("Соединение с БД закрыто");
            } catch (SQLException e) {
                System.err.println("Ошибка закрытия соединения: " + e.getMessage());
            }
        }
    }

    // Вспомогательный метод для получения имени клиента (можно добавить JOIN в запросы)
    public String getCustomerName(int customerId) {
        String sql = "SELECT full_name FROM customers WHERE customer_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, customerId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getString("full_name");
            }
        } catch (SQLException e) {
            System.err.println("Ошибка получения имени клиента: " + e.getMessage());
        }
        return "Клиент #" + customerId;
    }

    public String getCustomerPhone(int customerId) {
        String sql = "SELECT phone FROM customers WHERE customer_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, customerId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getString("phone");
            }
        } catch (SQLException e) {
            System.err.println("Ошибка получения телефона клиента: " + e.getMessage());
        }
        return "Не указан";
    }
}