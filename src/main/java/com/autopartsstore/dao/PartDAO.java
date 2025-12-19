package com.autopartsstore.dao;

import com.autopartsstore.model.Part;
import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

public class PartDAO {

    // Получить все запчасти
    public List<Part> getAllParts() {
        List<Part> parts = new ArrayList<>();
        String sql = "SELECT * FROM parts ORDER BY name";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Part part = mapResultSetToPart(rs);
                parts.add(part);
            }
            System.out.println("Найдено запчастей: " + parts.size());

        } catch (SQLException e) {
            System.err.println("Ошибка получения запчастей: " + e.getMessage());
        }
        return parts;
    }

    // Добавить запчасть
    public boolean addPart(Part part) {
        String sql = "INSERT INTO parts (sku, name, description, category_id, supplier_id, " +
                "purchase_price, selling_price, quantity_in_stock, min_stock_level, location_in_store) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            setPartParameters(pstmt, part);
            int rows = pstmt.executeUpdate();

            System.out.println("Добавлена запчасть: " + part.getName());
            return rows > 0;

        } catch (SQLException e) {
            System.err.println("Ошибка добавления: " + e.getMessage());
            return false;
        }
    }

    // Найти запчасти по имени
    public List<Part> searchParts(String keyword) {
        List<Part> parts = new ArrayList<>();
        String sql = "SELECT * FROM parts WHERE name LIKE ? OR sku LIKE ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Устанавливаем кодировку для поиска
            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    parts.add(mapResultSetToPart(rs));
                }
            }

            System.out.println("Найдено запчастей по '" + keyword + "': " + parts.size());

        } catch (SQLException e) {
            System.err.println("Ошибка поиска: " + e.getMessage());
            e.printStackTrace();
        }
        return parts;
    }

    public boolean deletePart(int partId) {
        String sql = "DELETE FROM parts WHERE part_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, partId);
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("✅ Запчасть с ID " + partId + " удалена");
                return true;
            } else {
                System.out.println("⚠️ Запчасть с ID " + partId + " не найдена");
                return false;
            }

        } catch (SQLException e) {
            System.err.println("❌ Ошибка удаления запчасти: " + e.getMessage());

            // Проверяем, есть ли связанные записи
            if (e.getMessage().contains("foreign key constraint")) {
                System.err.println("Невозможно удалить: есть связанные заказы");
            }

            return false;
        }
    }

    /**
     * Получить запчасть по ID
     */
    public Part getPartById(int partId) {
        String sql = "SELECT * FROM parts WHERE part_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, partId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToPart(rs);
                }
            }

        } catch (SQLException e) {
            System.err.println("Ошибка получения запчасти: " + e.getMessage());
        }

        return null;
    }

    /**
     * Обновить данные запчасти в БД
     */
    public boolean updatePart(Part part) {
        String sql = "UPDATE parts SET " +
                "sku = ?, name = ?, description = ?, category_id = ?, supplier_id = ?, " +
                "purchase_price = ?, selling_price = ?, quantity_in_stock = ?, " +
                "min_stock_level = ?, location_in_store = ? " +
                "WHERE part_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Устанавливаем параметры
            pstmt.setString(1, part.getSku());
            pstmt.setString(2, part.getName());
            pstmt.setString(3, part.getDescription());
            pstmt.setInt(4, part.getCategoryId());
            pstmt.setInt(5, part.getSupplierId());
            pstmt.setBigDecimal(6, part.getPurchasePrice());
            pstmt.setBigDecimal(7, part.getSellingPrice());
            pstmt.setInt(8, part.getQuantityInStock());
            pstmt.setInt(9, part.getMinStockLevel());
            pstmt.setString(10, part.getLocationInStore());
            pstmt.setInt(11, part.getPartId()); // ID для WHERE

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("✅ Запчасть с ID " + part.getPartId() + " обновлена");
                return true;
            } else {
                System.out.println("⚠️ Запчасть с ID " + part.getPartId() + " не найдена для обновления");
                return false;
            }

        } catch (SQLException e) {
            System.err.println("❌ Ошибка обновления запчасти: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // =========== СТАТИСТИЧЕСКИЕ МЕТОДЫ ===========

    /**
     * Получить детальную статистику по конкретной запчасти
     */
    public Map<String, Object> getPartDetailedStatistics(int partId) {
        Map<String, Object> stats = new HashMap<>();

        // Основная информация о запчасти
        Part part = getPartById(partId);
        if (part == null) {
            return stats;
        }

        stats.put("part", part);

        String sql = "SELECT " +
                "SUM(od.quantity) as total_sold, " +
                "SUM(od.subtotal) as total_revenue, " +
                "AVG(od.unit_price) as avg_sale_price, " +
                "MIN(o.order_date) as first_sale_date, " +
                "MAX(o.order_date) as last_sale_date, " +
                "COUNT(DISTINCT o.customer_id) as unique_customers " +
                "FROM order_details od " +
                "JOIN orders o ON od.order_id = o.order_id " +
                "WHERE od.part_id = ? AND o.status = 'completed'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, partId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    stats.put("total_sold", rs.getInt("total_sold"));
                    stats.put("total_revenue", rs.getBigDecimal("total_revenue"));
                    stats.put("avg_sale_price", rs.getBigDecimal("avg_sale_price"));
                    stats.put("first_sale_date", rs.getTimestamp("first_sale_date"));
                    stats.put("last_sale_date", rs.getTimestamp("last_sale_date"));
                    stats.put("unique_customers", rs.getInt("unique_customers"));
                }
            }

            // Получаем топ клиентов по этой запчасти
            sql = "SELECT c.customer_id, c.full_name, SUM(od.quantity) as total_bought " +
                    "FROM order_details od " +
                    "JOIN orders o ON od.order_id = o.order_id " +
                    "JOIN customers c ON o.customer_id = c.customer_id " +
                    "WHERE od.part_id = ? AND o.status = 'completed' " +
                    "GROUP BY c.customer_id, c.full_name " +
                    "ORDER BY total_bought DESC " +
                    "LIMIT 10";

            try (PreparedStatement pstmt2 = conn.prepareStatement(sql)) {
                pstmt2.setInt(1, partId);

                List<Map<String, Object>> topCustomers = new ArrayList<>();
                try (ResultSet rs = pstmt2.executeQuery()) {
                    while (rs.next()) {
                        Map<String, Object> customer = new HashMap<>();
                        customer.put("customer_id", rs.getInt("customer_id"));
                        customer.put("full_name", rs.getString("full_name"));
                        customer.put("total_bought", rs.getInt("total_bought"));
                        topCustomers.add(customer);
                    }
                }
                stats.put("top_customers", topCustomers);
            }

        } catch (SQLException e) {
            System.err.println("❌ Ошибка получения детальной статистики: " + e.getMessage());
            e.printStackTrace();
        }

        return stats;
    }

    /**
     * Получить статистику продаж по запчастям
     */
    public Map<Integer, Integer> getPartsSalesStatistics() {
        Map<Integer, Integer> salesMap = new HashMap<>();
        String sql = "SELECT part_id, SUM(quantity) as total_sold " +
                "FROM order_details " +
                "GROUP BY part_id " +
                "ORDER BY total_sold DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                salesMap.put(rs.getInt("part_id"), rs.getInt("total_sold"));
            }

            System.out.println("✅ Получена статистика продаж для " + salesMap.size() + " запчастей");

        } catch (SQLException e) {
            System.err.println("❌ Ошибка получения статистики продаж: " + e.getMessage());
            e.printStackTrace();
        }
        return salesMap;
    }

    /**
     * Получить топ продаваемых запчастей
     */
    public List<Map<String, Object>> getTopSellingParts(int limit) {
        List<Map<String, Object>> topParts = new ArrayList<>();
        String sql = "SELECT p.part_id, p.name, p.sku, SUM(od.quantity) as total_sold, " +
                "SUM(od.subtotal) as total_revenue, p.quantity_in_stock " +
                "FROM order_details od " +
                "JOIN parts p ON od.part_id = p.part_id " +
                "GROUP BY p.part_id, p.name, p.sku, p.quantity_in_stock " +
                "ORDER BY total_sold DESC " +
                "LIMIT ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, limit);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> partStats = new HashMap<>();
                    partStats.put("part_id", rs.getInt("part_id"));
                    partStats.put("name", rs.getString("name"));
                    partStats.put("sku", rs.getString("sku"));
                    partStats.put("total_sold", rs.getInt("total_sold"));
                    partStats.put("total_revenue", rs.getBigDecimal("total_revenue"));
                    partStats.put("quantity_in_stock", rs.getInt("quantity_in_stock"));

                    topParts.add(partStats);
                }
            }

            System.out.println("✅ Получено топ " + topParts.size() + " запчастей");

        } catch (SQLException e) {
            System.err.println("❌ Ошибка получения топ запчастей: " + e.getMessage());
            e.printStackTrace();
        }
        return topParts;
    }

    /**
     * Получить общее количество проданных запчастей
     */
    public int getTotalPartsSold() {
        String sql = "SELECT SUM(quantity) as total_sold FROM order_details";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                int total = rs.getInt("total_sold");
                System.out.println("✅ Всего продано запчастей: " + total);
                return total;
            }

        } catch (SQLException e) {
            System.err.println("❌ Ошибка получения общего количества продаж: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Получить статистику по остаткам на складе
     */
    public List<Map<String, Object>> getStockStatistics() {
        List<Map<String, Object>> stockStats = new ArrayList<>();
        String sql = "SELECT p.part_id, p.name, p.sku, p.quantity_in_stock, p.min_stock_level, " +
                "(p.quantity_in_stock - p.min_stock_level) as stock_difference, " +
                "c.name as category_name, s.name as supplier_name " +
                "FROM parts p " +
                "LEFT JOIN categories c ON p.category_id = c.category_id " +
                "LEFT JOIN suppliers s ON p.supplier_id = s.supplier_id " +
                "ORDER BY stock_difference ASC, p.quantity_in_stock ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> stats = new HashMap<>();
                stats.put("part_id", rs.getInt("part_id"));
                stats.put("name", rs.getString("name"));
                stats.put("sku", rs.getString("sku"));
                stats.put("quantity_in_stock", rs.getInt("quantity_in_stock"));
                stats.put("min_stock_level", rs.getInt("min_stock_level"));
                stats.put("stock_difference", rs.getInt("stock_difference"));
                stats.put("category_name", rs.getString("category_name"));
                stats.put("supplier_name", rs.getString("supplier_name"));

                stockStats.add(stats);
            }

            System.out.println("✅ Получена статистика по " + stockStats.size() + " запчастям");

        } catch (SQLException e) {
            System.err.println("❌ Ошибка получения статистики остатков: " + e.getMessage());
            e.printStackTrace();
        }
        return stockStats;
    }

    /**
     * Получить запчасти с низким остатком (ниже минимального уровня)
     */
    public List<Map<String, Object>> getLowStockParts() {
        List<Map<String, Object>> lowStockParts = new ArrayList<>();
        String sql = "SELECT p.part_id, p.name, p.sku, p.quantity_in_stock, p.min_stock_level, " +
                "(p.quantity_in_stock - p.min_stock_level) as stock_difference, " +
                "p.location_in_store, s.name as supplier_name, s.phone as supplier_phone " +
                "FROM parts p " +
                "LEFT JOIN suppliers s ON p.supplier_id = s.supplier_id " +
                "WHERE p.quantity_in_stock <= p.min_stock_level " +
                "ORDER BY stock_difference ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> partInfo = new HashMap<>();
                partInfo.put("part_id", rs.getInt("part_id"));
                partInfo.put("name", rs.getString("name"));
                partInfo.put("sku", rs.getString("sku"));
                partInfo.put("quantity_in_stock", rs.getInt("quantity_in_stock"));
                partInfo.put("min_stock_level", rs.getInt("min_stock_level"));
                partInfo.put("stock_difference", rs.getInt("stock_difference"));
                partInfo.put("location_in_store", rs.getString("location_in_store"));
                partInfo.put("supplier_name", rs.getString("supplier_name"));
                partInfo.put("supplier_phone", rs.getString("supplier_phone"));

                lowStockParts.add(partInfo);
            }

            System.out.println("✅ Найдено " + lowStockParts.size() + " запчастей с низким остатком");

        } catch (SQLException e) {
            System.err.println("❌ Ошибка получения запчастей с низким остатком: " + e.getMessage());
            e.printStackTrace();
        }
        return lowStockParts;
    }

    /**
     * Получить выручку по запчастям
     */
    public BigDecimal getTotalRevenue() {
        String sql = "SELECT SUM(od.subtotal) as total_revenue " +
                "FROM order_details od " +
                "JOIN orders o ON od.order_id = o.order_id " +
                "WHERE o.status = 'completed'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                BigDecimal revenue = rs.getBigDecimal("total_revenue");
                System.out.println("✅ Общая выручка: " + revenue);
                return revenue != null ? revenue : BigDecimal.ZERO;
            }

        } catch (SQLException e) {
            System.err.println("❌ Ошибка получения выручки: " + e.getMessage());
            e.printStackTrace();
        }
        return BigDecimal.ZERO;
    }

    /**
     * Получить статистику продаж по категориям
     */
    public List<Map<String, Object>> getSalesByCategory() {
        List<Map<String, Object>> categoryStats = new ArrayList<>();
        String sql = "SELECT c.name as category_name, COUNT(DISTINCT od.order_id) as order_count, " +
                "SUM(od.quantity) as total_quantity, SUM(od.subtotal) as total_revenue " +
                "FROM order_details od " +
                "JOIN parts p ON od.part_id = p.part_id " +
                "JOIN categories c ON p.category_id = c.category_id " +
                "GROUP BY c.category_id, c.name " +
                "ORDER BY total_revenue DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> stats = new HashMap<>();
                stats.put("category_name", rs.getString("category_name"));
                stats.put("order_count", rs.getInt("order_count"));
                stats.put("total_quantity", rs.getInt("total_quantity"));
                stats.put("total_revenue", rs.getBigDecimal("total_revenue"));

                categoryStats.add(stats);
            }

            System.out.println("✅ Получена статистика по " + categoryStats.size() + " категориям");

        } catch (SQLException e) {
            System.err.println("❌ Ошибка получения статистики по категориям: " + e.getMessage());
            e.printStackTrace();
        }
        return categoryStats;
    }

    /**
     * Получить запчасти, которые никогда не продавались
     */
    public List<Part> getNeverSoldParts() {
        List<Part> parts = new ArrayList<>();
        String sql = "SELECT p.* FROM parts p " +
                "LEFT JOIN order_details od ON p.part_id = od.part_id " +
                "WHERE od.part_id IS NULL " +
                "ORDER BY p.name";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                parts.add(mapResultSetToPart(rs));
            }

            System.out.println("✅ Найдено " + parts.size() + " запчастей, которые никогда не продавались");

        } catch (SQLException e) {
            System.err.println("❌ Ошибка получения непродаваемых запчастей: " + e.getMessage());
            e.printStackTrace();
        }
        return parts;
    }

    /**
     * Получить общую статистику по запчастям
     */
    public Map<String, Object> getGeneralStatistics() {
        Map<String, Object> stats = new HashMap<>();

        String sql = "SELECT " +
                "COUNT(*) as total_parts, " +
                "SUM(quantity_in_stock) as total_stock, " +
                "SUM(purchase_price * quantity_in_stock) as total_investment, " +
                "SUM(selling_price * quantity_in_stock) as potential_revenue, " +
                "AVG(selling_price - purchase_price) as avg_profit_margin, " +
                "COUNT(CASE WHEN quantity_in_stock <= min_stock_level THEN 1 END) as low_stock_count " +
                "FROM parts";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                stats.put("total_parts", rs.getInt("total_parts"));
                stats.put("total_stock", rs.getInt("total_stock"));
                stats.put("total_investment", rs.getBigDecimal("total_investment"));
                stats.put("potential_revenue", rs.getBigDecimal("potential_revenue"));
                stats.put("avg_profit_margin", rs.getBigDecimal("avg_profit_margin"));
                stats.put("low_stock_count", rs.getInt("low_stock_count"));

                // Добавляем дополнительные статистики
                stats.put("total_sold", getTotalPartsSold());
                stats.put("total_revenue", getTotalRevenue());
                stats.put("top_parts", getTopSellingParts(5));
            }

            System.out.println("✅ Получена общая статистика по запчастям");

        } catch (SQLException e) {
            System.err.println("❌ Ошибка получения общей статистики: " + e.getMessage());
            e.printStackTrace();
        }
        return stats;
    }

    /**
     * Получить статистику продаж по периодам для конкретной запчасти
     */
    public List<Map<String, Object>> getPartSalesByPeriod(int partId, String periodType) {
        List<Map<String, Object>> salesData = new ArrayList<>();
        String sql = "";

        switch (periodType.toLowerCase()) {
            case "daily":
                sql = "SELECT DATE(o.order_date) as period, SUM(od.quantity) as quantity_sold, " +
                        "SUM(od.subtotal) as revenue, AVG(od.unit_price) as avg_price " +
                        "FROM order_details od " +
                        "JOIN orders o ON od.order_id = o.order_id " +
                        "WHERE od.part_id = ? AND o.status = 'completed' " +
                        "AND o.order_date >= DATE_SUB(NOW(), INTERVAL 30 DAY) " +
                        "GROUP BY DATE(o.order_date) " +
                        "ORDER BY period DESC";
                break;
            case "monthly":
                sql = "SELECT DATE_FORMAT(o.order_date, '%Y-%m') as period, SUM(od.quantity) as quantity_sold, " +
                        "SUM(od.subtotal) as revenue, AVG(od.unit_price) as avg_price " +
                        "FROM order_details od " +
                        "JOIN orders o ON od.order_id = o.order_id " +
                        "WHERE od.part_id = ? AND o.status = 'completed' " +
                        "GROUP BY DATE_FORMAT(o.order_date, '%Y-%m') " +
                        "ORDER BY period DESC";
                break;
            case "yearly":
                sql = "SELECT YEAR(o.order_date) as period, SUM(od.quantity) as quantity_sold, " +
                        "SUM(od.subtotal) as revenue, AVG(od.unit_price) as avg_price " +
                        "FROM order_details od " +
                        "JOIN orders o ON od.order_id = o.order_id " +
                        "WHERE od.part_id = ? AND o.status = 'completed' " +
                        "GROUP BY YEAR(o.order_date) " +
                        "ORDER BY period DESC";
                break;
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, partId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> periodData = new HashMap<>();
                    periodData.put("period", rs.getString("period"));
                    periodData.put("quantity_sold", rs.getInt("quantity_sold"));
                    periodData.put("revenue", rs.getBigDecimal("revenue"));
                    periodData.put("avg_price", rs.getBigDecimal("avg_price"));

                    salesData.add(periodData);
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Ошибка получения статистики по периодам: " + e.getMessage());
            e.printStackTrace();
        }
        return salesData;
    }

    // Вспомогательные методы
    private Part mapResultSetToPart(ResultSet rs) throws SQLException {
        Part part = new Part();
        part.setPartId(rs.getInt("part_id"));
        part.setSku(rs.getString("sku"));
        part.setName(rs.getString("name"));
        part.setDescription(rs.getString("description"));
        part.setCategoryId(rs.getInt("category_id"));
        part.setSupplierId(rs.getInt("supplier_id"));
        part.setPurchasePrice(rs.getBigDecimal("purchase_price"));
        part.setSellingPrice(rs.getBigDecimal("selling_price"));
        part.setQuantityInStock(rs.getInt("quantity_in_stock"));
        part.setMinStockLevel(rs.getInt("min_stock_level"));
        part.setLocationInStore(rs.getString("location_in_store"));
        return part;
    }

    private void setPartParameters(PreparedStatement pstmt, Part part) throws SQLException {
        pstmt.setString(1, part.getSku());
        pstmt.setString(2, part.getName());
        pstmt.setString(3, part.getDescription());
        pstmt.setInt(4, part.getCategoryId());
        pstmt.setInt(5, part.getSupplierId());
        pstmt.setBigDecimal(6, part.getPurchasePrice());
        pstmt.setBigDecimal(7, part.getSellingPrice());
        pstmt.setInt(8, part.getQuantityInStock());
        pstmt.setInt(9, part.getMinStockLevel());
        pstmt.setString(10, part.getLocationInStore());
    }
}