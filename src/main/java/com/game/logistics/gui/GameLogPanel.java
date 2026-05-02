package com.game.logistics.gui;

import com.game.logistics.controller.GameController;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.*;

public class GameLogPanel extends JPanel {
    private GameController controller;
    private JTextPane logPane;
    private StyledDocument doc;
    private DecimalFormat currencyFormat;
    private List<String> logHistory;
    
    private Style defaultStyle;
    private Style warningStyle;
    private Style errorStyle;
    private Style successStyle;
    private Style infoStyle;
    private Style dayStyle;

    public GameLogPanel(GameController controller) {
        this.controller = controller;
        this.currencyFormat = new DecimalFormat("$#,##0.00");
        this.logHistory = new ArrayList<>();

        initializeComponents();
        layoutComponents();
        initializeStyles();
    }

    private void initializeComponents() {
        logPane = new JTextPane();
        logPane.setEditable(false);
        logPane.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        logPane.setBackground(new Color(25, 30, 40));
        logPane.setMargin(new Insets(10, 15, 10, 15));
        logPane.setCaretColor(new Color(200, 200, 200));
        logPane.setHighlighter(null);

        doc = logPane.getStyledDocument();
    }

    private void initializeStyles() {
        StyleContext sc = StyleContext.getDefaultStyleContext();
        
        defaultStyle = doc.addStyle("default", null);
        StyleConstants.setForeground(defaultStyle, new Color(220, 220, 220));
        StyleConstants.setFontFamily(defaultStyle, "微软雅黑");
        StyleConstants.setFontSize(defaultStyle, 13);

        dayStyle = doc.addStyle("day", defaultStyle);
        StyleConstants.setForeground(dayStyle, new Color(100, 200, 255));
        StyleConstants.setBold(dayStyle, true);

        infoStyle = doc.addStyle("info", defaultStyle);
        StyleConstants.setForeground(infoStyle, new Color(150, 200, 230));

        successStyle = doc.addStyle("success", defaultStyle);
        StyleConstants.setForeground(successStyle, new Color(100, 230, 150));
        StyleConstants.setBold(successStyle, true);

        warningStyle = doc.addStyle("warning", defaultStyle);
        StyleConstants.setForeground(warningStyle, new Color(255, 200, 100));
        StyleConstants.setBold(warningStyle, true);

        errorStyle = doc.addStyle("error", defaultStyle);
        StyleConstants.setForeground(errorStyle, new Color(255, 100, 100));
        StyleConstants.setBold(errorStyle, true);
    }

    private void layoutComponents() {
        setLayout(new BorderLayout(5, 5));
        setBackground(new Color(30, 35, 45));
        setBorder(new EmptyBorder(5, 10, 10, 10));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(new EmptyBorder(5, 5, 5, 5));

        JLabel titleLabel = new JLabel("📋 游戏日志");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        titleLabel.setForeground(new Color(180, 200, 220));
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        buttonPanel.setOpaque(false);

        JButton clearBtn = new JButton("清空");
        clearBtn.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        clearBtn.setForeground(new Color(200, 200, 200));
        clearBtn.setBackground(new Color(60, 70, 90));
        clearBtn.setFocusPainted(false);
        clearBtn.setBorderPainted(false);
        clearBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        clearBtn.addActionListener(e -> clearLog());

        buttonPanel.add(clearBtn);
        headerPanel.add(buttonPanel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(logPane);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(60, 70, 90), 1, true));
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        
        JScrollBar vScroll = scrollPane.getVerticalScrollBar();
        vScroll.setBackground(new Color(40, 50, 70));
        vScroll.setForeground(new Color(100, 120, 150));
        vScroll.setUnitIncrement(20);
        vScroll.setBlockIncrement(60);

        add(scrollPane, BorderLayout.CENTER);
    }

    public void addLog(String message) {
        addLog(message, "info");
    }

    public void addLog(String message, String styleType) {
        try {
            String time = "[" + String.format("%03d", controller.getCurrentDay()) + "] ";
            doc.insertString(doc.getLength(), time, dayStyle);

            Style style;
            switch (styleType.toLowerCase()) {
                case "warning":
                    style = warningStyle;
                    break;
                case "error":
                    style = errorStyle;
                    break;
                case "success":
                    style = successStyle;
                    break;
                case "day":
                    style = dayStyle;
                    break;
                default:
                    style = infoStyle;
            }

            doc.insertString(doc.getLength(), message + "\n", style);
            logHistory.add(message);

            logPane.setCaretPosition(doc.getLength());
            scrollToBottom();
        } catch (BadLocationException ex) {
            ex.printStackTrace();
        }
    }

    public void addDayStartLog() {
        addLog("═══ 第 " + controller.getCurrentDay() + " 天开始 ═══", "day");
    }

    public void addShipmentLog(com.game.logistics.model.Shipment shipment) {
        String productName = shipment.getCargo().getProduct().getName();
        String origin = shipment.getRoute().getOrigin().getName();
        String dest = shipment.getRoute().getDestination().getName();
        int quantity = (int) shipment.getCargo().getQuantity();
        String cost = currencyFormat.format(shipment.getTotalCost());
        
        addLog("创建运输: " + productName + " x" + quantity + 
                " 从 " + origin + " -> " + dest + 
                " (费用: " + cost + ")", "success");
    }

    public void addEventLog(com.game.logistics.event.GameEvent event) {
        String eventType = getEventTypeText(event.getEventType());
        addLog("【" + eventType + "】" + event.getName() + ": " + event.getDescription(), "warning");
    }

    public void addWarningLog(String message) {
        addLog("⚠️ 警告: " + message, "warning");
    }

    public void addErrorLog(String message) {
        addLog("❌ 错误: " + message, "error");
    }

    public void addSuccessLog(String message) {
        addLog("✅ " + message, "success");
    }

    private String getEventTypeText(com.game.logistics.event.GameEvent.EventType type) {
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
                return "未知事件";
        }
    }

    private void scrollToBottom() {
        JScrollBar vertical = ((JScrollPane) logPane.getParent().getParent()).getVerticalScrollBar();
        vertical.setValue(vertical.getMaximum());
    }

    public void clearLog() {
        try {
            doc.remove(0, doc.getLength());
            logHistory.clear();
            addLog("日志已清空", "info");
        } catch (BadLocationException ex) {
            ex.printStackTrace();
        }
    }

    public List<String> getLogHistory() {
        return new ArrayList<>(logHistory);
    }
}
