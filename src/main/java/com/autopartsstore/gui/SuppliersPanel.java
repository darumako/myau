package com.autopartsstore.gui;

import com.autopartsstore.dao.SupplierDAO;
import com.autopartsstore.model.Supplier;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;

public class SuppliersPanel extends JPanel {
    private JTable suppliersTable;
    private DefaultTableModel tableModel;
    private SupplierDAO supplierDAO;
    private JTextField searchField;
    private JLabel statusLabel;
    private JScrollPane scrollPane;

    // Синяя цветовая схема
    private final Color PRIMARY_COLOR = new Color(70, 130, 180);    // SteelBlue
    private final Color SECONDARY_COLOR = new Color(50, 100, 150);  // Darker blue
    private final Color BORDER_COLOR = new Color(30, 70, 120);      // Dark blue
    private final Color BACKGROUND_LIGHT = new Color(240, 248, 255); // AliceBlue
    private final Color BACKGROUND_MEDIUM = new Color(230, 240, 250);
    private final Color HIGHLIGHT_COLOR = new Color(200, 220, 240);  // Light blue
    private final Color ERROR_COLOR = new Color(180, 80, 80);        // Красный для удаления
    private final Color SUCCESS_COLOR = new Color(60, 179, 113);     // SeaGreen для успешных операций
    private final Color INFO_COLOR = new Color(70, 130, 180);        // SteelBlue для информации

    public SuppliersPanel() {
        supplierDAO = new SupplierDAO();
        setLayout(new BorderLayout(10, 10));
        setBackground(BACKGROUND_MEDIUM);
        initUI();
        loadSuppliers();
    }

    private void initUI() {
        // Панель поиска и статуса
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(BACKGROUND_LIGHT);
        topPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // Панель поиска
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBackground(BACKGROUND_LIGHT);
        searchPanel.add(new JLabel("Поиск поставщика:"));

        searchField = new JTextField(20);
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY_COLOR, 1),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        searchPanel.add(searchField);

        JButton searchButton = createStyledButton("Найти", PRIMARY_COLOR);
        searchButton.addActionListener(e -> searchSuppliers());
        searchPanel.add(searchButton);

        JButton clearButton = createStyledButton("Очистить", SECONDARY_COLOR);
        clearButton.addActionListener(e -> {
            searchField.setText("");
            loadSuppliers();
        });
        searchPanel.add(clearButton);

        topPanel.add(searchPanel, BorderLayout.WEST);

        // Статус
        statusLabel = new JLabel(" Готов");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        statusLabel.setForeground(SECONDARY_COLOR);
        topPanel.add(statusLabel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Таблица поставщиков
        String[] columns = {"ID", "Название компании", "Контактное лицо",
                "Телефон", "Email", "Адрес"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        suppliersTable = new JTable(tableModel);
        suppliersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        suppliersTable.setRowHeight(30);
        suppliersTable.setFont(new Font("Arial", Font.PLAIN, 12));

        // Настройка ширины колонок
        suppliersTable.getColumnModel().getColumn(0).setPreferredWidth(50);   // ID
        suppliersTable.getColumnModel().getColumn(1).setPreferredWidth(200);  // Название
        suppliersTable.getColumnModel().getColumn(2).setPreferredWidth(150);  // Контакт
        suppliersTable.getColumnModel().getColumn(3).setPreferredWidth(120);  // Телефон
        suppliersTable.getColumnModel().getColumn(4).setPreferredWidth(180);  // Email
        suppliersTable.getColumnModel().getColumn(5).setPreferredWidth(250);  // Адрес

        // ============ ГРАДИЕНТНЫЙ ЗАГОЛОВОК ТАБЛИЦЫ (СИНИЙ) ============
        suppliersTable.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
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
                "Уникальный номер поставщика",
                "Название компании или организации",
                "ФИО контактного лица",
                "Контактный телефон",
                "Электронная почта",
                "Юридический адрес"
        };

        // Устанавливаем заголовки с подсказками
        for (int i = 0; i < suppliersTable.getColumnCount(); i++) {
            final int columnIndex = i;
            suppliersTable.getColumnModel().getColumn(i).setHeaderRenderer(new DefaultTableCellRenderer() {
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

        // Подсветка строк в теле таблицы
        suppliersTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value,
                        isSelected, hasFocus, row, column);

                if (isSelected) {
                    c.setBackground(HIGHLIGHT_COLOR); // Светло-синий для выделения
                    c.setForeground(Color.BLACK);
                } else {
                    // Чередование строк для лучшей читаемости
                    if (row % 2 == 0) {
                        c.setBackground(BACKGROUND_LIGHT); // Очень светло-синий
                    } else {
                        c.setBackground(Color.WHITE);
                    }
                    c.setForeground(Color.BLACK);
                    c.setFont(new Font("Arial", Font.PLAIN, 12));
                }

                // Выравнивание
                if (column == 0) {
                    ((JLabel) c).setHorizontalAlignment(SwingConstants.CENTER);
                } else {
                    ((JLabel) c).setHorizontalAlignment(SwingConstants.LEFT);
                }

                return c;
            }
        });

