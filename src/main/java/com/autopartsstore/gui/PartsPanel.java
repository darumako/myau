package com.autopartsstore.gui;

import com.autopartsstore.dao.PartDAO;
import com.autopartsstore.model.Part;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;

public class PartsPanel extends JPanel {
    private PartDAO partDAO;
    private JTable partsTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    public PartsPanel() {
        partDAO = new PartDAO();
        initializeUI();
        loadParts();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Панель поиска
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchField = new JTextField(20);
        JButton searchButton = new JButton("Поиск");
        searchButton.addActionListener(e -> searchParts());
        JButton clearButton = new JButton("Сброс");
        clearButton.addActionListener(e -> {
            searchField.setText("");
            loadParts();
        });

        searchPanel.add(new JLabel("Поиск:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(clearButton);

        // Таблица с запчастями
        String[] columnNames = {"ID", "Артикул", "Название", "Цена покупки", "Цена продажи", "Остаток", "Мин. запас", "Место"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                switch (columnIndex) {
                    case 0: return Integer.class; // ID
                    case 3: return BigDecimal.class; // Цена покупки
                    case 4: return BigDecimal.class; // Цена продажи
                    case 5: return Integer.class; // Остаток
                    case 6: return Integer.class; // Мин. запас
                    default: return String.class;
                }
            }
        };

        partsTable = new JTable(tableModel);
        partsTable.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(partsTable);

        // Панель с кнопками
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton addButton = new JButton("Добавить");
        addButton.addActionListener(e -> showAddPartDialog());

        JButton editButton = new JButton("Редактировать");
        editButton.addActionListener(e -> editSelectedPart());

        JButton deleteButton = new JButton("Удалить");
        deleteButton.addActionListener(e -> deleteSelectedPart());

        // НОВАЯ КНОПКА: Статистика запчасти
        JButton statsButton = new JButton("Статистика запчасти");
        statsButton.addActionListener(e -> {
            int selectedRow = partsTable.getSelectedRow();
            if (selectedRow >= 0) {
                int partId = (int) tableModel.getValueAt(selectedRow, 0);
                showPartStatistics(partId);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Выберите запчасть для просмотра статистики",
                        "Внимание",
                        JOptionPane.WARNING_MESSAGE);
            }
        });

        JButton refreshButton = new JButton("Обновить");
        refreshButton.addActionListener(e -> loadParts());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(statsButton); // Добавляем кнопку статистики
        buttonPanel.add(refreshButton);

        // Расположение компонентов
        add(searchPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadParts() {
        tableModel.setRowCount(0);
        java.util.List<Part> parts = partDAO.getAllParts();
        for (Part part : parts) {
            tableModel.addRow(new Object[]{
                    part.getPartId(),
                    part.getSku(),
                    part.getName(),
                    part.getPurchasePrice(),
                    part.getSellingPrice(),
                    part.getQuantityInStock(),
                    part.getMinStockLevel(),
                    part.getLocationInStore()
            });
        }
    }

    private void searchParts() {
        String keyword = searchField.getText().trim();
        if (!keyword.isEmpty()) {
            tableModel.setRowCount(0);
            java.util.List<Part> parts = partDAO.searchParts(keyword);
            for (Part part : parts) {
                tableModel.addRow(new Object[]{
                        part.getPartId(),
                        part.getSku(),
                        part.getName(),
                        part.getPurchasePrice(),
                        part.getSellingPrice(),
                        part.getQuantityInStock(),
                        part.getMinStockLevel(),
                        part.getLocationInStore()
                });
            }
        }
    }

    private void showAddPartDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Добавить запчасть", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(10, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField skuField = new JTextField();
        JTextField nameField = new JTextField();
        JTextArea descArea = new JTextArea(3, 20);
        JScrollPane descScroll = new JScrollPane(descArea);
        JTextField categoryField = new JTextField();
        JTextField supplierField = new JTextField();
        JTextField purchasePriceField = new JTextField();
        JTextField sellingPriceField = new JTextField();
        JTextField quantityField = new JTextField();
        JTextField minStockField = new JTextField();
        JTextField locationField = new JTextField();

        formPanel.add(new JLabel("Артикул:"));
        formPanel.add(skuField);
        formPanel.add(new JLabel("Название:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Описание:"));
        formPanel.add(descScroll);
        formPanel.add(new JLabel("ID категории:"));
        formPanel.add(categoryField);
        formPanel.add(new JLabel("ID поставщика:"));
        formPanel.add(supplierField);
        formPanel.add(new JLabel("Цена покупки:"));
        formPanel.add(purchasePriceField);
        formPanel.add(new JLabel("Цена продажи:"));
        formPanel.add(sellingPriceField);
        formPanel.add(new JLabel("Количество:"));
        formPanel.add(quantityField);
        formPanel.add(new JLabel("Мин. запас:"));
        formPanel.add(minStockField);
        formPanel.add(new JLabel("Место на складе:"));
        formPanel.add(locationField);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("Сохранить");
        JButton cancelButton = new JButton("Отмена");

        saveButton.addActionListener(e -> {
            try {
                Part part = new Part();
                part.setSku(skuField.getText());
                part.setName(nameField.getText());
                part.setDescription(descArea.getText());
                part.setCategoryId(Integer.parseInt(categoryField.getText()));
                part.setSupplierId(Integer.parseInt(supplierField.getText()));
                part.setPurchasePrice(new BigDecimal(purchasePriceField.getText()));
                part.setSellingPrice(new BigDecimal(sellingPriceField.getText()));
                part.setQuantityInStock(Integer.parseInt(quantityField.getText()));
                part.setMinStockLevel(Integer.parseInt(minStockField.getText()));
                part.setLocationInStore(locationField.getText());

                if (partDAO.addPart(part)) {
                    JOptionPane.showMessageDialog(dialog, "Запчасть добавлена успешно!");
                    dialog.dispose();
                    loadParts();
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

    private void editSelectedPart() {
        int selectedRow = partsTable.getSelectedRow();
        if (selectedRow >= 0) {
            int partId = (int) tableModel.getValueAt(selectedRow, 0);
            Part part = partDAO.getPartById(partId);
            if (part != null) {
                showEditPartDialog(part);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Выберите запчасть для редактирования");
        }
    }

    private void showEditPartDialog(Part part) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Редактировать запчасть", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(10, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField skuField = new JTextField(part.getSku());
        JTextField nameField = new JTextField(part.getName());
        JTextArea descArea = new JTextArea(part.getDescription(), 3, 20);
        JScrollPane descScroll = new JScrollPane(descArea);
        JTextField categoryField = new JTextField(String.valueOf(part.getCategoryId()));
        JTextField supplierField = new JTextField(String.valueOf(part.getSupplierId()));
        JTextField purchasePriceField = new JTextField(part.getPurchasePrice().toString());
        JTextField sellingPriceField = new JTextField(part.getSellingPrice().toString());
        JTextField quantityField = new JTextField(String.valueOf(part.getQuantityInStock()));
        JTextField minStockField = new JTextField(String.valueOf(part.getMinStockLevel()));
        JTextField locationField = new JTextField(part.getLocationInStore());

        formPanel.add(new JLabel("Артикул:"));
        formPanel.add(skuField);
        formPanel.add(new JLabel("Название:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Описание:"));
        formPanel.add(descScroll);
        formPanel.add(new JLabel("ID категории:"));
        formPanel.add(categoryField);
        formPanel.add(new JLabel("ID поставщика:"));
        formPanel.add(supplierField);
        formPanel.add(new JLabel("Цена покупки:"));
        formPanel.add(purchasePriceField);
        formPanel.add(new JLabel("Цена продажи:"));
        formPanel.add(sellingPriceField);
        formPanel.add(new JLabel("Количество:"));
        formPanel.add(quantityField);
        formPanel.add(new JLabel("Мин. запас:"));
        formPanel.add(minStockField);
        formPanel.add(new JLabel("Место на складе:"));
        formPanel.add(locationField);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("Сохранить");
        JButton cancelButton = new JButton("Отмена");

        saveButton.addActionListener(e -> {
            try {
                part.setSku(skuField.getText());
                part.setName(nameField.getText());
                part.setDescription(descArea.getText());
                part.setCategoryId(Integer.parseInt(categoryField.getText()));
                part.setSupplierId(Integer.parseInt(supplierField.getText()));
                part.setPurchasePrice(new BigDecimal(purchasePriceField.getText()));
                part.setSellingPrice(new BigDecimal(sellingPriceField.getText()));
                part.setQuantityInStock(Integer.parseInt(quantityField.getText()));
                part.setMinStockLevel(Integer.parseInt(minStockField.getText()));
                part.setLocationInStore(locationField.getText());

                if (partDAO.updatePart(part)) {
                    JOptionPane.showMessageDialog(dialog, "Запчасть обновлена успешно!");
                    dialog.dispose();
                    loadParts();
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

    private void deleteSelectedPart() {
        int selectedRow = partsTable.getSelectedRow();
        if (selectedRow >= 0) {
            int partId = (int) tableModel.getValueAt(selectedRow, 0);
            String partName = (String) tableModel.getValueAt(selectedRow, 2);

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Вы уверены, что хотите удалить запчасть: " + partName + "?",
                    "Подтверждение удаления",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                if (partDAO.deletePart(partId)) {
                    JOptionPane.showMessageDialog(this, "Запчасть удалена успешно!");
                    loadParts();
                } else {
                    JOptionPane.showMessageDialog(this, "Не удалось удалить запчасть. Возможно, есть связанные заказы.",
                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Выберите запчасть для удаления");
        }
    }

    // НОВЫЙ МЕТОД: Показать статистику запчасти
    private void showPartStatistics(int partId) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Статистика запчасти", true);
        dialog.setSize(900, 700);
        dialog.setLocationRelativeTo(this);

        PartDetailStatisticsPanel statsPanel = new PartDetailStatisticsPanel(partId);
        dialog.add(statsPanel);
        dialog.setVisible(true);
    }
}