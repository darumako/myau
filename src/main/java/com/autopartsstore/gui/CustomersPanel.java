package com.autopartsstore.gui;

import com.autopartsstore.dao.CustomerDAO;
import com.autopartsstore.model.Customer;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;

public class CustomersPanel extends JPanel {
    private CustomerDAO customerDAO;
    private JTable customersTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    public CustomersPanel() {
        customerDAO = new CustomerDAO();
        initializeUI();
        loadCustomers();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Панель поиска
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchField = new JTextField(20);
        JButton searchButton = new JButton("Поиск");
        searchButton.addActionListener(e -> searchCustomers());
        JButton clearButton = new JButton("Сброс");
        clearButton.addActionListener(e -> {
            searchField.setText("");
            loadCustomers();
        });

        searchPanel.add(new JLabel("Поиск:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(clearButton);

        // Таблица с клиентами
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
        customersTable.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(customersTable);

        // Панель с кнопками
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton addButton = new JButton("Добавить");
        addButton.addActionListener(e -> showAddCustomerDialog());

        JButton editButton = new JButton("Редактировать");
        editButton.addActionListener(e -> editSelectedCustomer());

        JButton deleteButton = new JButton("Удалить");
        deleteButton.addActionListener(e -> deleteSelectedCustomer());

        // НОВАЯ КНОПКА: Статистика клиента
        JButton statsButton = new JButton("Статистика клиента");
        statsButton.addActionListener(e -> {
            int selectedRow = customersTable.getSelectedRow();
            if (selectedRow >= 0) {
                int customerId = (int) tableModel.getValueAt(selectedRow, 0);
                showCustomerStatistics(customerId);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Выберите клиента для просмотра статистики",
                        "Внимание",
                        JOptionPane.WARNING_MESSAGE);
            }
        });

        JButton vipButton = new JButton("VIP клиенты");
        vipButton.addActionListener(e -> showVipCustomers());

        JButton refreshButton = new JButton("Обновить");
        refreshButton.addActionListener(e -> loadCustomers());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(statsButton); // Добавляем кнопку статистики
        buttonPanel.add(vipButton);
        buttonPanel.add(refreshButton);

        // Расположение компонентов
        add(searchPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadCustomers() {
        tableModel.setRowCount(0);
        java.util.List<Customer> customers = customerDAO.getAllCustomers();
        for (Customer customer : customers) {
            tableModel.addRow(new Object[]{
                    customer.getCustomerId(),
                    customer.getFullName(),
                    customer.getPhone(),
                    customer.getEmail(),
                    customer.getAddress(),
                    customer.getDiscount()
            });
        }
    }

    private void searchCustomers() {
        String keyword = searchField.getText().trim();
        if (!keyword.isEmpty()) {
            tableModel.setRowCount(0);
            java.util.List<Customer> customers = customerDAO.searchCustomers(keyword);
            for (Customer customer : customers) {
                tableModel.addRow(new Object[]{
                        customer.getCustomerId(),
                        customer.getFullName(),
                        customer.getPhone(),
                        customer.getEmail(),
                        customer.getAddress(),
                        customer.getDiscount()
                });
            }
        }
    }

    private void showAddCustomerDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Добавить клиента", true);
        dialog.setSize(500, 350);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField nameField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField addressField = new JTextField();
        JTextField discountField = new JTextField("0");

        formPanel.add(new JLabel("ФИО:*"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Телефон:"));
        formPanel.add(phoneField);
        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailField);
        formPanel.add(new JLabel("Адрес:"));
        formPanel.add(addressField);
        formPanel.add(new JLabel("Скидка (%):"));
        formPanel.add(discountField);
        formPanel.add(new JLabel("* - обязательные поля"));
        formPanel.add(new JLabel(""));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("Сохранить");
        JButton cancelButton = new JButton("Отмена");

        saveButton.addActionListener(e -> {
            try {
                if (nameField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "ФИО обязательно для заполнения!", "Ошибка", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Customer customer = new Customer();
                customer.setFullName(nameField.getText());
                customer.setPhone(phoneField.getText());
                customer.setEmail(emailField.getText());
                customer.setAddress(addressField.getText());

                try {
                    BigDecimal discount = new BigDecimal(discountField.getText());
                    customer.setDiscount(discount);
                } catch (NumberFormatException ex) {
                    customer.setDiscount(BigDecimal.ZERO);
                }

                if (customerDAO.addCustomer(customer)) {
                    JOptionPane.showMessageDialog(dialog, "Клиент добавлен успешно!");
                    dialog.dispose();
                    loadCustomers();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Не удалось добавить клиента", "Ошибка", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Ошибка: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void editSelectedCustomer() {
        int selectedRow = customersTable.getSelectedRow();
        if (selectedRow >= 0) {
            int customerId = (int) tableModel.getValueAt(selectedRow, 0);
            Customer customer = customerDAO.getCustomerById(customerId);
            if (customer != null) {
                showEditCustomerDialog(customer);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Выберите клиента для редактирования");
        }
    }

    private void showEditCustomerDialog(Customer customer) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Редактировать клиента", true);
        dialog.setSize(500, 350);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField nameField = new JTextField(customer.getFullName());
        JTextField phoneField = new JTextField(customer.getPhone());
        JTextField emailField = new JTextField(customer.getEmail());
        JTextField addressField = new JTextField(customer.getAddress());
        JTextField discountField = new JTextField(customer.getDiscount().toString());

        formPanel.add(new JLabel("ФИО:*"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Телефон:"));
        formPanel.add(phoneField);
        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailField);
        formPanel.add(new JLabel("Адрес:"));
        formPanel.add(addressField);
        formPanel.add(new JLabel("Скидка (%):"));
        formPanel.add(discountField);
        formPanel.add(new JLabel("* - обязательные поля"));
        formPanel.add(new JLabel(""));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("Сохранить");
        JButton cancelButton = new JButton("Отмена");

        saveButton.addActionListener(e -> {
            try {
                if (nameField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "ФИО обязательно для заполнения!", "Ошибка", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                customer.setFullName(nameField.getText());
                customer.setPhone(phoneField.getText());
                customer.setEmail(emailField.getText());
                customer.setAddress(addressField.getText());

                try {
                    BigDecimal discount = new BigDecimal(discountField.getText());
                    customer.setDiscount(discount);
                } catch (NumberFormatException ex) {
                    customer.setDiscount(BigDecimal.ZERO);
                }

                if (customerDAO.updateCustomer(customer)) {
                    JOptionPane.showMessageDialog(dialog, "Клиент обновлен успешно!");
                    dialog.dispose();
                    loadCustomers();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Не удалось обновить клиента", "Ошибка", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Ошибка: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void deleteSelectedCustomer() {
        int selectedRow = customersTable.getSelectedRow();
        if (selectedRow >= 0) {
            int customerId = (int) tableModel.getValueAt(selectedRow, 0);
            String customerName = (String) tableModel.getValueAt(selectedRow, 1);

            // Проверяем, есть ли связанные заказы
            if (customerDAO.hasRelatedOrders(customerId)) {
                String orderDetails = customerDAO.getOrderDetails(customerId);
                JTextArea textArea = new JTextArea(orderDetails);
                textArea.setEditable(false);
                textArea.setLineWrap(true);
                textArea.setWrapStyleWord(true);

                JScrollPane scrollPane = new JScrollPane(textArea);
                scrollPane.setPreferredSize(new Dimension(400, 200));

                JOptionPane.showMessageDialog(this,
                        new Object[]{"Нельзя удалить клиента " + customerName + ", т.к. у него есть заказы:", scrollPane},
                        "Невозможно удалить",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Вы уверены, что хотите удалить клиента: " + customerName + "?",
                    "Подтверждение удаления",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                if (customerDAO.deleteCustomer(customerId)) {
                    JOptionPane.showMessageDialog(this, "Клиент удален успешно!");
                    loadCustomers();
                } else {
                    JOptionPane.showMessageDialog(this, "Не удалось удалить клиента",
                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Выберите клиента для удаления");
        }
    }

    private void showVipCustomers() {
        java.util.List<Customer> vipCustomers = customerDAO.getVipCustomers();

        if (vipCustomers.isEmpty()) {
            JOptionPane.showMessageDialog(this, "VIP клиенты не найдены");
            return;
        }

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "VIP клиенты", true);
        dialog.setSize(600, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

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
                    customer.getPhone(),
                    customer.getEmail(),
                    customer.getDiscount(),
                    customer.getTotalOrders()
            });
        }

        JTable vipTable = new JTable(vipModel);
        vipTable.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(vipTable);

        dialog.add(scrollPane, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    // НОВЫЙ МЕТОД: Показать статистику клиента
    private void showCustomerStatistics(int customerId) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Статистика клиента", true);
        dialog.setSize(1000, 800);
        dialog.setLocationRelativeTo(this);

        CustomerDetailStatisticsPanel statsPanel = new CustomerDetailStatisticsPanel(customerId);
        dialog.add(statsPanel);
        dialog.setVisible(true);
    }
}