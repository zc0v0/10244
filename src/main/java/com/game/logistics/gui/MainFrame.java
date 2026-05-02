package com.game.logistics.gui;

import com.game.logistics.controller.GameController;
import com.game.logistics.controller.GameEventListener;
import java.awt.*;
import javax.swing.*;

public class MainFrame extends JFrame implements GameEventListener {
    private GameController controller;
    private JTabbedPane tabbedPane;
    private MapPanel mapPanel;
    private ControlPanel controlPanel;
    private StatusPanel statusPanel;
    private EventPanel eventPanel;
    private WarehousePanel warehousePanel;
    private ShipmentPanel shipmentPanel;

    public MainFrame(GameController controller) {
        this.controller = controller;
        controller.addListener(this);
        
        initializeFrame();
        initializeComponents();
        layoutComponents();
    }

    private void initializeFrame() {
        setTitle("远洋商业帝国 - 物流操盘游戏");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 900);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1200, 700));
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void initializeComponents() {
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        mapPanel = new MapPanel(controller);
        controlPanel = new ControlPanel(controller);
        statusPanel = new StatusPanel(controller);
        eventPanel = new EventPanel(controller);
        warehousePanel = new WarehousePanel(controller);
        shipmentPanel = new ShipmentPanel(controller);
    }

    private void layoutComponents() {
        setLayout(new BorderLayout());

        add(statusPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout());
        
        tabbedPane.addTab("世界地图", mapPanel);
        tabbedPane.addTab("运输管理", shipmentPanel);
        tabbedPane.addTab("仓库管理", warehousePanel);
        tabbedPane.addTab("事件日志", eventPanel);
        tabbedPane.addTab("游戏控制", controlPanel);

        centerPanel.add(tabbedPane, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);
    }

    @Override
    public void onGameStateUpdated() {
        SwingUtilities.invokeLater(() -> {
            statusPanel.refresh();
            mapPanel.refresh();
            shipmentPanel.refresh();
            warehousePanel.refresh();
            eventPanel.refresh();
        });
    }

    @Override
    public void onGameOver() {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(this,
                "游戏结束！\n公司已破产...\n\n坚持了 " + controller.getCurrentDay() + " 天",
                "商业帝国崩塌",
                JOptionPane.ERROR_MESSAGE);
            
            int option = JOptionPane.showConfirmDialog(this,
                "是否重新开始游戏？",
                "游戏结束",
                JOptionPane.YES_NO_OPTION);
            
            if (option == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });
    }

    public MapPanel getMapPanel() { return mapPanel; }
    public ControlPanel getControlPanel() { return controlPanel; }
    public StatusPanel getStatusPanel() { return statusPanel; }
    public EventPanel getEventPanel() { return eventPanel; }
    public WarehousePanel getWarehousePanel() { return warehousePanel; }
    public ShipmentPanel getShipmentPanel() { return shipmentPanel; }
}
