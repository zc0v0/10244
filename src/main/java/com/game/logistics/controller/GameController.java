package com.game.logistics.controller;

import com.game.logistics.event.*;
import com.game.logistics.model.*;
import com.game.logistics.system.*;
import java.util.*;

public class GameController {
    private Player player;
    private LogisticsSystem logisticsSystem;
    private DynamicPricingSystem pricingSystem;
    private RiskSystem riskSystem;
    private EventSystem eventSystem;
    private List<GameEventListener> listeners;
    private boolean isGameOver;
    private int shipmentCounter;
    private int cargoCounter;

    public GameController() {
        this.listeners = new ArrayList<>();
        this.isGameOver = false;
        this.shipmentCounter = 1;
        this.cargoCounter = 1;
        initializeGame();
    }

    private void initializeGame() {
        player = new Player("环球物流帝国", 500000);
        logisticsSystem = new LogisticsSystem();
        pricingSystem = logisticsSystem.getPricingSystem();
        riskSystem = new RiskSystem();
        eventSystem = new EventSystem();

        initializePorts();
        initializeRoutes();
        initializeWarehouses();
        initializeProducts();
        initializeMarket();

        eventSystem.initialize(logisticsSystem, pricingSystem, riskSystem, player);
    }

    private void initializePorts() {
        Port shanghai = new Port("SHA", "上海港", "中国", 121.47, 31.23);
        Port singapore = new Port("SIN", "新加坡港", "新加坡", 103.82, 1.35);
        Port rotterdam = new Port("ROT", "鹿特丹港", "荷兰", 4.47, 51.92);
        Port losAngeles = new Port("LAX", "洛杉矶港", "美国", -118.24, 34.05);
        Port dubai = new Port("DXB", "迪拜港", "阿联酋", 55.27, 25.20);
        Port sydney = new Port("SYD", "悉尼港", "澳大利亚", 151.21, -33.87);
        Port hamburg = new Port("HAM", "汉堡港", "德国", 9.99, 53.55);
        Port mumbai = new Port("MUM", "孟买港", "印度", 72.87, 19.07);

        logisticsSystem.addPort(shanghai);
        logisticsSystem.addPort(singapore);
        logisticsSystem.addPort(rotterdam);
        logisticsSystem.addPort(losAngeles);
        logisticsSystem.addPort(dubai);
        logisticsSystem.addPort(sydney);
        logisticsSystem.addPort(hamburg);
        logisticsSystem.addPort(mumbai);
    }

    private void initializeRoutes() {
        List<Port> ports = logisticsSystem.getAllPorts();
        
        createRoute(ports.get(0), ports.get(1));
        createRoute(ports.get(0), ports.get(2));
        createRoute(ports.get(0), ports.get(3));
        createRoute(ports.get(0), ports.get(4));
        createRoute(ports.get(1), ports.get(2));
        createRoute(ports.get(1), ports.get(4));
        createRoute(ports.get(1), ports.get(5));
        createRoute(ports.get(2), ports.get(3));
        createRoute(ports.get(2), ports.get(6));
        createRoute(ports.get(3), ports.get(6));
        createRoute(ports.get(4), ports.get(2));
        createRoute(ports.get(7), ports.get(1));
        createRoute(ports.get(7), ports.get(4));
        createRoute(ports.get(6), ports.get(4));
    }

    private void createRoute(Port origin, Port destination) {
        String id = "ROUTE-" + origin.getId() + "-" + destination.getId();
        String name = origin.getName() + " -> " + destination.getName();
        Route route = new Route(id, name, origin, destination);
        logisticsSystem.addRoute(route);
    }

    private void initializeWarehouses() {
        List<Port> ports = logisticsSystem.getAllPorts();
        
        Warehouse shanghaiWh = new Warehouse("WH-SHA", "上海中心仓库", ports.get(0), 10000);
        Warehouse singaporeWh = new Warehouse("WH-SIN", "新加坡转运中心", ports.get(1), 8000);
        Warehouse rotterdamWh = new Warehouse("WH-ROT", "欧洲配送中心", ports.get(2), 12000);
        Warehouse laWh = new Warehouse("WH-LAX", "美西仓储", ports.get(3), 10000);
        Warehouse dubaiWh = new Warehouse("WH-DXB", "中东枢纽", ports.get(4), 6000);

        player.addWarehouse(shanghaiWh);
        player.addWarehouse(singaporeWh);
        player.addWarehouse(rotterdamWh);
        player.addWarehouse(laWh);
        player.addWarehouse(dubaiWh);

        for (Port port : ports) {
            for (Warehouse wh : player.getOwnedWarehouses()) {
                if (wh.getPort().getId().equals(port.getId())) {
                    port.addWarehouse(wh);
                }
            }
        }
    }

