package com.game.logistics.gui;

import com.game.logistics.controller.GameController;
import com.game.logistics.model.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List;
import javax.swing.*;

public class DraggableMapPanel extends JPanel implements MouseListener, MouseMotionListener, MouseWheelListener {
    private GameController controller;
    private Map<String, Point2D.Double> portCoordinates;
    private double minX, maxX, minY, maxY;
    private int margin = 80;
    
    private double scale = 1.0;
    private double translateX = 0.0;
    private double translateY = 0.0;
    private Point lastDragPoint;
    private boolean isDragging = false;
    
    private Point hoveredPortPoint;
    private String hoveredPortName;
    private Rectangle2D.Double mapBounds;

    public DraggableMapPanel(GameController controller) {
        this.controller = controller;
        this.portCoordinates = new HashMap<>();
        
        initializeMap();
        setupListeners();
        
        setBackground(new Color(25, 35, 55));
        setPreferredSize(new Dimension(900, 500));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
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
        minX -= xRange * 0.15;
        maxX += xRange * 0.15;
        minY -= yRange * 0.15;
        maxY += yRange * 0.15;
    }

    private void setupListeners() {
        addMouseListener(this);
        addMouseMotionListener(this);
        addMouseWheelListener(this);
    }

    private AffineTransform getTransform() {
        AffineTransform transform = new AffineTransform();
        transform.translate(getWidth() / 2.0 + translateX, getHeight() / 2.0 + translateY);
        transform.scale(scale, scale);
        transform.translate(-(maxX + minX) / 2.0, -(maxY + minY) / 2.0);
        return transform;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        AffineTransform oldTransform = g2d.getTransform();
        AffineTransform mapTransform = getTransform();
        g2d.transform(mapTransform);

        drawBackground(g2d);
        drawRoutes(g2d);
        drawShipments(g2d);
        drawPorts(g2d);
        drawWarehouses(g2d);

        g2d.setTransform(oldTransform);
        drawHoverTooltip(g2d);
        drawScaleIndicator(g2d);
    }

    private void drawBackground(Graphics2D g2d) {
        double xRange = maxX - minX;
        double yRange = maxY - minY;
        
        Rectangle2D.Double bgRect = new Rectangle2D.Double(minX, minY, xRange, yRange);
        g2d.setColor(new Color(30, 45, 70));
        g2d.fill(bgRect);
        mapBounds = bgRect;

        g2d.setColor(new Color(40, 60, 90, 100));
        g2d.setStroke(new BasicStroke(0.5f));
        
        double gridSizeX = xRange / 10;
        double gridSizeY = yRange / 10;
        
        for (double x = minX; x <= maxX; x += gridSizeX) {
            g2d.draw(new Line2D.Double(x, minY, x, maxY));
        }
        for (double y = minY; y <= maxY; y += gridSizeY) {
            g2d.draw(new Line2D.Double(minX, y, maxX, y));
        }
    }

    private void drawRoutes(Graphics2D g2d) {
        List<Route> routes = controller.getLogisticsSystem().getAllPorts().size() > 0 
            ? controller.getLogisticsSystem().getAllRoutes() 
            : new ArrayList<>();

        for (Route route : routes) {
            Point2D.Double origin = new Point2D.Double(route.getOrigin().getX(), route.getOrigin().getY());
            Point2D.Double dest = new Point2D.Double(route.getDestination().getX(), route.getDestination().getY());

            Color lineColor;
            Stroke stroke;
            
            if (route.isWeatherDisrupted()) {
                lineColor = new Color(255, 100, 100, 180);
                stroke = new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 
                                         1f, new float[] {10f, 5f}, 0f);
            } else {
                lineColor = new Color(100, 180, 255, 100);
                stroke = new BasicStroke(1.8f);
            }

            g2d.setColor(lineColor);
            g2d.setStroke(stroke);

            double midX = (origin.getX() + dest.getX()) / 2;
            double midY = (origin.getY() + dest.getY()) / 2;
            double offset = 5.0;
            double angle = Math.atan2(dest.getY() - origin.getY(), dest.getX() - origin.getX());
            double ctrlX = midX + Math.sin(angle) * offset;
            double ctrlY = midY - Math.cos(angle) * offset;

            QuadCurve2D curve = new QuadCurve2D.Double(
                origin.getX(), origin.getY(),
                ctrlX, ctrlY,
                dest.getX(), dest.getY()
            );
            g2d.draw(curve);
        }

