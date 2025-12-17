package com.autopartsstore.gui;

import com.autopartsstore.dao.CustomerDAO;
import com.autopartsstore.model.Customer;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

public class CustomersPanel extends JPanel {
    private JTable customersTable;
    private DefaultTableModel tableModel;
    private CustomerDAO customerDAO;
    private JTextField searchField;
    private JLabel statusLabel;

    public CustomersPanel() {
        customerDAO = new CustomerDAO();
        setLayout(new BorderLayout(10, 10));
        initUI();
        loadCustomers();
    }

    private void initUI() {
        // Панель поиска и статуса
        JPanel topPanel = new JPanel(new BorderLayout());

        // Панель поиска
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Поиск клиента:"));

        searchField = new JTextField(20);
        searchPanel.add(searchField);

        JButton searchButton = new JButton("🔍 Найти");
        searchButton.addActionListener(e -> searchCustomers());
        searchPanel.add(searchButton);

        JButton clearButton = new JButton("🗑️ Очистить");
        clearButton.addActionListener(e -> {
            searchField.setText("");
            loadCustomers();
        });
        searchPanel.add(clearButton);

        topPanel.add(searchPanel, BorderLayout.WEST);

        // Статус
        statusLabel = new JLabel(" Готов");
        topPanel.add(statusLabel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Таблица клиентов
        String[] columns = {"ID", "ФИО", "Телефон", "Email", "Скидка", "VIP", "Зарегистрирован"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Integer.class;
                if (columnIndex == 4) return BigDecimal.class;
                if (columnIndex == 5) return Boolean.class;
                return String.class;
            }
        };

        customersTable = new JTable(tableModel);
        customersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        customersTable.setRowHeight(25);

        // Настройка ширины колонок
        customersTable.getColumnModel().getColumn(0).setPreferredWidth(50);    // ID
        customersTable.getColumnModel().getColumn(1).setPreferredWidth(150);   // ФИО
        customersTable.getColumnModel().getColumn(2).setPreferredWidth(100);   // Телефон
        customersTable.getColumnModel().getColumn(3).setPreferredWidth(150);   // Email
        customersTable.getColumnModel().getColumn(4).setPreferredWidth(80);    // Скидка
        customersTable.getColumnModel().getColumn(5).setPreferredWidth(50);    // VIP
        customersTable.getColumnModel().getColumn(6).setPreferredWidth(120);   // Дата регистрации

        // Подсветка VIP клиентов
        customersTable.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value,
                        isSelected, hasFocus, row, column);

                // Проверяем, является ли клиент VIP (столбец 5)
                Boolean isVip = (Boolean) table.getValueAt(row, 5);

