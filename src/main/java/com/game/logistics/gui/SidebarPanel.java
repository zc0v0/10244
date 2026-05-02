package com.game.logistics.gui;

import com.game.logistics.controller.GameController;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class SidebarPanel extends JPanel {
    private GameController controller;
    private JPanel contentPanel;
    private CardLayout cardLayout;
    
    private JButton selectedButton;
    private Color selectedColor = new Color(52, 152, 219);
    private Color hoverColor = new Color(60, 140, 200);
    private Color normalColor = new Color(70, 80, 100);

    public SidebarPanel(GameController controller) {
        this.controller = controller;
        
        initializeComponents();
        layoutComponents();
    }

    private void initializeComponents() {
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        contentPanel.setBackground(new Color(245, 247, 250));
    }

    private void layoutComponents() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(40, 50, 70));
        setBorder(new EmptyBorder(0, 0, 0, 0));

        JPanel navPanel = createNavigationPanel();
        add(navPanel, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
    }

    private JPanel createNavigationPanel() {
        JPanel navPanel = new JPanel();
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
        navPanel.setBackground(new Color(35, 45, 65));
        navPanel.setBorder(new EmptyBorder(15, 10, 15, 10));
        navPanel.setPreferredSize(new Dimension(140, 400));

        JLabel titleLabel = new JLabel("功能菜单");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        titleLabel.setForeground(new Color(180, 200, 220));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        navPanel.add(titleLabel);
        navPanel.add(Box.createVerticalStrut(10));
        
        JSeparator separator = new JSeparator(SwingConstants.HORIZONTAL);
        separator.setMaximumSize(new Dimension(120, 2));
        separator.setForeground(new Color(70, 85, 110));
        navPanel.add(separator);
        navPanel.add(Box.createVerticalStrut(10));

        JButton transportBtn = createNavButton("运输管理", "TRANSPORT");
        JButton warehouseBtn = createNavButton("仓库管理", "WAREHOUSE");
        JButton eventBtn = createNavButton("事件日志", "EVENT");
        JButton controlBtn = createNavButton("游戏控制", "CONTROL");

        navPanel.add(transportBtn);
        navPanel.add(Box.createVerticalStrut(8));
        navPanel.add(warehouseBtn);
        navPanel.add(Box.createVerticalStrut(8));
        navPanel.add(eventBtn);
        navPanel.add(Box.createVerticalStrut(8));
        navPanel.add(controlBtn);
        
        navPanel.add(Box.createVerticalGlue());
        
        JLabel copyrightLabel = new JLabel("远洋商业帝国");
        copyrightLabel.setFont(new Font("微软雅黑", Font.PLAIN, 10));
        copyrightLabel.setForeground(new Color(100, 120, 150));
        copyrightLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        navPanel.add(copyrightLabel);

        selectButton(controlBtn);

        return navPanel;
    }

    private JButton createNavButton(String text, String cardKey) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        button.setMaximumSize(new Dimension(120, 40));
        button.setMinimumSize(new Dimension(120, 40));
        button.setPreferredSize(new Dimension(120, 40));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setBackground(normalColor);
        button.setForeground(new Color(220, 230, 240));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        button.addActionListener(e -> {
            selectButton(button);
            showPanel(cardKey);
        });

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (button != selectedButton) {
                    button.setBackground(hoverColor);
                }
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (button != selectedButton) {
                    button.setBackground(normalColor);
                }
            }
        });

        return button;
    }

    private void selectButton(JButton button) {
        if (selectedButton != null) {
            selectedButton.setBackground(normalColor);
        }
        selectedButton = button;
        button.setBackground(selectedColor);
    }

    private void showPanel(String cardKey) {
        JPanel panel = getOrCreatePanel(cardKey);
        contentPanel.add(panel, cardKey);
        cardLayout.show(contentPanel, cardKey);
    }

    private JPanel getOrCreatePanel(String cardKey) {
        switch (cardKey) {
            case "CONTROL":
                return createCompactControlPanel();
            case "TRANSPORT":
                ShipmentPanel sp = new ShipmentPanel(controller);
                sp.setBorder(new EmptyBorder(5, 5, 5, 5));
                return sp;
            case "WAREHOUSE":
                WarehousePanel wp = new WarehousePanel(controller);
                wp.setBorder(new EmptyBorder(5, 5, 5, 5));
                return wp;
            case "EVENT":
                EventPanel ep = new EventPanel(controller);
                ep.setBorder(new EmptyBorder(5, 5, 5, 5));
                return ep;
            default:
                return new JPanel();
        }
    }

    private JPanel createCompactControlPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        panel.setBackground(new Color(245, 247, 250));

        JLabel titleLabel = new JLabel("游戏控制中心");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setForeground(new Color(40, 50, 70));
        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(20));

        JPanel timePanel = createTimeControlPanel();
        timePanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(timePanel);
        panel.add(Box.createVerticalStrut(20));

        JPanel shipmentPanel = createQuickShipmentPanel();
        shipmentPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(shipmentPanel);

        panel.add(Box.createVerticalGlue());

        return panel;
    }

    private JPanel createTimeControlPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(2, 1, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 220), 1, true),
            "时间控制",
            javax.swing.border.TitledBorder.LEFT,
            javax.swing.border.TitledBorder.TOP,
            new Font("微软雅黑", Font.BOLD, 12),
            new Color(70, 80, 100)
        ));
        panel.setBackground(new Color(250, 252, 255));
        panel.setMaximumSize(new Dimension(400, 120));

        JButton nextDayBtn = new JButton("下一天");
        nextDayBtn.setFont(new Font("微软雅黑", Font.BOLD, 14));
        nextDayBtn.setBackground(new Color(52, 152, 219));
        nextDayBtn.setForeground(Color.WHITE);
        nextDayBtn.setFocusPainted(false);
        nextDayBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        nextDayBtn.addActionListener(e -> advanceDay());

        JPanel autoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        autoPanel.setOpaque(false);

        JButton autoPlayBtn = new JButton("开始自动播放");
        autoPlayBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        autoPlayBtn.setBackground(new Color(46, 204, 113));
        autoPlayBtn.setForeground(Color.WHITE);
        autoPlayBtn.setFocusPainted(false);
        autoPlayBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        javax.swing.Timer[] autoPlayTimer = {null};
        final boolean[] isAutoPlaying = {false};

        autoPlayBtn.addActionListener(e -> {
            if (!isAutoPlaying[0]) {
                isAutoPlaying[0] = true;
                autoPlayBtn.setText("停止自动播放");
                autoPlayBtn.setBackground(new Color(231, 76, 60));
                
                autoPlayTimer[0] = new javax.swing.Timer(500, evt -> {
                    if (isAutoPlaying[0] && !controller.isGameOver()) {
                        advanceDay();
                    } else {
                        ((javax.swing.Timer)evt.getSource()).stop();
                        isAutoPlaying[0] = false;
                        autoPlayBtn.setText("开始自动播放");
                        autoPlayBtn.setBackground(new Color(46, 204, 113));
                    }
                });
                autoPlayTimer[0].start();
            } else {
                isAutoPlaying[0] = false;
                autoPlayBtn.setText("开始自动播放");
                autoPlayBtn.setBackground(new Color(46, 204, 113));
                if (autoPlayTimer[0] != null) {
                    autoPlayTimer[0].stop();
                }
            }
        });

        autoPanel.add(autoPlayBtn);

        panel.add(nextDayBtn);
        panel.add(autoPanel);

        return panel;
    }

    private JPanel createQuickShipmentPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 220), 1, true),
            "快速创建运输单",
            javax.swing.border.TitledBorder.LEFT,
            javax.swing.border.TitledBorder.TOP,
            new Font("微软雅黑", Font.BOLD, 12),
            new Color(70, 80, 100)
        ));
        panel.setBackground(new Color(250, 252, 255));
        panel.setMaximumSize(new Dimension(450, 250));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;
        JComboBox<com.game.logistics.model.Warehouse> originCombo = new JComboBox<>();
        JComboBox<com.game.logistics.model.Port> destCombo = new JComboBox<>();
        JComboBox<com.game.logistics.model.Product> productCombo = new JComboBox<>();
        JSpinner quantitySpinner = new JSpinner(new SpinnerNumberModel(100, 1, 10000, 50));
        JComboBox<com.game.logistics.model.Cargo.ShipmentPriority> priorityCombo = new JComboBox<>(com.game.logistics.model.Cargo.ShipmentPriority.values());

        java.util.List<com.game.logistics.model.Warehouse> warehouses = controller.getPlayer().getOwnedWarehouses();
        for (com.game.logistics.model.Warehouse wh : warehouses) {
            originCombo.addItem(wh);
        }

        java.util.List<com.game.logistics.model.Port> ports = controller.getLogisticsSystem().getAllPorts();
        for (com.game.logistics.model.Port port : ports) {
            destCombo.addItem(port);
        }

        originCombo.addActionListener(e -> {
            productCombo.removeAllItems();
            com.game.logistics.model.Warehouse selectedWh = (com.game.logistics.model.Warehouse) originCombo.getSelectedItem();
            if (selectedWh != null) {
                for (java.util.Map.Entry<com.game.logistics.model.Product, Double> entry : selectedWh.getInventory().entrySet()) {
                    if (entry.getValue() > 0) {
                        productCombo.addItem(entry.getKey());
                    }
                }
            }
        });

        if (!warehouses.isEmpty()) {
            originCombo.setSelectedIndex(0);
        }

        priorityCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof com.game.logistics.model.Cargo.ShipmentPriority) {
                    com.game.logistics.model.Cargo.ShipmentPriority p = (com.game.logistics.model.Cargo.ShipmentPriority) value;
                    String label;
                    switch (p) {
                        case LOW: label = "低优先级 (85%费用)"; break;
                        case NORMAL: label = "正常 (100%费用)"; break;
                        case HIGH: label = "高优先级 (130%费用)"; break;
                        case URGENT: label = "紧急 (200%费用)"; break;
                        default: label = p.toString();
                    }
                    setText(label);
                }
                return this;
            }
        });

        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("起运仓库:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        formPanel.add(originCombo, gbc);
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        row++;

        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("目的港口:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        formPanel.add(destCombo, gbc);
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        row++;

        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("运输商品:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        formPanel.add(productCombo, gbc);
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        row++;

        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("数量:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        formPanel.add(quantitySpinner, gbc);
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        row++;

        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("优先级:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        formPanel.add(priorityCombo, gbc);
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        row++;

        panel.add(formPanel, BorderLayout.CENTER);

        JButton createBtn = new JButton("创建运输单");
        createBtn.setFont(new Font("微软雅黑", Font.BOLD, 13));
        createBtn.setBackground(new Color(155, 89, 182));
        createBtn.setForeground(Color.WHITE);
        createBtn.setFocusPainted(false);
        createBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        createBtn.addActionListener(e -> {
            com.game.logistics.model.Warehouse originWh = (com.game.logistics.model.Warehouse) originCombo.getSelectedItem();
            com.game.logistics.model.Port destPort = (com.game.logistics.model.Port) destCombo.getSelectedItem();
            com.game.logistics.model.Product product = (com.game.logistics.model.Product) productCombo.getSelectedItem();
            int quantity = (Integer) quantitySpinner.getValue();
            com.game.logistics.model.Cargo.ShipmentPriority priority = (com.game.logistics.model.Cargo.ShipmentPriority) priorityCombo.getSelectedItem();

            if (originWh == null || destPort == null || product == null) {
                JOptionPane.showMessageDialog(this, "请填写完整的运输信息", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            double available = originWh.getProductQuantity(product);
            if (available < quantity) {
                JOptionPane.showMessageDialog(this, 
                    "仓库中 " + product.getName() + " 库存不足！\n可用: " + available + "\n请求: " + quantity,
                    "库存不足", JOptionPane.WARNING_MESSAGE);
                return;
            }

            com.game.logistics.model.Shipment shipment = controller.createShipment(originWh, destPort, product, quantity, priority);
            
            if (shipment == null) {
                JOptionPane.showMessageDialog(this, 
                    "创建运输单失败！可能是资金不足或没有可用航线。",
                    "创建失败", JOptionPane.ERROR_MESSAGE);
                return;
            }

            JOptionPane.showMessageDialog(this, 
                "运输单创建成功！\n费用: " + new java.text.DecimalFormat("$#,##0.00").format(shipment.getTotalCost()),
                "成功", JOptionPane.INFORMATION_MESSAGE);

            originCombo.setSelectedItem(originWh);
        });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        btnPanel.setOpaque(false);
        btnPanel.add(createBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void advanceDay() {
        controller.advanceDay();
    }
}