        g2d.setStroke(new BasicStroke());
    }

    private void drawPorts(Graphics2D g2d) {
        List<Port> ports = controller.getLogisticsSystem().getAllPorts();

        for (Port port : ports) {
            double x = port.getX();
            double y = port.getY();
            double portRadius = 2.5;

            Color portColor;
            if (port.isOnStrike()) {
                portColor = new Color(255, 60, 60);
            } else {
                portColor = new Color(80, 220, 180);
            }

            Color outerGlow = new Color(portColor.getRed(), portColor.getGreen(), portColor.getBlue(), 60);
            g2d.setColor(outerGlow);
            g2d.fill(new Ellipse2D.Double(x - portRadius * 2.5, y - portRadius * 2.5, 
                                           portRadius * 5, portRadius * 5));

            GradientPaint gradient = new GradientPaint(
                (float)(x - portRadius), (float)(y - portRadius),
                portColor.brighter(),
                (float)(x + portRadius), (float)(y + portRadius),
                portColor.darker()
            );
            g2d.setPaint(gradient);
            g2d.fill(new Ellipse2D.Double(x - portRadius, y - portRadius, 
                                           portRadius * 2, portRadius * 2));

            g2d.setColor(Color.WHITE);
            g2d.setStroke(new BasicStroke(0.8f));
            g2d.draw(new Ellipse2D.Double(x - portRadius, y - portRadius, 
                                          portRadius * 2, portRadius * 2));

            g2d.setPaint(null);
            g2d.setColor(new Color(240, 240, 240));
            
            AffineTransform textTransform = g2d.getTransform();
            double textScale = 1.0 / scale;
            g2d.scale(textScale, textScale);
            
            Point2D.Double textPoint = transformPoint(new Point2D.Double(x, y + portRadius * 3), textTransform);
            g2d.setFont(new Font("微软雅黑", Font.BOLD, (int)(11 * textScale)));
            FontMetrics fm = g2d.getFontMetrics();
            int textWidth = fm.stringWidth(port.getName());
            g2d.drawString(port.getName(), (float)(textPoint.getX() - textWidth / 2.0), (float)textPoint.getY());

            if (port.isOnStrike()) {
                g2d.setColor(new Color(255, 200, 0));
                g2d.setFont(new Font("微软雅黑", Font.BOLD, (int)(9 * textScale)));
                Point2D.Double strikePoint = transformPoint(new Point2D.Double(x, y - portRadius * 3), textTransform);
                g2d.drawString("罢工!", (float)(strikePoint.getX() - 15), (float)strikePoint.getY());
            }

            g2d.setTransform(textTransform);
        }

        g2d.setStroke(new BasicStroke());
    }

    private void drawWarehouses(Graphics2D g2d) {
        List<Warehouse> warehouses = controller.getPlayer().getOwnedWarehouses();

        for (Warehouse warehouse : warehouses) {
            double x = warehouse.getPort().getX();
            double y = warehouse.getPort().getY();
            double offsetX = 4.0;
            double offsetY = -3.5;

            double whSize = 2.0;
            double rx = x + offsetX;
            double ry = y + offsetY;

            double usageRatio = warehouse.getCurrentUsage() / warehouse.getCapacity();

            Color whColor;
            if (usageRatio > 0.85) {
                whColor = new Color(255, 150, 0);
            } else if (usageRatio > 0.6) {
                whColor = new Color(255, 200, 80);
            } else {
                whColor = new Color(120, 220, 100);
            }

            g2d.setColor(whColor);
            g2d.fill(new Rectangle2D.Double(rx - whSize/2, ry - whSize/2, whSize, whSize));

            g2d.setColor(new Color(60, 60, 60));
            g2d.setStroke(new BasicStroke(0.5f));
            g2d.draw(new Rectangle2D.Double(rx - whSize/2, ry - whSize/2, whSize, whSize));

            double barWidth = whSize;
            double barHeight = 0.5;
            double barY = ry + whSize/2 + 0.5;

            g2d.setColor(new Color(180, 180, 180));
            g2d.fill(new Rectangle2D.Double(rx - barWidth/2, barY, barWidth, barHeight));

            g2d.setColor(new Color(60, 160, 255));
            g2d.fill(new Rectangle2D.Double(rx - barWidth/2, barY, barWidth * usageRatio, barHeight));
        }

        g2d.setStroke(new BasicStroke());
    }

    private void drawShipments(Graphics2D g2d) {
        List<Shipment> shipments = controller.getPlayer().getActiveShipments();

        for (Shipment shipment : shipments) {
            List<Port> path = shipment.getCurrentPath();
            int currentIndex = shipment.getCurrentPathIndex();

            if (currentIndex >= path.size() - 1) continue;

            Port currentPort = path.get(currentIndex);
            Port nextPort = path.get(currentIndex + 1);

            double cx = currentPort.getX();
            double cy = currentPort.getY();
            double nx = nextPort.getX();
            double ny = nextPort.getY();

            double totalDistance = currentPort.getDistance(nextPort);
            double daysNeeded = totalDistance / 15;
            double progress = Math.min(0.95, shipment.getDaysInTransit() / Math.max(1, daysNeeded));

            double x = cx + (nx - cx) * progress;
            double y = cy + (ny - cy) * progress;

            Color shipColor;
            switch (shipment.getStatus()) {
                case DELAYED:
                    shipColor = new Color(255, 80, 80);
                    break;
                case IN_TRANSIT:
                    shipColor = new Color(100, 200, 255);
                    break;
                default:
                    shipColor = new Color(180, 180, 180);
            }

            Color glowColor = new Color(shipColor.getRed(), shipColor.getGreen(), shipColor.getBlue(), 80);
            g2d.setColor(glowColor);
            g2d.fill(new Ellipse2D.Double(x - 1.8, y - 1.8, 3.6, 3.6));

            g2d.setColor(shipColor);
            g2d.fill(new Ellipse2D.Double(x - 1.0, y - 1.0, 2.0, 2.0));

            g2d.setColor(Color.WHITE);
            g2d.setStroke(new BasicStroke(0.4f));
            g2d.draw(new Ellipse2D.Double(x - 1.0, y - 1.0, 2.0, 2.0));

            if (shipment.getStatus() == Shipment.ShipmentStatus.DELAYED) {
                AffineTransform textTransform = g2d.getTransform();
                double textScale = 1.0 / scale;
                g2d.scale(textScale, textScale);
                
                g2d.setColor(new Color(255, 50, 50));
                g2d.setFont(new Font("微软雅黑", Font.BOLD, (int)(8 * textScale)));
                Point2D.Double textPoint = transformPoint(new Point2D.Double(x, y - 2.0), textTransform);
                g2d.drawString("!", (float)textPoint.getX() - 3, (float)textPoint.getY());

                g2d.setTransform(textTransform);
            }
        }

        g2d.setStroke(new BasicStroke());
    }

    private void drawHoverTooltip(Graphics2D g2d) {
        if (hoveredPortName != null && hoveredPortPoint != null) {
            g2d.setFont(new Font("微软雅黑", Font.PLAIN, 12));
            FontMetrics fm = g2d.getFontMetrics();
            int padding = 8;
            int textWidth = fm.stringWidth(hoveredPortName);
            int textHeight = fm.getHeight();

            int tooltipX = hoveredPortPoint.x + 15;
            int tooltipY = hoveredPortPoint.y - textHeight / 2;

            g2d.setColor(new Color(50, 50, 70, 230));
            g2d.fillRoundRect(tooltipX - padding, tooltipY - padding/2, 
                             textWidth + padding * 2, textHeight + padding, 5, 5);

            g2d.setColor(new Color(100, 180, 255));
            g2d.drawRoundRect(tooltipX - padding, tooltipY - padding/2, 
                             textWidth + padding * 2, textHeight + padding, 5, 5);

            g2d.setColor(Color.WHITE);
            g2d.drawString(hoveredPortName, tooltipX, tooltipY + fm.getAscent() - padding/2);
        }
    }

    private void drawScaleIndicator(Graphics2D g2d) {
        int indicatorX = 15;
        int indicatorY = getHeight() - 25;
        
        g2d.setColor(new Color(200, 200, 200, 180));
        g2d.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        g2d.drawString("缩放: " + String.format("%.1f", scale * 100) + "%  |  拖动鼠标平移 | 滚轮缩放", indicatorX, indicatorY);
    }

    private Point2D.Double transformPoint(Point2D.Double point, AffineTransform inverseTransform) {
        try {
            Point2D result = inverseTransform.inverseTransform(point, null);
            return new Point2D.Double(result.getX(), result.getY());
        } catch (Exception e) {
            return point;
        }
    }

    @Override
    public void mousePressed(MouseEvent e) {
        lastDragPoint = e.getPoint();
        isDragging = true;
        setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        isDragging = false;
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        if (isDragging && lastDragPoint != null) {
            double dx = e.getX() - lastDragPoint.getX();
            double dy = e.getY() - lastDragPoint.getY();
            translateX += dx;
            translateY += dy;
            lastDragPoint = e.getPoint();
            repaint();
        }
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        checkHoveredPort(e.getPoint());
    }

    private void checkHoveredPort(Point mousePoint) {
        try {
            AffineTransform transform = getTransform();
            AffineTransform inverseTransform = transform.createInverse();
            
            Point2D.Double worldPoint = new Point2D.Double(mousePoint.getX(), mousePoint.getY());
            Point2D transformed = inverseTransform.transform(worldPoint, null);

            hoveredPortName = null;
            hoveredPortPoint = null;

            List<Port> ports = controller.getLogisticsSystem().getAllPorts();
            for (Port port : ports) {
                double px = port.getX();
                double py = port.getY();
                double distance = Math.sqrt(Math.pow(transformed.getX() - px, 2) + 
                                            Math.pow(transformed.getY() - py, 2));
                
                double threshold = 5.0 / scale;
                if (distance < threshold) {
                    hoveredPortName = port.getName() + " (" + port.getCountry() + ")";
                    if (port.isOnStrike()) {
                        hoveredPortName += " [罢工中]";
                    }
                    hoveredPortPoint = mousePoint;
                    setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    break;
                }
            }

            if (hoveredPortName == null) {
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }

            repaint();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    @Override
    public void mouseWheelMoved(MouseWheelEvent e) {
        double zoomFactor = 0.1;
        double oldScale = scale;
        
        if (e.getWheelRotation() < 0) {
            scale = Math.min(5.0, scale * (1 + zoomFactor));
        } else {
            scale = Math.max(0.3, scale * (1 - zoomFactor));
        }

        double scaleRatio = scale / oldScale;
        Point mousePoint = e.getPoint();
        
        double centerX = getWidth() / 2.0;
        double centerY = getHeight() / 2.0;
        
        double mouseX = mousePoint.getX() - centerX - translateX;
        double mouseY = mousePoint.getY() - centerY - translateY;
        
        translateX += mouseX * (1 - scaleRatio);
        translateY += mouseY * (1 - scaleRatio);

        repaint();
    }

    @Override
    public void mouseClicked(MouseEvent e) {}
    
    @Override
    public void mouseEntered(MouseEvent e) {}
    
    @Override
    public void mouseExited(MouseEvent e) {}

    public void refresh() {
        initializeMap();
        repaint();
    }

    public void resetView() {
        scale = 1.0;
        translateX = 0.0;
        translateY = 0.0;
        repaint();
    }
}
