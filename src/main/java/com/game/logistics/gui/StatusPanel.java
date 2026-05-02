package com.game.logistics.gui;

import com.game.logistics.controller.GameController;
import com.game.logistics.model.*;
import java.awt.*;
import java.text.DecimalFormat;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class StatusPanel extends JPanel {
    private GameController controller;
    private DecimalFormat currencyFormat;
    private DecimalFormat decimalFormat;

    private JLabel dayLabel;
    private JLabel cashLabel;
    private JLabel assetsLabel;
    private JLabel reputationLabel;
    private JLabel exchangeRateLabel;
    private JLabel activeShipmentsLabel;

    public StatusPanel(GameController controller) {
        this.controller = controller;
        this.currencyFormat = new DecimalFormat("$#,##0.00");
        this.decimalFormat = new DecimalFormat("0.00");

        initializeComponents();
        layoutComponents();
        refresh();
    }

    private void initializeComponents() {
        dayLabel = createValueLabel("");
        cashLabel = createValueLabel("");
        assetsLabel = createValueLabel("");
        reputationLabel = createValueLabel("");
        exchangeRateLabel = createValueLabel("");
        activeShipmentsLabel = createValueLabel("");
    }

    private JLabel createValueLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("微软雅黑", Font.BOLD, 14));
        label.setForeground(new Color(50, 50, 50));
        return label;
    }

    private void layoutComponents() {
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(10, 15, 10, 15));
        setBackground(new Color(245, 247, 250));

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 5));
        leftPanel.setOpaque(false);

        leftPanel.add(createStatusItem("第", "天", dayLabel, new Color(41, 128, 185)));
        leftPanel.add(createStatusItem("资金: ", "", cashLabel, new Color(46, 204, 113)));
        leftPanel.add(createStatusItem("资产: ", "", assetsLabel, new Color(52, 152, 219)));
        leftPanel.add(createStatusItem("信誉: ", "/100", reputationLabel, new Color(155, 89, 182)));

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 5));
        rightPanel.setOpaque(false);

        rightPanel.add(createStatusItem("汇率: ", "", exchangeRateLabel, new Color(230, 126, 34)));
        rightPanel.add(createStatusItem("活跃运输: ", "单", activeShipmentsLabel, new Color(231, 76, 60)));

        add(leftPanel, BorderLayout.WEST);
        add(rightPanel, BorderLayout.EAST);
    }

    private JPanel createStatusItem(String prefix, String suffix, JLabel valueLabel, Color color) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 3, 0));
        panel.setOpaque(false);

        JLabel prefixLabel = new JLabel(prefix);
        prefixLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        prefixLabel.setForeground(new Color(100, 100, 100));

        valueLabel.setForeground(color);

        JLabel suffixLabel = new JLabel(suffix);
        suffixLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        suffixLabel.setForeground(new Color(100, 100, 100));

        panel.add(prefixLabel);
        panel.add(valueLabel);
        if (!suffix.isEmpty()) {
            panel.add(suffixLabel);
        }

        return panel;
    }

    public void refresh() {
        Player player = controller.getPlayer();

        dayLabel.setText(String.valueOf(player.getDay()));
        cashLabel.setText(currencyFormat.format(player.getCash()));
        assetsLabel.setText(currencyFormat.format(player.getTotalAssets()));
        reputationLabel.setText(decimalFormat.format(player.getReputation()));
        exchangeRateLabel.setText(decimalFormat.format(player.getExchangeRate()));
        activeShipmentsLabel.setText(String.valueOf(player.getActiveShipments().size()));

        if (player.getCash() < 50000) {
            cashLabel.setForeground(new Color(231, 76, 60));
        } else {
            cashLabel.setForeground(new Color(46, 204, 113));
        }
    }
}
