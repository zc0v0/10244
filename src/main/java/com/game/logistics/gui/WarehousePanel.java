package com.game.logistics.gui;

import com.game.logistics.controller.GameController;
import com.game.logistics.model.*;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class WarehousePanel extends JPanel {
    private GameController controller;
    private DecimalFormat currencyFormat;
    private JComboBox<Warehouse> warehouseCombo;
    private DefaultTableModel inventoryTableModel;
    private JTable inventoryTable;
    private JLabel totalCapacityLabel;
    private JLabel usedCapacityLabel;
    private JLabel availableCapacityLabel;
    private JLabel warehouseNameLabel;
    private JProgressBar capacityProgressBar;

    private static final String[] INVENTORY_COLUMNS = {"商品名称", "类别", "库存数量", "单位价值", "总价值", "滞销风险"};

    public WarehousePanel(GameController controller) {
        this.controller = controller;
        this.currencyFormat = new DecimalFormat("$#,##0.00");

        initializeComponents();
        layoutComponents();
        initializeData();
    }

    private void initializeComponents() {
        warehouseCombo = new JComboBox<>();
        warehouseCombo.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        warehouseCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Warehouse) {
                    Warehouse wh = (Warehouse) value;
                    setText(wh.getName() + " - " + wh.getPort().getName());
                }
                return this;
            }
        });

        warehouseNameLabel = new JLabel(" ");
        warehouseNameLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        warehouseNameLabel.setForeground(new Color(52, 152, 219));

        totalCapacityLabel = new JLabel("总容量: 0");
        usedCapacityLabel = new JLabel("已使用: 0");
        availableCapacityLabel = new JLabel("可用: 0");

        capacityProgressBar = new JProgressBar(0, 100);
        capacityProgressBar.setStringPainted(true);
        capacityProgressBar.setFont(new Font("微软雅黑", Font.BOLD, 12));

        inventoryTableModel = new DefaultTableModel(INVENTORY_COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 5) {
                    return Double.class;
                }
                return Object.class;
            }
        };

        inventoryTable = new JTable(inventoryTableModel);
        inventoryTable.setRowHeight(28);
        inventoryTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        inventoryTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        inventoryTable.setAutoCreateRowSorter(true);
        styleTable();
    }

    private void styleTable() {
        DefaultTableCellRenderer headerRenderer = (DefaultTableCellRenderer) inventoryTable.getTableHeader().getDefaultRenderer();
        headerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        headerRenderer.setFont(new Font("微软雅黑", Font.BOLD, 12));
        headerRenderer.setBackground(new Color(52, 152, 219));
        headerRenderer.setForeground(Color.WHITE);

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);

                if (column == 5 && value instanceof Double) {
                    double risk = (Double) value;
                    setText(String.format("%.1f%%", risk * 100));
                    if (risk > 0.7) {
                        setForeground(new Color(231, 76, 60));
                        setBackground(new Color(255, 240, 240));
                    } else if (risk > 0.4) {
                        setForeground(new Color(241, 196, 15));
                        setBackground(new Color(255, 250, 230));
                    } else {
                        setForeground(new Color(46, 204, 113));
                        if (!isSelected && row % 2 == 0) {
                            setBackground(new Color(250, 250, 250));
                        } else {
                            setBackground(Color.WHITE);
                        }
                    }
                } else {
                    if (!isSelected) {
                        if (row % 2 == 0) {
                            setBackground(new Color(250, 250, 250));
                        } else {
                            setBackground(Color.WHITE);
                        }
                        setForeground(Color.BLACK);
                    }
                }
                return this;
            }
        };

        for (int i = 0; i < inventoryTable.getColumnCount(); i++) {
            inventoryTable.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }

        inventoryTable.getColumnModel().getColumn(0).setPreferredWidth(150);
        inventoryTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        inventoryTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        inventoryTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        inventoryTable.getColumnModel().getColumn(4).setPreferredWidth(120);
        inventoryTable.getColumnModel().getColumn(5).setPreferredWidth(100);
    }

    private void layoutComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        JPanel selectionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        selectionPanel.add(new JLabel("选择仓库:"));
        selectionPanel.add(warehouseCombo);
        topPanel.add(selectionPanel, BorderLayout.NORTH);
        topPanel.add(warehouseNameLabel, BorderLayout.CENTER);

        JPanel infoPanel = new JPanel(new GridLayout(1, 4, 20, 10));
        infoPanel.setBorder(BorderFactory.createTitledBorder("仓库信息"));

        infoPanel.add(createInfoItem(totalCapacityLabel, new Color(52, 152, 219)));
        infoPanel.add(createInfoItem(usedCapacityLabel, new Color(241, 196, 15)));
        infoPanel.add(createInfoItem(availableCapacityLabel, new Color(46, 204, 113)));
        
        JPanel progressPanel = new JPanel(new BorderLayout(5, 5));
        progressPanel.setBorder(BorderFactory.createTitledBorder("容量使用率"));
        progressPanel.add(capacityProgressBar, BorderLayout.CENTER);
        infoPanel.add(progressPanel);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.add(infoPanel, BorderLayout.NORTH);

        JPanel inventoryPanel = new JPanel(new BorderLayout(5, 5));
        inventoryPanel.setBorder(BorderFactory.createTitledBorder("库存详情"));
        inventoryPanel.add(new JScrollPane(inventoryTable), BorderLayout.CENTER);
        centerPanel.add(inventoryPanel, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);

        warehouseCombo.addActionListener(e -> updateWarehouseDisplay());
    }

    private JPanel createInfoItem(JLabel label, Color color) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        
        label.setFont(new Font("微软雅黑", Font.BOLD, 14));
        label.setForeground(color);
        panel.add(label, BorderLayout.CENTER);
        
        return panel;
    }

    private void updateWarehouseDisplay() {
        Warehouse warehouse = (Warehouse) warehouseCombo.getSelectedItem();
        if (warehouse == null) return;

        warehouseNameLabel.setText(warehouse.getName() + " - " + warehouse.getPort().getName() + " (" + warehouse.getPort().getCountry() + ")");

        double capacity = warehouse.getCapacity();
        double used = warehouse.getCurrentUsage();
        double available = warehouse.getAvailableCapacity();
        double usagePercent = (used / capacity) * 100;

        totalCapacityLabel.setText("总容量: " + (int)capacity);
        usedCapacityLabel.setText("已使用: " + (int)used);
        availableCapacityLabel.setText("可用: " + (int)available);

        capacityProgressBar.setValue((int)Math.round(usagePercent));
        capacityProgressBar.setString(String.format("%.1f%%", usagePercent));

        if (usagePercent > 80) {
            capacityProgressBar.setForeground(new Color(231, 76, 60));
        } else if (usagePercent > 50) {
            capacityProgressBar.setForeground(new Color(241, 196, 15));
        } else {
            capacityProgressBar.setForeground(new Color(46, 204, 113));
        }

        updateInventoryTable(warehouse);
    }

    private void updateInventoryTable(Warehouse warehouse) {
        inventoryTableModel.setRowCount(0);

        Map<Product, Double> inventory = warehouse.getInventory();
        for (Map.Entry<Product, Double> entry : inventory.entrySet()) {
            Product product = entry.getKey();
            double quantity = entry.getValue();
            
            if (quantity <= 0) continue;

            double risk = controller.getRiskSystem().calculateOverstockRisk(warehouse, product);
            double totalValue = product.getValuePerUnit() * quantity;

            Object[] row = {
                product.getName(),
                product.getCategory(),
                (int)quantity,
                currencyFormat.format(product.getValuePerUnit()),
                currencyFormat.format(totalValue),
                risk
            };
            inventoryTableModel.addRow(row);
        }
    }

    private void initializeData() {
        List<Warehouse> warehouses = controller.getPlayer().getOwnedWarehouses();
        for (Warehouse wh : warehouses) {
            warehouseCombo.addItem(wh);
        }

        if (!warehouses.isEmpty()) {
            warehouseCombo.setSelectedIndex(0);
            updateWarehouseDisplay();
        }
    }

    public void refresh() {
        Warehouse selected = (Warehouse) warehouseCombo.getSelectedItem();
        if (selected != null) {
            updateWarehouseDisplay();
        }
    }
}
