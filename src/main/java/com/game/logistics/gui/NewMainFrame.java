package com.game.logistics.gui;

import com.game.logistics.controller.GameController;
import com.game.logistics.controller.GameEventListener;
import com.game.logistics.event.GameEvent;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class NewMainFrame extends JFrame implements GameEventListener {
    private GameController controller;
    private DecimalFormat currencyFormat;
    
    private DraggableMapPanel mapPanel;
    private SidebarPanel sidebarPanel;
    private GameLogPanel logPanel;
    private StatusBarPanel statusBar;

    public NewMainFrame(GameController controller) {
        this.controller = controller;
        this.currencyFormat = new DecimalFormat("$#,##0.00");
        
        controller.addListener(this);
        
        initializeFrame();
        initializeComponents();
        layoutComponents();
        
        showWelcomeMessage();
    }

    private void initializeFrame() {
        setTitle("远洋商业帝国 - 物流操盘游戏");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1500, 900);
        setMinimumSize(new Dimension(1200, 700));
        setLocationRelativeTo(null);
        
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            UIManager.put("OptionPane.messageFont", new Font("微软雅黑", Font.PLAIN, 13));
            UIManager.put("OptionPane.buttonFont", new Font("微软雅黑", Font.PLAIN, 12));
            UIManager.put("List.font", new Font("微软雅黑", Font.PLAIN, 12));
            UIManager.put("ComboBox.font", new Font("微软雅黑", Font.PLAIN, 12));
            UIManager.put("Table.font", new Font("微软雅黑", Font.PLAIN, 12));
            UIManager.put("TableHeader.font", new Font("微软雅黑", Font.BOLD, 12));
            UIManager.put("Label.font", new Font("微软雅黑", Font.PLAIN, 12));
            UIManager.put("Button.font", new Font("微软雅黑", Font.PLAIN, 12));
            UIManager.put("TextArea.font", new Font("微软雅黑", Font.PLAIN, 12));
            UIManager.put("TextField.font", new Font("微软雅黑", Font.PLAIN, 12));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void initializeComponents() {
        statusBar = new StatusBarPanel(controller);
        mapPanel = new DraggableMapPanel(controller);
        sidebarPanel = new SidebarPanel(controller);
        logPanel = new GameLogPanel(controller);
    }

    private void layoutComponents() {
        setLayout(new BorderLayout(5, 5));
        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(40, 50, 70));
        topPanel.setBorder(new EmptyBorder(5, 10, 5, 10));
        
        JLabel titleLabel = new JLabel("🌊 远洋商业帝国 - 物流操盘游戏");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setForeground(new Color(200, 220, 255));
        topPanel.add(titleLabel, BorderLayout.WEST);
        
        JPanel toolPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        toolPanel.setOpaque(false);
        
        JButton resetViewBtn = new JButton("🔄 重置视图");
        resetViewBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        resetViewBtn.setBackground(new Color(60, 75, 100));
        resetViewBtn.setForeground(new Color(220, 230, 240));
        resetViewBtn.setFocusPainted(false);
        resetViewBtn.setBorder(new LineBorder(new Color(80, 100, 130), 1, true));
        resetViewBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        resetViewBtn.addActionListener(e -> mapPanel.resetView());
        
        JButton nextDayBtn = new JButton("⏭️ 下一天");
        nextDayBtn.setFont(new Font("微软雅黑", Font.BOLD, 13));
        nextDayBtn.setBackground(new Color(52, 152, 219));
        nextDayBtn.setForeground(Color.WHITE);
        nextDayBtn.setFocusPainted(false);
        nextDayBtn.setBorder(new LineBorder(new Color(40, 120, 180), 1, true));
        nextDayBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        nextDayBtn.addActionListener(e -> advanceDay());
        
        JButton autoPlayBtn = new JButton("▶️ 自动播放");
        autoPlayBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        autoPlayBtn.setBackground(new Color(46, 204, 113));
        autoPlayBtn.setForeground(Color.WHITE);
        autoPlayBtn.setFocusPainted(false);
        autoPlayBtn.setBorder(new LineBorder(new Color(35, 170, 90), 1, true));
        autoPlayBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        javax.swing.Timer[] autoPlayTimer = {null};
        final boolean[] isAutoPlaying = {false};
        
        autoPlayBtn.addActionListener(e -> {
            if (!isAutoPlaying[0]) {
                isAutoPlaying[0] = true;
                autoPlayBtn.setText("⏹️ 停止");
                autoPlayBtn.setBackground(new Color(231, 76, 60));
                autoPlayBtn.setBorder(new LineBorder(new Color(200, 60, 45), 1, true));
                
                autoPlayTimer[0] = new javax.swing.Timer(600, evt -> {
                    if (isAutoPlaying[0] && !controller.isGameOver()) {
                        advanceDay();
                    } else {
                        ((javax.swing.Timer)evt.getSource()).stop();
                        isAutoPlaying[0] = false;
                        autoPlayBtn.setText("▶️ 自动播放");
                        autoPlayBtn.setBackground(new Color(46, 204, 113));
                        autoPlayBtn.setBorder(new LineBorder(new Color(35, 170, 90), 1, true));
                    }
                });
                autoPlayTimer[0].start();
            } else {
                isAutoPlaying[0] = false;
                autoPlayBtn.setText("▶️ 自动播放");
                autoPlayBtn.setBackground(new Color(46, 204, 113));
                autoPlayBtn.setBorder(new LineBorder(new Color(35, 170, 90), 1, true));
                if (autoPlayTimer[0] != null) {
                    autoPlayTimer[0].stop();
                }
            }
        });
        
        toolPanel.add(resetViewBtn);
        toolPanel.add(nextDayBtn);
        toolPanel.add(autoPlayBtn);
        
        topPanel.add(toolPanel, BorderLayout.EAST);
        
        add(topPanel, BorderLayout.NORTH);
        
        add(statusBar, BorderLayout.NORTH);
        
        JSplitPane centerSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        centerSplit.setDividerLocation(0.65);
        centerSplit.setResizeWeight(0.65);
        centerSplit.setContinuousLayout(true);
        centerSplit.setBorder(null);
        
        JPanel mapContainer = new JPanel(new BorderLayout(0, 0));
        mapContainer.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(80, 100, 130), 1),
            " 世界地图 [拖动平移 | 滚轮缩放 | 悬停查看信息] ",
            javax.swing.border.TitledBorder.LEFT,
            javax.swing.border.TitledBorder.TOP,
            new Font("微软雅黑", Font.BOLD, 13),
            new Color(180, 200, 220)
        ));
        mapContainer.setBackground(new Color(30, 40, 60));
        mapContainer.add(mapPanel, BorderLayout.CENTER);
        
        JSplitPane mapLogSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        mapLogSplit.setDividerLocation(0.75);
        mapLogSplit.setResizeWeight(0.75);
        mapLogSplit.setContinuousLayout(true);
        mapLogSplit.setBorder(null);
        
        mapLogSplit.setTopComponent(mapContainer);
        mapLogSplit.setBottomComponent(logPanel);
        
        centerSplit.setLeftComponent(mapLogSplit);
        centerSplit.setRightComponent(sidebarPanel);
        
        add(centerSplit, BorderLayout.CENTER);
    }

    private void advanceDay() {
        controller.advanceDay();
    }

    private void showWelcomeMessage() {
        SwingUtilities.invokeLater(() -> {
            logPanel.addLog("═══════════════════════════════════════════", "day");
            logPanel.addLog("      🌊 欢迎来到远洋商业帝国！🌊", "day");
            logPanel.addLog("═══════════════════════════════════════════", "day");
            logPanel.addLog("");
            logPanel.addLog("您的初始资金: " + currencyFormat.format(controller.getPlayer().getCash()), "success");
            logPanel.addLog("您拥有 " + controller.getPlayer().getOwnedWarehouses().size() + " 个海外仓库", "info");
            logPanel.addLog("");
            logPanel.addLog("💡 游戏提示:", "info");
            logPanel.addLog("   • 创建运输单将商品运送到其他港口盈利", "info");
            logPanel.addLog("   • 注意监控仓库库存和滞销风险", "info");
            logPanel.addLog("   • 应对突发事件及时调整航线", "info");
            logPanel.addLog("   • 一旦资金断裂，游戏结束！", "warning");
            logPanel.addLog("");
            logPanel.addDayStartLog();
        });
    }

    @Override
    public void onGameStateUpdated() {
        SwingUtilities.invokeLater(() -> {
            statusBar.refresh();
            mapPanel.refresh();
            
            List<GameEvent> newEvents = controller.getEventSystem().getActiveEvents();
            for (GameEvent event : newEvents) {
                if (!isEventLogged(event)) {
                    logPanel.addEventLog(event);
                }
            }
            
            logPanel.addDayStartLog();
        });
    }

    private boolean isEventLogged(GameEvent event) {
        return false;
    }

    @Override
    public void onGameOver() {
        SwingUtilities.invokeLater(() -> {
            logPanel.addErrorLog("═══════════════════════════════════════════");
            logPanel.addErrorLog("           ❌ 游戏结束！破产！");
            logPanel.addErrorLog("═══════════════════════════════════════════");
            logPanel.addErrorLog("您的公司在第 " + controller.getCurrentDay() + " 天宣告破产");
            logPanel.addErrorLog("错误的物流决策导致资金链断裂...");
            logPanel.addErrorLog("");
            
            Object[] options = {"重新开始", "退出游戏"};
            int choice = JOptionPane.showOptionDialog(
                this,
                "您的商业帝国已崩塌...\n\n" +
                "坚持了 " + controller.getCurrentDay() + " 天\n\n" +
                "是否重新开始？",
                "游戏结束 - 商业帝国崩塌",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.ERROR_MESSAGE,
                null,
                options,
                options[0]
            );
            
            if (choice == JOptionPane.YES_OPTION) {
                System.exit(0);
            } else {
                System.exit(0);
            }
        });
    }

    private class StatusBarPanel extends JPanel {
        private GameController controller;
        private DecimalFormat currencyFormat;
        
        private JLabel dayLabel;
        private JLabel cashLabel;
        private JLabel assetsLabel;
        private JLabel reputationLabel;
        private JLabel exchangeLabel;
        private JLabel shipmentsLabel;

        public StatusBarPanel(GameController controller) {
            this.controller = controller;
            this.currencyFormat = new DecimalFormat("$#,##0.00");
            
            initializeComponents();
            layoutComponents();
            refresh();
        }

        private void initializeComponents() {
            dayLabel = createStatusLabel("", new Color(100, 200, 255));
            cashLabel = createStatusLabel("", new Color(100, 230, 150));
            assetsLabel = createStatusLabel("", new Color(150, 200, 255));
            reputationLabel = createStatusLabel("", new Color(220, 180, 255));
            exchangeLabel = createStatusLabel("", new Color(255, 200, 100));
            shipmentsLabel = createStatusLabel("", new Color(255, 150, 150));
        }

        private JLabel createStatusLabel(String text, Color color) {
            JLabel label = new JLabel(text);
            label.setFont(new Font("微软雅黑", Font.BOLD, 13));
            label.setForeground(color);
            return label;
        }

        private void layoutComponents() {
            setLayout(new FlowLayout(FlowLayout.LEFT, 30, 8));
            setBackground(new Color(245, 247, 250));
            setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(200, 210, 220)));

            add(createStatusItem("📅 第 ", " 天", dayLabel));
            add(createStatusItem("💰 资金: ", "", cashLabel));
            add(createStatusItem("🏢 资产: ", "", assetsLabel));
            add(createStatusItem("⭐ 信誉: ", "/100", reputationLabel));
            add(createStatusItem("💱 汇率: ", "", exchangeLabel));
            add(createStatusItem("🚢 运输中: ", " 单", shipmentsLabel));
        }

        private JPanel createStatusItem(String prefix, String suffix, JLabel valueLabel) {
            JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 3, 0));
            panel.setOpaque(false);

            JLabel prefixLabel = new JLabel(prefix);
            prefixLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
            prefixLabel.setForeground(new Color(100, 110, 130));

            JLabel suffixLabel = new JLabel(suffix);
            suffixLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
            suffixLabel.setForeground(new Color(100, 110, 130));

            panel.add(prefixLabel);
            panel.add(valueLabel);
            if (!suffix.isEmpty()) {
                panel.add(suffixLabel);
            }

            return panel;
        }

        public void refresh() {
            com.game.logistics.model.Player player = controller.getPlayer();

            dayLabel.setText(String.valueOf(player.getDay()));
            cashLabel.setText(currencyFormat.format(player.getCash()));
            assetsLabel.setText(currencyFormat.format(player.getTotalAssets()));
            reputationLabel.setText(String.format("%.1f", player.getReputation()));
            exchangeLabel.setText(String.format("%.4f", player.getExchangeRate()));
            shipmentsLabel.setText(String.valueOf(player.getActiveShipments().size()));

            if (player.getCash() < 50000) {
                cashLabel.setForeground(new Color(231, 76, 60));
            } else {
                cashLabel.setForeground(new Color(46, 204, 113));
            }
        }
    }
}
