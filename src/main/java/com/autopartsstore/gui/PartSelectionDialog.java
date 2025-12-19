package com.autopartsstore.gui;

import com.autopartsstore.dao.PartDAO;
import com.autopartsstore.model.Part;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PartSelectionDialog extends JDialog {
    private JTable partsTable;
    private DefaultTableModel tableModel;
    private int selectedPartId = -1;

    public PartSelectionDialog(JFrame parent) {
        super(parent, "Выбор запчасти", true);
        setSize(600, 400);
        setLocationRelativeTo(parent);
        initUI();
        loadParts();
    }

    private void initUI() {
        // Создаем главную панель с отступами
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columns = {"ID", "Артикул", "Название", "Цена"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        partsTable = new JTable(tableModel);
        partsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        partsTable.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(partsTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Список запчастей"));

        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton selectButton = new JButton("Выбрать");
        selectButton.addActionListener(e -> selectPart());
        JButton cancelButton = new JButton("Отмена");
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(selectButton);
        buttonPanel.add(cancelButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Добавляем главную панель в диалог
        setContentPane(mainPanel);

        // Ускорители клавиш
        getRootPane().registerKeyboardAction(
                e -> selectPart(),
                KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ENTER, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        getRootPane().registerKeyboardAction(
                e -> dispose(),
                KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );
    }

    private void loadParts() {
        PartDAO partDAO = new PartDAO();
        List<Part> parts = partDAO.getAllParts();

        for (Part part : parts) {
            tableModel.addRow(new Object[]{
                    part.getPartId(),
                    part.getSku(),
                    part.getName(),
                    part.getSellingPrice()
            });
        }
    }

    private void selectPart() {
        int row = partsTable.getSelectedRow();
        if (row >= 0) {
            selectedPartId = (int) tableModel.getValueAt(row, 0);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Выберите запчасть из таблицы",
                    "Предупреждение",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    public int getSelectedPartId() {
        return selectedPartId;
    }
}