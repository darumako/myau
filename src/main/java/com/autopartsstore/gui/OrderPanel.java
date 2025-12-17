package com.autopartsstore.gui;

import com.autopartsstore.dao.OrderDAO;
import com.autopartsstore.dao.CustomerDAO;
import com.autopartsstore.dao.PartDAO;
import com.autopartsstore.model.Order;
import com.autopartsstore.model.OrderDetail;
import com.autopartsstore.model.Customer;
import com.autopartsstore.model.Part;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.ArrayList;

public class OrderPanel extends JPanel {
    private JTable ordersTable;
    private DefaultTableModel tableModel;
    private OrderDAO orderDAO;
    private CustomerDAO customerDAO;
    private PartDAO partDAO;
    private JComboBox<String> statusFilterCombo;
    private JLabel statusLabel;

    public OrderPanel() {
        orderDAO = new OrderDAO();
        customerDAO = new CustomerDAO();
        partDAO = new PartDAO();
        setLayout(new BorderLayout(10, 10));
        initUI();
        loadOrders();
    }

    private void initUI() {
        // Панель фильтров
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.add(new JLabel("Фильтр по статусу:"));

        statusFilterCombo = new JComboBox<>(new String[]{"Все", "Ожидает", "В обработке", "Завершен", "Отменен"});
        statusFilterCombo.addActionListener(e -> filterOrdersByStatus());
        filterPanel.add(statusFilterCombo);

        JButton refreshButton = new JButton("🔄 Обновить");
        refreshButton.addActionListener(e -> loadOrders());
        filterPanel.add(refreshButton);

        add(filterPanel, BorderLayout.NORTH);

        // Таблица заказов
        String[] columns = {"ID", "Дата", "Клиент", "Телефон", "Сумма", "Статус", "Примечания"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        ordersTable = new JTable(tableModel);
        ordersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ordersTable.setRowHeight(25);

        // Настройка ширины колонок
        ordersTable.getColumnModel().getColumn(0).setPreferredWidth(50);    // ID
        ordersTable.getColumnModel().getColumn(1).setPreferredWidth(120);   // Дата
        ordersTable.getColumnModel().getColumn(2).setPreferredWidth(150);   // Клиент
        ordersTable.getColumnModel().getColumn(3).setPreferredWidth(100);   // Телефон
        ordersTable.getColumnModel().getColumn(4).setPreferredWidth(90);    // Сумма
        ordersTable.getColumnModel().getColumn(5).setPreferredWidth(100);   // Статус
        ordersTable.getColumnModel().getColumn(6).setPreferredWidth(200);   // Примечания

        // Подсветка статусов
        ordersTable.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value,
                        isSelected, hasFocus, row, column);

                // Подсвечиваем столбец статуса
                if (column == 5) {
                    String status = (String) value;
                    if (status != null) {
                        switch (status) {
                            case "Ожидает":
                                c.setBackground(new Color(255, 200, 100)); // Оранжевый
                                break;
                            case "В обработке":
                                c.setBackground(new Color(100, 150, 255)); // Голубой
                                c.setForeground(Color.WHITE);
                                break;
                            case "Завершен":
                                c.setBackground(new Color(100, 200, 100)); // Зеленый
                                c.setForeground(Color.WHITE);
                                break;
                            case "Отменен":
                                c.setBackground(new Color(255, 100, 100)); // Красный
                                c.setForeground(Color.WHITE);
                                break;
                            default:
                                if (isSelected) {
                                    c.setBackground(table.getSelectionBackground());
                                } else {
                                    c.setBackground(table.getBackground());
                                }
                        }
                    }
                } else if (isSelected) {
                    c.setBackground(table.getSelectionBackground());
                    c.setForeground(table.getSelectionForeground());
                } else {
                    c.setBackground(table.getBackground());
                    c.setForeground(table.getForeground());
                }

                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(ordersTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Список заказов"));
        add(scrollPane, BorderLayout.CENTER);

        // Панель кнопок
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // Кнопка создания нового заказа
        JButton newOrderButton = new JButton("➕ Новый заказ");
        newOrderButton.addActionListener(e -> createNewOrder());
        buttonPanel.add(newOrderButton);

        // Кнопка просмотра деталей
        JButton viewDetailsButton = new JButton("👁️ Просмотреть");
        viewDetailsButton.addActionListener(e -> viewOrderDetails());
        buttonPanel.add(viewDetailsButton);

        // Кнопка изменения статуса
        JButton changeStatusButton = new JButton("🔄 Изменить статус");
        changeStatusButton.addActionListener(e -> changeOrderStatus());
        buttonPanel.add(changeStatusButton);

        // Кнопка удаления
        JButton deleteButton = new JButton("🗑️ Удалить");
        deleteButton.setForeground(Color.WHITE);
        deleteButton.setBackground(new Color(220, 80, 80));
        deleteButton.addActionListener(e -> deleteOrder());
        buttonPanel.add(deleteButton);

        // Кнопка статистики
        JButton statsButton = new JButton("📊 Статистика");
        statsButton.addActionListener(e -> showStatistics());
        buttonPanel.add(statsButton);

        // Кнопка печати
        JButton printButton = new JButton("🖨️ Печать");
        printButton.addActionListener(e -> printOrder());
        buttonPanel.add(printButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // Контекстное меню
        createContextMenu();

        // Статус бар
        statusLabel = new JLabel(" Готов");
        add(statusLabel, BorderLayout.SOUTH);
    }

    private void createContextMenu() {
        JPopupMenu contextMenu = new JPopupMenu();

        JMenuItem newOrderItem = new JMenuItem("Новый заказ");
        newOrderItem.addActionListener(e -> createNewOrder());
        contextMenu.add(newOrderItem);

        JMenuItem viewItem = new JMenuItem("Просмотреть детали");
        viewItem.addActionListener(e -> viewOrderDetails());
        contextMenu.add(viewItem);

        JMenuItem changeStatusItem = new JMenuItem("Изменить статус");
        changeStatusItem.addActionListener(e -> changeOrderStatus());
        contextMenu.add(changeStatusItem);

        contextMenu.addSeparator();

        JMenuItem deleteItem = new JMenuItem("Удалить заказ");
        deleteItem.addActionListener(e -> deleteOrder());
        contextMenu.add(deleteItem);

        contextMenu.addSeparator();

        JMenuItem refreshItem = new JMenuItem("Обновить список");
        refreshItem.addActionListener(e -> loadOrders());
        contextMenu.add(refreshItem);

        ordersTable.setComponentPopupMenu(contextMenu);
    }

    private void loadOrders() {
        tableModel.setRowCount(0);
        statusLabel.setText(" Загрузка...");

        List<Order> orders = orderDAO.getAllOrders();

        for (Order order : orders) {
            Object[] row = {
                    order.getOrderId(),
                    order.getFormattedDate(),
                    order.getCustomerName() != null ? order.getCustomerName() : "Клиент #" + order.getCustomerId(),
                    order.getCustomerPhone() != null ? order.getCustomerPhone() : "Не указан",
                    String.format("%.2f руб.", order.getTotalAmount()),
                    order.getStatusRu(),
                    order.getNotes() != null ? order.getNotes() : ""
            };
            tableModel.addRow(row);
        }

        statusLabel.setText(" Загружено: " + orders.size() + " заказов");
        updateStatusBar();
    }

    private void filterOrdersByStatus() {
        String selectedStatus = (String) statusFilterCombo.getSelectedItem();

        if (selectedStatus.equals("Все")) {
            loadOrders();
            return;
        }

        tableModel.setRowCount(0);

        // Конвертируем русский статус в английский
        String statusEn = convertStatusToEnglish(selectedStatus);
        List<Order> orders = orderDAO.getOrdersByStatus(statusEn);

        for (Order order : orders) {
            Object[] row = {
                    order.getOrderId(),
                    order.getFormattedDate(),
                    order.getCustomerName() != null ? order.getCustomerName() : "Клиент #" + order.getCustomerId(),
                    order.getCustomerPhone() != null ? order.getCustomerPhone() : "Не указан",
                    String.format("%.2f руб.", order.getTotalAmount()),
                    order.getStatusRu(),
                    order.getNotes() != null ? order.getNotes() : ""
            };
            tableModel.addRow(row);
        }

        statusLabel.setText(" Найдено: " + orders.size() + " заказов со статусом '" + selectedStatus + "'");
    }

    private String convertStatusToEnglish(String statusRu) {
        switch (statusRu) {
            case "Ожидает": return "pending";
            case "В обработке": return "processing";
            case "Завершен": return "completed";
            case "Отменен": return "cancelled";
            default: return statusRu;
        }
    }

    private void updateStatusBar() {
        int total = tableModel.getRowCount();
        int pending = 0, processing = 0, completed = 0, cancelled = 0;
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (int i = 0; i < total; i++) {
            String status = (String) tableModel.getValueAt(i, 5);
            String amountStr = (String) tableModel.getValueAt(i, 4);

            if (amountStr != null && amountStr.contains("руб.")) {
                try {
                    String cleanAmount = amountStr.replace(" руб.", "").trim();
                    totalAmount = totalAmount.add(new BigDecimal(cleanAmount));
                } catch (Exception e) {
                    // Игнорируем ошибки парсинга
                }
            }

            if (status != null) {
                switch (status) {
                    case "Ожидает": pending++; break;
                    case "В обработке": processing++; break;
                    case "Завершен": completed++; break;
                    case "Отменен": cancelled++; break;
                }
            }
        }

        String status = String.format(" Всего: %d | Ожидает: %d | В обработке: %d | Завершено: %d | Отменено: %d | Общая сумма: %.2f руб.",
                total, pending, processing, completed, cancelled, totalAmount);
        statusLabel.setText(status);
    }

    private void createNewOrder() {
        NewOrderDialog dialog = new NewOrderDialog((Frame) SwingUtilities.getWindowAncestor(this));
        dialog.setVisible(true);

        if (dialog.isOrderCreated()) {
            loadOrders();
        }
    }

    private void viewOrderDetails() {
        int selectedRow = ordersTable.getSelectedRow();
        if (selectedRow == -1) {
            showNoSelectionError("Выберите заказ для просмотра");
            return;
        }

        int orderId = (int) tableModel.getValueAt(selectedRow, 0);
        Order order = orderDAO.getOrderById(orderId);

        if (order != null) {
            OrderDetailsDialog dialog = new OrderDetailsDialog((Frame) SwingUtilities.getWindowAncestor(this), order);
            dialog.setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Не удалось загрузить данные заказа",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void changeOrderStatus() {
        int selectedRow = ordersTable.getSelectedRow();
        if (selectedRow == -1) {
            showNoSelectionError("Выберите заказ для изменения статуса");
            return;
        }

        int orderId = (int) tableModel.getValueAt(selectedRow, 0);
        String currentStatus = (String) tableModel.getValueAt(selectedRow, 5);
        String customerName = (String) tableModel.getValueAt(selectedRow, 2);
        String amount = (String) tableModel.getValueAt(selectedRow, 4);

        // Диалог выбора статуса
        String[] statuses = {"Ожидает", "В обработке", "Завершен", "Отменен"};
        String newStatus = (String) JOptionPane.showInputDialog(this,
                "Изменить статус заказа:\n" +
                        "Заказ #" + orderId + "\n" +
                        "Клиент: " + customerName + "\n" +
                        "Сумма: " + amount + "\n" +
                        "Текущий статус: " + currentStatus + "\n\n" +
                        "Выберите новый статус:",
                "Изменение статуса",
                JOptionPane.QUESTION_MESSAGE,
                null,
                statuses,
                currentStatus);

        if (newStatus != null && !newStatus.equals(currentStatus)) {
            String statusEn = convertStatusToEnglish(newStatus);

            boolean updated = orderDAO.updateOrderStatus(orderId, statusEn);

            if (updated) {
                tableModel.setValueAt(newStatus, selectedRow, 5);

                JOptionPane.showMessageDialog(this,
                        "Статус заказа #" + orderId + " изменен на: " + newStatus,
                        "Успешно",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    private void deleteOrder() {
        int selectedRow = ordersTable.getSelectedRow();
        if (selectedRow == -1) {
            showNoSelectionError("Выберите заказ для удаления");
            return;
        }

        int orderId = (int) tableModel.getValueAt(selectedRow, 0);
        String customerName = (String) tableModel.getValueAt(selectedRow, 2);
        String amount = (String) tableModel.getValueAt(selectedRow, 4);
        String status = (String) tableModel.getValueAt(selectedRow, 5);

        // Проверяем, можно ли удалять завершенные заказы
        if (status.equals("Завершен")) {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Внимание! Вы пытаетесь удалить завершенный заказ.\n" +
                            "Это может нарушить финансовую отчетность.\n\n" +
                            "Заказ #" + orderId + "\n" +
                            "Клиент: " + customerName + "\n" +
                            "Сумма: " + amount + "\n\n" +
                            "Вы уверены, что хотите удалить этот заказ?",
                    "Подтверждение удаления",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Удалить заказ?\n" +
                        "Заказ #" + orderId + "\n" +
                        "Клиент: " + customerName + "\n" +
                        "Сумма: " + amount + "\n" +
                        "Статус: " + status,
                "Подтверждение удаления",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean deleted = orderDAO.deleteOrder(orderId);

            if (deleted) {
                tableModel.removeRow(selectedRow);
                statusLabel.setText(" Удален заказ #" + orderId);

                JOptionPane.showMessageDialog(this,
                        "Заказ успешно удален",
                        "Успешно",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    private void showStatistics() {
        String stats = orderDAO.getOrdersStatistics();

        JTextArea textArea = new JTextArea(stats);
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(500, 400));

        JOptionPane.showMessageDialog(this, scrollPane,
                "Статистика по заказам",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void printOrder() {
        int selectedRow = ordersTable.getSelectedRow();
        if (selectedRow == -1) {
            showNoSelectionError("Выберите заказ для печати");
            return;
        }

        int orderId = (int) tableModel.getValueAt(selectedRow, 0);
        Order order = orderDAO.getOrderById(orderId);

        if (order != null) {
            // Генерируем текст для печати
            StringBuilder printText = new StringBuilder();
            printText.append("=================================\n");
            printText.append("        НАКЛАДНАЯ №").append(orderId).append("\n");
            printText.append("=================================\n");
            printText.append("Дата: ").append(order.getFormattedDate()).append("\n");
            printText.append("Клиент: ").append(order.getCustomerName()).append("\n");
            printText.append("Телефон: ").append(order.getCustomerPhone()).append("\n");
            printText.append("Статус: ").append(order.getStatusRu()).append("\n");
            printText.append("=================================\n");
            printText.append("ПОЗИЦИИ:\n");

            BigDecimal total = BigDecimal.ZERO;
            int itemNumber = 1;

            for (OrderDetail detail : order.getOrderDetails()) {
                printText.append(String.format("%2d. %-30s x%d = %.2f руб.\n",
                        itemNumber++,
                        detail.getPartName() != null ? detail.getPartName() : "Запчасть #" + detail.getPartId(),
                        detail.getQuantity(),
                        detail.getSubtotal()));
                total = total.add(detail.getSubtotal());
            }

            printText.append("=================================\n");
            printText.append(String.format("ИТОГО: %.2f руб.\n", total));

            if (order.getNotes() != null && !order.getNotes().isEmpty()) {
                printText.append("Примечание: ").append(order.getNotes()).append("\n");
            }

            printText.append("=================================\n");
            printText.append("Спасибо за покупку!\n");
            printText.append("=================================\n");

            // Показываем в диалоговом окне
            JTextArea textArea = new JTextArea(printText.toString());
            textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            textArea.setEditable(false);

            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(600, 400));

            JOptionPane.showMessageDialog(this, scrollPane,
                    "Накладная №" + orderId,
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showNoSelectionError(String message) {
        JOptionPane.showMessageDialog(this,
                message,
                "Не выбран заказ",
                JOptionPane.WARNING_MESSAGE);
    }

    // Внутренние классы для диалогов

    private class NewOrderDialog extends JDialog {
        private JComboBox<Customer> customerCombo;
        private JTextArea notesArea;
        private DefaultTableModel cartTableModel;
        private JTable cartTable;
        private List<OrderDetail> cartItems;
        private boolean orderCreated = false;

        public NewOrderDialog(Frame parent) {
            super(parent, "Создание нового заказа", true);
            cartItems = new ArrayList<>();
            initDialog();
        }

        private void initDialog() {
            setLayout(new BorderLayout(10, 10));
            setSize(800, 600);
            setLocationRelativeTo(getParent());

            // Левая панель - выбор клиента и запчастей
            JPanel leftPanel = new JPanel(new BorderLayout(5, 5));

            // Выбор клиента
            JPanel customerPanel = new JPanel(new BorderLayout(5, 5));
            customerPanel.setBorder(BorderFactory.createTitledBorder("Выбор клиента"));

            List<Customer> customers = customerDAO.getAllCustomers();
            customerCombo = new JComboBox<>(customers.toArray(new Customer[0]));
            customerCombo.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value,
                                                              int index, boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    if (value instanceof Customer) {
                        Customer customer = (Customer) value;
                        setText(customer.getFullName() + " (" + customer.getPhone() + ")");
                    }
                    return this;
                }
            });

            customerPanel.add(new JLabel("Клиент:"), BorderLayout.NORTH);
            customerPanel.add(customerCombo, BorderLayout.CENTER);

            // Кнопка нового клиента
            JButton newCustomerButton = new JButton("Новый клиент");
            newCustomerButton.addActionListener(e -> createNewCustomer());
            customerPanel.add(newCustomerButton, BorderLayout.SOUTH);

            leftPanel.add(customerPanel, BorderLayout.NORTH);

            // Поиск и добавление запчастей
            JPanel partsPanel = new JPanel(new BorderLayout(5, 5));
            partsPanel.setBorder(BorderFactory.createTitledBorder("Добавление запчастей"));

            JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JTextField searchField = new JTextField(20);
            JButton searchButton = new JButton("Найти");

            DefaultTableModel partsTableModel = new DefaultTableModel(
                    new String[]{"ID", "Артикул", "Название", "Цена", "На складе"}, 0);
            JTable partsTable = new JTable(partsTableModel);

            searchButton.addActionListener(e -> {
                String keyword = searchField.getText().trim();
                List<Part> parts = partDAO.searchParts(keyword);

                partsTableModel.setRowCount(0);
                for (Part part : parts) {
                    Object[] row = {
                            part.getPartId(),
                            part.getSku(),
                            part.getName(),
                            String.format("%.2f руб.", part.getSellingPrice()),
                            part.getQuantityInStock()
                    };
                    partsTableModel.addRow(row);
                }
            });

            searchPanel.add(new JLabel("Поиск:"));
            searchPanel.add(searchField);
            searchPanel.add(searchButton);

            JButton addToCartButton = new JButton("Добавить в заказ");
            addToCartButton.addActionListener(e -> {
                int selectedRow = partsTable.getSelectedRow();
                if (selectedRow != -1) {
                    int partId = (int) partsTableModel.getValueAt(selectedRow, 0);
                    String partName = (String) partsTableModel.getValueAt(selectedRow, 2);
                    String priceStr = (String) partsTableModel.getValueAt(selectedRow, 3);
                    int stock = (int) partsTableModel.getValueAt(selectedRow, 4);

                    // Запрашиваем количество
                    String quantityStr = JOptionPane.showInputDialog(this,
                            "Введите количество для '" + partName + "':\n" +
                                    "Доступно на складе: " + stock + " шт.",
                            "1");

                    if (quantityStr != null && !quantityStr.trim().isEmpty()) {
                        try {
                            int quantity = Integer.parseInt(quantityStr.trim());

                            if (quantity <= 0) {
                                JOptionPane.showMessageDialog(this,
                                        "Количество должно быть больше 0",
                                        "Ошибка",
                                        JOptionPane.ERROR_MESSAGE);
                                return;
                            }

                            if (quantity > stock) {
                                JOptionPane.showMessageDialog(this,
                                        "Недостаточно на складе. Доступно: " + stock + " шт.",
                                        "Ошибка",
                                        JOptionPane.ERROR_MESSAGE);
                                return;
                            }

                            // Извлекаем цену из строки
                            BigDecimal price = new BigDecimal(priceStr.replace(" руб.", "").trim());

                            // Добавляем в корзину
                            OrderDetail detail = new OrderDetail(0, partId, quantity, price);
                            detail.setPartName(partName);
                            detail.setPartSku((String) partsTableModel.getValueAt(selectedRow, 1));

                            cartItems.add(detail);
                            updateCartTable();

                        } catch (NumberFormatException ex) {
                            JOptionPane.showMessageDialog(this,
                                    "Некорректное количество",
                                    "Ошибка",
                                    JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }
            });

            partsPanel.add(searchPanel, BorderLayout.NORTH);
            partsPanel.add(new JScrollPane(partsTable), BorderLayout.CENTER);
            partsPanel.add(addToCartButton, BorderLayout.SOUTH);

            leftPanel.add(partsPanel, BorderLayout.CENTER);

            // Правая панель - корзина и итоги
            JPanel rightPanel = new JPanel(new BorderLayout(5, 5));

            // Корзина
            JPanel cartPanel = new JPanel(new BorderLayout(5, 5));
            cartPanel.setBorder(BorderFactory.createTitledBorder("Корзина"));

            cartTableModel = new DefaultTableModel(
                    new String[]{"Запчасть", "Кол-во", "Цена", "Сумма"}, 0);
            cartTable = new JTable(cartTableModel);

            JPanel cartButtonsPanel = new JPanel(new FlowLayout());
            JButton removeFromCartButton = new JButton("Удалить");
            JButton clearCartButton = new JButton("Очистить");

            removeFromCartButton.addActionListener(e -> {
                int selectedRow = cartTable.getSelectedRow();
                if (selectedRow != -1 && selectedRow < cartItems.size()) {
                    cartItems.remove(selectedRow);
                    updateCartTable();
                }
            });

            clearCartButton.addActionListener(e -> {
                cartItems.clear();
                updateCartTable();
            });

            cartButtonsPanel.add(removeFromCartButton);
            cartButtonsPanel.add(clearCartButton);

            cartPanel.add(new JScrollPane(cartTable), BorderLayout.CENTER);
            cartPanel.add(cartButtonsPanel, BorderLayout.SOUTH);

            rightPanel.add(cartPanel, BorderLayout.CENTER);

            // Итоги и примечания
            JPanel summaryPanel = new JPanel(new BorderLayout(5, 5));

            JPanel notesPanel = new JPanel(new BorderLayout(5, 5));
            notesPanel.setBorder(BorderFactory.createTitledBorder("Примечания"));
            notesArea = new JTextArea(3, 20);
            notesPanel.add(new JScrollPane(notesArea), BorderLayout.CENTER);

            summaryPanel.add(notesPanel, BorderLayout.CENTER);

            // Панель с кнопками
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

            JButton createButton = new JButton("💾 Создать заказ");
            JButton cancelButton = new JButton("❌ Отмена");

            createButton.addActionListener(e -> createOrder());
            cancelButton.addActionListener(e -> dispose());

            buttonPanel.add(createButton);
            buttonPanel.add(cancelButton);

            summaryPanel.add(buttonPanel, BorderLayout.SOUTH);

            rightPanel.add(summaryPanel, BorderLayout.SOUTH);

            // Сборка диалога
            add(leftPanel, BorderLayout.WEST);
            add(rightPanel, BorderLayout.CENTER);

            // Загружаем все запчасти по умолчанию
            searchButton.doClick();
        }

        private void updateCartTable() {
            cartTableModel.setRowCount(0);
            BigDecimal total = BigDecimal.ZERO;

            for (OrderDetail item : cartItems) {
                Object[] row = {
                        item.getPartName() != null ? item.getPartName() : "Запчасть #" + item.getPartId(),
                        item.getQuantity(),
                        String.format("%.2f руб.", item.getUnitPrice()),
                        String.format("%.2f руб.", item.getSubtotal())
                };
                cartTableModel.addRow(row);
                total = total.add(item.getSubtotal());
            }

            // Обновляем итоговую сумму
            if (cartItems.size() > 0) {
                cartTableModel.addRow(new Object[]{"ИТОГО:", "", "", String.format("%.2f руб.", total)});
            }
        }

        private void createNewCustomer() {
            JOptionPane.showMessageDialog(this,
                    "Для добавления нового клиента перейдите на вкладку 'Клиенты'",
                    "Информация",
                    JOptionPane.INFORMATION_MESSAGE);
        }

        private void createOrder() {
            if (customerCombo.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this,
                        "Выберите клиента",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (cartItems.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Добавьте запчасти в заказ",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            Customer selectedCustomer = (Customer) customerCombo.getSelectedItem();

            // Рассчитываем итоговую сумму
            BigDecimal total = BigDecimal.ZERO;
            for (OrderDetail item : cartItems) {
                total = total.add(item.getSubtotal());
            }

            // Учитываем скидку клиента
            BigDecimal discount = selectedCustomer.getDiscount();
            BigDecimal discountAmount = BigDecimal.ZERO;

            if (discount != null && discount.compareTo(BigDecimal.ZERO) > 0) {
                discountAmount = total.multiply(discount)
                        .divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);
                total = total.subtract(discountAmount);
            }

            // Создаем заказ
            Order order = new Order();
            order.setCustomerId(selectedCustomer.getCustomerId());
            order.setTotalAmount(total);
            order.setStatus("pending");
            order.setNotes(notesArea.getText().trim());

            int orderId = orderDAO.createOrder(order, cartItems);

            if (orderId > 0) {
                orderCreated = true;
                JOptionPane.showMessageDialog(this,
                        "Заказ успешно создан!\n" +
                                "Номер заказа: #" + orderId + "\n" +
                                "Клиент: " + selectedCustomer.getFullName() + "\n" +
                                "Сумма: " + String.format("%.2f", total) + " руб." +
                                (discountAmount.compareTo(BigDecimal.ZERO) > 0 ?
                                        "\nСкидка: " + discount + "% (" + String.format("%.2f", discountAmount) + " руб.)" : ""),
                        "Успешно",
                        JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Ошибка при создании заказа",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
            }
        }

        public boolean isOrderCreated() {
            return orderCreated;
        }
    }

    private class OrderDetailsDialog extends JDialog {
        public OrderDetailsDialog(Frame parent, Order order) {
            super(parent, "Детали заказа #" + order.getOrderId(), true);
            initDialog(order);
        }

        private void initDialog(Order order) {
            setLayout(new BorderLayout(10, 10));
            setSize(600, 500);
            setLocationRelativeTo(getParent());

            // Информация о заказе
            JPanel infoPanel = new JPanel(new GridLayout(6, 2, 5, 5));
            infoPanel.setBorder(BorderFactory.createTitledBorder("Информация о заказе"));

            infoPanel.add(new JLabel("Номер заказа:"));
            infoPanel.add(new JLabel(String.valueOf(order.getOrderId())));

            infoPanel.add(new JLabel("Дата:"));
            infoPanel.add(new JLabel(order.getFormattedDate()));

            infoPanel.add(new JLabel("Клиент:"));
            infoPanel.add(new JLabel(order.getCustomerName() != null ? order.getCustomerName() : "Неизвестно"));

            infoPanel.add(new JLabel("Телефон:"));
            infoPanel.add(new JLabel(order.getCustomerPhone() != null ? order.getCustomerPhone() : "Не указан"));

            infoPanel.add(new JLabel("Статус:"));
            String status = order.getStatusRu();
            JLabel statusLabel = new JLabel(status);

            // Простая подсветка цветом
            if (status != null) {
                switch (status) {
                    case "Ожидает":
                        statusLabel.setForeground(new Color(255, 165, 0));
                        break;
                    case "В обработке":
                        statusLabel.setForeground(new Color(30, 144, 255));
                        break;
                    case "Завершен":
                        statusLabel.setForeground(new Color(34, 139, 34));
                        break;
                    case "Отменен":
                        statusLabel.setForeground(new Color(220, 20, 60));
                        break;
                    default:
                        statusLabel.setForeground(Color.BLACK);
                }
            }

            infoPanel.add(statusLabel);

            infoPanel.add(new JLabel("Сумма:"));
            infoPanel.add(new JLabel(String.format("%.2f руб.", order.getTotalAmount())));

            // Детали заказа
            JPanel detailsPanel = new JPanel(new BorderLayout(5, 5));
            detailsPanel.setBorder(BorderFactory.createTitledBorder("Состав заказа"));

            DefaultTableModel detailsTableModel = new DefaultTableModel(
                    new String[]{"Запчасть", "Кол-во", "Цена", "Сумма"}, 0);

            BigDecimal total = BigDecimal.ZERO;
            List<OrderDetail> orderDetails = order.getOrderDetails();
            if (orderDetails != null) {
                for (OrderDetail detail : orderDetails) {
                    Object[] row = {
                            detail.getPartName() != null ? detail.getPartName() : "Запчасть #" + detail.getPartId(),
                            detail.getQuantity(),
                            String.format("%.2f руб.", detail.getUnitPrice()),
                            String.format("%.2f руб.", detail.getSubtotal())
                    };
                    detailsTableModel.addRow(row);
                    total = total.add(detail.getSubtotal());
                }
            }

            detailsTableModel.addRow(new Object[]{"ИТОГО:", "", "", String.format("%.2f руб.", total)});

            JTable detailsTable = new JTable(detailsTableModel);
            detailsPanel.add(new JScrollPane(detailsTable), BorderLayout.CENTER);

            // Примечания
            JPanel notesPanel = new JPanel(new BorderLayout(5, 5));
            notesPanel.setBorder(BorderFactory.createTitledBorder("Примечания"));

            JTextArea notesArea = new JTextArea(order.getNotes() != null ? order.getNotes() : "Нет примечаний");
            notesArea.setEditable(false);
            notesPanel.add(new JScrollPane(notesArea), BorderLayout.CENTER);

            // Кнопки
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

            JButton printButton = new JButton("🖨️ Печать");
            printButton.addActionListener(e -> {
                // Создаем текст для печати
                StringBuilder printText = new StringBuilder();
                printText.append("=================================\n");
                printText.append("        НАКЛАДНАЯ №").append(order.getOrderId()).append("\n");
                printText.append("=================================\n");
                printText.append("Дата: ").append(order.getFormattedDate()).append("\n");
                printText.append("Клиент: ").append(order.getCustomerName()).append("\n");
                printText.append("Телефон: ").append(order.getCustomerPhone()).append("\n");
                printText.append("Статус: ").append(order.getStatusRu()).append("\n");
                printText.append("=================================\n");
                printText.append("ПОЗИЦИИ:\n");

                int itemNumber = 1;
                for (OrderDetail detail : order.getOrderDetails()) {
                    printText.append(String.format("%2d. %-30s x%d = %.2f руб.\n",
                            itemNumber++,
                            detail.getPartName() != null ? detail.getPartName() : "Запчасть #" + detail.getPartId(),
                            detail.getQuantity(),
                            detail.getSubtotal()));
                }

                printText.append("=================================\n");
                printText.append(String.format("ИТОГО: %.2f руб.\n", order.getTotalAmount()));

                if (order.getNotes() != null && !order.getNotes().isEmpty()) {
                    printText.append("Примечание: ").append(order.getNotes()).append("\n");
                }

                printText.append("=================================\n");
                printText.append("Спасибо за покупку!\n");
                printText.append("=================================\n");

                // Показываем в отдельном окне
                JTextArea printArea = new JTextArea(printText.toString());
                printArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
                printArea.setEditable(false);

                JScrollPane printScroll = new JScrollPane(printArea);
                printScroll.setPreferredSize(new Dimension(500, 400));

                JOptionPane.showMessageDialog(this, printScroll,
                        "Накладная №" + order.getOrderId(),
                        JOptionPane.INFORMATION_MESSAGE);
            });

            JButton closeButton = new JButton("✖️ Закрыть");
            closeButton.addActionListener(e -> dispose());

            buttonPanel.add(printButton);
            buttonPanel.add(closeButton);

            // Сборка диалога
            JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
            contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            contentPanel.add(infoPanel, BorderLayout.NORTH);
            contentPanel.add(detailsPanel, BorderLayout.CENTER);
            contentPanel.add(notesPanel, BorderLayout.SOUTH);

            add(contentPanel, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);

            // Устанавливаем минимальные размеры
            infoPanel.setPreferredSize(new Dimension(550, 150));
            detailsPanel.setPreferredSize(new Dimension(550, 200));
            notesPanel.setPreferredSize(new Dimension(550, 100));
        }
    }
}