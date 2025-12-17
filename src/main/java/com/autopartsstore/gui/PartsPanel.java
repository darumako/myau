package com.autopartsstore.gui;

import com.autopartsstore.dao.PartDAO;
import com.autopartsstore.model.Part;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

public class PartsPanel extends JPanel {
    private JTable partsTable;
    private DefaultTableModel tableModel;
    private PartDAO partDAO;
    private JTextField searchField;

    public PartsPanel() {
        partDAO = new PartDAO();
        setLayout(new BorderLayout(10, 10));
        initUI();
        loadParts();
    }

    private void initUI() {
        // Панель поиска
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Поиск:"));

        searchField = new JTextField(20);
        searchPanel.add(searchField);

        JButton searchButton = new JButton("Найти");
        searchButton.addActionListener(e -> searchParts());
        searchPanel.add(searchButton);

        JButton clearButton = new JButton("Сброс");
        clearButton.addActionListener(e -> {
            searchField.setText("");
            loadParts();
        });
        searchPanel.add(clearButton);

        add(searchPanel, BorderLayout.NORTH);

        // Таблица с данными
        String[] columns = {"ID", "Артикул", "Название", "Цена покупки", "Цена продажи",
                "Количество", "Мин. запас", "Место"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Таблица не редактируемая напрямую
            }
        };

        partsTable = new JTable(tableModel);
        partsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        partsTable.getColumnModel().getColumn(0).setPreferredWidth(50);   // ID
        partsTable.getColumnModel().getColumn(1).setPreferredWidth(100);  // Артикул
        partsTable.getColumnModel().getColumn(2).setPreferredWidth(200);  // Название
        partsTable.getColumnModel().getColumn(3).setPreferredWidth(100);  // Цена покупки
        partsTable.getColumnModel().getColumn(4).setPreferredWidth(100);  // Цена продажи
        partsTable.getColumnModel().getColumn(5).setPreferredWidth(80);   // Количество
        partsTable.getColumnModel().getColumn(6).setPreferredWidth(80);   // Мин. запас
        partsTable.getColumnModel().getColumn(7).setPreferredWidth(80);   // Место

        JScrollPane scrollPane = new JScrollPane(partsTable);
        add(scrollPane, BorderLayout.CENTER);

        // Панель кнопок
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton addButton = new JButton("Добавить");
        addButton.addActionListener(e -> showAddDialog());
        buttonPanel.add(addButton);

        JButton editButton = new JButton("Редактировать");
        editButton.addActionListener(e -> showEditDialog());
        buttonPanel.add(editButton);

        JButton deleteButton = new JButton("Удалить");
        deleteButton.addActionListener(e -> deletePart());
        buttonPanel.add(deleteButton);

        JButton refreshButton = new JButton("Обновить");
        refreshButton.addActionListener(e -> loadParts());
        buttonPanel.add(refreshButton);

        JButton lowStockButton = new JButton("Низкий запас");
        lowStockButton.addActionListener(e -> showLowStock());
        buttonPanel.add(lowStockButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadParts() {
        tableModel.setRowCount(0); // Очищаем таблицу

        List<Part> parts = partDAO.getAllParts();
        for (Part part : parts) {
            Object[] row = {
                    part.getPartId(),
                    part.getSku(),
                    part.getName(),
                    part.getPurchasePrice() + " руб.",
                    part.getSellingPrice() + " руб.",
                    part.getQuantityInStock(),
                    part.getMinStockLevel(),
                    part.getLocationInStore()
            };
            tableModel.addRow(row);
        }

        // Подсвечиваем строки с низким запасом
        highlightLowStock();
    }

    private void searchParts() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            loadParts();
            return;
        }

        tableModel.setRowCount(0);
        List<Part> parts = partDAO.searchParts(keyword);

        for (Part part : parts) {
            Object[] row = {
                    part.getPartId(),
                    part.getSku(),
                    part.getName(),
                    part.getPurchasePrice() + " руб.",
                    part.getSellingPrice() + " руб.",
                    part.getQuantityInStock(),
                    part.getMinStockLevel(),
                    part.getLocationInStore()
            };
            tableModel.addRow(row);
        }

        highlightLowStock();

        JOptionPane.showMessageDialog(this,
                "Найдено запчастей: " + parts.size(),
                "Результаты поиска",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void highlightLowStock() {
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            int quantity = (int) tableModel.getValueAt(i, 5);
            int minStock = (int) tableModel.getValueAt(i, 6);

            if (quantity <= minStock) {
                partsTable.setRowSelectionInterval(i, i);
            }
        }
    }

