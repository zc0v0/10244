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

public class ShipmentPanel extends JPanel {
    private GameController controller;
    private DecimalFormat currencyFormat;
    private DefaultTableModel activeShipmentsTableModel;
    private DefaultTableModel completedShipmentsTableModel;
    private JTable activeShipmentsTable;
    private JTable completedShipmentsTable;
    private JTextArea shipmentDetail;
    private JButton changePriorityButton;
    private JButton rerouteButton;

    private static final String[] ACTIVE_COLUMNS = {"运输单ID", "商品", "数量", "起点", "终点", "当前位置", "状态", "已运输天数", "总成本"};
    private static final String[] COMPLETED_COLUMNS = {"运输单ID", "商品", "数量", "起点", "终点", "总天数", "总成本"};

    public ShipmentPanel(GameController controller) {
        this.controller = controller;
        this.currencyFormat = new DecimalFormat("$#,##0.00");

        initializeComponents();
        layoutComponents();
        setupListeners();
        refresh();
    }

    private void initializeComponents() {
        activeShipmentsTableModel = new DefaultTableModel(ACTIVE_COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        completedShipmentsTableModel = new DefaultTableModel(COMPLETED_COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        activeShipmentsTable = new JTable(activeShipmentsTableModel);
        activeShipmentsTable.setRowHeight(28);
        activeShipmentsTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        activeShipmentsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        activeShipmentsTable.setAutoCreateRowSorter(true);
        styleTable(activeShipmentsTable);

        completedShipmentsTable = new JTable(completedShipmentsTableModel);
        completedShipmentsTable.setRowHeight(28);
        completedShipmentsTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        completedShipmentsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        completedShipmentsTable.setAutoCreateRowSorter(true);
        styleTable(completedShipmentsTable);

        shipmentDetail = new JTextArea();
        shipmentDetail.setEditable(false);
        shipmentDetail.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        shipmentDetail.setLineWrap(true);
        shipmentDetail.setWrapStyleWord(true);
        shipmentDetail.setBackground(new Color(245, 247, 250));
        shipmentDetail.setBorder(new EmptyBorder(10, 10, 10, 10));

        changePriorityButton = new JButton("更改优先级");
        changePriorityButton.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        changePriorityButton.setBackground(new Color(52, 152, 219));
        changePriorityButton.setForeground(Color.WHITE);
        changePriorityButton.setFocusPainted(false);
        changePriorityButton.setEnabled(false);

        rerouteButton = new JButton("更改航线");
        rerouteButton.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        rerouteButton.setBackground(new Color(155, 89, 182));
        rerouteButton.setForeground(Color.WHITE);
        rerouteButton.setFocusPainted(false);
        rerouteButton.setEnabled(false);
    }

    private void styleTable(JTable table) {
        DefaultTableCellRenderer headerRenderer = (DefaultTableCellRenderer) table.getTableHeader().getDefaultRenderer();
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

                int statusColumn = -1;
                if (table == activeShipmentsTable) {
                    statusColumn = 6;
                }

                if (column == statusColumn && value != null) {
                    String status = value.toString();
                    if (status.contains("延迟")) {
                        setForeground(new Color(231, 76, 60));
                        setBackground(new Color(255, 240, 240));
                    } else if (status.contains("运输中")) {
                        setForeground(new Color(52, 152, 219));
                        if (!isSelected && row % 2 == 0) {
                            setBackground(new Color(250, 250, 250));
                        } else {
                            setBackground(Color.WHITE);
                        }
                    } else if (status.contains("港口")) {
                        setForeground(new Color(241, 196, 15));
                        if (!isSelected && row % 2 == 0) {
                            setBackground(new Color(250, 250, 250));
                        } else {
                            setBackground(Color.WHITE);
                        }
                    } else {
                        setForeground(Color.BLACK);
                        if (!isSelected && row % 2 == 0) {
                            setBackground(new Color(250, 250, 250));
                        } else {
                            setBackground(Color.WHITE);
                        }
                    }
                } else {
                    setForeground(Color.BLACK);
                    if (!isSelected) {
                        if (row % 2 == 0) {
                            setBackground(new Color(250, 250, 250));
                        } else {
                            setBackground(Color.WHITE);
                        }
                    }
                }
                return this;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }
    }

    private void layoutComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 15, 15, 15));

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("微软雅黑", Font.PLAIN, 13));

        JPanel activePanel = new JPanel(new BorderLayout(10, 10));
        
        JPanel toolbarPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        toolbarPanel.add(changePriorityButton);
        toolbarPanel.add(rerouteButton);
        activePanel.add(toolbarPanel, BorderLayout.NORTH);

        activePanel.add(new JScrollPane(activeShipmentsTable), BorderLayout.CENTER);

        JPanel completedPanel = new JPanel(new BorderLayout(5, 5));
        completedPanel.add(new JScrollPane(completedShipmentsTable), BorderLayout.CENTER);

        tabbedPane.addTab("活跃运输单 (" + controller.getPlayer().getActiveShipments().size() + ")", activePanel);
        tabbedPane.addTab("已完成运输单", completedPanel);

        add(tabbedPane, BorderLayout.CENTER);

        JPanel detailPanel = new JPanel(new BorderLayout(5, 5));
        detailPanel.setBorder(BorderFactory.createTitledBorder("运输单详情"));
        detailPanel.add(new JScrollPane(shipmentDetail), BorderLayout.CENTER);
        add(detailPanel, BorderLayout.SOUTH);
    }

    private void setupListeners() {
        activeShipmentsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = activeShipmentsTable.getSelectedRow();
                if (selectedRow >= 0) {
                    int modelRow = activeShipmentsTable.convertRowIndexToModel(selectedRow);
                    List<Shipment> activeShipments = controller.getPlayer().getActiveShipments();
                    if (modelRow < activeShipments.size()) {
                        displayShipmentDetail(activeShipments.get(modelRow));
                        changePriorityButton.setEnabled(true);
                        rerouteButton.setEnabled(true);
                    }
                } else {
                    changePriorityButton.setEnabled(false);
                    rerouteButton.setEnabled(false);
                }
            }
        });

        completedShipmentsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = completedShipmentsTable.getSelectedRow();
                if (selectedRow >= 0) {
                    int modelRow = completedShipmentsTable.convertRowIndexToModel(selectedRow);
                    List<Shipment> completedShipments = controller.getPlayer().getCompletedShipments();
                    int index = completedShipments.size() - 1 - modelRow;
                    if (index >= 0 && index < completedShipments.size()) {
                        displayShipmentDetail(completedShipments.get(index));
                    }
                }
                changePriorityButton.setEnabled(false);
                rerouteButton.setEnabled(false);
            }
        });

        changePriorityButton.addActionListener(e -> changePriority());
        rerouteButton.addActionListener(e -> rerouteShipment());
    }

    private void displayShipmentDetail(Shipment shipment) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== 运输单详情 ===\n\n");
        sb.append("运输单ID: ").append(shipment.getId()).append("\n");
        sb.append("状态: ").append(getStatusText(shipment.getStatus())).append("\n");
        sb.append("优先级: ").append(getPriorityText(shipment.getCargo().getPriority())).append("\n\n");
        
        sb.append("=== 货物信息 ===\n");
        sb.append("商品: ").append(shipment.getCargo().getProduct().getName()).append("\n");
        sb.append("数量: ").append((int)shipment.getCargo().getQuantity()).append("\n");
        sb.append("单位价值: ").append(currencyFormat.format(shipment.getCargo().getProduct().getValuePerUnit())).append("\n");
        sb.append("当前价值: ").append(currencyFormat.format(shipment.getCargo().getCurrentValue())).append("\n");
        if (shipment.getCargo().getDaysInStorage() > 0) {
            sb.append("存储天数: ").append(shipment.getCargo().getDaysInStorage()).append(" 天\n");
            sb.append("折旧率: ").append(String.format("%.1f%%", shipment.getCargo().getDepreciationRate() * 100)).append("\n");
        }
        sb.append("\n");

        sb.append("=== 航线信息 ===\n");
        sb.append("航线: ").append(shipment.getRoute().getName()).append("\n");
        sb.append("起点: ").append(shipment.getRoute().getOrigin().getName()).append("\n");
        sb.append("终点: ").append(shipment.getRoute().getDestination().getName()).append("\n");
        sb.append("当前位置: ").append(shipment.getCurrentLocation() != null ? shipment.getCurrentLocation().getName() : "未知").append("\n");
        sb.append("已运输天数: ").append(shipment.getDaysInTransit()).append(" 天\n");
        sb.append("总成本: ").append(currencyFormat.format(shipment.getTotalCost())).append("\n\n");

        sb.append("=== 运输路径 ===\n");
        List<Port> path = shipment.getCurrentPath();
        for (int i = 0; i < path.size(); i++) {
            Port port = path.get(i);
            if (i < shipment.getCurrentPathIndex()) {
                sb.append("[已完成] ");
            } else if (i == shipment.getCurrentPathIndex()) {
                sb.append("[当前位置] ");
            } else {
                sb.append("[待运输] ");
            }
            sb.append(port.getName()).append("\n");
        }

        shipmentDetail.setText(sb.toString());
        shipmentDetail.setCaretPosition(0);
    }

    private String getStatusText(Shipment.ShipmentStatus status) {
        switch (status) {
            case PENDING:
                return "等待中";
            case IN_TRANSIT:
                return "运输中";
            case AT_PORT:
                return "在港口";
            case DELIVERED:
                return "已送达";
            case DELAYED:
                return "延迟";
            case CANCELLED:
                return "已取消";
            default:
                return "未知";
        }
    }

    private String getPriorityText(Cargo.ShipmentPriority priority) {
        switch (priority) {
            case LOW:
                return "低优先级";
            case NORMAL:
                return "正常";
            case HIGH:
                return "高优先级";
            case URGENT:
                return "紧急";
            default:
                return "未知";
        }
    }

    private void changePriority() {
        int selectedRow = activeShipmentsTable.getSelectedRow();
        if (selectedRow < 0) return;

        int modelRow = activeShipmentsTable.convertRowIndexToModel(selectedRow);
        List<Shipment> activeShipments = controller.getPlayer().getActiveShipments();
        if (modelRow >= activeShipments.size()) return;

        Shipment shipment = activeShipments.get(modelRow);

        String[] options = {"低优先级", "正常", "高优先级", "紧急"};
        int currentIndex = shipment.getCargo().getPriority().ordinal();
        
        String selected = (String) JOptionPane.showInputDialog(
            this,
            "选择新的运输优先级:",
            "更改优先级",
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[currentIndex]
        );

        if (selected != null) {
            Cargo.ShipmentPriority newPriority = Cargo.ShipmentPriority.valueOf(
                selected.replace("低优先级", "LOW")
                       .replace("正常", "NORMAL")
                       .replace("高优先级", "HIGH")
                       .replace("紧急", "URGENT")
            );

            controller.changeShipmentPriority(shipment, newPriority);
            displayShipmentDetail(shipment);
            refresh();
        }
    }

    private void rerouteShipment() {
        int selectedRow = activeShipmentsTable.getSelectedRow();
        if (selectedRow < 0) return;

        int modelRow = activeShipmentsTable.convertRowIndexToModel(selectedRow);
        List<Shipment> activeShipments = controller.getPlayer().getActiveShipments();
        if (modelRow >= activeShipments.size()) return;

        Shipment shipment = activeShipments.get(modelRow);
        Port currentPort = shipment.getCurrentLocation();
        Port destination = shipment.getRoute().getDestination();

        if (currentPort == null || currentPort.getId().equals(destination.getId())) {
            JOptionPane.showMessageDialog(this, 
                "无法更改航线：运输已接近完成", 
                "提示", 
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        List<Route> availableRoutes = controller.getLogisticsSystem().findAllRoutes(currentPort, destination);
        if (availableRoutes.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "没有可用的替代航线", 
                "错误", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        DefaultListModel<String> routeListModel = new DefaultListModel<>();
        for (Route route : availableRoutes) {
            double cost = controller.getPricingSystem().calculateRouteCost(route, shipment.getCargo());
            String info = String.format("%s (成本: %s, 预计: %.1f天)",
                route.getName(), currencyFormat.format(cost), route.getTotalDuration());
            routeListModel.addElement(info);
        }

        JList<String> routeList = new JList<>(routeListModel);
        routeList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        routeList.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        routeList.setSelectedIndex(0);

        JOptionPane.showMessageDialog(
            this,
            new JScrollPane(routeList),
            "选择新航线",
            JOptionPane.QUESTION_MESSAGE
        );

        int selectedIndex = routeList.getSelectedIndex();
        if (selectedIndex >= 0 && selectedIndex < availableRoutes.size()) {
            controller.rerouteShipment(shipment, availableRoutes.get(selectedIndex));
            displayShipmentDetail(shipment);
            refresh();
        }
    }

    public void refresh() {
        activeShipmentsTableModel.setRowCount(0);
        List<Shipment> activeShipments = controller.getPlayer().getActiveShipments();
        for (Shipment shipment : activeShipments) {
            Object[] row = {
                shipment.getId(),
                shipment.getCargo().getProduct().getName(),
                (int)shipment.getCargo().getQuantity(),
                shipment.getRoute().getOrigin().getName(),
                shipment.getRoute().getDestination().getName(),
                shipment.getCurrentLocation() != null ? shipment.getCurrentLocation().getName() : "未知",
                getStatusText(shipment.getStatus()),
                (int)shipment.getDaysInTransit(),
                currencyFormat.format(shipment.getTotalCost())
            };
            activeShipmentsTableModel.addRow(row);
        }

        completedShipmentsTableModel.setRowCount(0);
        List<Shipment> completedShipments = controller.getPlayer().getCompletedShipments();
        for (int i = completedShipments.size() - 1; i >= 0; i--) {
            Shipment shipment = completedShipments.get(i);
            Object[] row = {
                shipment.getId(),
                shipment.getCargo().getProduct().getName(),
                (int)shipment.getCargo().getQuantity(),
                shipment.getRoute().getOrigin().getName(),
                shipment.getRoute().getDestination().getName(),
                (int)shipment.getDaysInTransit(),
                currencyFormat.format(shipment.getTotalCost())
            };
            completedShipmentsTableModel.addRow(row);
        }
    }
}
