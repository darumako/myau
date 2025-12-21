package com.autopartsstore.gui;

import com.autopartsstore.dao.PartDAO;
import com.autopartsstore.model.Part;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;

public class PartsPanel extends JPanel {
    private PartDAO partDAO;
    private JTable partsTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JLabel statusLabel;
    private JScrollPane scrollPane;

    // Синяя цветовая схема (как в SuppliersPanel)
    private final Color PRIMARY_COLOR = new Color(70, 130, 180);    // SteelBlue
    private final Color SECONDARY_COLOR = new Color(50, 100, 150);  // Darker blue
    private final Color BORDER_COLOR = new Color(30, 70, 120);      // Dark blue
    private final Color BACKGROUND_LIGHT = new Color(240, 248, 255); // AliceBlue
    private final Color BACKGROUND_MEDIUM = new Color(230, 240, 250);
    private final Color HIGHLIGHT_COLOR = new Color(200, 220, 240);  // Light blue
    private final Color ERROR_COLOR = new Color(180, 80, 80);        // Красный для удаления
    private final Color WARNING_COLOR = new Color(255, 165, 0);      // Оранжевый для предупреждений
    private final Color SUCCESS_COLOR = new Color(60, 179, 113);     // SeaGreen для успешных операций

    public PartsPanel() {
        partDAO = new PartDAO();
        setLayout(new BorderLayout(10, 10));
        setBackground(BACKGROUND_MEDIUM);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        initializeUI();
        loadParts();
    }

    private void initializeUI() {
        // ============ ПАНЕЛЬ ПОИСКА И СТАТУСА ============
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(BACKGROUND_LIGHT);
        topPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // Панель поиска
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBackground(BACKGROUND_LIGHT);
        searchPanel.add(new JLabel("Поиск запчасти:"));

        searchField = new JTextField(20);
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY_COLOR, 1),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        searchPanel.add(searchField);

        JButton searchButton = createStyledButton("Найти", PRIMARY_COLOR);
        searchButton.addActionListener(e -> searchParts());
        searchPanel.add(searchButton);

        JButton clearButton = createStyledButton("Сброс", SECONDARY_COLOR);
        clearButton.addActionListener(e -> {
            searchField.setText("");
            loadParts();
        });
        searchPanel.add(clearButton);

        topPanel.add(searchPanel, BorderLayout.WEST);

        // Статус
        statusLabel = new JLabel(" Готов");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        statusLabel.setForeground(SECONDARY_COLOR);
        topPanel.add(statusLabel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // ============ ТАБЛИЦА ЗАПЧАСТЕЙ ============
        String[] columnNames = {"ID", "Артикул", "Название", "Цена покупки", "Цена продажи",
                "Остаток", "Мин. запас", "Место"};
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
        partsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        partsTable.setRowHeight(30);
        partsTable.setFont(new Font("Arial", Font.PLAIN, 12));

        // Настройка ширины колонок
        partsTable.getColumnModel().getColumn(0).setPreferredWidth(50);   // ID
        partsTable.getColumnModel().getColumn(1).setPreferredWidth(120);  // Артикул
        partsTable.getColumnModel().getColumn(2).setPreferredWidth(200);  // Название
        partsTable.getColumnModel().getColumn(3).setPreferredWidth(100);  // Цена покупки
        partsTable.getColumnModel().getColumn(4).setPreferredWidth(100);  // Цена продажи
        partsTable.getColumnModel().getColumn(5).setPreferredWidth(80);   // Остаток
        partsTable.getColumnModel().getColumn(6).setPreferredWidth(80);   // Мин. запас
        partsTable.getColumnModel().getColumn(7).setPreferredWidth(150);  // Место

        // ============ ГРАДИЕНТНЫЙ ЗАГОЛОВОК ТАБЛИЦЫ ============
        partsTable.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel header = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);

