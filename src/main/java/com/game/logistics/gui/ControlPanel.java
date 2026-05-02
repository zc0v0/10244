package com.game.logistics.gui;

import com.game.logistics.controller.GameController;
import com.game.logistics.model.*;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class ControlPanel extends JPanel {
    private GameController controller;
    private DecimalFormat currencyFormat;
    private DecimalFormat decimalFormat;

    private JButton nextDayButton;
    private JButton autoPlayButton;
    private JButton createShipmentButton;
    
    private JComboBox<Warehouse> originWarehouseCombo;
    private JComboBox<Port> destinationPortCombo;
    private JComboBox<Product> productCombo;
    private JSpinner quantitySpinner;
    private JComboBox<Cargo.ShipmentPriority> priorityCombo;
    private JTextArea gameLog;
    private boolean isAutoPlaying;
    private javax.swing.Timer autoPlayTimer;

    public ControlPanel(GameController controller) {
        this.controller = controller;
        this.currencyFormat = new DecimalFormat("$#,##0.00");
        this.decimalFormat = new DecimalFormat("0.00");
        this.isAutoPlaying = false;

        initializeComponents();
        layoutComponents();
        initializeData();
    }

    private void initializeComponents() {
        nextDayButton = new JButton("下一天 (空格)");
        nextDayButton.setFont(new Font("微软雅黑", Font.BOLD, 14));
        nextDayButton.setBackground(new Color(52, 152, 219));
        nextDayButton.setForeground(Color.WHITE);
        nextDayButton.setFocusPainted(false);

        autoPlayButton = new JButton("开始自动播放");
        autoPlayButton.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        autoPlayButton.setBackground(new Color(46, 204, 113));
        autoPlayButton.setForeground(Color.WHITE);
        autoPlayButton.setFocusPainted(false);

        createShipmentButton = new JButton("创建运输单");
        createShipmentButton.setFont(new Font("微软雅黑", Font.BOLD, 12));
        createShipmentButton.setBackground(new Color(155, 89, 182));
        createShipmentButton.setForeground(Color.WHITE);
        createShipmentButton.setFocusPainted(false);

        originWarehouseCombo = new JComboBox<>();
        originWarehouseCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Warehouse) {
                    Warehouse wh = (Warehouse) value;
                    setText(wh.getName() + " (" + (int)wh.getCurrentUsage() + "/" + (int)wh.getCapacity() + ")");
                }
                return this;
            }
        });

        destinationPortCombo = new JComboBox<>();
        destinationPortCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Port) {
                    Port port = (Port) value;
                    setText(port.getName() + " (" + port.getCountry() + ")");
                }
                return this;
            }
        });

        productCombo = new JComboBox<>();
        productCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Product) {
                    Product p = (Product) value;
                    setText(p.getName() + " ($" + p.getBasePrice() + ")");
                }
                return this;
            }
        });

        quantitySpinner = new JSpinner(new SpinnerNumberModel(100, 1, 10000, 50));
        
        priorityCombo = new JComboBox<>(Cargo.ShipmentPriority.values());
        priorityCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Cargo.ShipmentPriority) {
                    Cargo.ShipmentPriority p = (Cargo.ShipmentPriority) value;
                    String label;
                    switch (p) {
                        case LOW: label = "低优先级 (85%费用)"; break;
                        case NORMAL: label = "正常优先级 (100%费用)"; break;
                        case HIGH: label = "高优先级 (130%费用)"; break;
                        case URGENT: label = "紧急 (200%费用)"; break;
                        default: label = p.toString();
                    }
                    setText(label);
                }
                return this;
            }
        });

        gameLog = new JTextArea();
        gameLog.setEditable(false);
        gameLog.setFont(new Font("Consolas", Font.PLAIN, 12));
        gameLog.setBackground(new Color(245, 245, 245));
        gameLog.setMargin(new Insets(5, 5, 5, 5));

        setupListeners();
    }

    private void setupListeners() {
        nextDayButton.addActionListener(e -> advanceDay());
        autoPlayButton.addActionListener(e -> toggleAutoPlay());
        createShipmentButton.addActionListener(e -> createShipment());

        originWarehouseCombo.addActionListener(e -> updateProductList());
    }

    private void advanceDay() {
        controller.advanceDay();
        addLog("第 " + controller.getCurrentDay() + " 天开始");
        updateProductList();
    }

    private void toggleAutoPlay() {
        isAutoPlaying = !isAutoPlaying;
        if (isAutoPlaying) {
            autoPlayButton.setText("停止自动播放");
            autoPlayButton.setBackground(new Color(231, 76, 60));
            startAutoPlay();
        } else {
            autoPlayButton.setText("开始自动播放");
            autoPlayButton.setBackground(new Color(46, 204, 113));
            stopAutoPlay();
        }
    }

    private void startAutoPlay() {
        autoPlayTimer = new javax.swing.Timer(500, e -> {
            if (isAutoPlaying) {
                advanceDay();
                if (controller.isGameOver()) {
                    stopAutoPlay();
                }
            }
        });
        autoPlayTimer.start();
    }

    private void stopAutoPlay() {
        if (autoPlayTimer != null) {
            autoPlayTimer.stop();
            autoPlayTimer = null;
        }
        isAutoPlaying = false;
        autoPlayButton.setText("开始自动播放");
        autoPlayButton.setBackground(new Color(46, 204, 113));
    }

    private void createShipment() {
        Warehouse originWh = (Warehouse) originWarehouseCombo.getSelectedItem();
        Port destPort = (Port) destinationPortCombo.getSelectedItem();
        Product product = (Product) productCombo.getSelectedItem();
        int quantity = (Integer) quantitySpinner.getValue();
        Cargo.ShipmentPriority priority = (Cargo.ShipmentPriority) priorityCombo.getSelectedItem();

        if (originWh == null || destPort == null || product == null) {
            JOptionPane.showMessageDialog(this, "请填写完整的运输信息", 
                "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double available = originWh.getProductQuantity(product);
        if (available < quantity) {
            JOptionPane.showMessageDialog(this, 
                "仓库中 " + product.getName() + " 库存不足！\n可用: " + available + "\n请求: " + quantity,
                "库存不足", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Shipment shipment = controller.createShipment(originWh, destPort, product, quantity, priority);
        
        if (shipment == null) {
            JOptionPane.showMessageDialog(this, 
                "创建运输单失败！可能是资金不足或没有可用航线。",
                "创建失败", JOptionPane.ERROR_MESSAGE);
            return;
        }

        addLog("创建运输单: " + product.getName() + " x " + quantity + 
               " 从 " + originWh.getPort().getName() + " 到 " + destPort.getName() +
               " (费用: " + currencyFormat.format(shipment.getTotalCost()) + ")");
        
        updateProductList();
    }

    private void updateProductList() {
        productCombo.removeAllItems();
        
        Warehouse selectedWh = (Warehouse) originWarehouseCombo.getSelectedItem();
        if (selectedWh != null) {
            Map<Product, Double> inventory = selectedWh.getInventory();
            for (Map.Entry<Product, Double> entry : inventory.entrySet()) {
                if (entry.getValue() > 0) {
                    productCombo.addItem(entry.getKey());
                }
            }
        }
    }

    private void layoutComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        buttonPanel.add(nextDayButton);
        buttonPanel.add(autoPlayButton);
        topPanel.add(buttonPanel, BorderLayout.WEST);

        JPanel shipmentPanel = createShipmentPanel();
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.add(shipmentPanel, BorderLayout.NORTH);

        JPanel logPanel = new JPanel(new BorderLayout(5, 5));
        logPanel.setBorder(BorderFactory.createTitledBorder("游戏日志"));
        logPanel.add(new JScrollPane(gameLog), BorderLayout.CENTER);
        centerPanel.add(logPanel, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
    }

    private JPanel createShipmentPanel() {
        JPanel panel = new JPanel();
        panel.setBorder(BorderFactory.createTitledBorder("创建新运输单"));
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;

        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("起运仓库:"), gbc);
        gbc.gridx = 1; gbc.gridy = row;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0.5;
        panel.add(originWarehouseCombo, gbc);
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("目的港口:"), gbc);
        gbc.gridx = 1; gbc.gridy = row;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0.5;
        panel.add(destinationPortCombo, gbc);
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("运输商品:"), gbc);
        gbc.gridx = 1; gbc.gridy = row;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0.5;
        panel.add(productCombo, gbc);
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;

        row++;
        gbc.gridx = 2; gbc.gridy = row - 3;
        panel.add(new JLabel("数量:"), gbc);
        gbc.gridx = 3; gbc.gridy = row - 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0.3;
        panel.add(quantitySpinner, gbc);
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;

        gbc.gridx = 2; gbc.gridy = row - 2;
        panel.add(new JLabel("优先级:"), gbc);
        gbc.gridx = 3; gbc.gridy = row - 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0.3;
        panel.add(priorityCombo, gbc);
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;

        row++;
        gbc.gridx = 2; gbc.gridy = row - 2;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(createShipmentButton, gbc);

        return panel;
    }

    private void initializeData() {
        List<Warehouse> warehouses = controller.getPlayer().getOwnedWarehouses();
        for (Warehouse wh : warehouses) {
            originWarehouseCombo.addItem(wh);
        }

        List<Port> ports = controller.getLogisticsSystem().getAllPorts();
        for (Port port : ports) {
            destinationPortCombo.addItem(port);
        }

        if (!warehouses.isEmpty()) {
            originWarehouseCombo.setSelectedIndex(0);
            updateProductList();
        }

        addLog("欢迎来到远洋商业帝国！");
        addLog("您的初始资金: " + currencyFormat.format(controller.getPlayer().getCash()));
        addLog("请规划您的物流路线，注意应对突发事件！");
    }

    private void addLog(String message) {
        String time = "[" + String.format("%03d", controller.getCurrentDay()) + "] ";
        gameLog.append(time + message + "\n");
        gameLog.setCaretPosition(gameLog.getDocument().getLength());
    }

    public void refresh() {
        updateProductList();
    }
}
