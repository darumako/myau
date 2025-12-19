package com.autopartsstore.gui;

import com.autopartsstore.dao.PartDAO;
import com.autopartsstore.dao.OrderDAO;
import com.autopartsstore.model.Part;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;
import java.math.BigDecimal;

public class PartDetailStatisticsPanel extends JPanel {
    private PartDAO partDAO;
    private OrderDAO orderDAO;
    private int partId;

    private JLabel partNameLabel;
    private JLabel skuLabel;
    private JLabel stockLabel;
    private JLabel priceLabel;
    private JLabel soldLabel;
    private JLabel revenueLabel;
    private JLabel avgPriceLabel;
    private JTable salesHistoryTable;
    private DefaultTableModel salesModel;
    private JTextArea detailsTextArea;

    public PartDetailStatisticsPanel(int partId) {
        this.partId = partId;
        this.partDAO = new PartDAO();
        this.orderDAO = new OrderDAO();
        initializeUI();
        loadPartStatistics();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Панель с основной информацией
        JPanel infoPanel = createInfoPanel();

        // Панель с детальной статистикой
        JPanel statsPanel = createStatsPanel();

        // Панель с историей продаж
        JPanel historyPanel = createHistoryPanel();

        // Панель с дополнительной информацией
        JPanel detailsPanel = createDetailsPanel();

        // Расположение панелей
        JPanel topPanel = new JPanel(new GridLayout(2, 1, 0, 10));
        topPanel.add(infoPanel);
        topPanel.add(statsPanel);

        JSplitPane mainSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        mainSplit.setTopComponent(topPanel);

        JSplitPane bottomSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        bottomSplit.setLeftComponent(historyPanel);
        bottomSplit.setRightComponent(detailsPanel);
        bottomSplit.setDividerLocation(400);

        mainSplit.setBottomComponent(bottomSplit);
        mainSplit.setDividerLocation(200);

        add(mainSplit, BorderLayout.CENTER);

        // Кнопка обновления
        JButton refreshButton = new JButton("Обновить статистику");
        refreshButton.addActionListener(e -> loadPartStatistics());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(refreshButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JPanel createInfoPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Информация о запчасти"));

        partNameLabel = new JLabel("Название: ");
        skuLabel = new JLabel("Артикул: ");
        stockLabel = new JLabel("Остаток на складе: ");
        priceLabel = new JLabel("Цена продажи: ");

        Font boldFont = new Font("Arial", Font.BOLD, 12);
        partNameLabel.setFont(boldFont);
        skuLabel.setFont(boldFont);

        panel.add(partNameLabel);
        panel.add(skuLabel);
        panel.add(stockLabel);
        panel.add(priceLabel);

        return panel;
    }

    private JPanel createStatsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 10, 0));
        panel.setBorder(BorderFactory.createTitledBorder("Статистика продаж"));

        soldLabel = createStatBox("Всего продано", "0 шт");
        revenueLabel = createStatBox("Выручка", "0 руб");
        avgPriceLabel = createStatBox("Средняя цена", "0 руб");

        panel.add(soldLabel);
        panel.add(revenueLabel);
        panel.add(avgPriceLabel);

        return panel;
    }

    private JLabel createStatBox(String title, String value) {
        JPanel panel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        JLabel valueLabel = new JLabel(value, SwingConstants.CENTER);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 14));
        valueLabel.setForeground(Color.BLUE);

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(valueLabel, BorderLayout.CENTER);

        return valueLabel;
    }

    private JPanel createHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("История продаж"));

        String[] columns = {"Дата заказа", "ID заказа", "Количество", "Цена", "Сумма", "Клиент"};
        salesModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                switch (columnIndex) {
                    case 0: return java.util.Date.class;
                    case 1: return Integer.class;
                    case 2: return Integer.class;
                    case 3: return BigDecimal.class;
                    case 4: return BigDecimal.class;
                    default: return String.class;
                }
            }
        };

        salesHistoryTable = new JTable(salesModel);
        salesHistoryTable.setRowHeight(25);
        salesHistoryTable.getColumnModel().getColumn(5).setPreferredWidth(150);

        JScrollPane scrollPane = new JScrollPane(salesHistoryTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createDetailsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Детальная информация"));

        detailsTextArea = new JTextArea();
        detailsTextArea.setEditable(false);
        detailsTextArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        detailsTextArea.setLineWrap(true);
        detailsTextArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(detailsTextArea);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void loadPartStatistics() {
        // Загружаем основную информацию о запчасти
        Part part = partDAO.getPartById(partId);
        if (part != null) {
            updatePartInfo(part);
            loadSalesStatistics(part);
            loadSalesHistory();
            loadDetailedInfo(part);
        } else {
            partNameLabel.setText("Запчасть не найдена!");
        }
    }

    private void updatePartInfo(Part part) {
        partNameLabel.setText("Название: " + part.getName());
        skuLabel.setText("Артикул: " + part.getSku());
        stockLabel.setText("Остаток на складе: " + part.getQuantityInStock() + " шт.");
        priceLabel.setText("Цена продажи: " + part.getSellingPrice() + " руб");
    }

    private void loadSalesStatistics(Part part) {
        // Получаем статистику продаж по этой запчасти
        Map<String, Object> stats = partDAO.getPartDetailedStatistics(partId);

        int totalSold = 0;
        BigDecimal totalRevenue = BigDecimal.ZERO;
        BigDecimal avgPrice = BigDecimal.ZERO;

        if (!stats.isEmpty()) {
            totalSold = (int) stats.getOrDefault("total_sold", 0);
            totalRevenue = (BigDecimal) stats.getOrDefault("total_revenue", BigDecimal.ZERO);
            avgPrice = (BigDecimal) stats.getOrDefault("avg_sale_price", BigDecimal.ZERO);
        }

        soldLabel.setText(totalSold + " шт");
        revenueLabel.setText(String.format("%.2f руб", totalRevenue));
        avgPriceLabel.setText(String.format("%.2f руб", avgPrice));
    }

    private void loadSalesHistory() {
        salesModel.setRowCount(0);

        // Запрос для получения истории продаж конкретной запчасти
        String sql = "SELECT o.order_date, o.order_id, od.quantity, od.unit_price, od.subtotal, " +
                "c.full_name as customer_name " +
                "FROM order_details od " +
                "JOIN orders o ON od.order_id = o.order_id " +
                "JOIN customers c ON o.customer_id = c.customer_id " +
                "WHERE od.part_id = ? AND o.status = 'completed' " +
                "ORDER BY o.order_date DESC";

        try {
            // Используем соединение из OrderDAO
            java.sql.Connection conn = orderDAO.getConnection();
            if (conn != null && !conn.isClosed()) {
                try (java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setInt(1, partId);
                    try (java.sql.ResultSet rs = pstmt.executeQuery()) {
                        while (rs.next()) {
                            salesModel.addRow(new Object[]{
                                    rs.getTimestamp("order_date"),
                                    rs.getInt("order_id"),
                                    rs.getInt("quantity"),
                                    rs.getBigDecimal("unit_price"),
                                    rs.getBigDecimal("subtotal"),
                                    rs.getString("customer_name")
                            });
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Ошибка загрузки истории продаж: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadDetailedInfo(Part part) {
        StringBuilder details = new StringBuilder();
        details.append("=== ДЕТАЛЬНАЯ ИНФОРМАЦИЯ ===\n\n");
        details.append("ID: ").append(part.getPartId()).append("\n");
        details.append("Название: ").append(part.getName()).append("\n");
        details.append("Артикул: ").append(part.getSku()).append("\n");
        details.append("Описание: ").append(part.getDescription()).append("\n");
        details.append("Цена покупки: ").append(part.getPurchasePrice()).append(" руб\n");
        details.append("Цена продажи: ").append(part.getSellingPrice()).append(" руб\n");

        BigDecimal profit = part.getSellingPrice().subtract(part.getPurchasePrice());
        details.append("Наценка: ").append(profit).append(" руб\n");

        if (part.getPurchasePrice().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal margin = profit.divide(part.getPurchasePrice(), 4, BigDecimal.ROUND_HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
            details.append("Маржинальность: ").append(margin.setScale(2)).append("%\n");
        }

        details.append("Остаток на складе: ").append(part.getQuantityInStock()).append(" шт\n");
        details.append("Минимальный запас: ").append(part.getMinStockLevel()).append(" шт\n");

        int stockDiff = part.getQuantityInStock() - part.getMinStockLevel();
        details.append("Разница с минимумом: ").append(stockDiff).append(" шт\n");

        if (stockDiff <= 0) {
            details.append("⚠️ ВНИМАНИЕ: Остаток ниже минимального уровня!\n");
        }

        details.append("Место на складе: ").append(part.getLocationInStore()).append("\n\n");

        // Добавляем статистику
        Map<String, Object> stats = partDAO.getPartDetailedStatistics(partId);
        if (!stats.isEmpty()) {
            details.append("=== СТАТИСТИКА ПРОДАЖ ===\n");
            details.append("Всего продано: ").append(stats.get("total_sold")).append(" шт\n");
            details.append("Общая выручка: ").append(stats.get("total_revenue")).append(" руб\n");
            details.append("Средняя цена продажи: ").append(stats.get("avg_sale_price")).append(" руб\n");
            details.append("Уникальных покупателей: ").append(stats.get("unique_customers")).append("\n");

            if (stats.get("first_sale_date") != null) {
                details.append("Первая продажа: ").append(stats.get("first_sale_date")).append("\n");
            }

            if (stats.get("last_sale_date") != null) {
                details.append("Последняя продажа: ").append(stats.get("last_sale_date")).append("\n");
            }

            // Топ клиентов
            List<Map<String, Object>> topCustomers = (List<Map<String, Object>>) stats.get("top_customers");
            if (topCustomers != null && !topCustomers.isEmpty()) {
                details.append("\n=== ТОП ПОКУПАТЕЛЕЙ ===\n");
                for (int i = 0; i < Math.min(topCustomers.size(), 5); i++) {
                    Map<String, Object> customer = topCustomers.get(i);
                    details.append((i + 1)).append(". ")
                            .append(customer.get("full_name"))
                            .append(" - купил ")
                            .append(customer.get("total_bought"))
                            .append(" шт\n");
                }
            }
        }

        detailsTextArea.setText(details.toString());
    }
}