    private void initializeProducts() {
        Product electronics = new Product("PROD-ELC", "消费电子", "电子产品", 500);
        Product clothing = new Product("PROD-CLO", "服装服饰", "纺织品", 50);
        Product food = new Product("PROD-FOO", "冷冻食品", "生鲜食品", 30);
        Product machinery = new Product("PROD-MAC", "工业机械", "机械设备", 2000);
        Product chemicals = new Product("PROD-CHE", "化工原料", "化工品", 200);
        Product autoParts = new Product("PROD-AUT", "汽车配件", "汽车零部件", 300);

        List<Warehouse> warehouses = player.getOwnedWarehouses();
        if (!warehouses.isEmpty()) {
            warehouses.get(0).addProduct(electronics, 500);
            warehouses.get(0).addProduct(clothing, 1000);
            warehouses.get(0).addProduct(food, 200);
            warehouses.get(0).addProduct(machinery, 100);
            warehouses.get(0).addProduct(chemicals, 300);
            warehouses.get(0).addProduct(autoParts, 400);
        }
    }

    private void initializeMarket() {
        List<Port> ports = logisticsSystem.getAllPorts();
        String[] categories = {"PROD-ELC", "PROD-CLO", "PROD-FOO", "PROD-MAC", "PROD-CHE", "PROD-AUT"};
        String[] productNames = {"消费电子", "服装服饰", "冷冻食品", "工业机械", "化工原料", "汽车配件"};
        String[] productCategories = {"电子产品", "纺织品", "生鲜食品", "机械设备", "化工品", "汽车零部件"};
        double[] basePrices = {500, 50, 30, 2000, 200, 300};

        for (int i = 0; i < categories.length; i++) {
            Product product = new Product(categories[i], productNames[i], productCategories[i], basePrices[i]);
            for (Port port : ports) {
                riskSystem.addProductToMarket(product, port.getCountry());
            }
        }
    }

    public void advanceDay() {
        if (isGameOver) return;

        player.incrementDay();

        processDailyCosts();
        processActiveShipments();
        processMarketChanges();
        eventSystem.processDay(player.getDay());
        checkGameOver();
        notifyListeners();
    }

    private void processDailyCosts() {
        double dailyStorageCost = 0;
        for (Warehouse warehouse : player.getOwnedWarehouses()) {
            dailyStorageCost += warehouse.getStorageCostPerDay() * (warehouse.getCurrentUsage() / warehouse.getCapacity());
            riskSystem.processDailyStorage(warehouse);
        }
        if (dailyStorageCost > 0) {
            player.deductCash(dailyStorageCost);
        }
    }

    private void processActiveShipments() {
        List<Shipment> shipmentsToRemove = new ArrayList<>();
        
        for (Shipment shipment : player.getActiveShipments()) {
            if (shipment.getStatus() == Shipment.ShipmentStatus.DELIVERED) {
                shipmentsToRemove.add(shipment);
                processDeliveryCompletion(shipment);
            } else if (shipment.getStatus() == Shipment.ShipmentStatus.IN_TRANSIT) {
                double distancePerDay = 15;
                Port currentPort = shipment.getCurrentLocation();
                Port nextPort = shipment.getNextPort();
                
                if (nextPort != null) {
                    double distance = currentPort.getDistance(nextPort);
                    double daysNeeded = distance / distancePerDay;
                    
                    if (shipment.getDaysInTransit() >= daysNeeded) {
                        shipment.moveToNextPort();
                    }
                }
            }
        }

        for (Shipment shipment : shipmentsToRemove) {
            player.removeActiveShipment(shipment);
        }
    }

    private void processDeliveryCompletion(Shipment shipment) {
        Cargo cargo = shipment.getCargo();
        double revenue = cargo.getCurrentValue() * 1.2;
        player.addCash(revenue);
        player.setReputation(player.getReputation() + 2);
    }

