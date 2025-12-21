package com.autopartsstore.gui;

import com.autopartsstore.dao.CustomerDAO;
import com.autopartsstore.model.Customer;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;

public class CustomersPanel extends JPanel {
    private CustomerDAO customerDAO;
    private JTable customersTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JLabel statusLabel;
    private JScrollPane scrollPane;

    // Синяя цветовая схема (как в других панелях)
    private final Color PRIMARY_COLOR = new Color(70, 130, 180);    // SteelBlue
    private final Color SECONDARY_COLOR = new Color(50, 100, 150);  // Darker blue
    private final Color BORDER_COLOR = new Color(30, 70, 120);      // Dark blue
    private final Color BACKGROUND_LIGHT = new Color(240, 248, 255); // AliceBlue
    private final Color BACKGROUND_MEDIUM = new Color(230, 240, 250);
    private final Color HIGHLIGHT_COLOR = new Color(200, 220, 240);  // Light blue
    private final Color ERROR_COLOR = new Color(180, 80, 80);        // Красный для удаления
    private final Color SUCCESS_COLOR = new Color(60, 179, 113);     // SeaGreen для успешных операций
    private final Color VIP_COLOR = new Color(255, 215, 0);          // Gold для VIP клиентов
    private final Color DISCOUNT_COLOR = new Color(138, 43, 226);    // BlueViolet для скидок

    public CustomersPanel() {
        customerDAO = new CustomerDAO();
        setLayout(new BorderLayout(10, 10));
        setBackground(BACKGROUND_MEDIUM);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        initializeUI();
        loadCustomers();
    }

    private void initializeUI() {
        // ============ ПАНЕЛЬ ПОИСКА И СТАТУСА ============
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(BACKGROUND_LIGHT);
        topPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // Панель поиска
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBackground(BACKGROUND_LIGHT);
        searchPanel.add(new JLabel("Поиск клиента:"));

        searchField = new JTextField(20);
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY_COLOR, 1),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        searchPanel.add(searchField);

        JButton searchButton = createStyledButton("Найти", PRIMARY_COLOR);
        searchButton.addActionListener(e -> searchCustomers());
        searchPanel.add(searchButton);

        JButton clearButton = createStyledButton("Сброс", SECONDARY_COLOR);
        clearButton.addActionListener(e -> {
            searchField.setText("");
            loadCustomers();
        });
        searchPanel.add(clearButton);

        topPanel.add(searchPanel, BorderLayout.WEST);

        // Статус
        statusLabel = new JLabel(" Готов");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        statusLabel.setForeground(SECONDARY_COLOR);
        topPanel.add(statusLabel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // ============ ТАБЛИЦА КЛИЕНТОВ ============
        String[] columnNames = {"ID", "ФИО", "Телефон", "Email", "Адрес", "Скидка (%)"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                switch (columnIndex) {
                    case 0: return Integer.class; // ID
                    case 5: return BigDecimal.class; // Скидка
                    default: return String.class;
                }
            }
        };

        customersTable = new JTable(tableModel);
        customersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        customersTable.setRowHeight(30);
        customersTable.setFont(new Font("Arial", Font.PLAIN, 12));

        // Настройка ширины колонок
        customersTable.getColumnModel().getColumn(0).setPreferredWidth(50);   // ID
        customersTable.getColumnModel().getColumn(1).setPreferredWidth(200);  // ФИО
        customersTable.getColumnModel().getColumn(2).setPreferredWidth(120);  // Телефон
        customersTable.getColumnModel().getColumn(3).setPreferredWidth(180);  // Email
        customersTable.getColumnModel().getColumn(4).setPreferredWidth(250);  // Адрес
        customersTable.getColumnModel().getColumn(5).setPreferredWidth(80);   // Скидка

