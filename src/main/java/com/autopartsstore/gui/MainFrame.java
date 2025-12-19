package com.autopartsstore.gui;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("Магазин автозапчастей - Система управления");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);

        initUI();
    }

    private void initUI() {
        // Создаем меню
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("Файл");
        JMenuItem exitItem = new JMenuItem("Выход");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exitItem);

        JMenu statsMenu = new JMenu("Статистика");
        JMenuItem partsStatsItem = new JMenuItem("Статистика запчастей");
        JMenuItem customersStatsItem = new JMenuItem("Статистика клиентов");
        JMenuItem ordersStatsItem = new JMenuItem("Статистика заказов");

        partsStatsItem.addActionListener(e -> showPartsStatistics());
        customersStatsItem.addActionListener(e -> showCustomersStatistics());
        ordersStatsItem.addActionListener(e -> showOrdersStatistics());

        statsMenu.add(partsStatsItem);
        statsMenu.add(customersStatsItem);
        statsMenu.add(ordersStatsItem);

        JMenu helpMenu = new JMenu("Справка");
        JMenuItem aboutItem = new JMenuItem("О программе");
        aboutItem.addActionListener(e ->
                JOptionPane.showMessageDialog(this,
                        "Магазин автозапчастей\nВерсия 1.0\nКурсовая работа\n\n" +
                                "Система управления магазином автозапчастей с полной статистикой.",
                        "О программе",
                        JOptionPane.INFORMATION_MESSAGE)
        );
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(statsMenu);
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);

        // Создаем панель с вкладками
        JTabbedPane tabbedPane = new JTabbedPane();

        // Основные вкладки
        tabbedPane.addTab("🔧 Запчасти", new PartsPanel());
        tabbedPane.addTab("🏭 Поставщики", new SuppliersPanel());
        tabbedPane.addTab("👥 Клиенты", new CustomersPanel());
        tabbedPane.addTab("📦 Заказы", new OrderPanel());

        // Вкладки статистики
        tabbedPane.addTab("📊 Статистика запчастей", createPartsStatsWelcomePanel());
        tabbedPane.addTab("📈 Статистика клиентов", createCustomerStatsWelcomePanel());

        // Вкладка общей статистики
        tabbedPane.addTab("📋 Общая статистика", createGeneralStatsPanel());

        add(tabbedPane);
    }

    private JPanel createPartsStatsWelcomePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel contentPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        JLabel iconLabel = new JLabel("📊");
        iconLabel.setFont(new Font("Arial", Font.PLAIN, 48));

        JLabel titleLabel = new JLabel("Статистика запчастей", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));

        JLabel instructionLabel = new JLabel(
                "<html><div style='text-align: center;'>"
                        + "<b>Доступные способы просмотра статистики:</b><br><br>"
                        + "1. <b>Из вкладки \"Запчасти\":</b><br>"
                        + "&nbsp;&nbsp;&nbsp;Выберите запчасть в таблице → нажмите кнопку \"Статистика запчасти\"<br><br>"
                        + "2. <b>Из меню:</b><br>"
                        + "&nbsp;&nbsp;&nbsp;Статистика → Статистика запчастей<br><br>"
                        + "3. <b>Из этого окна:</b><br>"
                        + "&nbsp;&nbsp;&nbsp;Нажмите на кнопку ниже, чтобы выбрать запчасть"
                        + "</div></html>",
                SwingConstants.CENTER
        );
        instructionLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        JButton openButton = new JButton("Выбрать запчасть для статистики");
        openButton.setFont(new Font("Arial", Font.BOLD, 14));
        openButton.addActionListener(e -> {
            PartSelectionDialog dialog = new PartSelectionDialog(this);
            dialog.setVisible(true);
            int partId = dialog.getSelectedPartId();
            if (partId > 0) {
                showPartStatsDialog(partId);
            }
        });

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(10, 10, 20, 10);
        contentPanel.add(iconLabel, gbc);

        gbc.gridy = 1;
        contentPanel.add(titleLabel, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(20, 50, 20, 50);
        contentPanel.add(instructionLabel, gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(30, 10, 10, 10);
        contentPanel.add(openButton, gbc);

        panel.add(contentPanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createCustomerStatsWelcomePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel contentPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        JLabel iconLabel = new JLabel("📈");
        iconLabel.setFont(new Font("Arial", Font.PLAIN, 48));

        JLabel titleLabel = new JLabel("Статистика клиентов", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));

        JLabel instructionLabel = new JLabel(
                "<html><div style='text-align: center;'>"
                        + "<b>Доступные способы просмотра статистики:</b><br><br>"
                        + "1. <b>Из вкладки \"Клиенты\":</b><br>"
                        + "&nbsp;&nbsp;&nbsp;Выберите клиента в таблице → нажмите кнопку \"Статистика клиента\"<br><br>"
                        + "2. <b>Из меню:</b><br>"
                        + "&nbsp;&nbsp;&nbsp;Статистика → Статистика клиентов<br><br>"
                        + "3. <b>Из этого окна:</b><br>"
                        + "&nbsp;&nbsp;&nbsp;Нажмите на кнопку ниже, чтобы выбрать клиента"
                        + "</div></html>",
                SwingConstants.CENTER
        );
        instructionLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        JButton openButton = new JButton("Выбрать клиента для статистики");
        openButton.setFont(new Font("Arial", Font.BOLD, 14));
        openButton.addActionListener(e -> {
            CustomerSelectionDialog dialog = new CustomerSelectionDialog(this);
            dialog.setVisible(true);
            int customerId = dialog.getSelectedCustomerId();
            if (customerId > 0) {
                showCustomerStatsDialog(customerId);
            }
        });

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(10, 10, 20, 10);
        contentPanel.add(iconLabel, gbc);

        gbc.gridy = 1;
        contentPanel.add(titleLabel, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(20, 50, 20, 50);
        contentPanel.add(instructionLabel, gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(30, 10, 10, 10);
        contentPanel.add(openButton, gbc);

        panel.add(contentPanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createGeneralStatsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextArea statsArea = new JTextArea();
        statsArea.setEditable(false);
        statsArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JButton refreshButton = new JButton("Обновить статистику");
        refreshButton.addActionListener(e -> {
            com.autopartsstore.dao.OrderDAO orderDAO = new com.autopartsstore.dao.OrderDAO();
            String stats = orderDAO.getOrdersStatistics();
            statsArea.setText(stats);
        });

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(refreshButton);

        panel.add(new JScrollPane(statsArea), BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        // Загружаем статистику при открытии
        refreshButton.doClick();

        return panel;
    }

    private void showPartsStatistics() {
        PartSelectionDialog dialog = new PartSelectionDialog(this);
        dialog.setVisible(true);
        int partId = dialog.getSelectedPartId();
        if (partId > 0) {
            showPartStatsDialog(partId);
        }
    }

    private void showCustomersStatistics() {
        CustomerSelectionDialog dialog = new CustomerSelectionDialog(this);
        dialog.setVisible(true);
        int customerId = dialog.getSelectedCustomerId();
        if (customerId > 0) {
            showCustomerStatsDialog(customerId);
        }
    }

    private void showPartStatsDialog(int partId) {
        JDialog dialog = new JDialog(this, "Статистика запчасти", true);
        dialog.setSize(900, 700);
        dialog.setLocationRelativeTo(this);

        PartDetailStatisticsPanel statsPanel = new PartDetailStatisticsPanel(partId);
        dialog.add(statsPanel);
        dialog.setVisible(true);
    }

    private void showCustomerStatsDialog(int customerId) {
        JDialog dialog = new JDialog(this, "Статистика клиента", true);
        dialog.setSize(1000, 800);
        dialog.setLocationRelativeTo(this);

        CustomerDetailStatisticsPanel statsPanel = new CustomerDetailStatisticsPanel(customerId);
        dialog.add(statsPanel);
        dialog.setVisible(true);
    }

    private void showOrdersStatistics() {
        JDialog dialog = new JDialog(this, "Статистика заказов", true);
        dialog.setSize(800, 600);
        dialog.setLocationRelativeTo(this);

        JTextArea statsArea = new JTextArea();
        statsArea.setEditable(false);
        statsArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        com.autopartsstore.dao.OrderDAO orderDAO = new com.autopartsstore.dao.OrderDAO();
        String stats = orderDAO.getOrdersStatistics();
        statsArea.setText(stats);

        JScrollPane scrollPane = new JScrollPane(statsArea);
        dialog.add(scrollPane);
        dialog.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }

            MainFrame frame = new MainFrame();
            frame.setVisible(true);
            System.out.println("✅ Графический интерфейс запущен успешно!");
        });
    }
}