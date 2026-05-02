package com.game.logistics.gui;

import com.game.logistics.controller.GameController;
import com.game.logistics.event.GameEvent;
import com.game.logistics.model.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List;
import javax.swing.*;

public class MapPanel extends JPanel {
    private GameController controller;
    private Map<String, Point2D.Double> portCoordinates;
    private double minX, maxX, minY, maxY;
    private int margin = 60;

    public MapPanel(GameController controller) {
        this.controller = controller;
        this.portCoordinates = new HashMap<>();
        initializeMap();
        setBackground(new Color(30, 40, 60));
        setPreferredSize(new Dimension(1000, 600));
    }

    private void initializeMap() {
        List<Port> ports = controller.getLogisticsSystem().getAllPorts();
        if (ports.isEmpty()) return;

        minX = Double.MAX_VALUE;
        maxX = Double.MIN_VALUE;
        minY = Double.MAX_VALUE;
        maxY = Double.MIN_VALUE;

        for (Port port : ports) {
            minX = Math.min(minX, port.getX());
            maxX = Math.max(maxX, port.getX());
            minY = Math.min(minY, port.getY());
            maxY = Math.max(maxY, port.getY());
        }

        double xRange = maxX - minX;
        double yRange = maxY - minY;
        minX -= xRange * 0.1;
        maxX += xRange * 0.1;
        minY -= yRange * 0.1;
        maxY += yRange * 0.1;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawBackground(g2d);
        drawRoutes(g2d);
        drawShipments(g2d);
        drawPorts(g2d);
        drawWarehouses(g2d);
    }

