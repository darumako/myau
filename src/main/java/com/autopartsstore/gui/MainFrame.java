package com.autopartsstore.gui;

import javax.swing.*;

public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("Магазин автозапчастей - Система управления");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null); // Центрируем окно

        initUI();
    }

    private void initUI() {
        // Создаем меню
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("Файл");
        JMenuItem exitItem = new JMenuItem("Выход");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exitItem);

        JMenu helpMenu = new JMenu("Справка");
        JMenuItem aboutItem = new JMenuItem("О программе");
        aboutItem.addActionListener(e ->
                JOptionPane.showMessageDialog(this,
                        "Магазин автозапчастей\nВерсия 1.0\nКурсовая работа",
                        "О программе",
                        JOptionPane.INFORMATION_MESSAGE)
        );
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);

        // Создаем панель с вкладками
        JTabbedPane tabbedPane = new JTabbedPane();

        // Вкладка 1: Запчасти
        tabbedPane.addTab("🔧 Запчасти", new PartsPanel());

        // Вкладка 2: Поставщики (пока заглушка)
        tabbedPane.addTab("🏭 Поставщики", new SuppliersPanel());

        // Вкладка 3: Клиенты (пока заглушка)
        tabbedPane.addTab("👥 Клиенты", new CustomersPanel());

        // Вкладка 4: Заказы (пока заглушка)
        tabbedPane.addTab("📦 Заказы", new OrderPanel());

        add(tabbedPane);
    }

    public static void main(String[] args) {
        // Запуск в потоке GUI
        SwingUtilities.invokeLater(() -> {
            try {
                // Устанавливаем системный вид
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