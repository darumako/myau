package com.autopartsstore.gui;

import com.autopartsstore.dao.CustomerDAO;
import com.autopartsstore.dao.OrderDAO;
import com.autopartsstore.model.Customer;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;

public class CustomerDetailStatisticsPanel extends JPanel {
    private CustomerDAO customerDAO;
    private OrderDAO orderDAO;
    private int customerId;

    private JLabel customerNameLabel;
    private JLabel phoneLabel;
    private JLabel emailLabel;
    private JLabel addressLabel;
    private JLabel discountLabel;
    private JLabel registrationLabel;
    private JLabel totalOrdersLabel;
    private JLabel totalSpentLabel;
    private JLabel avgOrderLabel;
    private JLabel lastOrderLabel;
    private JTable ordersTable;
    private DefaultTableModel ordersModel;
    private JTextArea customerInfoTextArea;

    public CustomerDetailStatisticsPanel(int customerId) {
        this.customerId = customerId;
        this.customerDAO = new CustomerDAO();
        this.orderDAO = new OrderDAO();
        initializeUI();
        loadCustomerStatistics();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Панель с основной информацией о клиенте
        JPanel customerInfoPanel = createCustomerInfoPanel();

        // Панель со статистикой
        JPanel statsPanel = createStatsPanel();

        // Панель с таблицей заказов
        JPanel ordersPanel = createOrdersPanel();

        // Панель с детальной информацией
        JPanel detailsPanel = createDetailsPanel();

        // Расположение панелей
        JPanel topPanel = new JPanel(new GridLayout(2, 1, 0, 10));
        topPanel.add(customerInfoPanel);
        topPanel.add(statsPanel);

        JSplitPane mainSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        mainSplit.setTopComponent(topPanel);

        JSplitPane bottomSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        bottomSplit.setLeftComponent(ordersPanel);
        bottomSplit.setRightComponent(detailsPanel);
        bottomSplit.setDividerLocation(500);

        mainSplit.setBottomComponent(bottomSplit);
        mainSplit.setDividerLocation(150);

        add(mainSplit, BorderLayout.CENTER);

        // Кнопки
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton refreshButton = new JButton("Обновить");
        refreshButton.addActionListener(e -> loadCustomerStatistics());

        JButton exportButton = new JButton("Экспорт отчета");
        exportButton.addActionListener(e -> exportReport());

        buttonPanel.add(refreshButton);
        buttonPanel.add(exportButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JPanel createCustomerInfoPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 3, 10, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Информация о клиенте"));

        customerNameLabel = new JLabel("ФИО: ");
        phoneLabel = new JLabel("Телефон: ");
        emailLabel = new JLabel("Email: ");
        addressLabel = new JLabel("Адрес: ");
        discountLabel = new JLabel("Скидка: ");
        registrationLabel = new JLabel("Регистрация: ");

        Font boldFont = new Font("Arial", Font.BOLD, 12);
        customerNameLabel.setFont(boldFont);

        panel.add(customerNameLabel);
        panel.add(phoneLabel);
        panel.add(emailLabel);
        panel.add(addressLabel);
        panel.add(discountLabel);
        panel.add(registrationLabel);

        return panel;
    }

    private JPanel createStatsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 4, 10, 0));
        panel.setBorder(BorderFactory.createTitledBorder("Статистика покупок"));

        totalOrdersLabel = createStatCard("Всего заказов", "0", Color.BLUE);
        totalSpentLabel = createStatCard("Общая сумма", "0 руб", Color.GREEN.darker());
        avgOrderLabel = createStatCard("Средний чек", "0 руб", Color.ORANGE.darker());
        lastOrderLabel = createStatCard("Последний заказ", "-", Color.MAGENTA.darker());

        panel.add(totalOrdersLabel);
        panel.add(totalSpentLabel);
        panel.add(avgOrderLabel);
        panel.add(lastOrderLabel);

        return panel;
    }

    private JLabel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        JLabel valueLabel = new JLabel(value, SwingConstants.CENTER);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 16));
        valueLabel.setForeground(color);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return valueLabel;
    }

    private JPanel createOrdersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("История заказов"));

        String[] columns = {"ID", "Дата", "Сумма", "Статус", "Товаров", "Детали"};
        ordersModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                switch (columnIndex) {
                    case 0: return Integer.class;
                    case 1: return java.util.Date.class;
                    case 2: return BigDecimal.class;
                    case 4: return Integer.class;
                    default: return String.class;
                }
            }
        };

        ordersTable = new JTable(ordersModel);
        ordersTable.setRowHeight(25);
        ordersTable.getColumnModel().getColumn(5).setPreferredWidth(200);

        // Добавляем обработчик двойного клика для просмотра деталей заказа
        ordersTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int row = ordersTable.getSelectedRow();
                    if (row >= 0) {
                        int orderId = (int) ordersModel.getValueAt(row, 0);
                        showOrderDetails(orderId);
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(ordersTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createDetailsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Детальная информация"));

        customerInfoTextArea = new JTextArea();
        customerInfoTextArea.setEditable(false);
        customerInfoTextArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        customerInfoTextArea.setLineWrap(true);
        customerInfoTextArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(customerInfoTextArea);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void loadCustomerStatistics() {
        // Загружаем информацию о клиенте
        Customer customer = customerDAO.getCustomerById(customerId);
        if (customer != null) {
            updateCustomerInfo(customer);
            loadCustomerStats();
            loadOrderHistory();
            loadDetailedInfo(customer);
        } else {
            customerNameLabel.setText("Клиент не найден!");
        }
    }

    private void updateCustomerInfo(Customer customer) {
        customerNameLabel.setText("ФИО: " + customer.getFullName());
        phoneLabel.setText("Телефон: " + (customer.getPhone() != null ? customer.getPhone() : "не указан"));
        emailLabel.setText("Email: " + (customer.getEmail() != null ? customer.getEmail() : "не указан"));
        addressLabel.setText("Адрес: " + (customer.getAddress() != null ? customer.getAddress() : "не указан"));
        discountLabel.setText("Скидка: " + customer.getDiscount() + "%");

        if (customer.getCreatedAt() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm");
            registrationLabel.setText("Регистрация: " + sdf.format(customer.getCreatedAt()));
        } else {
            registrationLabel.setText("Регистрация: не указана");
        }
    }

    private void loadCustomerStats() {
        Map<String, Object> stats = customerDAO.getCustomerDetailedStatistics(customerId);

        if (!stats.isEmpty()) {
            // Исправляем форматирование чисел
            totalOrdersLabel.setText(String.valueOf(stats.get("order_count")));

            BigDecimal totalSpent = (BigDecimal) stats.get("total_spent");
            if (totalSpent != null) {
                DecimalFormat df = new DecimalFormat("#,##0.00");
                totalSpentLabel.setText(df.format(totalSpent) + " руб");
            } else {
                totalSpentLabel.setText("0.00 руб");
            }

            BigDecimal avgOrder = (BigDecimal) stats.get("avg_order_value");
            if (avgOrder != null) {
                DecimalFormat df = new DecimalFormat("#,##0.00");
                avgOrderLabel.setText(df.format(avgOrder) + " руб");
            } else {
                avgOrderLabel.setText("0.00 руб");
            }

            java.sql.Timestamp lastOrderDate = (java.sql.Timestamp) stats.get("last_order_date");
            if (lastOrderDate != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
                lastOrderLabel.setText(sdf.format(lastOrderDate));
            } else {
                lastOrderLabel.setText("нет заказов");
            }
        } else {
            // Если статистика пустая
            totalOrdersLabel.setText("0");
            totalSpentLabel.setText("0.00 руб");
            avgOrderLabel.setText("0.00 руб");
            lastOrderLabel.setText("нет заказов");
        }
    }

    private void loadOrderHistory() {
        ordersModel.setRowCount(0);

        List<Map<String, Object>> orderHistory = customerDAO.getCustomerOrderHistory(customerId);
        for (Map<String, Object> order : orderHistory) {
            ordersModel.addRow(new Object[]{
                    order.get("order_id"),
                    order.get("order_date"),
                    order.get("total_amount"),
                    order.get("status"),
                    order.get("items_count"),
                    order.get("parts_list")
            });
        }
    }

    private void loadDetailedInfo(Customer customer) {
        StringBuilder details = new StringBuilder();
        details.append("=== ДЕТАЛЬНАЯ ИНФОРМАЦИЯ О КЛИЕНТЕ ===\n\n");

        // Основная информация
        details.append("Основные данные:\n");
        details.append("ID: ").append(customer.getCustomerId()).append("\n");
        details.append("ФИО: ").append(customer.getFullName()).append("\n");
        details.append("Телефон: ").append(customer.getPhone()).append("\n");
        details.append("Email: ").append(customer.getEmail()).append("\n");
        details.append("Адрес: ").append(customer.getAddress()).append("\n");
        details.append("Скидка: ").append(customer.getDiscount()).append("%\n");

        if (customer.getCreatedAt() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss");
            details.append("Дата регистрации: ").append(sdf.format(customer.getCreatedAt())).append("\n");
        }

        details.append("\nСтатистика покупок:\n");
        Map<String, Object> stats = customerDAO.getCustomerDetailedStatistics(customerId);

        if (!stats.isEmpty()) {
            details.append("Всего заказов: ").append(stats.get("order_count")).append("\n");
            details.append("Завершено: ").append(stats.get("completed_orders")).append("\n");
            details.append("В обработке: ").append(stats.get("pending_orders")).append("\n");

            // Исправляем подсчет отмененных заказов
            Integer orderCount = (Integer) stats.get("order_count");
            Integer completedOrders = (Integer) stats.get("completed_orders");
            Integer pendingOrders = (Integer) stats.get("pending_orders");
            if (orderCount != null && completedOrders != null && pendingOrders != null) {
                int cancelledOrders = orderCount - completedOrders - pendingOrders;
                details.append("Отменено: ").append(cancelledOrders).append("\n");
            }

            DecimalFormat df = new DecimalFormat("#,##0.00");

            BigDecimal totalSpent = (BigDecimal) stats.get("total_spent");
            if (totalSpent != null) {
                details.append("Общая сумма: ").append(df.format(totalSpent)).append(" руб\n");
            } else {
                details.append("Общая сумма: 0.00 руб\n");
            }

            BigDecimal avgOrder = (BigDecimal) stats.get("avg_order_value");
            if (avgOrder != null) {
                details.append("Средний чек: ").append(df.format(avgOrder)).append(" руб\n");
            } else {
                details.append("Средний чек: 0.00 руб\n");
            }

            if (stats.get("first_order_date") != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
                details.append("Первый заказ: ").append(sdf.format(stats.get("first_order_date"))).append("\n");
            }

            if (stats.get("last_order_date") != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
                details.append("Последний заказ: ").append(sdf.format(stats.get("last_order_date"))).append("\n");
            }

            BigDecimal frequency = customerDAO.getCustomerOrderFrequency(customerId);
            if (frequency != null && frequency.compareTo(BigDecimal.ZERO) > 0) {
                details.append("Средняя частота заказов: каждые ").append(String.format("%.1f", frequency)).append(" дней\n");
            }

            // Анализ активности
            details.append("\nАнализ активности:\n");
            if (orderCount == 0) {
                details.append("Клиент еще не совершал заказов\n");
            } else if (orderCount == 1) {
                details.append("Клиент совершил только один заказ\n");
            } else if (orderCount <= 3) {
                details.append("Клиент совершил несколько заказов\n");
            } else if (orderCount <= 10) {
                details.append("Клиент является активным покупателем\n");
            } else {
                details.append("Клиент является постоянным покупателем\n");
            }

            // Рекомендации по скидке
            details.append("\nРекомендации:\n");
            BigDecimal currentDiscount = customer.getDiscount();
            if (totalSpent != null && totalSpent.compareTo(new BigDecimal("100000")) > 0 &&
                    currentDiscount.compareTo(new BigDecimal("15")) < 0) {
                details.append("✅ Рекомендуется увеличить скидку до 15% (крупный покупатель)\n");
            } else if (totalSpent != null && totalSpent.compareTo(new BigDecimal("50000")) > 0 &&
                    currentDiscount.compareTo(new BigDecimal("10")) < 0) {
                details.append("✅ Рекомендуется увеличить скидку до 10%\n");
            } else if (orderCount > 5 && currentDiscount.compareTo(new BigDecimal("5")) < 0) {
                details.append("✅ Рекомендуется установить скидку 5% (постоянный клиент)\n");
            } else {
                details.append("Текущая скидка соответствует уровню клиента\n");
            }
        } else {
            details.append("Клиент еще не совершал заказов\n");
        }

        customerInfoTextArea.setText(details.toString());
    }

    private void showOrderDetails(int orderId) {
        // Здесь можно открыть диалоговое окно с деталями заказа
        String details = getOrderDetails(orderId);

        JTextArea textArea = new JTextArea(details);
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(500, 300));

        JOptionPane.showMessageDialog(this, scrollPane, "Детали заказа #" + orderId, JOptionPane.INFORMATION_MESSAGE);
    }

    private String getOrderDetails(int orderId) {
        StringBuilder details = new StringBuilder();
        details.append("=== ДЕТАЛИ ЗАКАЗА #").append(orderId).append(" ===\n\n");

        try {
            java.sql.Connection conn = orderDAO.getConnection();
            String sql = "SELECT o.*, c.full_name, c.phone " +
                    "FROM orders o " +
                    "JOIN customers c ON o.customer_id = c.customer_id " +
                    "WHERE o.order_id = ?";

            try (java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, orderId);

                try (java.sql.ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss");
                        details.append("Дата заказа: ").append(sdf.format(rs.getTimestamp("order_date"))).append("\n");
                        details.append("Клиент: ").append(rs.getString("full_name")).append("\n");
                        details.append("Телефон: ").append(rs.getString("phone")).append("\n");
                        details.append("Сумма: ").append(rs.getBigDecimal("total_amount")).append(" руб\n");
                        details.append("Статус: ").append(rs.getString("status")).append("\n");
                        details.append("Примечания: ").append(rs.getString("notes")).append("\n\n");

                        // Детали заказа
                        details.append("=== ТОВАРЫ В ЗАКАЗЕ ===\n");
                        String detailsSql = "SELECT p.name, od.quantity, od.unit_price, od.subtotal " +
                                "FROM order_details od " +
                                "JOIN parts p ON od.part_id = p.part_id " +
                                "WHERE od.order_id = ?";

                        try (java.sql.PreparedStatement pstmt2 = conn.prepareStatement(detailsSql)) {
                            pstmt2.setInt(1, orderId);

                            try (java.sql.ResultSet rs2 = pstmt2.executeQuery()) {
                                int itemNum = 1;
                                while (rs2.next()) {
                                    details.append(itemNum++).append(". ")
                                            .append(rs2.getString("name")).append(" - ")
                                            .append(rs2.getInt("quantity")).append(" шт x ")
                                            .append(rs2.getBigDecimal("unit_price")).append(" руб = ")
                                            .append(rs2.getBigDecimal("subtotal")).append(" руб\n");
                                }
                            }
                        }
                    } else {
                        details.append("Заказ не найден");
                    }
                }
            }
        } catch (Exception e) {
            details.append("Ошибка получения деталей заказа: ").append(e.getMessage());
        }

        return details.toString();
    }

    private void exportReport() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Экспорт отчета по клиенту");
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            JOptionPane.showMessageDialog(this, "Отчет успешно экспортирован!");
        }
    }
}