        // ============ СИНЯЯ ГРАДИЕНТНАЯ ОБВОДКА И РАМКА ============
        scrollPane = new JScrollPane(suppliersTable);

        // Создаем синюю рамку с заголовком
        TitledBorder titledBorder = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
                "Список поставщиков",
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

        // Кнопка добавления
        JButton addButton = createStyledButton("Добавить", SUCCESS_COLOR);
        addButton.addActionListener(e -> showAddDialog());
        buttonPanel.add(addButton);

        // Кнопка редактирования
        JButton editButton = createStyledButton("️Редактировать", PRIMARY_COLOR);
        editButton.addActionListener(e -> showEditDialog());
        buttonPanel.add(editButton);

        // КНОПКА УДАЛЕНИЯ
        JButton deleteButton = createStyledButton("Удалить", ERROR_COLOR);
        deleteButton.addActionListener(e -> deleteSelectedSupplier());
        buttonPanel.add(deleteButton);

        // Кнопка обновления
        JButton refreshButton = createStyledButton("Обновить", SECONDARY_COLOR);
        refreshButton.addActionListener(e -> loadSuppliers());
        buttonPanel.add(refreshButton);

        // Кнопка информации
        JButton infoButton = createStyledButton("Информация", INFO_COLOR);
        infoButton.addActionListener(e -> showSupplierInfo());
        buttonPanel.add(infoButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // Контекстное меню для таблицы
        createContextMenu();

        // Поиск по нажатию Enter
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    searchSuppliers();
                }
            }
        });
    }

    // Метод для создания стилизованных кнопок с черным текстом
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBackground(bgColor);
        button.setForeground(Color.BLACK); // ЧЕРНЫЙ ТЕКСТ вместо белого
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
                button.setForeground(Color.BLACK); // Черный текст сохраняется при наведении
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
                button.setForeground(Color.BLACK); // Черный текст сохраняется
            }
        });

        return button;
    }

    private void createContextMenu() {
        JPopupMenu contextMenu = new JPopupMenu();

        JMenuItem addItem = new JMenuItem("➕ Добавить поставщика");
        addItem.addActionListener(e -> showAddDialog());
        contextMenu.add(addItem);

        JMenuItem editItem = new JMenuItem("✏️ Редактировать");
        editItem.addActionListener(e -> showEditDialog());
        contextMenu.add(editItem);

        JMenuItem deleteItem = new JMenuItem("X Удалить");
        deleteItem.addActionListener(e -> deleteSelectedSupplier());
        contextMenu.add(deleteItem);

        contextMenu.addSeparator();

        JMenuItem infoItem = new JMenuItem("ℹ️ Подробная информация");
        infoItem.addActionListener(e -> showSupplierInfo());
        contextMenu.add(infoItem);

        contextMenu.addSeparator();

        JMenuItem refreshItem = new JMenuItem("🔄 Обновить список");
        refreshItem.addActionListener(e -> loadSuppliers());
        contextMenu.add(refreshItem);

        suppliersTable.setComponentPopupMenu(contextMenu);
    }

    private void loadSuppliers() {
        SwingUtilities.invokeLater(() -> {
            tableModel.setRowCount(0);
            statusLabel.setText(" Загрузка...");

            List<Supplier> suppliers = supplierDAO.getAllSuppliers();

            for (Supplier supplier : suppliers) {
                Object[] row = {
                        supplier.getSupplierId(),
                        supplier.getName(),
                        supplier.getContactPerson() != null ? supplier.getContactPerson() : "Не указано",
                        supplier.getPhone() != null ? supplier.getPhone() : "Не указан",
                        supplier.getEmail() != null ? supplier.getEmail() : "Не указан",
                        supplier.getAddress() != null ? supplier.getAddress() : "Не указан"
                };
                tableModel.addRow(row);
            }

            statusLabel.setText(" Загружено: " + suppliers.size() + " поставщиков");
        });
    }

    private void searchSuppliers() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            loadSuppliers();
            return;
        }

        tableModel.setRowCount(0);
        List<Supplier> suppliers = supplierDAO.searchSuppliers(keyword);

        for (Supplier supplier : suppliers) {
            Object[] row = {
                    supplier.getSupplierId(),
                    supplier.getName(),
                    supplier.getContactPerson() != null ? supplier.getContactPerson() : "Не указано",
                    supplier.getPhone() != null ? supplier.getPhone() : "Не указан",
                    supplier.getEmail() != null ? supplier.getEmail() : "Не указан",
                    supplier.getAddress() != null ? supplier.getAddress() : "Не указан"
            };
            tableModel.addRow(row);
        }

        statusLabel.setText(" Найдено: " + suppliers.size() + " поставщиков");

        if (suppliers.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "По запросу '" + keyword + "' ничего не найдено",
                    "Результаты поиска",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showAddDialog() {
        SupplierDialog dialog = new SupplierDialog((Frame) SwingUtilities.getWindowAncestor(this),
                "Добавить нового поставщика", null);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            loadSuppliers();
        }
    }

    private void showEditDialog() {
        int selectedRow = suppliersTable.getSelectedRow();
        if (selectedRow == -1) {
            showNoSelectionError("Выберите поставщика для редактирования");
            return;
        }

        int supplierId = (int) tableModel.getValueAt(selectedRow, 0);
        Supplier supplier = supplierDAO.getSupplierById(supplierId);

        if (supplier != null) {
            SupplierDialog dialog = new SupplierDialog((Frame) SwingUtilities.getWindowAncestor(this),
                    "Редактировать поставщика", supplier);
            dialog.setVisible(true);

            if (dialog.isSaved()) {
                loadSuppliers();
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "Не удалось загрузить данные поставщика",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedSupplier() {
        int selectedRow = suppliersTable.getSelectedRow();
        if (selectedRow == -1) {
            showNoSelectionError("Выберите поставщика для удаления");
            return;
        }

        int supplierId = (int) tableModel.getValueAt(selectedRow, 0);
        String supplierName = (String) tableModel.getValueAt(selectedRow, 1);
        String contactPerson = (String) tableModel.getValueAt(selectedRow, 2);

        int confirm = showDeleteConfirmationDialog(supplierName, contactPerson, supplierId);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean deleted = supplierDAO.deleteSupplier(supplierId);

            if (deleted) {
                tableModel.removeRow(selectedRow);

                JOptionPane.showMessageDialog(this,
                        "Поставщик успешно удален:\n" +
                                "ID: " + supplierId + "\n" +
                                "Название: " + supplierName + "\n" +
                                "Контакт: " + contactPerson,
                        "Успешно удалено",
                        JOptionPane.INFORMATION_MESSAGE);

                statusLabel.setText(" Удален: " + supplierName);

                if (tableModel.getRowCount() == 0) {
                    statusLabel.setText(" Нет поставщиков");
                }

            } else {
                JOptionPane.showMessageDialog(this,
                        "Не удалось удалить поставщика.\n" +
                                "Возможные причины:\n" +
                                "1. Есть связанные запчасти у этого поставщика\n" +
                                "2. Ошибка базы данных\n" +
                                "3. Поставщик не найден",
                        "Ошибка удаления",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private int showDeleteConfirmationDialog(String name, String contact, int id) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JLabel iconLabel = new JLabel();
        iconLabel.setIcon(UIManager.getIcon("OptionPane.warningIcon"));
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JTextArea textArea = new JTextArea(
                "ВНИМАНИЕ! УДАЛЕНИЕ ПОСТАВЩИКА\n\n" +
                        "ID: " + id + "\n" +
                        "Название: " + name + "\n" +
                        "Контакт: " + contact + "\n\n" +
                        "Проверьте, что у этого поставщика нет связанных запчастей!\n" +
                        "Это действие невозможно отменить!"
        );
        textArea.setEditable(false);
        textArea.setBackground(panel.getBackground());
        textArea.setFont(new Font("Arial", Font.PLAIN, 12));

        panel.add(iconLabel, BorderLayout.WEST);
        panel.add(textArea, BorderLayout.CENTER);

        return JOptionPane.showConfirmDialog(this,
                panel,
                "ПОДТВЕРЖДЕНИЕ УДАЛЕНИЯ ПОСТАВЩИКА",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
    }

    private void showSupplierInfo() {
        int selectedRow = suppliersTable.getSelectedRow();
        if (selectedRow == -1) {
            showNoSelectionError("Выберите поставщика для просмотра информации");
            return;
        }

        int supplierId = (int) tableModel.getValueAt(selectedRow, 0);
        Supplier supplier = supplierDAO.getSupplierById(supplierId);

        if (supplier != null) {
            String info = String.format(
                    "=== ИНФОРМАЦИЯ О ПОСТАВЩИКЕ ===\n\n" +
                            "ID: %d\n" +
                            "Название компании: %s\n" +
                            "Контактное лицо: %s\n" +
                            "Телефон: %s\n" +
                            "Email: %s\n" +
                            "Адрес: %s\n\n" +
                            "============================",
                    supplier.getSupplierId(),
                    supplier.getName(),
                    supplier.getContactPerson() != null ? supplier.getContactPerson() : "Не указано",
                    supplier.getPhone() != null ? supplier.getPhone() : "Не указан",
                    supplier.getEmail() != null ? supplier.getEmail() : "Не указан",
                    supplier.getAddress() != null ? supplier.getAddress() : "Не указан"
            );

            JTextArea textArea = new JTextArea(info);
            textArea.setEditable(false);
            textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(500, 300));

            JOptionPane.showMessageDialog(this, scrollPane,
                    "Информация о поставщике",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showNoSelectionError(String message) {
        JOptionPane.showMessageDialog(this,
                message,
                "Не выбран поставщик",
                JOptionPane.WARNING_MESSAGE);
    }

    // Внутренний класс для диалога добавления/редактирования поставщиков
    private class SupplierDialog extends JDialog {
        private JTextField nameField, contactField, phoneField, emailField;
        private JTextArea addressArea;
        private boolean saved = false;
        private Supplier supplier;

        public SupplierDialog(Frame parent, String title, Supplier supplier) {
            super(parent, title, true);
            this.supplier = supplier;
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
            contactField = new JTextField(30);
            phoneField = new JTextField(30);
            emailField = new JTextField(30);
            addressArea = new JTextArea(3, 30);
            JScrollPane addressScroll = new JScrollPane(addressArea);

            if (supplier != null) {
                nameField.setText(supplier.getName());
                contactField.setText(supplier.getContactPerson() != null ? supplier.getContactPerson() : "");
                phoneField.setText(supplier.getPhone() != null ? supplier.getPhone() : "");
                emailField.setText(supplier.getEmail() != null ? supplier.getEmail() : "");
                addressArea.setText(supplier.getAddress() != null ? supplier.getAddress() : "");
            }

            int row = 0;
            addField(fieldsPanel, gbc, "Название компании *:", nameField, row++);
            addField(fieldsPanel, gbc, "Контактное лицо:", contactField, row++);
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

            // Панель с кнопками
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            buttonPanel.setBackground(BACKGROUND_LIGHT);

            JButton saveButton = createStyledButton("💾 Сохранить", SUCCESS_COLOR);
            JButton cancelButton = createStyledButton("❌ Отмена", ERROR_COLOR);

            saveButton.addActionListener(e -> {
                if (validateInput()) {
                    saveSupplier();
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
            hintLabel.setHorizontalAlignment(SwingConstants.RIGHT);
            hintLabel.setForeground(SECONDARY_COLOR);
            add(hintLabel, BorderLayout.NORTH);

            pack();
            setLocationRelativeTo(getParent());
            setMinimumSize(new Dimension(500, 350));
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
                JOptionPane.showMessageDialog(this,
                        "Введите название компании",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
                nameField.requestFocus();
                return false;
            }

            String email = emailField.getText().trim();
            if (!email.isEmpty() && !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                JOptionPane.showMessageDialog(this,
                        "Некорректный формат email",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
                emailField.requestFocus();
                return false;
            }

            return true;
        }

        private void saveSupplier() {
            Supplier newSupplier = new Supplier();
            newSupplier.setName(nameField.getText().trim());
            newSupplier.setContactPerson(contactField.getText().trim());
            newSupplier.setPhone(phoneField.getText().trim());
            newSupplier.setEmail(emailField.getText().trim());
            newSupplier.setAddress(addressArea.getText().trim());

            boolean success;

            if (supplier != null) {
                newSupplier.setSupplierId(supplier.getSupplierId());
                success = supplierDAO.updateSupplier(newSupplier);
            } else {
                success = supplierDAO.addSupplier(newSupplier);
            }

            if (success) {
                JOptionPane.showMessageDialog(SupplierDialog.this,
                        "Данные поставщика сохранены",
                        "Успешно",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(SupplierDialog.this,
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