                header.setOpaque(true);
                header.setFont(new Font("Arial", Font.BOLD, 13));
                header.setForeground(Color.BLACK);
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
                "Уникальный номер запчасти",
                "Артикул/код производителя",
                "Название запчасти",
                "Закупочная цена",
                "Цена продажи",
                "Количество на складе",
                "Минимальный запас",
                "Место хранения на складе"
        };

        // Устанавливаем заголовки с подсказками
        for (int i = 0; i < partsTable.getColumnCount(); i++) {
            final int columnIndex = i;
            partsTable.getColumnModel().getColumn(i).setHeaderRenderer(new DefaultTableCellRenderer() {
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
                    label.setForeground(Color.black);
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

        // Подсветка строк в теле таблицы с цветовым кодированием
        partsTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value,
                        isSelected, hasFocus, row, column);

                if (isSelected) {
                    c.setBackground(HIGHLIGHT_COLOR);
                    c.setForeground(Color.BLACK);
                } else {
                    // Получаем данные для цветового кодирования
                    int quantity = 0;
                    int minStock = 0;
                    if (row < tableModel.getRowCount()) {
                        Object qtyObj = tableModel.getValueAt(row, 5);
                        Object minObj = tableModel.getValueAt(row, 6);

                        if (qtyObj instanceof Integer) quantity = (Integer) qtyObj;
                        if (minObj instanceof Integer) minStock = (Integer) minObj;
                    }

                    // Цветовое кодирование по остаткам
                    if (quantity <= 0) {
                        c.setBackground(new Color(255, 200, 200)); // Красный для нулевого остатка
                    } else if (quantity <= minStock) {
                        c.setBackground(new Color(255, 230, 200)); // Оранжевый для низкого остатка
                    } else {
                        // Чередование строк для нормального остатка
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
                if (column == 0 || column == 5 || column == 6) {
                    ((JLabel) c).setHorizontalAlignment(SwingConstants.CENTER);
                } else if (column == 3 || column == 4) {
                    ((JLabel) c).setHorizontalAlignment(SwingConstants.RIGHT);
                } else {
                    ((JLabel) c).setHorizontalAlignment(SwingConstants.LEFT);
                }

                return c;
            }
        });

        // ============ СИНЯЯ ГРАДИЕНТНАЯ ОБВОДКА И РАМКА ============
        scrollPane = new JScrollPane(partsTable);

        // Создаем синюю рамку с заголовком
        TitledBorder titledBorder = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
                "Список запчастей",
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
        addButton.addActionListener(e -> showAddPartDialog());
        buttonPanel.add(addButton);

        JButton editButton = createStyledButton("Редактировать", PRIMARY_COLOR);
        editButton.addActionListener(e -> editSelectedPart());
        buttonPanel.add(editButton);

        JButton deleteButton = createStyledButton("Удалить", ERROR_COLOR);
        deleteButton.addActionListener(e -> deleteSelectedPart());
        buttonPanel.add(deleteButton);

        JButton statsButton = createStyledButton("Статистика", new Color(138, 43, 226)); // BlueViolet
        statsButton.addActionListener(e -> {
            int selectedRow = partsTable.getSelectedRow();
            if (selectedRow >= 0) {
                int partId = (int) tableModel.getValueAt(selectedRow, 0);
                showPartStatistics(partId);
            } else {
                showNoSelectionError("Выберите запчасть для просмотра статистики");
            }
        });
        buttonPanel.add(statsButton);

        JButton refreshButton = createStyledButton("Обновить", SECONDARY_COLOR);
        refreshButton.addActionListener(e -> loadParts());
        buttonPanel.add(refreshButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // ============ КОНТЕКСТНОЕ МЕНЮ ============
        createContextMenu();

        // Поиск по нажатию Enter
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    searchParts();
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

        JMenuItem addItem = new JMenuItem("Добавить запчасть");
        addItem.addActionListener(e -> showAddPartDialog());
        contextMenu.add(addItem);

        JMenuItem editItem = new JMenuItem("Редактировать");
        editItem.addActionListener(e -> editSelectedPart());
        contextMenu.add(editItem);

        JMenuItem deleteItem = new JMenuItem("Удалить");
        deleteItem.addActionListener(e -> deleteSelectedPart());
        contextMenu.add(deleteItem);

        contextMenu.addSeparator();

        JMenuItem statsItem = new JMenuItem("Статистика запчасти");
        statsItem.addActionListener(e -> {
            int selectedRow = partsTable.getSelectedRow();
            if (selectedRow >= 0) {
                int partId = (int) tableModel.getValueAt(selectedRow, 0);
                showPartStatistics(partId);
            }
        });
        contextMenu.add(statsItem);

        contextMenu.addSeparator();

        JMenuItem refreshItem = new JMenuItem("Обновить список");
        refreshItem.addActionListener(e -> loadParts());
        contextMenu.add(refreshItem);

        partsTable.setComponentPopupMenu(contextMenu);
    }

    private void loadParts() {
        SwingUtilities.invokeLater(() -> {
            tableModel.setRowCount(0);
            statusLabel.setText(" Загрузка...");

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
                        part.getLocationInStore() != null ? part.getLocationInStore() : "Не указано"
                });
            }

            statusLabel.setText(" Загружено: " + parts.size() + " запчастей");
        });
    }

    private void searchParts() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            loadParts();
            return;
        }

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
                    part.getLocationInStore() != null ? part.getLocationInStore() : "Не указано"
            });
        }

        statusLabel.setText(" Найдено: " + parts.size() + " запчастей");

        if (parts.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "По запросу '" + keyword + "' ничего не найдено",
                    "Результаты поиска",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showAddPartDialog() {
        PartDialog dialog = new PartDialog((Frame) SwingUtilities.getWindowAncestor(this),
                "Добавить новую запчасть", null);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            loadParts();
        }
    }

    private void editSelectedPart() {
        int selectedRow = partsTable.getSelectedRow();
        if (selectedRow == -1) {
            showNoSelectionError("Выберите запчасть для редактирования");
            return;
        }

        int partId = (int) tableModel.getValueAt(selectedRow, 0);
        Part part = partDAO.getPartById(partId);

        if (part != null) {
            PartDialog dialog = new PartDialog((Frame) SwingUtilities.getWindowAncestor(this),
                    "Редактировать запчасть", part);
            dialog.setVisible(true);

            if (dialog.isSaved()) {
                loadParts();
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "Не удалось загрузить данные запчасти",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedPart() {
        int selectedRow = partsTable.getSelectedRow();
        if (selectedRow == -1) {
            showNoSelectionError("Выберите запчасть для удаления");
            return;
        }

        int partId = (int) tableModel.getValueAt(selectedRow, 0);
        String partName = (String) tableModel.getValueAt(selectedRow, 2);
        String partSku = (String) tableModel.getValueAt(selectedRow, 1);

        int confirm = showDeleteConfirmationDialog(partName, partSku, partId);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean deleted = partDAO.deletePart(partId);

            if (deleted) {
                tableModel.removeRow(selectedRow);

                JOptionPane.showMessageDialog(this,
                        "Запчасть успешно удалена:\n" +
                                "ID: " + partId + "\n" +
                                "Артикул: " + partSku + "\n" +
                                "Название: " + partName,
                        "Успешно удалено",
                        JOptionPane.INFORMATION_MESSAGE);

                statusLabel.setText(" Удалена: " + partName);

                if (tableModel.getRowCount() == 0) {
                    statusLabel.setText(" Нет запчастей");
                }

            } else {
                JOptionPane.showMessageDialog(this,
                        "Не удалось удалить запчасть.\n" +
                                "Возможные причины:\n" +
                                "1. Есть связанные заказы с этой запчастью\n" +
                                "2. Ошибка базы данных\n" +
                                "3. Запчасть не найдена",
                        "Ошибка удаления",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private int showDeleteConfirmationDialog(String name, String sku, int id) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JLabel iconLabel = new JLabel();
        iconLabel.setIcon(UIManager.getIcon("OptionPane.warningIcon"));
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JTextArea textArea = new JTextArea(
                "ВНИМАНИЕ! УДАЛЕНИЕ ЗАПЧАСТИ\n\n" +
                        "ID: " + id + "\n" +
                        "Артикул: " + sku + "\n" +
                        "Название: " + name + "\n\n" +
                        "Проверьте, что у этой запчасти нет связанных заказов!\n" +
                        "Это действие невозможно отменить!"
        );
        textArea.setEditable(false);
        textArea.setBackground(panel.getBackground());
        textArea.setFont(new Font("Arial", Font.PLAIN, 12));

        panel.add(iconLabel, BorderLayout.WEST);
        panel.add(textArea, BorderLayout.CENTER);

        return JOptionPane.showConfirmDialog(this,
                panel,
                "ПОДТВЕРЖДЕНИЕ УДАЛЕНИЯ ЗАПЧАСТИ",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
    }

    private void showNoSelectionError(String message) {
        JOptionPane.showMessageDialog(this,
                message,
                "Не выбрана запчасть",
                JOptionPane.WARNING_MESSAGE);
    }

    private void showPartStatistics(int partId) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Статистика запчасти", true);
        dialog.setSize(900, 700);
        dialog.setLocationRelativeTo(this);

        PartDetailStatisticsPanel statsPanel = new PartDetailStatisticsPanel(partId);
        dialog.add(statsPanel);
        dialog.setVisible(true);
    }

    // Внутренний класс для диалога добавления/редактирования запчастей
    private class PartDialog extends JDialog {
        private JTextField skuField, nameField, categoryField, supplierField;
        private JTextField purchasePriceField, sellingPriceField, quantityField, minStockField, locationField;
        private JTextArea descArea;
        private boolean saved = false;
        private Part part;

        public PartDialog(Frame parent, String title, Part part) {
            super(parent, title, true);
            this.part = part;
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

            skuField = new JTextField(30);
            nameField = new JTextField(30);
            descArea = new JTextArea(3, 30);
            JScrollPane descScroll = new JScrollPane(descArea);
            categoryField = new JTextField(30);
            supplierField = new JTextField(30);
            purchasePriceField = new JTextField(30);
            sellingPriceField = new JTextField(30);
            quantityField = new JTextField(30);
            minStockField = new JTextField(30);
            locationField = new JTextField(30);

            // Установка стилей для полей
            setFieldStyle(skuField);
            setFieldStyle(nameField);
            setFieldStyle(categoryField);
            setFieldStyle(supplierField);
            setFieldStyle(purchasePriceField);
            setFieldStyle(sellingPriceField);
            setFieldStyle(quantityField);
            setFieldStyle(minStockField);
            setFieldStyle(locationField);
            descArea.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(PRIMARY_COLOR, 1),
                    BorderFactory.createEmptyBorder(5, 5, 5, 5)
            ));

            if (part != null) {
                skuField.setText(part.getSku());
                nameField.setText(part.getName());
                descArea.setText(part.getDescription() != null ? part.getDescription() : "");
                categoryField.setText(String.valueOf(part.getCategoryId()));
                supplierField.setText(String.valueOf(part.getSupplierId()));
                purchasePriceField.setText(part.getPurchasePrice().toString());
                sellingPriceField.setText(part.getSellingPrice().toString());
                quantityField.setText(String.valueOf(part.getQuantityInStock()));
                minStockField.setText(String.valueOf(part.getMinStockLevel()));
                locationField.setText(part.getLocationInStore() != null ? part.getLocationInStore() : "");
            }

            int row = 0;
            addField(fieldsPanel, gbc, "Артикул *:", skuField, row++);
            addField(fieldsPanel, gbc, "Название *:", nameField, row++);

            gbc.gridx = 0;
            gbc.gridy = row;
            gbc.gridwidth = 1;
            fieldsPanel.add(new JLabel("Описание:"), gbc);

            gbc.gridx = 1;
            gbc.gridwidth = 2;
            gbc.fill = GridBagConstraints.BOTH;
            gbc.weighty = 0.5;
            fieldsPanel.add(descScroll, gbc);
            gbc.weighty = 0;
            row++;

            addField(fieldsPanel, gbc, "ID категории *:", categoryField, row++);
            addField(fieldsPanel, gbc, "ID поставщика *:", supplierField, row++);
            addField(fieldsPanel, gbc, "Цена покупки *:", purchasePriceField, row++);
            addField(fieldsPanel, gbc, "Цена продажи *:", sellingPriceField, row++);
            addField(fieldsPanel, gbc, "Количество *:", quantityField, row++);
            addField(fieldsPanel, gbc, "Мин. запас *:", minStockField, row++);
            addField(fieldsPanel, gbc, "Место хранения:", locationField, row++);

            // Панель с кнопками
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            buttonPanel.setBackground(BACKGROUND_LIGHT);

            JButton saveButton = createStyledButton("💾 Сохранить", SUCCESS_COLOR);
            JButton cancelButton = createStyledButton("❌ Отмена", ERROR_COLOR);

            saveButton.addActionListener(e -> {
                if (validateInput()) {
                    savePart();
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
            setMinimumSize(new Dimension(550, 450));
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
            if (skuField.getText().trim().isEmpty()) {
                showValidationError("Введите артикул запчасти", skuField);
                return false;
            }
            if (nameField.getText().trim().isEmpty()) {
                showValidationError("Введите название запчасти", nameField);
                return false;
            }
            if (categoryField.getText().trim().isEmpty() || !isInteger(categoryField.getText())) {
                showValidationError("Введите корректный ID категории", categoryField);
                return false;
            }
            if (supplierField.getText().trim().isEmpty() || !isInteger(supplierField.getText())) {
                showValidationError("Введите корректный ID поставщика", supplierField);
                return false;
            }
            if (purchasePriceField.getText().trim().isEmpty() || !isDecimal(purchasePriceField.getText())) {
                showValidationError("Введите корректную цену покупки", purchasePriceField);
                return false;
            }
            if (sellingPriceField.getText().trim().isEmpty() || !isDecimal(sellingPriceField.getText())) {
                showValidationError("Введите корректную цену продажи", sellingPriceField);
                return false;
            }
            if (quantityField.getText().trim().isEmpty() || !isInteger(quantityField.getText())) {
                showValidationError("Введите корректное количество", quantityField);
                return false;
            }
            if (minStockField.getText().trim().isEmpty() || !isInteger(minStockField.getText())) {
                showValidationError("Введите корректный минимальный запас", minStockField);
                return false;
            }

            // Проверка, что цена продажи больше цены покупки
            try {
                BigDecimal purchasePrice = new BigDecimal(purchasePriceField.getText().trim());
                BigDecimal sellingPrice = new BigDecimal(sellingPriceField.getText().trim());
                if (sellingPrice.compareTo(purchasePrice) <= 0) {
                    JOptionPane.showMessageDialog(this,
                            "Цена продажи должна быть выше цены покупки",
                            "Ошибка валидации",
                            JOptionPane.ERROR_MESSAGE);
                    sellingPriceField.requestFocus();
                    return false;
                }
            } catch (Exception e) {
                // Ошибка уже обработана выше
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

        private boolean isInteger(String str) {
            try {
                Integer.parseInt(str);
                return true;
            } catch (NumberFormatException e) {
                return false;
            }
        }

        private boolean isDecimal(String str) {
            try {
                new BigDecimal(str);
                return true;
            } catch (NumberFormatException e) {
                return false;
            }
        }

        private void savePart() {
            try {
                Part newPart = new Part();
                newPart.setSku(skuField.getText().trim());
                newPart.setName(nameField.getText().trim());
                newPart.setDescription(descArea.getText().trim());
                newPart.setCategoryId(Integer.parseInt(categoryField.getText().trim()));
                newPart.setSupplierId(Integer.parseInt(supplierField.getText().trim()));
                newPart.setPurchasePrice(new BigDecimal(purchasePriceField.getText().trim()));
                newPart.setSellingPrice(new BigDecimal(sellingPriceField.getText().trim()));
                newPart.setQuantityInStock(Integer.parseInt(quantityField.getText().trim()));
                newPart.setMinStockLevel(Integer.parseInt(minStockField.getText().trim()));
                newPart.setLocationInStore(locationField.getText().trim());

                boolean success;

                if (part != null) {
                    newPart.setPartId(part.getPartId());
                    success = partDAO.updatePart(newPart);
                } else {
                    success = partDAO.addPart(newPart);
                }

                if (success) {
                    JOptionPane.showMessageDialog(PartDialog.this,
                            "Данные запчасти сохранены",
                            "Успешно",
                            JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(PartDialog.this,
                            "Ошибка сохранения данных",
                            "Ошибка",
                            JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(PartDialog.this,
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