    private void processMarketChanges() {
        riskSystem.updateMarketDemand();
        
        if (Math.random() < 0.05) {
            List<Port> ports = logisticsSystem.getAllPorts();
            if (!ports.isEmpty()) {
                Port randomPort = ports.get(new Random().nextInt(ports.size()));
                pricingSystem.setPortCongestion(randomPort.getId(), 
                    pricingSystem.getPortCongestionFees().getOrDefault(randomPort.getId(), 0.0) + 5);
            }
        }
    }

    public Shipment createShipment(Warehouse originWh, Port destPort, 
                                     Product product, double quantity, 
                                     Cargo.ShipmentPriority priority) {
        if (!player.canAfford(0)) {
            return null;
        }

        double available = originWh.getProductQuantity(product);
        if (available < quantity) {
            return null;
        }

        Cargo cargo = new Cargo("CARGO-" + cargoCounter++, product, quantity);
        cargo.setPriority(priority);
        cargo.setOriginWarehouse(originWh);
        cargo.setOriginPort(originWh.getPort());
        cargo.setDestinationPort(destPort);

        Route bestRoute = logisticsSystem.findBestRoute(originWh.getPort(), destPort, cargo);
        if (bestRoute == null) {
            return null;
        }

        double cost = pricingSystem.calculateRouteCost(bestRoute, cargo);
        if (!player.canAfford(cost)) {
            return null;
        }

        originWh.removeProduct(product, quantity);
        player.deductCash(cost);

        Shipment shipment = logisticsSystem.createShipment(cargo, bestRoute, 
            "SHIP-" + shipmentCounter++);
        shipment.setStatus(Shipment.ShipmentStatus.IN_TRANSIT);
        player.addActiveShipment(shipment);

        notifyListeners();
        return shipment;
    }

    public void changeShipmentPriority(Shipment shipment, Cargo.ShipmentPriority newPriority) {
        Cargo.ShipmentPriority oldPriority = shipment.getCargo().getPriority();
        shipment.getCargo().setPriority(newPriority);

        double oldMultiplier = getPriorityMultiplier(oldPriority);
        double newMultiplier = getPriorityMultiplier(newPriority);
        double costDelta = shipment.getTotalCost() * (newMultiplier / oldMultiplier - 1);

        if (costDelta > 0 && player.canAfford(costDelta)) {
            player.deductCash(costDelta);
            shipment.setTotalCost(shipment.getTotalCost() + costDelta);
        }
    }

    private double getPriorityMultiplier(Cargo.ShipmentPriority priority) {
        switch (priority) {
            case LOW: return 0.85;
            case NORMAL: return 1.0;
            case HIGH: return 1.3;
            case URGENT: return 2.0;
            default: return 1.0;
        }
    }

    public void rerouteShipment(Shipment shipment, Route newRoute) {
        double oldCost = shipment.getTotalCost();
        double newCost = pricingSystem.calculateRouteCost(newRoute, shipment.getCargo());
        double costDiff = newCost - oldCost;

        if (costDiff > 0 && !player.canAfford(costDiff)) {
            return;
        }

        if (costDiff > 0) {
            player.deductCash(costDiff);
        } else if (costDiff < 0) {
            player.addCash(-costDiff);
        }

        shipment.setRoute(newRoute);
        shipment.setTotalCost(newCost);

        List<Port> newPath = new ArrayList<>();
        newPath.add(newRoute.getOrigin());
        newPath.addAll(newRoute.getIntermediatePorts());
        newPath.add(newRoute.getDestination());
        shipment.setCurrentPath(newPath);
        shipment.setCurrentPathIndex(0);
        shipment.setCurrentLocation(newRoute.getOrigin());
    }

    private void checkGameOver() {
        if (player.isBankrupt()) {
            isGameOver = true;
            notifyGameOver();
        }
    }

    private void notifyListeners() {
        for (GameEventListener listener : listeners) {
            listener.onGameStateUpdated();
        }
    }

    private void notifyGameOver() {
        for (GameEventListener listener : listeners) {
            listener.onGameOver();
        }
    }

    public void addListener(GameEventListener listener) {
        listeners.add(listener);
    }

    public void removeListener(GameEventListener listener) {
        listeners.remove(listener);
    }

    public Player getPlayer() { return player; }
    public LogisticsSystem getLogisticsSystem() { return logisticsSystem; }
    public DynamicPricingSystem getPricingSystem() { return pricingSystem; }
    public RiskSystem getRiskSystem() { return riskSystem; }
    public EventSystem getEventSystem() { return eventSystem; }
    public boolean isGameOver() { return isGameOver; }
    public int getCurrentDay() { return player.getDay(); }
}