    private void drawBackground(Graphics2D g2d) {
        g2d.setColor(new Color(40, 50, 80));
        g2d.fillRect(0, 0, getWidth(), getHeight());

        g2d.setColor(new Color(50, 60, 90));
        g2d.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 
                                      1f, new float[] {10f, 5f}, 0f));

        int gridSize = 50;
        for (int x = 0; x < getWidth(); x += gridSize) {
            g2d.drawLine(x, 0, x, getHeight());
        }
        for (int y = 0; y < getHeight(); y += gridSize) {
            g2d.drawLine(0, y, getWidth(), y);
        }

        g2d.setStroke(new BasicStroke());
    }

    private Point2D.Double convertToScreen(Port port) {
        return convertToScreen(port.getX(), port.getY());
    }

    private Point2D.Double convertToScreen(double x, double y) {
        double screenX = margin + (x - minX) / (maxX - minX) * (getWidth() - 2 * margin);
        double screenY = margin + (maxY - y) / (maxY - minY) * (getHeight() - 2 * margin);
        return new Point2D.Double(screenX, screenY);
    }

    private void drawRoutes(Graphics2D g2d) {
        List<Route> routes = controller.getLogisticsSystem().getAllRoutes();

        for (Route route : routes) {
            Point2D.Double origin = convertToScreen(route.getOrigin());
            Point2D.Double dest = convertToScreen(route.getDestination());

            Color lineColor;
            if (route.isWeatherDisrupted()) {
                lineColor = new Color(255, 100, 100, 150);
            } else {
                lineColor = new Color(100, 150, 255, 100);
            }

            g2d.setColor(lineColor);
            g2d.setStroke(new BasicStroke(2.5f));

            double midX = (origin.getX() + dest.getX()) / 2;
            double midY = (origin.getY() + dest.getY()) / 2;
            double offset = 30;
            double angle = Math.atan2(dest.getY() - origin.getY(), dest.getX() - origin.getX());
            double ctrlX = midX + Math.sin(angle) * offset;
            double ctrlY = midY - Math.cos(angle) * offset;

            QuadCurve2D curve = new QuadCurve2D.Double(
                origin.getX(), origin.getY(),
                ctrlX, ctrlY,
                dest.getX(), dest.getY()
            );
            g2d.draw(curve);

            drawArrow(g2d, curve);
        }

        g2d.setStroke(new BasicStroke());
    }

    private void drawArrow(Graphics2D g2d, QuadCurve2D curve) {
        double t = 0.85;
        double x1 = curve.getX1();
        double y1 = curve.getY1();
        double cx = curve.getCtrlX();
        double cy = curve.getCtrlY();
        double x2 = curve.getX2();
        double y2 = curve.getY2();

        double x = Math.pow(1-t, 2) * x1 + 2 * (1-t) * t * cx + Math.pow(t, 2) * x2;
        double y = Math.pow(1-t, 2) * y1 + 2 * (1-t) * t * cy + Math.pow(t, 2) * y2;

        double dx = 2 * (1-t) * (cx - x1) + 2 * t * (x2 - cx);
        double dy = 2 * (1-t) * (cy - y1) + 2 * t * (y2 - cy);
        double angle = Math.atan2(dy, dx);

        int arrowLen = 10;
        int arrowWidth = 6;

        Polygon arrow = new Polygon();
        arrow.addPoint((int)x, (int)y);
        arrow.addPoint(
            (int)(x - arrowLen * Math.cos(angle - Math.PI/6)),
            (int)(y - arrowLen * Math.sin(angle - Math.PI/6))
        );
        arrow.addPoint(
            (int)(x - arrowLen * Math.cos(angle + Math.PI/6)),
            (int)(y - arrowLen * Math.sin(angle + Math.PI/6))
        );

        g2d.fill(arrow);
    }

    private void drawPorts(Graphics2D g2d) {
        List<Port> ports = controller.getLogisticsSystem().getAllPorts();

        for (Port port : ports) {
            Point2D.Double pos = convertToScreen(port);
            int portRadius = 20;

            Color portColor;
            if (port.isOnStrike()) {
                portColor = new Color(255, 50, 50);
            } else {
                portColor = new Color(50, 200, 150);
            }

            GradientPaint gradient = new GradientPaint(
                (float)pos.getX() - portRadius, (float)pos.getY() - portRadius,
                portColor.brighter(),
                (float)pos.getX() + portRadius, (float)pos.getY() + portRadius,
                portColor.darker()
            );
            g2d.setPaint(gradient);

            g2d.fillOval((int)(pos.getX() - portRadius), (int)(pos.getY() - portRadius), 
                         portRadius * 2, portRadius * 2);

            g2d.setColor(Color.WHITE);
            g2d.setStroke(new BasicStroke(2f));
            g2d.drawOval((int)(pos.getX() - portRadius), (int)(pos.getY() - portRadius), 
                         portRadius * 2, portRadius * 2);

            g2d.setColor(new Color(240, 240, 240));
            g2d.setFont(new Font("微软雅黑", Font.BOLD, 11));
            FontMetrics fm = g2d.getFontMetrics();
            int textWidth = fm.stringWidth(port.getName());
            g2d.drawString(port.getName(), (int)(pos.getX() - textWidth/2), (int)(pos.getY() + portRadius + 18));

            if (port.isOnStrike()) {
                g2d.setColor(new Color(255, 200, 0));
                g2d.setFont(new Font("微软雅黑", Font.BOLD, 9));
                g2d.drawString("罢工!", (int)(pos.getX() - 12), (int)(pos.getY() - portRadius - 5));
            }
        }

        g2d.setStroke(new BasicStroke());
    }

    private void drawWarehouses(Graphics2D g2d) {
        List<Warehouse> warehouses = controller.getPlayer().getOwnedWarehouses();

        for (Warehouse warehouse : warehouses) {
            Point2D.Double pos = convertToScreen(warehouse.getPort());
            int offsetX = 35;
            int offsetY = -35;

            int whSize = 16;
            int x = (int)(pos.getX() + offsetX);
            int y = (int)(pos.getY() + offsetY);

            double usageRatio = warehouse.getCurrentUsage() / warehouse.getCapacity();

            Color whColor;
            if (usageRatio > 0.8) {
                whColor = new Color(255, 150, 0);
            } else if (usageRatio > 0.5) {
                whColor = new Color(255, 200, 50);
            } else {
                whColor = new Color(150, 220, 100);
            }

            g2d.setColor(whColor);
            g2d.fillRect(x - whSize/2, y - whSize/2, whSize, whSize);

            g2d.setColor(new Color(80, 80, 80));
            g2d.setStroke(new BasicStroke(1.5f));
            g2d.drawRect(x - whSize/2, y - whSize/2, whSize, whSize);

            int barWidth = whSize;
            int barHeight = 4;
            int barY = y + whSize/2 + 3;

            g2d.setColor(new Color(200, 200, 200));
            g2d.fillRect(x - barWidth/2, barY, barWidth, barHeight);

            g2d.setColor(new Color(50, 150, 255));
            g2d.fillRect(x - barWidth/2, barY, (int)(barWidth * usageRatio), barHeight);
        }

        g2d.setStroke(new BasicStroke());
    }

    private void drawShipments(Graphics2D g2d) {
        List<Shipment> shipments = controller.getPlayer().getActiveShipments();

        for (Shipment shipment : shipments) {
            Route route = shipment.getRoute();
            List<Port> path = shipment.getCurrentPath();
            int currentIndex = shipment.getCurrentPathIndex();

            if (currentIndex >= path.size() - 1) continue;

            Port currentPort = path.get(currentIndex);
            Port nextPort = path.get(currentIndex + 1);

            Point2D.Double currentPos = convertToScreen(currentPort);
            Point2D.Double nextPos = convertToScreen(nextPort);

            double progress = Math.min(0.95, shipment.getDaysInTransit() / 
                                        Math.max(1, currentPort.getDistance(nextPort) / 15));

            double x = currentPos.getX() + (nextPos.getX() - currentPos.getX()) * progress;
            double y = currentPos.getY() + (nextPos.getY() - currentPos.getY()) * progress;

            Color shipColor;
            switch (shipment.getStatus()) {
                case DELAYED:
                    shipColor = new Color(255, 100, 100);
                    break;
                case IN_TRANSIT:
                    shipColor = new Color(100, 200, 255);
                    break;
                default:
                    shipColor = new Color(180, 180, 180);
            }

            g2d.setColor(shipColor);
            int shipSize = 12;
            g2d.fillOval((int)(x - shipSize/2), (int)(y - shipSize/2), shipSize, shipSize);

            g2d.setColor(Color.WHITE);
            g2d.setStroke(new BasicStroke(1.5f));
            g2d.drawOval((int)(x - shipSize/2), (int)(y - shipSize/2), shipSize, shipSize);

            if (shipment.getStatus() == Shipment.ShipmentStatus.DELAYED) {
                g2d.setColor(new Color(255, 50, 50));
                g2d.setFont(new Font("微软雅黑", Font.BOLD, 9));
                g2d.drawString("!", (int)(x - 2), (int)(y + 3));
            }
        }

        g2d.setStroke(new BasicStroke());
    }

    public void refresh() {
        initializeMap();
        repaint();
    }
}