                if (Boolean.TRUE.equals(isVip)) {
                    c.setBackground(new Color(255, 255, 200)); // Светло-желтый для VIP
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                } else if (isSelected) {
                    c.setBackground(table.getSelectionBackground());
                } else {
                    c.setBackground(table.getBackground());
                }

                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(customersTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Список клиентов"));
        add(scrollPane, BorderLayout.CENTER);

        // Панель кнопок управления
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // Кнопка добавления
        JButton addButton = new JButton("➕ Добавить");
        addButton.addActionListener(e -> showAddDialog());
        buttonPanel.add(addButton);

        // Кнопка редактирования
        JButton editButton = new JButton("✏️ Редактировать");
        editButton.addActionListener(e -> showEditDialog());
        buttonPanel.add(editButton);

        // Кнопка удаления
        JButton deleteButton = new JButton("🗑️ Удалить");
        deleteButton.setForeground(Color.WHITE);
        deleteButton.setBackground(new Color(220, 80, 80));
        deleteButton.addActionListener(e -> deleteSelectedCustomer());
        buttonPanel.add(deleteButton);

        // Кнопка обновления
        JButton refreshButton = new JButton("🔄 Обновить");
        refreshButton.addActionListener(e -> loadCustomers());
        buttonPanel.add(refreshButton);

        // Кнопка VIP клиентов
        JButton vipButton = new JButton("⭐ VIP клиенты");
        vipButton.addActionListener(e -> showVipCustomers());
        buttonPanel.add(vipButton);

        // Кнопка статистики
        JButton statsButton = new JButton("📊 Статистика");
        statsButton.addActionListener(e -> showStatistics());
        buttonPanel.add(statsButton);

        // Кнопка скидки
        JButton discountButton = new JButton("🎁 Установить скидку");
        discountButton.addActionListener(e -> setCustomerDiscount());
        buttonPanel.add(discountButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // Контекстное меню для таблицы
        createContextMenu();
    }

    private void createContextMenu() {
        JPopupMenu contextMenu = new JPopupMenu();

        JMenuItem addItem = new JMenuItem("Добавить клиента");
        addItem.addActionListener(e -> showAddDialog());
        contextMenu.add(addItem);

        JMenuItem editItem = new JMenuItem("Редактировать");
        editItem.addActionListener(e -> showEditDialog());
        contextMenu.add(editItem);

        JMenuItem deleteItem = new JMenuItem("Удалить");
        deleteItem.addActionListener(e -> deleteSelectedCustomer());
        contextMenu.add(deleteItem);

        contextMenu.addSeparator();

        JMenuItem vipItem = new JMenuItem("Показать VIP");
        vipItem.addActionListener(e -> showVipCustomers());
        contextMenu.add(vipItem);

        JMenuItem discountItem = new JMenuItem("Установить скидку");
        discountItem.addActionListener(e -> setCustomerDiscount());
        contextMenu.add(discountItem);

        JMenuItem statsItem = new JMenuItem("Статистика");
        statsItem.addActionListener(e -> showStatistics());
        contextMenu.add(statsItem);

        contextMenu.addSeparator();

        JMenuItem refreshItem = new JMenuItem("Обновить список");
        refreshItem.addActionListener(e -> loadCustomers());
        contextMenu.add(refreshItem);

        customersTable.setComponentPopupMenu(contextMenu);
    }

    private void loadCustomers() {
        SwingUtilities.invokeLater(() -> {
            tableModel.setRowCount(0);
            statusLabel.setText(" Загрузка...");

            List<Customer> customers = customerDAO.getAllCustomers();

            for (Customer customer : customers) {
                // Получаем статистику по заказам для определения VIP
                boolean isVip = customer.isVip();

                Object[] row = {
                        customer.getCustomerId(),
                        customer.getFullName(),
                        customer.getPhone() != null ? customer.getPhone() : "Не указан",
                        customer.getEmail() != null ? customer.getEmail() : "Не указан",
                        customer.getDiscount(),
                        isVip,
                        customer.getCreatedAt() != null ?
                                customer.getCreatedAt().toString().substring(0, 16) : "Неизвестно"
                };
                tableModel.addRow(row);
            }

            statusLabel.setText(" Загружено: " + customers.size() + " клиентов");
            updateStatusBar();
        });
    }

    private void updateStatusBar() {
        int total = tableModel.getRowCount();
        int vipCount = 0;
        int withDiscount = 0;

        for (int i = 0; i < total; i++) {
            Boolean isVip = (Boolean) tableModel.getValueAt(i, 5);
            BigDecimal discount = (BigDecimal) tableModel.getValueAt(i, 4);

            if (Boolean.TRUE.equals(isVip)) vipCount++;
            if (discount.compareTo(BigDecimal.ZERO) > 0) withDiscount++;
        }

        String status = String.format(" Всего: %d | VIP: %d | Со скидкой: %d",
                total, vipCount, withDiscount);
        statusLabel.setText(status);
    }

    private void searchCustomers() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            loadCustomers();
            return;
        }

        tableModel.setRowCount(0);
        List<Customer> customers = customerDAO.searchCustomers(keyword);

