package com.game.logistics.gui;

import com.game.logistics.controller.GameController;
import com.game.logistics.event.*;
import com.game.logistics.model.*;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class EventPanel extends JPanel {
    private GameController controller;
    private DecimalFormat currencyFormat;
    private DefaultTableModel activeEventsTableModel;
    private DefaultTableModel historyTableModel;
    private JTable activeEventsTable;
    private JTable historyTable;
    private JTextArea eventDetail;

    private static final String[] ACTIVE_COLUMNS = {"事件名称", "类型", "严重程度", "剩余天数", "状态"};
    private static final String[] HISTORY_COLUMNS = {"第几天", "事件名称", "类型", "严重程度", "持续天数"};

    public EventPanel(GameController controller) {
        this.controller = controller;
        this.currencyFormat = new DecimalFormat("$#,##0.00");

        initializeComponents();
        layoutComponents();
        refresh();
    }

    private void initializeComponents() {
        activeEventsTableModel = new DefaultTableModel(ACTIVE_COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        historyTableModel = new DefaultTableModel(HISTORY_COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        activeEventsTable = new JTable(activeEventsTableModel);
        activeEventsTable.setRowHeight(25);
        activeEventsTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        activeEventsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        styleTable(activeEventsTable);

        historyTable = new JTable(historyTableModel);
        historyTable.setRowHeight(25);
        historyTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        historyTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        styleTable(historyTable);

        eventDetail = new JTextArea();
        eventDetail.setEditable(false);
        eventDetail.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        eventDetail.setLineWrap(true);
        eventDetail.setWrapStyleWord(true);
        eventDetail.setBackground(new Color(245, 247, 250));
        eventDetail.setBorder(new EmptyBorder(10, 10, 10, 10));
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
                
                if (!isSelected) {
                    if (row % 2 == 0) {
                        setBackground(new Color(250, 250, 250));
                    } else {
                        setBackground(Color.WHITE);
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
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel topPanel = new JPanel(new GridLayout(1, 2, 10, 10));

        JPanel activePanel = new JPanel(new BorderLayout(5, 5));
        activePanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(231, 76, 60), 2),
            " 当前活跃事件 ",
            javax.swing.border.TitledBorder.LEFT,
            javax.swing.border.TitledBorder.TOP,
            new Font("微软雅黑", Font.BOLD, 14),
            new Color(231, 76, 60)
        ));
        activePanel.add(new JScrollPane(activeEventsTable), BorderLayout.CENTER);
        topPanel.add(activePanel);

        JPanel historyPanel = new JPanel(new BorderLayout(5, 5));
        historyPanel.setBorder(BorderFactory.createTitledBorder(
            "历史事件日志"
        ));
        historyPanel.add(new JScrollPane(historyTable), BorderLayout.CENTER);
        topPanel.add(historyPanel);

        add(topPanel, BorderLayout.CENTER);

        JPanel detailPanel = new JPanel(new BorderLayout(5, 5));
        detailPanel.setBorder(BorderFactory.createTitledBorder("事件详情"));
        detailPanel.add(new JScrollPane(eventDetail), BorderLayout.CENTER);
        add(detailPanel, BorderLayout.SOUTH);

        addEventSelectionListeners();
    }

    private void addEventSelectionListeners() {
        activeEventsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = activeEventsTable.getSelectedRow();
                if (selectedRow >= 0) {
                    List<GameEvent> activeEvents = controller.getEventSystem().getActiveEvents();
                    if (selectedRow < activeEvents.size()) {
                        displayEventDetail(activeEvents.get(selectedRow));
                    }
                }
            }
        });

        historyTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = historyTable.getSelectedRow();
                if (selectedRow >= 0) {
                    List<GameEvent> history = controller.getEventSystem().getEventHistory();
                    int reversedIndex = history.size() - 1 - selectedRow;
                    if (reversedIndex >= 0 && reversedIndex < history.size()) {
                        displayEventDetail(history.get(reversedIndex));
                    }
                }
            }
        });
    }

    private void displayEventDetail(GameEvent event) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== 事件详情 ===\n\n");
        sb.append("事件名称: ").append(event.getName()).append("\n");
        sb.append("事件类型: ").append(getEventTypeName(event.getEventType())).append("\n");
        sb.append("严重程度: ").append(formatSeverity(event.getSeverity())).append("\n");
        sb.append("持续天数: ").append(event.getDurationDays()).append(" 天\n");
        if (event.isActive()) {
            sb.append("剩余天数: ").append(event.getDaysRemaining()).append(" 天\n");
        }
        sb.append("\n描述: ").append(event.getDescription()).append("\n");
        
        sb.append("\n=== 影响范围 ===\n");
        if (event instanceof ExtremeWeatherEvent) {
            ExtremeWeatherEvent e = (ExtremeWeatherEvent) event;
            sb.append("受影响航线: ").append(e.getAffectedRoutes().size()).append(" 条\n");
            sb.append("受影响港口: ").append(e.getAffectedPorts().size()).append(" 个\n");
        } else if (event instanceof PortStrikeEvent) {
            PortStrikeEvent e = (PortStrikeEvent) event;
            sb.append("罢工港口: ").append(e.getAffectedPort().getName()).append("\n");
        } else if (event instanceof ExchangeRateCrashEvent) {
            ExchangeRateCrashEvent e = (ExchangeRateCrashEvent) event;
            sb.append("汇率乘数: ").append(e.getExchangeRateMultiplier()).append("\n");
            sb.append("受影响货币: ").append(e.getAffectedCurrency()).append("\n");
        }

        eventDetail.setText(sb.toString());
        eventDetail.setCaretPosition(0);
    }

    private String getEventTypeName(GameEvent.EventType type) {
        switch (type) {
            case EXTREME_WEATHER:
                return "极端天气";
            case PORT_STRIKE:
                return "港口罢工";
            case EXCHANGE_RATE_CRASH:
                return "汇率暴跌";
            case FUEL_CRISIS:
                return "燃油危机";
            case PIRATE_ATTACK:
                return "海盗袭击";
            case MARKET_BOOM:
                return "市场繁荣";
            default:
                return "未知类型";
        }
    }

    private String formatSeverity(double severity) {
        if (severity < 0.4) {
            return "轻度 (" + String.format("%.1f", severity) + ")";
        } else if (severity < 0.7) {
            return "中度 (" + String.format("%.1f", severity) + ")";
        } else {
            return "严重 (" + String.format("%.1f", severity) + ")";
        }
    }

    private Color getSeverityColor(double severity) {
        if (severity < 0.4) {
            return new Color(46, 204, 113);
        } else if (severity < 0.7) {
            return new Color(241, 196, 15);
        } else {
            return new Color(231, 76, 60);
        }
    }

    public void refresh() {
        activeEventsTableModel.setRowCount(0);
        List<GameEvent> activeEvents = controller.getEventSystem().getActiveEvents();
        for (GameEvent event : activeEvents) {
            Object[] row = {
                event.getName(),
                getEventTypeName(event.getEventType()),
                String.format("%.2f", event.getSeverity()),
                event.getDaysRemaining(),
                event.isActive() ? "进行中" : "已结束"
            };
            activeEventsTableModel.addRow(row);
        }

        historyTableModel.setRowCount(0);
        List<GameEvent> history = controller.getEventSystem().getEventHistory();
        for (int i = history.size() - 1; i >= 0; i--) {
            GameEvent event = history.get(i);
            Object[] row = {
                event.getStartTime() != null ? "第 " + (controller.getCurrentDay() - event.getDurationDays() + event.getDaysRemaining()) + " 天" : "未知",
                event.getName(),
                getEventTypeName(event.getEventType()),
                String.format("%.2f", event.getSeverity()),
                event.getDurationDays()
            };
            historyTableModel.addRow(row);
        }
    }
}
