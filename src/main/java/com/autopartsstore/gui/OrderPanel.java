package com.autopartsstore.gui;

import com.autopartsstore.dao.OrderDAO;
import com.autopartsstore.dao.CustomerDAO;
import com.autopartsstore.dao.PartDAO;
import com.autopartsstore.model.Order;
import com.autopartsstore.model.OrderDetail;
import com.autopartsstore.model.Customer;
import com.autopartsstore.model.Part;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.ArrayList;
import java.util.Date;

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
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        initUI();
        loadOrders();
    }

    private void initUI() {
        // Заголовок
        JLabel titleLabel = new JLabel("Управление заказами", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        add(titleLabel, BorderLayout.NORTH);

        // Панель фильтров и поиска
        JPanel controlPanel = new JPanel(new BorderLayout(5, 5));

        // Панель фильтров слева
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.add(new JLabel("Фильтр по статусу:"));

        statusFilterCombo = new JComboBox<>(new String[]{"Все", "Ожидает", "В обработке", "Завершен", "Отменен"});
        statusFilterCombo.addActionListener(e -> filterOrdersByStatus());
        filterPanel.add(statusFilterCombo);

        // Кнопка сброса фильтра
        JButton resetFilterButton = new JButton("Сбросить фильтр");
        resetFilterButton.addActionListener(e -> {
            statusFilterCombo.setSelectedIndex(0);
            loadOrders();
        });
        filterPanel.add(resetFilterButton);

        controlPanel.add(filterPanel, BorderLayout.WEST);

        // Панель кнопок справа
        JPanel buttonPanelTop = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton refreshButton = new JButton("Обновить");
        refreshButton.addActionListener(e -> loadOrders());
        buttonPanelTop.add(refreshButton);

        JButton newOrderButton = new JButton("Новый заказ");
        newOrderButton.addActionListener(e -> createNewOrder());
        newOrderButton.setBackground(new Color(100, 200, 100));
        newOrderButton.setForeground(Color.BLACK);
        newOrderButton.setFont(new Font("Arial", Font.PLAIN, 12));
        buttonPanelTop.add(newOrderButton);

        controlPanel.add(buttonPanelTop, BorderLayout.EAST);

        add(controlPanel, BorderLayout.NORTH);

        // Таблица заказов
        String[] columns = {"ID", "Дата", "Клиент", "Телефон", "Сумма", "Статус", "Примечания"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Integer.class;
                if (columnIndex == 4) return BigDecimal.class;
                return String.class;
            }
        };

        ordersTable = new JTable(tableModel);
        ordersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ordersTable.setRowHeight(30);
        ordersTable.setFont(new Font("Arial", Font.PLAIN, 12));

        // Запретить перетаскивание колонок для стабильности отображения
        ordersTable.getTableHeader().setReorderingAllowed(false);

        // ВАРИАНТ 4: Градиентный заголовок таблицы
        ordersTable.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel header = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);

                // Основные настройки
                header.setOpaque(true);
                header.setFont(new Font("Arial", Font.BOLD, 13));
                header.setForeground(Color.WHITE);
                header.setHorizontalAlignment(SwingConstants.CENTER);

                // Градиентный фон (имитация)
                // Для настоящего градиента нужно переопределить paintComponent,
                // но этот способ дает хороший визуальный эффект
                Color topColor = new Color(70, 130, 180);    // Светло-синий сверху
                Color bottomColor = new Color(50, 100, 150); // Темно-синий снизу

                // Создаем градиентный эффект через смешивание цветов
                float ratio = (float) column / table.getColumnCount();
                int red = (int) (topColor.getRed() * (1 - ratio) + bottomColor.getRed() * ratio);
                int green = (int) (topColor.getGreen() * (1 - ratio) + bottomColor.getGreen() * ratio);
                int blue = (int) (topColor.getBlue() * (1 - ratio) + bottomColor.getBlue() * ratio);

                Color gradientColor = new Color(red, green, blue);
                header.setBackground(gradientColor);

                // Стильная рамка
                header.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 1, 2, 1, new Color(30, 70, 120)), // Внешняя
                        BorderFactory.createEmptyBorder(8, 10, 8, 10)                       // Внутренняя
                ));

                // Эффект при наведении
                if (table.getTableHeader().getCursor().getType() == Cursor.HAND_CURSOR) {
                    header.setBackground(new Color(90, 150, 200)); // Более светлый при наведении
                }

                return header;
            }

            @Override
            protected void paintComponent(Graphics g) {
                // Создаем настоящий градиентный фон
                Graphics2D g2d = (Graphics2D) g;

                // Включаем сглаживание
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Создаем градиент
                GradientPaint gradient = new GradientPaint(
                        0, 0, new Color(70, 130, 180),
                        0, getHeight(), new Color(50, 100, 150)
                );

                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());

                // Рисуем текст поверх градиента
                super.paintComponent(g);

                // Добавляем легкое свечение к тексту для лучшей читаемости
                g2d.setColor(new Color(255, 255, 255, 100));
                g2d.drawString(getText(), getInsets().left + 1, getHeight() / 2 + 1);
            }
        });

        // Подсказки для заголовков
        String[] tooltips = {
                "Номер заказа",
                "Дата и время создания заказа",
                "ФИО клиента",
                "Контактный телефон клиента",
                "Общая сумма заказа в рублях",
                "Текущий статус выполнения заказа",
                "Дополнительные примечания к заказу"
        };

        // Устанавливаем заголовки с подсказками
        for (int i = 0; i < ordersTable.getColumnCount(); i++) {
            final int columnIndex = i;
            ordersTable.getColumnModel().getColumn(i).setHeaderRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value,
                                                               boolean isSelected, boolean hasFocus, int row, int column) {
                    JLabel label = (JLabel) super.getTableCellRendererComponent(
                            table, value, isSelected, hasFocus, row, column);

                    label.setToolTipText(tooltips[columnIndex]);
                    label.setHorizontalAlignment(SwingConstants.CENTER);

                    // Градиентный фон для каждого заголовка
                    Color startColor = new Color(70, 130, 180);
                    Color endColor = new Color(50, 100, 150);

                    // Разный градиент для каждой колонки
                    float progress = (float) columnIndex / (table.getColumnCount() - 1);
                    int red = (int) (startColor.getRed() * (1 - progress) + endColor.getRed() * progress);
                    int green = (int) (startColor.getGreen() * (1 - progress) + endColor.getGreen() * progress);
                    int blue = (int) (startColor.getBlue() * (1 - progress) + endColor.getBlue() * progress);

                    label.setBackground(new Color(red, green, blue));
                    label.setForeground(Color.WHITE);
                    label.setFont(new Font("Arial", Font.BOLD, 12));

                    // Стильная рамка
                    label.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(0, 0, 2, 1, new Color(30, 70, 120)),
                            BorderFactory.createEmptyBorder(6, 8, 6, 8)
                    ));

                    return label;
                }
            });
        }

        // Настройка ширины колонок
        ordersTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        ordersTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        ordersTable.getColumnModel().getColumn(2).setPreferredWidth(180);
        ordersTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        ordersTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        ordersTable.getColumnModel().getColumn(5).setPreferredWidth(120);
        ordersTable.getColumnModel().getColumn(6).setPreferredWidth(250);

        // Подсветка статусов в теле таблицы
        ordersTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value,
                        isSelected, hasFocus, row, column);

                if (isSelected) {
                    c.setBackground(table.getSelectionBackground());
                    c.setForeground(table.getSelectionForeground());
                } else {
                    // Подсвечиваем столбец статуса (5-й столбец, индекс 5)
                    if (column == 5 && value instanceof String) {
                        String status = (String) value;

                        // Устанавливаем разные цвета для статусов
                        if (status.equals("Ожидает")) {
                            c.setBackground(new Color(255, 255, 200)); // светло-желтый
                            c.setForeground(new Color(255, 140, 0));   // темно-оранжевый
                        } else if (status.equals("В обработке")) {
                            c.setBackground(new Color(200, 230, 255)); // светло-голубой
                            c.setForeground(new Color(0, 100, 200));   // синий
                        } else if (status.equals("Завершен")) {
                            c.setBackground(new Color(200, 255, 200)); // светло-зеленый
                            c.setForeground(new Color(0, 128, 0));     // зеленый
                        } else if (status.equals("Отменен")) {
                            c.setBackground(new Color(255, 220, 220)); // светло-красный
                            c.setForeground(new Color(178, 34, 34));   // красный
                        } else {
                            c.setBackground(table.getBackground());
                            c.setForeground(table.getForeground());
                        }

                        // Жирный шрифт для статуса
                        c.setFont(new Font("Arial", Font.BOLD, 12));
                    } else {
                        // Череда строк для остальных ячеек
                        if (row % 2 == 0) {
                            c.setBackground(new Color(245, 245, 245)); // очень светло-серый
                        } else {
                            c.setBackground(Color.WHITE);
                        }
                        c.setForeground(table.getForeground());
                        c.setFont(new Font("Arial", Font.PLAIN, 12));
                    }
                }

                // Выравнивание
                if (column == 0 || column == 4) {
                    ((JLabel) c).setHorizontalAlignment(SwingConstants.RIGHT);
                } else if (column == 5) {
                    ((JLabel) c).setHorizontalAlignment(SwingConstants.CENTER);
                } else {
                    ((JLabel) c).setHorizontalAlignment(SwingConstants.LEFT);
                }

                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(ordersTable);
        // Исправленная строка с TitledBorder:
        TitledBorder titledBorder = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(70, 130, 180), 2),
                "Список заказов",
                TitledBorder.LEFT,
                TitledBorder.TOP
        );
        titledBorder.setTitleFont(new Font("Arial", Font.BOLD, 14));
        titledBorder.setTitleColor(new Color(70, 130, 180));
        scrollPane.setBorder(titledBorder);

        scrollPane.getViewport().setBackground(Color.WHITE);

        // Настраиваем цвет фона заголовка скролл-панели
        scrollPane.getViewport().setOpaque(true);
        scrollPane.setOpaque(true);

        add(scrollPane, BorderLayout.CENTER);

        // Панель кнопок управления
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        actionPanel.setBorder(BorderFactory.createTitledBorder("Действия"));

        JButton viewDetailsButton = new JButton("Просмотреть");
        viewDetailsButton.addActionListener(e -> viewOrderdetails());
        actionPanel.add(viewDetailsButton);

        JButton changeStatusButton = new JButton("Изменить статус");
        changeStatusButton.addActionListener(e -> changeOrderStatus());
        actionPanel.add(changeStatusButton);

        actionPanel.add(Box.createHorizontalStrut(50));


        JButton exportButton = new JButton("Экспорт");
        exportButton.addActionListener(e -> exportOrders());
        actionPanel.add(exportButton);

        add(actionPanel, BorderLayout.SOUTH);

        // Статус бар с градиентом
        statusLabel = new JLabel(" Готов");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        statusLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(3, 5, 3, 5)
        ));

        // Градиентный фон для статус-бара
        JPanel statusPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gradient = new GradientPaint(
                        0, 0, new Color(240, 240, 240),
                        0, getHeight(), new Color(220, 220, 220)
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        statusPanel.setOpaque(false);
        statusPanel.add(statusLabel, BorderLayout.WEST);

        add(statusPanel, BorderLayout.SOUTH);

        // Контекстное меню
        createContextMenu();

        // Двойной клик для просмотра деталей
        ordersTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    viewOrderdetails();
                }
            }
        });
    }

    private void createContextMenu() {
        JPopupMenu contextMenu = new JPopupMenu();

        JMenuItem newOrderItem = new JMenuItem("Новый заказ");
        newOrderItem.addActionListener(e -> createNewOrder());
        contextMenu.add(newOrderItem);

        contextMenu.addSeparator();

        JMenuItem viewItem = new JMenuItem("Просмотреть детали");
        viewItem.addActionListener(e -> viewOrderdetails());
        contextMenu.add(viewItem);

        contextMenu.addSeparator();

        // Подменю для изменения статуса
        JMenu changeStatusMenu = new JMenu("Изменить статус на");
        contextMenu.add(changeStatusMenu);

        JMenuItem pendingItem = new JMenuItem("🟡 Ожидает");
        JMenuItem processingItem = new JMenuItem("🔵 В обработке");
        JMenuItem completedItem = new JMenuItem("✅ Завершен");
        JMenuItem cancelledItem = new JMenuItem("❌ Отменен");

        pendingItem.addActionListener(e -> quickChangeStatus("pending"));
        processingItem.addActionListener(e -> quickChangeStatus("processing"));
        completedItem.addActionListener(e -> quickChangeStatus("completed"));
        cancelledItem.addActionListener(e -> quickChangeStatus("cancelled"));

        changeStatusMenu.add(pendingItem);
        changeStatusMenu.add(processingItem);
        changeStatusMenu.add(completedItem);
        changeStatusMenu.add(cancelledItem);

        contextMenu.addSeparator();

        JMenuItem refreshItem = new JMenuItem("Обновить список");
        refreshItem.addActionListener(e -> loadOrders());
        contextMenu.add(refreshItem);

        ordersTable.setComponentPopupMenu(contextMenu);
    }

    private void loadOrders() {
        SwingWorker<List<Order>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Order> doInBackground() {
                statusLabel.setText(" Загрузка заказов...");
                return orderDAO.getAllOrders();
            }

            @Override
            protected void done() {
                try {
                    tableModel.setRowCount(0);
                    List<Order> orders = get();

                    for (Order order : orders) {
                        // Получаем имя клиента через OrderDAO
                        String customerName = orderDAO.getCustomerName(order.getCustomerId());
                        String phone = orderDAO.getCustomerPhone(order.getCustomerId());

                        String notes = order.getNotes() != null ?
                                (order.getNotes().length() > 50 ?
                                        order.getNotes().substring(0, 47) + "..." : order.getNotes()) : "";

                        Object[] row = {
                                order.getOrderId(),
                                order.getFormattedDate(),
                                customerName,
                                phone,
                                order.getTotalAmount(),
                                order.getStatusRu(),
                                notes
                        };
                        tableModel.addRow(row);
                    }

                    updateStatusBar();
                    statusLabel.setText(" Загружено " + orders.size() + " заказов");

                } catch (Exception e) {
                    JOptionPane.showMessageDialog(OrderPanel.this,
                            "Ошибка при загрузке заказов: " + e.getMessage(),
                            "Ошибка",
                            JOptionPane.ERROR_MESSAGE);
                    statusLabel.setText(" Ошибка загрузки");
                }
            }
        };
        worker.execute();
    }

    private void filterOrdersByStatus() {
        String selectedStatus = (String) statusFilterCombo.getSelectedItem();

        if (selectedStatus.equals("Все")) {
            loadOrders();
            return;
        }

        tableModel.setRowCount(0);

        String statusEn = convertStatusToEnglish(selectedStatus);
        List<Order> orders = orderDAO.getOrdersByStatus(statusEn);

        for (Order order : orders) {
            String customerName = orderDAO.getCustomerName(order.getCustomerId());
            String phone = orderDAO.getCustomerPhone(order.getCustomerId());

            Object[] row = {
                    order.getOrderId(),
                    order.getFormattedDate(),
                    customerName,
                    phone,
                    order.getTotalAmount(),
                    order.getStatusRu(),
                    order.getNotes() != null ? order.getNotes() : ""
            };
            tableModel.addRow(row);
        }

        statusLabel.setText(" Найдено " + orders.size() + " заказов со статусом '" + selectedStatus + "'");
    }

    private String convertStatusToEnglish(String statusRu) {
        switch (statusRu) {
            case "Ожидает":
                return "pending";
            case "В обработке":
                return "processing";
            case "Завершен":
                return "completed";
            case "Отменен":
                return "cancelled";
            default:
                return statusRu;
        }
    }

    private String convertStatusToRussian(String statusEn) {
        switch (statusEn) {
            case "pending":
                return "Ожидает";
            case "processing":
                return "В обработке";
            case "completed":
                return "Завершен";
            case "cancelled":
                return "Отменен";
            default:
                return "Ожидает";
        }
    }

    private void updateStatusBar() {
        int total = tableModel.getRowCount();
        int pending = 0, processing = 0, completed = 0, cancelled = 0;
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (int i = 0; i < total; i++) {
            String status = (String) tableModel.getValueAt(i, 5);
            Object amountObj = tableModel.getValueAt(i, 4);

            if (amountObj instanceof BigDecimal) {
                totalAmount = totalAmount.add((BigDecimal) amountObj);
            } else if (amountObj instanceof Double) {
                totalAmount = totalAmount.add(BigDecimal.valueOf((Double) amountObj));
            } else if (amountObj != null) {
                try {
                    totalAmount = totalAmount.add(new BigDecimal(amountObj.toString()));
                } catch (Exception e) {
                    // Игнорируем ошибки парсинга
                }
            }

            if (status != null) {
                switch (status) {
                    case "Ожидает":
                        pending++;
                        break;
                    case "В обработке":
                        processing++;
                        break;
                    case "Завершен":
                        completed++;
                        break;
                    case "Отменен":
                        cancelled++;
                        break;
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

    private void viewOrderdetails() {
        int selectedRow = ordersTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Выберите заказ для просмотра",
                    "Не выбран заказ",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int orderId = (int) tableModel.getValueAt(selectedRow, 0);

        SwingWorker<Order, Void> worker = new SwingWorker<>() {
            @Override
            protected Order doInBackground() {
                statusLabel.setText(" Загрузка деталей заказа #" + orderId + "...");
                return orderDAO.getOrderById(orderId);
            }

            @Override
            protected void done() {
                try {
                    Order order = get();

                    if (order != null) {
                        OrderDetailsDialog dialog = new OrderDetailsDialog(
                                (Frame) SwingUtilities.getWindowAncestor(OrderPanel.this), order);
                        dialog.setVisible(true);
                        statusLabel.setText(" Детали заказа #" + orderId + " загружены");
                    } else {
                        JOptionPane.showMessageDialog(OrderPanel.this,
                                "Не удалось загрузить данные заказа",
                                "Ошибка",
                                JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(OrderPanel.this,
                            "Ошибка: " + e.getMessage(),
                            "Ошибка",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void changeOrderStatus() {
        int selectedRow = ordersTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Выберите заказ для изменения статуса",
                    "Не выбран заказ",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int orderId = (int) tableModel.getValueAt(selectedRow, 0);
        String currentStatusRu = (String) tableModel.getValueAt(selectedRow, 5);
        String customerName = (String) tableModel.getValueAt(selectedRow, 2);
        Object amountObj = tableModel.getValueAt(selectedRow, 4);
        String amount = "0.00 руб.";

        if (amountObj instanceof BigDecimal) {
            amount = String.format("%.2f руб.", (BigDecimal) amountObj);
        } else if (amountObj != null) {
            amount = amountObj.toString() + " руб.";
        }

        // Конвертируем текущий статус из русского в английский для OrderDAO
        String currentStatusEn = convertStatusToEnglish(currentStatusRu);

        // Диалог выбора статуса с иконками
        JDialog statusDialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                "Изменение статуса заказа #" + orderId, true);
        statusDialog.setLayout(new BorderLayout(10, 10));
        statusDialog.setSize(400, 300);
        statusDialog.setLocationRelativeTo(this);

        // Информационная панель
        JPanel infoPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        infoPanel.add(new JLabel("Заказ: #" + orderId));
        infoPanel.add(new JLabel("Клиент: " + customerName));
        infoPanel.add(new JLabel("Сумма: " + amount));
        infoPanel.add(new JLabel("Текущий статус: " + currentStatusRu));

        // Панель выбора статуса
        JPanel statusPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        statusPanel.setBorder(BorderFactory.createTitledBorder("Выберите новый статус"));

        ButtonGroup statusGroup = new ButtonGroup();
        JRadioButton pendingRadio = new JRadioButton("🟡 Ожидает");
        JRadioButton processingRadio = new JRadioButton("🔵 В обработке");
        JRadioButton completedRadio = new JRadioButton("✅ Завершен");
        JRadioButton cancelledRadio = new JRadioButton("❌ Отменен");

        // Устанавливаем текущий выбранный статус
        switch (currentStatusEn) {
            case "pending":
                pendingRadio.setSelected(true);
                break;
            case "processing":
                processingRadio.setSelected(true);
                break;
            case "completed":
                completedRadio.setSelected(true);
                break;
            case "cancelled":
                cancelledRadio.setSelected(true);
                break;
        }

        statusGroup.add(pendingRadio);
        statusGroup.add(processingRadio);
        statusGroup.add(completedRadio);
        statusGroup.add(cancelledRadio);

        statusPanel.add(pendingRadio);
        statusPanel.add(processingRadio);
        statusPanel.add(completedRadio);
        statusPanel.add(cancelledRadio);

        // Панель кнопок
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("Сохранить");
        JButton cancelButton = new JButton("Отмена");

        // Используем массив для сохранения финальных значений
        final String[] statusData = new String[2]; // [0] - русский статус, [1] - английский статус

        saveButton.addActionListener(e -> {
            if (pendingRadio.isSelected()) {
                statusData[0] = "Ожидает";
                statusData[1] = "pending";
            } else if (processingRadio.isSelected()) {
                statusData[0] = "В обработке";
                statusData[1] = "processing";
            } else if (completedRadio.isSelected()) {
                statusData[0] = "Завершен";
                statusData[1] = "completed";
            } else if (cancelledRadio.isSelected()) {
                statusData[0] = "Отменен";
                statusData[1] = "cancelled";
            }

            // Проверяем, изменился ли статус
            if (statusData[1].equals(currentStatusEn)) {
                JOptionPane.showMessageDialog(statusDialog,
                        "Статус не изменился",
                        "Информация",
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            // Подтверждение для некоторых статусов
            if (statusData[1].equals("cancelled")) {
                int confirm = JOptionPane.showConfirmDialog(statusDialog,
                        "<html><b>Вы уверены, что хотите отменить заказ?</b><br>" +
                                "Это действие нельзя отменить.</html>",
                        "Подтверждение отмены",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE);

                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            if (statusData[1].equals("completed") && currentStatusEn.equals("pending")) {
                int confirm = JOptionPane.showConfirmDialog(statusDialog,
                        "<html><b>Перейти из 'Ожидает' сразу в 'Завершен'?</b><br>" +
                                "Рекомендуется сначала перевести в 'В обработке'.</html>",
                        "Подтверждение",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE);

                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            // Обновляем статус в базе данных
            final String finalNewStatusEn = statusData[1];
            final String finalNewStatusRu = statusData[0];
            final int finalSelectedRow = selectedRow;
            final int finalOrderId = orderId;

            SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
                @Override
                protected Boolean doInBackground() {
                    statusLabel.setText(" Обновление статуса заказа #" + finalOrderId + "...");
                    return orderDAO.updateOrderStatus(finalOrderId, finalNewStatusEn);
                }

                @Override
                protected void done() {
                    try {
                        boolean updated = get();

                        if (updated) {
                            // Обновляем таблицу
                            SwingUtilities.invokeLater(() -> {
                                tableModel.setValueAt(finalNewStatusRu, finalSelectedRow, 5);
                                updateStatusBar();

                                JOptionPane.showMessageDialog(OrderPanel.this,
                                        "<html><b>Статус заказа #" + finalOrderId + " изменен</b><br>" +
                                                "Новый статус: " + finalNewStatusRu + "</html>",
                                        "Успешно",
                                        JOptionPane.INFORMATION_MESSAGE);

                                statusLabel.setText(" Статус заказа #" + finalOrderId + " обновлен");
                            });
                        } else {
                            SwingUtilities.invokeLater(() -> {
                                JOptionPane.showMessageDialog(OrderPanel.this,
                                        "Ошибка при изменении статуса",
                                        "Ошибка",
                                        JOptionPane.ERROR_MESSAGE);
                            });
                        }
                    } catch (Exception ex) {
                        SwingUtilities.invokeLater(() -> {
                            JOptionPane.showMessageDialog(OrderPanel.this,
                                    "Ошибка: " + ex.getMessage(),
                                    "Ошибка",
                                    JOptionPane.ERROR_MESSAGE);
                        });
                    } finally {
                        statusDialog.dispose();
                    }
                }
            };
            worker.execute();
        });

        cancelButton.addActionListener(e -> statusDialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        // Собираем диалог
        statusDialog.add(infoPanel, BorderLayout.NORTH);
        statusDialog.add(statusPanel, BorderLayout.CENTER);
        statusDialog.add(buttonPanel, BorderLayout.SOUTH);

        statusDialog.setVisible(true);
    }

    // Метод для быстрого изменения статуса из контекстного меню
    private void quickChangeStatus(String newStatusEn) {
        int selectedRow = ordersTable.getSelectedRow();
        if (selectedRow == -1) return;

        final int orderId = (int) tableModel.getValueAt(selectedRow, 0);
        String currentStatusRu = (String) tableModel.getValueAt(selectedRow, 5);
        String currentStatusEn = convertStatusToEnglish(currentStatusRu);
        final String newStatusRu = convertStatusToRussian(newStatusEn);
        final String finalNewStatusEn = newStatusEn;
        final int finalSelectedRow = selectedRow;

        // Проверяем, не тот же ли статус
        if (newStatusEn.equals(currentStatusEn)) {
            JOptionPane.showMessageDialog(this,
                    "Статус уже установлен: " + currentStatusRu,
                    "Информация",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Подтверждение для отмены
        if (newStatusEn.equals("cancelled")) {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Вы уверены, что хотите отменить заказ #" + orderId + "?",
                    "Подтверждение отмены",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);

            if (confirm != JOptionPane.YES_OPTION) return;
        }

        // Обновляем статус
        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() {
                return orderDAO.updateOrderStatus(orderId, finalNewStatusEn);
            }

            @Override
            protected void done() {
                try {
                    boolean updated = get();
                    if (updated) {
                        SwingUtilities.invokeLater(() -> {
                            tableModel.setValueAt(newStatusRu, finalSelectedRow, 5);
                            updateStatusBar();

                            JOptionPane.showMessageDialog(OrderPanel.this,
                                    "Статус заказа #" + orderId + " изменен на: " + newStatusRu,
                                    "Успешно",
                                    JOptionPane.INFORMATION_MESSAGE);
                        });
                    }
                } catch (Exception e) {
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(OrderPanel.this,
                                "Ошибка: " + e.getMessage(),
                                "Ошибка",
                                JOptionPane.ERROR_MESSAGE);
                    });
                }
            }
        };
        worker.execute();
    }


    private void exportOrders() {
        JOptionPane.showMessageDialog(this,
                "Функция экспорта в разработке",
                "Информация",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // ===============================================
    // ВНУТРЕННИЙ КЛАСС ДЛЯ СОЗДАНИЯ НОВОГО ЗАКАЗА
    // ===============================================

    private class NewOrderDialog extends JDialog {
        private JComboBox<Customer> customerCombo;
        private JTextArea notesArea;
        private DefaultTableModel cartTableModel;
        private JTable cartTable;
        private List<OrderDetail> cartItems;
        private boolean orderCreated = false;
        private BigDecimal totalAmount;
        private JLabel totalLabel;
        private DefaultTableModel partsTableModel;
        private JTable partsTable;

        public NewOrderDialog(Frame parent) {
            super(parent, "Создание нового заказа", true);
            cartItems = new ArrayList<>();
            totalAmount = BigDecimal.ZERO;
            initDialog();
        }

        private void initDialog() {
            setLayout(new BorderLayout(10, 10));
            setSize(1000, 700);
            setLocationRelativeTo(getParent());

            // Панель клиента
            JPanel customerPanel = createCustomerPanel();

            // Панель товаров
            JPanel partsPanel = createPartsPanel();

            // Панель корзины
            JPanel cartPanel = createCartPanel();

            // Сборка диалога
            JSplitPane mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, partsPanel, cartPanel);
            mainSplit.setDividerLocation(600);
            mainSplit.setResizeWeight(0.6);

            add(customerPanel, BorderLayout.NORTH);
            add(mainSplit, BorderLayout.CENTER);

            // Загружаем данные
            loadCustomers();
            loadAllParts();
        }

        private JPanel createCustomerPanel() {
            JPanel panel = new JPanel(new BorderLayout(10, 10));
            panel.setBorder(BorderFactory.createTitledBorder("Информация о клиенте"));

            JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));

            topPanel.add(new JLabel("Клиент:"));

            customerCombo = new JComboBox<>();
            customerCombo.setPreferredSize(new Dimension(300, 25));
            topPanel.add(customerCombo);

            JButton newCustomerButton = new JButton("Новый клиент");
            newCustomerButton.addActionListener(e -> createNewCustomer());
            topPanel.add(newCustomerButton);

            JButton refreshButton = new JButton("Обновить");
            refreshButton.addActionListener(e -> loadCustomers());
            topPanel.add(refreshButton);

            panel.add(topPanel, BorderLayout.NORTH);

            return panel;
        }

        private JPanel createPartsPanel() {
            JPanel panel = new JPanel(new BorderLayout(5, 5));
            panel.setBorder(BorderFactory.createTitledBorder("Каталог запчастей"));

            // Панель поиска
            JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));

            JLabel searchLabel = new JLabel("Поиск:");
            JTextField searchField = new JTextField(20);
            JButton searchButton = new JButton("Найти");
            JButton showAllButton = new JButton("Показать все");

            searchPanel.add(searchLabel);
            searchPanel.add(searchField);
            searchPanel.add(searchButton);
            searchPanel.add(showAllButton);

            // Таблица товаров
            String[] columns = {"ID", "Артикул", "Название", "Цена", "На складе"};
            partsTableModel = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            partsTable = new JTable(partsTableModel);
            partsTable.setRowHeight(25);
            partsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

            // Настройка колонок
            partsTable.getColumnModel().getColumn(0).setPreferredWidth(50);
            partsTable.getColumnModel().getColumn(1).setPreferredWidth(80);
            partsTable.getColumnModel().getColumn(2).setPreferredWidth(200);
            partsTable.getColumnModel().getColumn(3).setPreferredWidth(80);
            partsTable.getColumnModel().getColumn(4).setPreferredWidth(80);

            // Кнопка добавления в корзину
            JButton addToCartButton = new JButton("Добавить в заказ");
            addToCartButton.addActionListener(e -> {
                int selectedRow = partsTable.getSelectedRow();
                if (selectedRow != -1) {
                    addPartToCart(selectedRow);
                } else {
                    JOptionPane.showMessageDialog(NewOrderDialog.this,
                            "Выберите запчасть из списка",
                            "Ошибка",
                            JOptionPane.WARNING_MESSAGE);
                }
            });

            // Обработчики событий
            searchButton.addActionListener(e -> searchParts(searchField.getText().trim()));
            showAllButton.addActionListener(e -> loadAllParts());

            // Двойной клик для добавления
            partsTable.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent evt) {
                    if (evt.getClickCount() == 2) {
                        int row = partsTable.getSelectedRow();
                        if (row != -1) {
                            addPartToCart(row);
                        }
                    }
                }
            });

            panel.add(searchPanel, BorderLayout.NORTH);
            panel.add(new JScrollPane(partsTable), BorderLayout.CENTER);
            panel.add(addToCartButton, BorderLayout.SOUTH);

            return panel;
        }

        private JPanel createCartPanel() {
            JPanel panel = new JPanel(new BorderLayout(5, 5));
            panel.setBorder(BorderFactory.createTitledBorder("Корзина"));

            // Таблица корзины
            String[] columns = {"Запчасть", "Кол-во", "Цена", "Сумма"};
            cartTableModel = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            cartTable = new JTable(cartTableModel);
            cartTable.setRowHeight(25);

            // Кнопки управления корзиной
            JPanel cartButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));

            JButton removeButton = new JButton("Удалить");
            JButton clearButton = new JButton("Очистить");
            JButton updateButton = new JButton("Обновить");

            removeButton.addActionListener(e -> removeFromCart());
            clearButton.addActionListener(e -> clearCart());
            updateButton.addActionListener(e -> updateCartTotal());

            cartButtonPanel.add(removeButton);
            cartButtonPanel.add(clearButton);
            cartButtonPanel.add(updateButton);

            // Итоговая сумма
            JPanel totalPanel = new JPanel(new BorderLayout());
            totalLabel = new JLabel("Итого: 0.00 руб.", SwingConstants.RIGHT);
            totalLabel.setFont(new Font("Arial", Font.BOLD, 14));
            totalLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

            // Примечания
            JPanel notesPanel = new JPanel(new BorderLayout(5, 5));
            notesPanel.setBorder(BorderFactory.createTitledBorder("Примечания к заказу"));

            notesArea = new JTextArea(3, 20);
            notesArea.setLineWrap(true);
            notesArea.setWrapStyleWord(true);

            // Кнопки сохранения/отмены
            JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));

            JButton createButton = new JButton("Создать заказ");
            JButton cancelButton = new JButton("Отмена");

            createButton.addActionListener(e -> createOrder());
            cancelButton.addActionListener(e -> dispose());

            createButton.setBackground(new Color(100, 200, 100));
            createButton.setForeground(Color.BLACK);
            createButton.setFont(new Font("Arial", Font.PLAIN, 12));

            buttonPanel.add(createButton);
            buttonPanel.add(cancelButton);

            bottomPanel.add(totalLabel, BorderLayout.NORTH);
            bottomPanel.add(notesPanel, BorderLayout.CENTER);
            bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

            notesPanel.add(new JScrollPane(notesArea), BorderLayout.CENTER);

            panel.add(new JScrollPane(cartTable), BorderLayout.CENTER);
            panel.add(cartButtonPanel, BorderLayout.NORTH);
            panel.add(bottomPanel, BorderLayout.SOUTH);

            return panel;
        }

        private void loadCustomers() {
            SwingWorker<List<Customer>, Void> worker = new SwingWorker<>() {
                @Override
                protected List<Customer> doInBackground() {
                    return customerDAO.getAllCustomers();
                }

                @Override
                protected void done() {
                    try {
                        List<Customer> customers = get();
                        customerCombo.removeAllItems();

                        for (Customer customer : customers) {
                            customerCombo.addItem(customer);
                        }

                        if (customers.isEmpty()) {
                            JOptionPane.showMessageDialog(NewOrderDialog.this,
                                    "Нет зарегистрированных клиентов. Сначала добавьте клиентов.",
                                    "Информация",
                                    JOptionPane.INFORMATION_MESSAGE);
                        }
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(NewOrderDialog.this,
                                "Ошибка загрузки клиентов: " + e.getMessage(),
                                "Ошибка",
                                JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();
        }

        private void loadAllParts() {
            searchParts("");
        }

        private void searchParts(String keyword) {
            SwingWorker<List<Part>, Void> worker = new SwingWorker<>() {
                @Override
                protected List<Part> doInBackground() {
                    return partDAO.searchParts(keyword);
                }

                @Override
                protected void done() {
                    try {
                        List<Part> parts = get();
                        partsTableModel.setRowCount(0);

                        for (Part part : parts) {
                            Object[] row = {
                                    part.getPartId(),
                                    part.getSku(),
                                    part.getName(),
                                    part.getSellingPrice(),
                                    part.getQuantityInStock()
                            };
                            partsTableModel.addRow(row);
                        }
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(NewOrderDialog.this,
                                "Ошибка загрузки запчастей: " + e.getMessage(),
                                "Ошибка",
                                JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();
        }

        private void addPartToCart(int row) {
            int partId = (int) partsTableModel.getValueAt(row, 0);
            String partSku = (String) partsTableModel.getValueAt(row, 1);
            String partName = (String) partsTableModel.getValueAt(row, 2);
            BigDecimal price = (BigDecimal) partsTableModel.getValueAt(row, 3);
            int stock = (int) partsTableModel.getValueAt(row, 4);

            // Проверяем, есть ли уже в корзине
            for (OrderDetail item : cartItems) {
                if (item.getPartId() == partId) {
                    // Увеличиваем количество
                    int newQuantity = item.getQuantity() + 1;
                    if (newQuantity <= stock) {
                        item.setQuantity(newQuantity);
                        updateCartTotal();
                        return;
                    } else {
                        JOptionPane.showMessageDialog(this,
                                "Недостаточно на складе. Доступно: " + stock + " шт.",
                                "Ошибка",
                                JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }
            }

            // Запрашиваем количество для нового товара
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

                    // Добавляем в корзину
                    OrderDetail detail = new OrderDetail();
                    detail.setPartId(partId);
                    detail.setQuantity(quantity);
                    detail.setUnitPrice(price);
                    detail.setPartName(partName);
                    detail.setPartSku(partSku);

                    cartItems.add(detail);
                    updateCartTotal();

                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this,
                            "Некорректное количество",
                            "Ошибка",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        }

        private void removeFromCart() {
            int selectedRow = cartTable.getSelectedRow();
            if (selectedRow != -1 && selectedRow < cartItems.size()) {
                cartItems.remove(selectedRow);
                updateCartTotal();
            }
        }

        private void clearCart() {
            if (cartItems.isEmpty()) {
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Очистить корзину?",
                    "Подтверждение",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                cartItems.clear();
                updateCartTotal();
            }
        }

        private void updateCartTotal() {
            cartTableModel.setRowCount(0);
            totalAmount = BigDecimal.ZERO;

            for (OrderDetail item : cartItems) {
                BigDecimal subtotal = item.getUnitPrice().multiply(
                        BigDecimal.valueOf(item.getQuantity()));

                Object[] row = {
                        item.getPartName() != null ? item.getPartName() : "Запчасть #" + item.getPartId(),
                        item.getQuantity(),
                        String.format("%.2f руб.", item.getUnitPrice()),
                        String.format("%.2f руб.", subtotal)
                };
                cartTableModel.addRow(row);
                totalAmount = totalAmount.add(subtotal);
            }

            totalLabel.setText("Итого: " + String.format("%.2f", totalAmount) + " руб.");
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

            // Проверяем наличие всех товаров на складе
            for (OrderDetail item : cartItems) {
                Part part = partDAO.getPartById(item.getPartId());
                if (part == null || part.getQuantityInStock() < item.getQuantity()) {
                    JOptionPane.showMessageDialog(this,
                            "Товар '" + item.getPartName() + "' недоступен в количестве " +
                                    item.getQuantity() + " шт.\n" +
                                    "Доступно: " + (part != null ? part.getQuantityInStock() : 0) + " шт.",
                            "Ошибка",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            Customer selectedCustomer = (Customer) customerCombo.getSelectedItem();

            // Учитываем скидку клиента
            BigDecimal discount = selectedCustomer.getDiscount();
            final BigDecimal discountAmount;
            final BigDecimal finalAmount;

            if (discount != null && discount.compareTo(BigDecimal.ZERO) > 0) {
                discountAmount = totalAmount.multiply(discount)
                        .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
                finalAmount = totalAmount.subtract(discountAmount);
            } else {
                discountAmount = BigDecimal.ZERO;
                finalAmount = totalAmount;
            }

            // Подтверждение
            StringBuilder confirmMsg = new StringBuilder();
            confirmMsg.append("<html><b>Подтверждение заказа</b><br><br>");
            confirmMsg.append("Клиент: <b>").append(selectedCustomer.getFullName()).append("</b><br>");
            confirmMsg.append("Количество позиций: <b>").append(cartItems.size()).append("</b><br>");
            confirmMsg.append("Общая сумма: <b>").append(String.format("%.2f", totalAmount)).append(" руб.</b><br>");

            if (discountAmount.compareTo(BigDecimal.ZERO) > 0) {
                confirmMsg.append("Скидка: <b>").append(discount).append("% (")
                        .append(String.format("%.2f", discountAmount)).append(" руб.)</b><br>");
                confirmMsg.append("Итого к оплате: <b>").append(String.format("%.2f", finalAmount))
                        .append(" руб.</b><br>");
            }

            confirmMsg.append("<br>Создать заказ?</html>");

            int confirm = JOptionPane.showConfirmDialog(this,
                    confirmMsg.toString(),
                    "Подтверждение создания заказа",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            // Создаем заказ
            Order order = new Order();
            order.setCustomerId(selectedCustomer.getCustomerId());
            order.setTotalAmount(finalAmount);
            order.setStatus("pending");
            order.setNotes(notesArea.getText().trim());

            SwingWorker<Integer, Void> worker = new SwingWorker<>() {
                @Override
                protected Integer doInBackground() {
                    return orderDAO.createOrder(order, cartItems);
                }

                @Override
                protected void done() {
                    try {
                        int orderId = get();

                        if (orderId > 0) {
                            orderCreated = true;

                            StringBuilder successMsg = new StringBuilder();
                            successMsg.append("<html><b>Заказ успешно создан!</b><br><br>");
                            successMsg.append("Номер заказа: <b>#").append(orderId).append("</b><br>");
                            successMsg.append("Клиент: <b>").append(selectedCustomer.getFullName()).append("</b><br>");
                            successMsg.append("Сумма: <b>").append(String.format("%.2f", finalAmount)).append(" руб.</b>");

                            if (discountAmount.compareTo(BigDecimal.ZERO) > 0) {
                                successMsg.append("<br>Скидка: <b>").append(discount).append("% (")
                                        .append(String.format("%.2f", discountAmount)).append(" руб.)</b>");
                            }

                            successMsg.append("</html>");

                            JOptionPane.showMessageDialog(NewOrderDialog.this,
                                    successMsg.toString(),
                                    "Успешно",
                                    JOptionPane.INFORMATION_MESSAGE);

                            dispose();
                        } else {
                            JOptionPane.showMessageDialog(NewOrderDialog.this,
                                    "Ошибка при создании заказа",
                                    "Ошибка",
                                    JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(NewOrderDialog.this,
                                "Ошибка: " + e.getMessage(),
                                "Ошибка",
                                JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();
        }

        public boolean isOrderCreated() {
            return orderCreated;
        }
    }

    // ===============================================
    // ВНУТРЕННИЙ КЛАСС ДЛЯ ПРОСМОТРА ДЕТАЛЕЙ ЗАКАЗА
    // ===============================================

    private class OrderDetailsDialog extends JDialog {
        public OrderDetailsDialog(Frame parent, Order order) {
            super(parent, "Детали заказа #" + order.getOrderId(), true);
            initDialog(order);
        }

        private void initDialog(Order order) {
            setLayout(new BorderLayout(10, 10));
            setSize(700, 550);
            setLocationRelativeTo(getParent());

            // Информация о заказе
            JPanel infoPanel = createOrderInfoPanel(order);

            // Детали заказа
            JPanel detailsPanel = createOrderDetailsPanel(order);

            // Кнопки
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

            JButton closeButton = new JButton("Закрыть");
            closeButton.addActionListener(e -> dispose());


            buttonPanel.add(closeButton);

            add(infoPanel, BorderLayout.NORTH);
            add(detailsPanel, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);
        }

        private JPanel createOrderInfoPanel(Order order) {
            JPanel panel = new JPanel(new GridLayout(6, 2, 10, 5));
            panel.setBorder(BorderFactory.createTitledBorder("Основная информация"));
            panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            addInfoRow(panel, "Номер заказа:", String.valueOf(order.getOrderId()));
            addInfoRow(panel, "Дата создания:", order.getFormattedDate());
            addInfoRow(panel, "ID клиента:", String.valueOf(order.getCustomerId()));
            addInfoRow(panel, "Имя клиента:", orderDAO.getCustomerName(order.getCustomerId()));
            addInfoRow(panel, "Телефон:", orderDAO.getCustomerPhone(order.getCustomerId()));

            // Статус с цветом
            JLabel statusLabel = new JLabel(order.getStatusRu());
            statusLabel.setFont(new Font("Arial", Font.BOLD, 12));

            switch (order.getStatusRu()) {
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

            panel.add(new JLabel("Статус:"));
            panel.add(statusLabel);

            addInfoRow(panel, "Сумма:", String.format("%.2f руб.", order.getTotalAmount()));

            // Примечания, если есть
            if (order.getNotes() != null && !order.getNotes().isEmpty()) {
                JPanel notesPanel = new JPanel(new BorderLayout(5, 5));
                notesPanel.setBorder(BorderFactory.createTitledBorder("Примечания"));

                JTextArea notesArea = new JTextArea(order.getNotes());
                notesArea.setEditable(false);
                notesArea.setLineWrap(true);
                notesArea.setWrapStyleWord(true);
                notesArea.setBackground(panel.getBackground());

                notesPanel.add(new JScrollPane(notesArea), BorderLayout.CENTER);

                JPanel wrapper = new JPanel(new BorderLayout());
                wrapper.add(panel, BorderLayout.NORTH);
                wrapper.add(notesPanel, BorderLayout.CENTER);
                return wrapper;
            }

            return panel;
        }

        private JPanel createOrderDetailsPanel(Order order) {
            JPanel panel = new JPanel(new BorderLayout(5, 5));
            panel.setBorder(BorderFactory.createTitledBorder("Состав заказа"));

            String[] columns = {"№", "Запчасть", "Артикул", "Кол-во", "Цена", "Сумма"};
            DefaultTableModel model = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            JTable table = new JTable(model);
            table.setRowHeight(25);

            BigDecimal total = BigDecimal.ZERO;
            List<OrderDetail> details = order.getOrderDetails();

            if (details != null && !details.isEmpty()) {
                int itemNumber = 1;
                for (OrderDetail detail : details) {
                    String partName = detail.getPartName() != null ?
                            detail.getPartName() : "Запчасть #" + detail.getPartId();
                    String sku = detail.getPartSku() != null ?
                            detail.getPartSku() : "N/A";

                    Object[] row = {
                            itemNumber++,
                            partName,
                            sku,
                            detail.getQuantity(),
                            String.format("%.2f руб.", detail.getUnitPrice()),
                            String.format("%.2f руб.", detail.getSubtotal())
                    };
                    model.addRow(row);
                    total = total.add(detail.getSubtotal());
                }

                // Итоговая строка
                model.addRow(new Object[]{"", "", "", "", "ИТОГО:",
                        String.format("%.2f руб.", total)});
            } else {
                model.addRow(new Object[]{"", "Нет данных", "", "", "", ""});
            }

            panel.add(new JScrollPane(table), BorderLayout.CENTER);
            return panel;
        }

        private void addInfoRow(JPanel panel, String label, String value) {
            panel.add(new JLabel(label));
            panel.add(new JLabel(value));
        }
    }
}