        for (Customer customer : customers) {
            boolean isVip = customer.isVip();

            Object[] row = {
                    customer.getCustomerId(),
                    customer.getFullName(),
                    customer.getPhone() != null ? customer.getPhone() : "Не указан",
                    customer.getEmail() != null ? customer.getEmail() : "Не указан",
                    customer.getDiscount(),
                    isVip,
                    customer.getCreatedAt() != null ?
                            customer.getCreatedAt().toString().substring(0, 16) : "Неизвестно"
            };
            tableModel.addRow(row);
        }

        statusLabel.setText(" Найдено: " + customers.size() + " клиентов");

        if (customers.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "По запросу '" + keyword + "' ничего не найдено",
                    "Результаты поиска",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showAddDialog() {
        CustomerDialog dialog = new CustomerDialog((Frame) SwingUtilities.getWindowAncestor(this),
                "Добавить нового клиента", null);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            loadCustomers();
        }
    }

    private void showEditDialog() {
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
        String phone = (String) tableModel.getValueAt(selectedRow, 2);

        // Диалог подтверждения удаления
        int confirm = showDeleteConfirmationDialog(customerName, phone, customerId);

        if (confirm == JOptionPane.YES_OPTION) {
            // Пробуем удалить
            boolean deleted = customerDAO.deleteCustomer(customerId);

            if (deleted) {
                // Удаляем строку из таблицы
                tableModel.removeRow(selectedRow);

                // Показываем сообщение об успехе
                JOptionPane.showMessageDialog(this,
                        "Клиент успешно удален:\n" +
                                "ID: " + customerId + "\n" +
                                "ФИО: " + customerName + "\n" +
                                "Телефон: " + phone,
                        "Успешно удалено",
                        JOptionPane.INFORMATION_MESSAGE);

                statusLabel.setText(" Удален: " + customerName);

                // Если после удаления таблица пустая, обновляем статус
                if (tableModel.getRowCount() == 0) {
                    statusLabel.setText(" Нет клиентов");
                }

            } else {
                // Сообщение об ошибке
                JOptionPane.showMessageDialog(this,
                        "Не удалось удалить клиента.\n" +
                                "Возможные причины:\n" +
                                "1. Есть связанные заказы у этого клиента\n" +
                                "2. Ошибка базы данных\n" +
                                "3. Клиент не найден",
                        "Ошибка удаления",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private int showDeleteConfirmationDialog(String name, String phone, int id) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JLabel iconLabel = new JLabel();
        iconLabel.setIcon(UIManager.getIcon("OptionPane.warningIcon"));
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JTextArea textArea = new JTextArea(
                "ВНИМАНИЕ! УДАЛЕНИЕ КЛИЕНТА\n\n" +
                        "ID: " + id + "\n" +
                        "ФИО: " + name + "\n" +
                        "Телефон: " + phone + "\n\n" +
                        "Проверьте, что у этого клиента нет связанных заказов!\n" +
                        "Это действие невозможно отменить!"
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
        tableModel.setRowCount(0);

        List<Customer> vipCustomers = customerDAO.getVipCustomers();

        for (Customer customer : vipCustomers) {
            Object[] row = {
                    customer.getCustomerId(),
                    customer.getFullName(),
                    customer.getPhone() != null ? customer.getPhone() : "Не указан",
                    customer.getEmail() != null ? customer.getEmail() : "Не указан",
                    customer.getDiscount(),
                    true, // Все они VIP
                    customer.getCreatedAt() != null ?
                            customer.getCreatedAt().toString().substring(0, 16) : "Неизвестно"
            };
            tableModel.addRow(row);
        }

        statusLabel.setText(" VIP клиентов: " + vipCustomers.size());

        if (vipCustomers.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Нет VIP клиентов",
                    "Информация",
                    JOptionPane.INFORMATION_MESSAGE);
            loadCustomers();
        }
    }

    private void showStatistics() {
        String stats = customerDAO.getCustomersStatistics();

        JTextArea textArea = new JTextArea(stats);
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 300));

        JOptionPane.showMessageDialog(this, scrollPane,
                "Статистика по клиентам",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void setCustomerDiscount() {
        int selectedRow = customersTable.getSelectedRow();
        if (selectedRow == -1) {
            showNoSelectionError("Выберите клиента для установки скидки");
            return;
        }

        int customerId = (int) tableModel.getValueAt(selectedRow, 0);
        String customerName = (String) tableModel.getValueAt(selectedRow, 1);
        BigDecimal currentDiscount = (BigDecimal) tableModel.getValueAt(selectedRow, 4);

        // Диалог для ввода скидки
        String discountStr = JOptionPane.showInputDialog(this,
                "Установите скидку для клиента:\n" +
                        "ФИО: " + customerName + "\n" +
                        "Текущая скидка: " + currentDiscount + "%\n\n" +
                        "Введите новую скидку (0-100%):",
                currentDiscount.toString());

        if (discountStr != null && !discountStr.trim().isEmpty()) {
            try {
                BigDecimal newDiscount = new BigDecimal(discountStr.trim());

                if (newDiscount.compareTo(BigDecimal.ZERO) < 0 || newDiscount.compareTo(new BigDecimal("100")) > 0) {
                    JOptionPane.showMessageDialog(this,
                            "Скидка должна быть от 0 до 100%",
                            "Ошибка",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                boolean updated = customerDAO.updateCustomerDiscount(customerId, newDiscount);

                if (updated) {
                    tableModel.setValueAt(newDiscount, selectedRow, 4);

                    // Обновляем статус VIP
                    boolean isVip = newDiscount.compareTo(new BigDecimal("10")) >= 0;
                    tableModel.setValueAt(isVip, selectedRow, 5);

                    JOptionPane.showMessageDialog(this,
                            "Скидка для клиента " + customerName + " установлена: " + newDiscount + "%",
                            "Успешно",
                            JOptionPane.INFORMATION_MESSAGE);
                }

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                        "Некорректное значение скидки",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showNoSelectionError(String message) {
        JOptionPane.showMessageDialog(this,
                message,
                "Не выбран клиент",
                JOptionPane.WARNING_MESSAGE);
    }

    // Внутренний класс для диалога добавления/редактирования клиентов
    private class CustomerDialog extends JDialog {
        private JTextField nameField, phoneField, emailField;
        private JTextArea addressArea;
        private JTextField discountField;
        private boolean saved = false;
        private Customer customer;

        public CustomerDialog(Frame parent, String title, Customer customer) {
            super(parent, title, true);
            this.customer = customer;
            initDialog();
        }

        private void initDialog() {
            setLayout(new BorderLayout(10, 10));

            // Основная панель с полями
            JPanel fieldsPanel = new JPanel(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1.0;

            // Поля формы
            nameField = new JTextField(30);
            phoneField = new JTextField(30);
            emailField = new JTextField(30);
            addressArea = new JTextArea(3, 30);
            discountField = new JTextField(10);

            JScrollPane addressScroll = new JScrollPane(addressArea);

            // Если редактируем существующего клиента - заполняем поля
            if (customer != null) {
                nameField.setText(customer.getFullName());
                phoneField.setText(customer.getPhone() != null ? customer.getPhone() : "");
                emailField.setText(customer.getEmail() != null ? customer.getEmail() : "");
                addressArea.setText(customer.getAddress() != null ? customer.getAddress() : "");
                discountField.setText(customer.getDiscount().toString());
            } else {
                discountField.setText("0");
            }

            // Расположение полей
            int row = 0;

            addField(fieldsPanel, gbc, "ФИО *:", nameField, row++);
            addField(fieldsPanel, gbc, "Телефон:", phoneField, row++);
            addField(fieldsPanel, gbc, "Email:", emailField, row++);

            gbc.gridx = 0;
            gbc.gridy = row;
            gbc.gridwidth = 1;
            fieldsPanel.add(new JLabel("Адрес:"), gbc);

            gbc.gridx = 1;
            gbc.gridwidth = 2;
            gbc.fill = GridBagConstraints.BOTH;
            gbc.weighty = 1.0;
            fieldsPanel.add(addressScroll, gbc);

            row++;
            gbc.gridx = 0;
            gbc.gridy = row;
            gbc.gridwidth = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weighty = 0;
            fieldsPanel.add(new JLabel("Скидка (%):"), gbc);

            gbc.gridx = 1;
            fieldsPanel.add(discountField, gbc);

            // Панель с кнопками
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

            JButton saveButton = new JButton("💾 Сохранить");
            JButton cancelButton = new JButton("❌ Отмена");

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

            // Сборка диалога
            add(fieldsPanel, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);

            // Подсказка
            JLabel hintLabel = new JLabel("* - обязательные поля. Скидка от 0 до 100%");
            hintLabel.setFont(new Font("Arial", Font.ITALIC, 10));
            hintLabel.setHorizontalAlignment(SwingConstants.RIGHT);
            add(hintLabel, BorderLayout.NORTH);

            pack();
            setLocationRelativeTo(getParent());
            setMinimumSize(new Dimension(500, 400));
        }

        private void addField(JPanel panel, GridBagConstraints gbc, String label,
                              JComponent field, int row) {
            gbc.gridx = 0;
            gbc.gridy = row;
            gbc.gridwidth = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weighty = 0;
            panel.add(new JLabel(label), gbc);

            gbc.gridx = 1;
            gbc.gridwidth = 2;
            panel.add(field, gbc);
        }

        private boolean validateInput() {
            // Проверка ФИО
            if (nameField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Введите ФИО клиента",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
                nameField.requestFocus();
                return false;
            }

            // Проверка телефона (если введен)
            String phone = phoneField.getText().trim();
            if (!phone.isEmpty() && !phone.matches("^\\+?[0-9\\s\\-\\(\\)]{7,}$")) {
                JOptionPane.showMessageDialog(this,
                        "Некорректный формат телефона",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
                phoneField.requestFocus();
                return false;
            }

            // Проверка email (если введен)
            String email = emailField.getText().trim();
            if (!email.isEmpty() && !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                JOptionPane.showMessageDialog(this,
                        "Некорректный формат email",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
                emailField.requestFocus();
                return false;
            }

            // Проверка скидки
            try {
                BigDecimal discount = new BigDecimal(discountField.getText().trim());
                if (discount.compareTo(BigDecimal.ZERO) < 0 || discount.compareTo(new BigDecimal("100")) > 0) {
                    JOptionPane.showMessageDialog(this,
                            "Скидка должна быть от 0 до 100%",
                            "Ошибка",
                            JOptionPane.ERROR_MESSAGE);
                    discountField.requestFocus();
                    return false;
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                        "Некорректное значение скидки",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
                discountField.requestFocus();
                return false;
            }

            return true;
        }

        private void saveCustomer() {
            Customer newCustomer = new Customer();
            newCustomer.setFullName(nameField.getText().trim());
            newCustomer.setPhone(phoneField.getText().trim());
            newCustomer.setEmail(emailField.getText().trim());
            newCustomer.setAddress(addressArea.getText().trim());
            newCustomer.setDiscount(new BigDecimal(discountField.getText().trim()));

            boolean success;

            if (customer != null) {
                // Редактирование существующего
                newCustomer.setCustomerId(customer.getCustomerId());
                success = customerDAO.updateCustomer(newCustomer);
            } else {
                // Добавление нового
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
        }

        public boolean isSaved() {
            return saved;
        }
    }
}