    private void showAddDialog() {
        PartDialog dialog = new PartDialog((Frame) SwingUtilities.getWindowAncestor(this),
                "Добавить запчасть", null);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            loadParts(); // Обновляем таблицу
        }
    }

    private void showEditDialog() {
        int selectedRow = partsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Выберите запчасть для редактирования",
                    "Внимание",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int partId = (int) tableModel.getValueAt(selectedRow, 0);

        // Здесь нужно получить запчасть по ID из базы данных
        // Пока используем заглушку
        JOptionPane.showMessageDialog(this,
                "Редактирование запчасти ID: " + partId + "\n" +
                        "Функция в разработке",
                "Информация",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void deletePart() {
        int selectedRow = partsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Выберите запчасть для удаления",
                    "Внимание",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int partId = (int) tableModel.getValueAt(selectedRow, 0);
        String partName = (String) tableModel.getValueAt(selectedRow, 2);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Удалить запчасть: " + partName + "?\n" +
                        "ID: " + partId,
                "Подтверждение удаления",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            // Здесь должна быть логика удаления из базы данных
            // partDAO.deletePart(partId);

            tableModel.removeRow(selectedRow);
            JOptionPane.showMessageDialog(this,
                    "Запчасть удалена (временно из таблицы)",
                    "Успешно",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showLowStock() {
        tableModel.setRowCount(0);

        // Пока заглушка - показываем все запчасти
        List<Part> parts = partDAO.getAllParts();

        int lowStockCount = 0;
        for (Part part : parts) {
            if (part.getQuantityInStock() <= part.getMinStockLevel()) {
                lowStockCount++;
                Object[] row = {
                        part.getPartId(),
                        part.getSku(),
                        part.getName(),
                        part.getPurchasePrice() + " руб.",
                        part.getSellingPrice() + " руб.",
                        part.getQuantityInStock(),
                        part.getMinStockLevel(),
                        part.getLocationInStore()
                };
                tableModel.addRow(row);
            }
        }

        if (lowStockCount == 0) {
            JOptionPane.showMessageDialog(this,
                    "Нет запчастей с низким запасом",
                    "Информация",
                    JOptionPane.INFORMATION_MESSAGE);
            loadParts(); // Возвращаем полный список
        }
    }

    // Внутренний класс для диалога добавления/редактирования
    private class PartDialog extends JDialog {
        private JTextField skuField, nameField, descField;
        private JTextField purchasePriceField, sellingPriceField;
        private JTextField quantityField, minStockField, locationField;
        private JComboBox<String> categoryCombo, supplierCombo;
        private boolean saved = false;

        public PartDialog(Frame parent, String title, Part part) {
            super(parent, title, true);
            setLayout(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.fill = GridBagConstraints.HORIZONTAL;

            // Поля формы
            skuField = new JTextField(20);
            nameField = new JTextField(20);
            descField = new JTextField(20);
            purchasePriceField = new JTextField(20);
            sellingPriceField = new JTextField(20);
            quantityField = new JTextField(20);
            minStockField = new JTextField(20);
            locationField = new JTextField(20);

            // Выпадающие списки (пока заглушки)
            categoryCombo = new JComboBox<>(new String[]{"Тормоза", "Двигатель", "Электрика", "Подвеска", "Кузов"});
            supplierCombo = new JComboBox<>(new String[]{"AutoParts Supply", "CarTech Components", "MotoMaster Ltd."});

            // Если редактируем существующую запчасть - заполняем поля
            if (part != null) {
                skuField.setText(part.getSku());
                nameField.setText(part.getName());
                descField.setText(part.getDescription());
                purchasePriceField.setText(part.getPurchasePrice().toString());
                sellingPriceField.setText(part.getSellingPrice().toString());
                quantityField.setText(String.valueOf(part.getQuantityInStock()));
                minStockField.setText(String.valueOf(part.getMinStockLevel()));
                locationField.setText(part.getLocationInStore());
            }

            // Расположение полей на форме
            int row = 0;

            addField(gbc, "Артикул:", skuField, row++);
            addField(gbc, "Название:", nameField, row++);
            addField(gbc, "Описание:", descField, row++);
            addField(gbc, "Категория:", categoryCombo, row++);
            addField(gbc, "Поставщик:", supplierCombo, row++);
            addField(gbc, "Цена покупки:", purchasePriceField, row++);
            addField(gbc, "Цена продажи:", sellingPriceField, row++);
            addField(gbc, "Количество:", quantityField, row++);
            addField(gbc, "Мин. запас:", minStockField, row++);
            addField(gbc, "Место хранения:", locationField, row++);

            // Кнопки
            gbc.gridx = 0;
            gbc.gridy = row;
            gbc.gridwidth = 2;
            gbc.fill = GridBagConstraints.NONE;
            gbc.anchor = GridBagConstraints.CENTER;

            JPanel buttonPanel = new JPanel();
            JButton saveButton = new JButton("Сохранить");
            JButton cancelButton = new JButton("Отмена");

            saveButton.addActionListener(e -> {
                if (validateInput()) {
                    saved = true;
                    dispose();

                    // Здесь должна быть логика сохранения в БД
                    JOptionPane.showMessageDialog(PartDialog.this,
                            "Запчасть сохранена (временно)",
                            "Успешно",
                            JOptionPane.INFORMATION_MESSAGE);
                }
            });

            cancelButton.addActionListener(e -> dispose());

            buttonPanel.add(saveButton);
            buttonPanel.add(cancelButton);
            add(buttonPanel, gbc);

            pack();
            setLocationRelativeTo(parent);
        }

        private void addField(GridBagConstraints gbc, String label, JComponent field, int row) {
            gbc.gridx = 0;
            gbc.gridy = row;
            gbc.gridwidth = 1;
            add(new JLabel(label), gbc);

            gbc.gridx = 1;
            gbc.gridwidth = 2;
            add(field, gbc);
        }

        private boolean validateInput() {
            try {
                // Проверяем обязательные поля
                if (skuField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Введите артикул", "Ошибка", JOptionPane.ERROR_MESSAGE);
                    return false;
                }

                if (nameField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Введите название", "Ошибка", JOptionPane.ERROR_MESSAGE);
                    return false;
                }

                // Проверяем числовые поля
                new BigDecimal(purchasePriceField.getText());
                new BigDecimal(sellingPriceField.getText());
                Integer.parseInt(quantityField.getText());
                Integer.parseInt(minStockField.getText());

                return true;

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                        "Некорректные числовые значения",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
                return false;
            }
        }

        public boolean isSaved() {
            return saved;
        }
    }
}