package com.autopartsstore.gui;

import com.autopartsstore.dao.CustomerDAO;
import com.autopartsstore.model.Customer;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CustomerSelectionDialog extends JDialog {
    private JTable customersTable;
    private DefaultTableModel tableModel;
    private int selectedCustomerId = -1;

    public CustomerSelectionDialog(JFrame parent) {
        super(parent, "Выбор клиента", true);
        setSize(600, 400);
        setLocationRelativeTo(parent);
        initUI();
        loadCustomers();
    }

    private void initUI() {
        // Создаем главную панель с отступами
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columns = {"ID", "ФИО", "Телефон", "Email"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        customersTable = new JTable(tableModel);
        customersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        customersTable.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(customersTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Список клиентов"));

        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton selectButton = new JButton("Выбрать");
        selectButton.addActionListener(e -> selectCustomer());
        JButton cancelButton = new JButton("Отмена");
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(selectButton);
        buttonPanel.add(cancelButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Добавляем главную панель в диалог
        setContentPane(mainPanel);

        // Ускорители клавиш
        getRootPane().registerKeyboardAction(
                e -> selectCustomer(),
                KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ENTER, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        getRootPane().registerKeyboardAction(
                e -> dispose(),
                KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );
    }

    private void loadCustomers() {
        CustomerDAO customerDAO = new CustomerDAO();
        List<Customer> customers = customerDAO.getAllCustomers();

        for (Customer customer : customers) {
            tableModel.addRow(new Object[]{
                    customer.getCustomerId(),
                    customer.getFullName(),
                    customer.getPhone(),
                    customer.getEmail()
            });
        }
    }

    private void selectCustomer() {
        int row = customersTable.getSelectedRow();
        if (row >= 0) {
            selectedCustomerId = (int) tableModel.getValueAt(row, 0);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Выберите клиента из таблицы",
                    "Предупреждение",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    public int getSelectedCustomerId() {
        return selectedCustomerId;
    }
}