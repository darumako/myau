package com.autopartsstore.dao;

import com.autopartsstore.model.Part;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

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