        // ============ ГРАДИЕНТНЫЙ ЗАГОЛОВОК ТАБЛИЦЫ ============
        customersTable.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel header = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);

                header.setOpaque(true);
                header.setFont(new Font("Arial", Font.BOLD, 13));
                header.setForeground(Color.WHITE);
                header.setHorizontalAlignment(SwingConstants.CENTER);

                // Градиентный синий фон для заголовков
                float progress = (float) column / (table.getColumnCount() - 1);
                int red = (int) (PRIMARY_COLOR.getRed() * (1 - progress) + SECONDARY_COLOR.getRed() * progress);
                int green = (int) (PRIMARY_COLOR.getGreen() * (1 - progress) + SECONDARY_COLOR.getGreen() * progress);
                int blue = (int) (PRIMARY_COLOR.getBlue() * (1 - progress) + SECONDARY_COLOR.getBlue() * progress);

                header.setBackground(new Color(red, green, blue));

                // Стильная синяя рамка для заголовков
                header.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 1, BORDER_COLOR),
                        BorderFactory.createEmptyBorder(8, 10, 8, 10)
                ));

                return header;
            }
        });

        // Подсказки для заголовков
        String[] tooltips = {
                "Уникальный номер клиента",
                "Полное имя клиента",
                "Контактный телефон",
                "Электронная почта",
                "Адрес доставки",
                "Процент скидки для клиента"
        };

        // Устанавливаем заголовки с подсказками
        for (int i = 0; i < customersTable.getColumnCount(); i++) {
            final int columnIndex = i;
            customersTable.getColumnModel().getColumn(i).setHeaderRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value,
                                                               boolean isSelected, boolean hasFocus, int row, int column) {
                    JLabel label = (JLabel) super.getTableCellRendererComponent(
                            table, value, isSelected, hasFocus, row, column);

                    label.setToolTipText(tooltips[columnIndex]);
                    label.setHorizontalAlignment(SwingConstants.CENTER);

                    // Градиентный синий фон для каждого заголовка
                    float progress = (float) columnIndex / (table.getColumnCount() - 1);
                    int red = (int) (PRIMARY_COLOR.getRed() * (1 - progress) + SECONDARY_COLOR.getRed() * progress);
                    int green = (int) (PRIMARY_COLOR.getGreen() * (1 - progress) + SECONDARY_COLOR.getGreen() * progress);
                    int blue = (int) (PRIMARY_COLOR.getBlue() * (1 - progress) + SECONDARY_COLOR.getBlue() * progress);

                    label.setBackground(new Color(red, green, blue));
                    label.setForeground(Color.WHITE);
                    label.setFont(new Font("Arial", Font.BOLD, 12));

                    // Стильная синяя рамка
                    label.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(0, 0, 2, 1, BORDER_COLOR),
                            BorderFactory.createEmptyBorder(6, 8, 6, 8)
                    ));

                    return label;
                }
            });
        }

        // Подсветка строк в теле таблицы с цветовым кодированием по скидкам
        customersTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value,
                        isSelected, hasFocus, row, column);

                if (isSelected) {
                    c.setBackground(HIGHLIGHT_COLOR);
                    c.setForeground(Color.BLACK);
                } else {
                    // Получаем данные для цветового кодирования по скидкам
                    BigDecimal discount = BigDecimal.ZERO;
                    if (row < tableModel.getRowCount()) {
                        Object discountObj = tableModel.getValueAt(row, 5);
                        if (discountObj instanceof BigDecimal) {
                            discount = (BigDecimal) discountObj;
                        }
                    }

                    // Цветовое кодирование по уровню скидки
                    if (discount.compareTo(new BigDecimal("15")) >= 0) {
                        c.setBackground(new Color(255, 250, 205)); // Светло-золотой для VIP (скидка ≥15%)
                    } else if (discount.compareTo(new BigDecimal("5")) > 0) {
                        c.setBackground(new Color(230, 240, 255)); // Светло-синий для постоянных (скидка >5%)
                    } else {
                        // Чередование строк для обычных клиентов
                        if (row % 2 == 0) {
                            c.setBackground(BACKGROUND_LIGHT);
                        } else {
                            c.setBackground(Color.WHITE);
                        }
                    }

                    c.setForeground(Color.BLACK);
                    c.setFont(new Font("Arial", Font.PLAIN, 12));
                }

                // Выравнивание
                if (column == 0 || column == 5) {
                    ((JLabel) c).setHorizontalAlignment(SwingConstants.CENTER);
                } else {
                    ((JLabel) c).setHorizontalAlignment(SwingConstants.LEFT);
                }

                // Особый цвет для колонки скидки
                if (column == 5 && !isSelected) {
                    BigDecimal discount = BigDecimal.ZERO;
                    if (row < tableModel.getRowCount()) {
                        Object discountObj = tableModel.getValueAt(row, column);
                        if (discountObj instanceof BigDecimal) {
                            discount = (BigDecimal) discountObj;
                            if (discount.compareTo(BigDecimal.ZERO) > 0) {
                                c.setForeground(DISCOUNT_COLOR);
                                ((JLabel) c).setFont(new Font("Arial", Font.BOLD, 12));
                            }
                        }
                    }
                }

                return c;
            }
        });

        // ============ СИНЯЯ ГРАДИЕНТНАЯ ОБВОДКА И РАМКА ============
        scrollPane = new JScrollPane(customersTable);

        // Создаем синюю рамку с заголовком
        TitledBorder titledBorder = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
                "Список клиентов",
                TitledBorder.LEFT,
                TitledBorder.TOP
        );

        titledBorder.setTitleFont(new Font("Arial", Font.BOLD, 14));
        titledBorder.setTitleColor(PRIMARY_COLOR);
        scrollPane.setBorder(titledBorder);

        // Настраиваем синий фон
        scrollPane.getViewport().setBackground(BACKGROUND_LIGHT);
        scrollPane.getViewport().setOpaque(true);
        scrollPane.setOpaque(true);

        add(scrollPane, BorderLayout.CENTER);

        // ============ ПАНЕЛЬ КНОПОК УПРАВЛЕНИЯ ============
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        buttonPanel.setBackground(BACKGROUND_LIGHT);
        buttonPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, PRIMARY_COLOR),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        // Создание стилизованных кнопок
        JButton addButton = createStyledButton("Добавить", SUCCESS_COLOR);
        addButton.addActionListener(e -> showAddCustomerDialog());
        buttonPanel.add(addButton);

        JButton editButton = createStyledButton("Редактировать", PRIMARY_COLOR);
        editButton.addActionListener(e -> editSelectedCustomer());
        buttonPanel.add(editButton);

        JButton deleteButton = createStyledButton("Удалить", ERROR_COLOR);
        deleteButton.addActionListener(e -> deleteSelectedCustomer());
        buttonPanel.add(deleteButton);

        JButton statsButton = createStyledButton("Статистика", DISCOUNT_COLOR);
        statsButton.addActionListener(e -> {
            int selectedRow = customersTable.getSelectedRow();
            if (selectedRow >= 0) {
                int customerId = (int) tableModel.getValueAt(selectedRow, 0);
                showCustomerStatistics(customerId);
            } else {
                showNoSelectionError("Выберите клиента для просмотра статистики");
            }
        });
        buttonPanel.add(statsButton);

        JButton vipButton = createStyledButton("VIP клиенты", VIP_COLOR);
        vipButton.addActionListener(e -> showVipCustomers());
        buttonPanel.add(vipButton);

        JButton refreshButton = createStyledButton("Обновить", SECONDARY_COLOR);
        refreshButton.addActionListener(e -> loadCustomers());
        buttonPanel.add(refreshButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // ============ КОНТЕКСТНОЕ МЕНЮ ============
        createContextMenu();

        // Поиск по нажатию Enter
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    searchCustomers();
                }
            }
        });
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBackground(bgColor);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bgColor.darker(), 1),
                BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Эффект при наведении
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    private void createContextMenu() {
        JPopupMenu contextMenu = new JPopupMenu();

        JMenuItem addItem = new JMenuItem("➕ Добавить клиента");
        addItem.addActionListener(e -> showAddCustomerDialog());
        contextMenu.add(addItem);

        JMenuItem editItem = new JMenuItem("✏️ Редактировать");
        editItem.addActionListener(e -> editSelectedCustomer());
        contextMenu.add(editItem);

        JMenuItem deleteItem = new JMenuItem("X Удалить");
        deleteItem.addActionListener(e -> deleteSelectedCustomer());
        contextMenu.add(deleteItem);

        contextMenu.addSeparator();

        JMenuItem statsItem = new JMenuItem("📊 Статистика клиента");
        statsItem.addActionListener(e -> {
            int selectedRow = customersTable.getSelectedRow();
            if (selectedRow >= 0) {
                int customerId = (int) tableModel.getValueAt(selectedRow, 0);
                showCustomerStatistics(customerId);
            }
        });
        contextMenu.add(statsItem);

        JMenuItem vipItem = new JMenuItem("⭐ Показать VIP клиентов");
        vipItem.addActionListener(e -> showVipCustomers());
        contextMenu.add(vipItem);

        contextMenu.addSeparator();

        JMenuItem refreshItem = new JMenuItem("🔄 Обновить список");
        refreshItem.addActionListener(e -> loadCustomers());
        contextMenu.add(refreshItem);

        customersTable.setComponentPopupMenu(contextMenu);
    }

    private void loadCustomers() {
        SwingUtilities.invokeLater(() -> {
            tableModel.setRowCount(0);
            statusLabel.setText(" Загрузка...");

            java.util.List<Customer> customers = customerDAO.getAllCustomers();
            for (Customer customer : customers) {
                tableModel.addRow(new Object[]{
                        customer.getCustomerId(),
                        customer.getFullName(),
                        customer.getPhone() != null ? customer.getPhone() : "Не указан",
                        customer.getEmail() != null ? customer.getEmail() : "Не указан",
                        customer.getAddress() != null ? customer.getAddress() : "Не указан",
                        customer.getDiscount()
                });
            }

            statusLabel.setText(" Загружено: " + customers.size() + " клиентов");
        });
    }

    private void searchCustomers() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            loadCustomers();
            return;
        }

        tableModel.setRowCount(0);
        java.util.List<Customer> customers = customerDAO.searchCustomers(keyword);

        for (Customer customer : customers) {
            tableModel.addRow(new Object[]{
                    customer.getCustomerId(),
                    customer.getFullName(),
                    customer.getPhone() != null ? customer.getPhone() : "Не указан",
                    customer.getEmail() != null ? customer.getEmail() : "Не указан",
                    customer.getAddress() != null ? customer.getAddress() : "Не указан",
                    customer.getDiscount()
            });
        }

        statusLabel.setText(" Найдено: " + customers.size() + " клиентов");

        if (customers.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "По запросу '" + keyword + "' ничего не найдено",
                    "Результаты поиска",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showAddCustomerDialog() {
        CustomerDialog dialog = new CustomerDialog((Frame) SwingUtilities.getWindowAncestor(this),
                "Добавить нового клиента", null);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            loadCustomers();
        }
    }

    private void editSelectedCustomer() {
        int selectedRow = customersTable.getSelectedRow();
        if (selectedRow == -1) {
            showNoSelectionError("Выберите клиента для редактирования");
            return;
        }

        int customerId = (int) tableModel.getValueAt(selectedRow, 0);
        Customer customer = customerDAO.getCustomerById(customerId);

        if (customer != null) {
            CustomerDialog dialog = new CustomerDialog((Frame) SwingUtilities.getWindowAncestor(this),
                    "Редактировать клиента", customer);
            dialog.setVisible(true);

            if (dialog.isSaved()) {
                loadCustomers();
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "Не удалось загрузить данные клиента",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedCustomer() {
        int selectedRow = customersTable.getSelectedRow();
        if (selectedRow == -1) {
            showNoSelectionError("Выберите клиента для удаления");
            return;
        }

        int customerId = (int) tableModel.getValueAt(selectedRow, 0);
        String customerName = (String) tableModel.getValueAt(selectedRow, 1);
        BigDecimal discount = (BigDecimal) tableModel.getValueAt(selectedRow, 5);

        // Проверяем, есть ли связанные заказы
        if (customerDAO.hasRelatedOrders(customerId)) {
            String orderDetails = customerDAO.getOrderDetails(customerId);
            JTextArea textArea = new JTextArea("Нельзя удалить клиента " + customerName +
                    ", т.к. у него есть связанные заказы:\n\n" + orderDetails);
            textArea.setEditable(false);
            textArea.setLineWrap(true);
            textArea.setWrapStyleWord(true);
            textArea.setFont(new Font("Monospaced", Font.PLAIN, 11));

            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(500, 300));

            JOptionPane.showMessageDialog(this, scrollPane,
                    "Невозможно удалить",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = showDeleteConfirmationDialog(customerName, discount, customerId);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean deleted = customerDAO.deleteCustomer(customerId);

            if (deleted) {
                tableModel.removeRow(selectedRow);

                JOptionPane.showMessageDialog(this,
                        "Клиент успешно удален:\n" +
                                "ID: " + customerId + "\n" +
                                "ФИО: " + customerName + "\n" +
                                "Скидка: " + discount + "%",
                        "Успешно удалено",
                        JOptionPane.INFORMATION_MESSAGE);

                statusLabel.setText(" Удален: " + customerName);

                if (tableModel.getRowCount() == 0) {
                    statusLabel.setText(" Нет клиентов");
                }

            } else {
                JOptionPane.showMessageDialog(this,
                        "Не удалось удалить клиента.\n" +
                                "Возможные причины:\n" +
                                "1. Ошибка базы данных\n" +
                                "2. Клиент не найден\n" +
                                "3. Проблема с соединением",
                        "Ошибка удаления",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private int showDeleteConfirmationDialog(String name, BigDecimal discount, int id) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JLabel iconLabel = new JLabel();
        iconLabel.setIcon(UIManager.getIcon("OptionPane.warningIcon"));
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);

        String discountInfo = discount.compareTo(BigDecimal.ZERO) > 0 ?
                "Скидка: " + discount + "%\n\n" : "";

        JTextArea textArea = new JTextArea(
                "ВНИМАНИЕ! УДАЛЕНИЕ КЛИЕНТА\n\n" +
                        "ID: " + id + "\n" +
                        "ФИО: " + name + "\n" +
                        discountInfo +
                        "Это действие невозможно отменить!\n" +
                        "У клиента не должно быть связанных заказов."
        );
        textArea.setEditable(false);
        textArea.setBackground(panel.getBackground());
        textArea.setFont(new Font("Arial", Font.PLAIN, 12));

        panel.add(iconLabel, BorderLayout.WEST);
        panel.add(textArea, BorderLayout.CENTER);

        return JOptionPane.showConfirmDialog(this,
                panel,
                "ПОДТВЕРЖДЕНИЕ УДАЛЕНИЯ КЛИЕНТА",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
    }

    private void showVipCustomers() {
        java.util.List<Customer> vipCustomers = customerDAO.getVipCustomers();

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "⭐ VIP Клиенты", true);
        dialog.setSize(700, 500);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(BACKGROUND_LIGHT);

        if (vipCustomers.isEmpty()) {
            JPanel emptyPanel = new JPanel(new BorderLayout());
            emptyPanel.setBackground(BACKGROUND_LIGHT);
            JLabel emptyLabel = new JLabel("VIP клиенты не найдены", SwingConstants.CENTER);
            emptyLabel.setFont(new Font("Arial", Font.BOLD, 14));
            emptyLabel.setForeground(SECONDARY_COLOR);
            emptyPanel.add(emptyLabel, BorderLayout.CENTER);
            dialog.add(emptyPanel);
            dialog.setVisible(true);
            return;
        }

        String[] columnNames = {"ID", "ФИО", "Телефон", "Email", "Скидка (%)", "Заказов"};
        DefaultTableModel vipModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (Customer customer : vipCustomers) {
            vipModel.addRow(new Object[]{
                    customer.getCustomerId(),
                    customer.getFullName(),
                    customer.getPhone() != null ? customer.getPhone() : "Не указан",
                    customer.getEmail() != null ? customer.getEmail() : "Не указан",
                    customer.getDiscount(),
                    customer.getTotalOrders()
            });
        }

        JTable vipTable = new JTable(vipModel);
        vipTable.setRowHeight(30);
        vipTable.setFont(new Font("Arial", Font.PLAIN, 12));

        // Стилизация таблицы VIP клиентов
        vipTable.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel header = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                header.setOpaque(true);
                header.setBackground(VIP_COLOR);
                header.setForeground(Color.BLACK);
                header.setFont(new Font("Arial", Font.BOLD, 12));
                header.setHorizontalAlignment(SwingConstants.CENTER);
                return header;
            }
        });

        // Подсветка строк VIP
        vipTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value,
                        isSelected, hasFocus, row, column);

                if (isSelected) {
                    c.setBackground(VIP_COLOR.brighter());
                } else {
                    c.setBackground(new Color(255, 250, 205)); // Светло-золотой
                }
                c.setForeground(Color.BLACK);

                if (column == 4) { // Колонка скидки
                    c.setForeground(DISCOUNT_COLOR);
                    ((JLabel) c).setFont(new Font("Arial", Font.BOLD, 12));
                }

                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(vipTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(VIP_COLOR, 2),
                "VIP Клиенты (скидка ≥15% или много заказов)",
                TitledBorder.LEFT,
                TitledBorder.TOP
        ));

        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        infoPanel.setBackground(BACKGROUND_LIGHT);
        infoPanel.add(new JLabel("Всего VIP клиентов: " + vipCustomers.size()));

        dialog.setLayout(new BorderLayout());
        dialog.add(infoPanel, BorderLayout.NORTH);
        dialog.add(scrollPane, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    private void showCustomerStatistics(int customerId) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Статистика клиента", true);
        dialog.setSize(1000, 800);
        dialog.setLocationRelativeTo(this);

        CustomerDetailStatisticsPanel statsPanel = new CustomerDetailStatisticsPanel(customerId);
        dialog.add(statsPanel);
        dialog.setVisible(true);
    }

    private void showNoSelectionError(String message) {
        JOptionPane.showMessageDialog(this,
                message,
                "Не выбран клиент",
                JOptionPane.WARNING_MESSAGE);
    }

    // Внутренний класс для диалога добавления/редактирования клиентов
    private class CustomerDialog extends JDialog {
        private JTextField nameField, phoneField, emailField, addressField, discountField;
        private boolean saved = false;
        private Customer customer;

        public CustomerDialog(Frame parent, String title, Customer customer) {
            super(parent, title, true);
            this.customer = customer;
            initDialog();
        }

        private void initDialog() {
            setLayout(new BorderLayout(10, 10));
            getContentPane().setBackground(BACKGROUND_LIGHT);

            // Основная панель с полями
            JPanel fieldsPanel = new JPanel(new GridBagLayout());
            fieldsPanel.setBackground(BACKGROUND_LIGHT);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1.0;

            nameField = new JTextField(30);
            phoneField = new JTextField(30);
            emailField = new JTextField(30);
            addressField = new JTextField(30);
            discountField = new JTextField(30);

            // Установка стилей для полей
            setFieldStyle(nameField);
            setFieldStyle(phoneField);
            setFieldStyle(emailField);
            setFieldStyle(addressField);
            setFieldStyle(discountField);

            if (customer != null) {
                nameField.setText(customer.getFullName());
                phoneField.setText(customer.getPhone() != null ? customer.getPhone() : "");
                emailField.setText(customer.getEmail() != null ? customer.getEmail() : "");
                addressField.setText(customer.getAddress() != null ? customer.getAddress() : "");
                discountField.setText(customer.getDiscount().toString());
            } else {
                discountField.setText("0");
            }

            int row = 0;
            addField(fieldsPanel, gbc, "ФИО *:", nameField, row++);
            addField(fieldsPanel, gbc, "Телефон:", phoneField, row++);
            addField(fieldsPanel, gbc, "Email:", emailField, row++);
            addField(fieldsPanel, gbc, "Адрес:", addressField, row++);
            addField(fieldsPanel, gbc, "Скидка (%):", discountField, row++);

            // Панель с кнопками
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            buttonPanel.setBackground(BACKGROUND_LIGHT);

            JButton saveButton = createStyledButton("💾 Сохранить", SUCCESS_COLOR);
            JButton cancelButton = createStyledButton("❌ Отмена", ERROR_COLOR);

            saveButton.addActionListener(e -> {
                if (validateInput()) {
                    saveCustomer();
                    saved = true;
                    dispose();
                }
            });

            cancelButton.addActionListener(e -> dispose());

            buttonPanel.add(saveButton);
            buttonPanel.add(cancelButton);

            add(fieldsPanel, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);

            JLabel hintLabel = new JLabel("* - обязательные поля");
            hintLabel.setFont(new Font("Arial", Font.ITALIC, 10));
            hintLabel.setForeground(SECONDARY_COLOR);
            hintLabel.setHorizontalAlignment(SwingConstants.RIGHT);
            add(hintLabel, BorderLayout.NORTH);

            pack();
            setLocationRelativeTo(getParent());
            setMinimumSize(new Dimension(500, 300));
        }

        private void setFieldStyle(JTextField field) {
            field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(PRIMARY_COLOR, 1),
                    BorderFactory.createEmptyBorder(5, 5, 5, 5)
            ));
        }

        private void addField(JPanel panel, GridBagConstraints gbc, String label,
                              JComponent field, int row) {
            gbc.gridx = 0;
            gbc.gridy = row;
            gbc.gridwidth = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weighty = 0;
            JLabel lbl = new JLabel(label);
            lbl.setFont(new Font("Arial", Font.PLAIN, 12));
            panel.add(lbl, gbc);

            gbc.gridx = 1;
            gbc.gridwidth = 2;
            panel.add(field, gbc);
        }

        private boolean validateInput() {
            if (nameField.getText().trim().isEmpty()) {
                showValidationError("Введите ФИО клиента", nameField);
                return false;
            }

            String email = emailField.getText().trim();
            if (!email.isEmpty() && !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                showValidationError("Некорректный формат email", emailField);
                return false;
            }

            String phone = phoneField.getText().trim();
            if (!phone.isEmpty() && !phone.matches("^[+0-9\\s()-]*$")) {
                showValidationError("Некорректный формат телефона", phoneField);
                return false;
            }

            String discountStr = discountField.getText().trim();
            if (!discountStr.isEmpty()) {
                try {
                    BigDecimal discount = new BigDecimal(discountStr);
                    if (discount.compareTo(BigDecimal.ZERO) < 0 || discount.compareTo(new BigDecimal("100")) > 0) {
                        showValidationError("Скидка должна быть от 0 до 100%", discountField);
                        return false;
                    }
                } catch (NumberFormatException e) {
                    showValidationError("Некорректный формат скидки", discountField);
                    return false;
                }
            }

            return true;
        }

        private void showValidationError(String message, JTextField field) {
            JOptionPane.showMessageDialog(this,
                    message,
                    "Ошибка валидации",
                    JOptionPane.ERROR_MESSAGE);
            field.requestFocus();
        }

        private void saveCustomer() {
            try {
                Customer newCustomer = new Customer();
                newCustomer.setFullName(nameField.getText().trim());
                newCustomer.setPhone(phoneField.getText().trim());
                newCustomer.setEmail(emailField.getText().trim());
                newCustomer.setAddress(addressField.getText().trim());

                String discountStr = discountField.getText().trim();
                BigDecimal discount = discountStr.isEmpty() ? BigDecimal.ZERO : new BigDecimal(discountStr);
                newCustomer.setDiscount(discount);

                boolean success;

                if (customer != null) {
                    newCustomer.setCustomerId(customer.getCustomerId());
                    success = customerDAO.updateCustomer(newCustomer);
                } else {
                    success = customerDAO.addCustomer(newCustomer);
                }

                if (success) {
                    JOptionPane.showMessageDialog(CustomerDialog.this,
                            "Данные клиента сохранены",
                            "Успешно",
                            JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(CustomerDialog.this,
                            "Ошибка сохранения данных",
                            "Ошибка",
                            JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(CustomerDialog.this,
                        "Ошибка: " + e.getMessage(),
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
            }
        }

        public boolean isSaved() {
            return saved;
        }
    }
}