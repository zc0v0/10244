package com.game.logistics.system;

import com.game.logistics.model.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class DynamicPricingSystem {
    private Map<String, Double> routeDemandFactors;
    private double baseFuelPrice;
    private double fuelVolatility;
    private Random random;
    private Map<String, Double> portCongestionFees;

    public DynamicPricingSystem() {
        this.routeDemandFactors = new HashMap<>();
        this.baseFuelPrice = 2.5;
        this.fuelVolatility = 0.1;
        this.random = new Random();
        this.portCongestionFees = new HashMap<>();
    }

    public double calculateRouteCost(Route route, Cargo cargo) {
        double baseCost = route.getBaseCostPerContainer();
        
        double fuelMultiplier = getFuelPriceMultiplier();
        double demandMultiplier = getRouteDemandMultiplier(route);
        double congestionMultiplier = getPortCongestionMultiplier(route);
        double weatherMultiplier = route.getWeatherMultiplier();
        double priorityMultiplier = getPriorityMultiplier(cargo.getPriority());
        
        double totalMultiplier = fuelMultiplier * demandMultiplier * congestionMultiplier * 
                                 weatherMultiplier * priorityMultiplier;

        return baseCost * totalMultiplier;
    }

    private double getFuelPriceMultiplier() {
        double change = (random.nextDouble() - 0.5) * fuelVolatility;
        double multiplier = 1 + change;
        return Math.max(0.7, Math.min(1.5, multiplier));
    }

    private double getRouteDemandMultiplier(Route route) {
        String routeKey = route.getOrigin().getId() + "-" + route.getDestination().getId();
        double baseDemand = routeDemandFactors.getOrDefault(routeKey, 1.0);
        double fluctuation = 1 + (random.nextDouble() - 0.5) * 0.2;
        return baseDemand * fluctuation;
    }

    private double getPortCongestionMultiplier(Route route) {
        double originFee = portCongestionFees.getOrDefault(route.getOrigin().getId(), 0.0);
        double destFee = portCongestionFees.getOrDefault(route.getDestination().getId(), 0.0);
        return 1 + (originFee + destFee) / 100.0;
    }

    private double getPriorityMultiplier(Cargo.ShipmentPriority priority) {
        switch (priority) {
            case LOW:
                return 0.85;
            case NORMAL:
                return 1.0;
            case HIGH:
                return 1.3;
            case URGENT:
                return 2.0;
            default:
                return 1.0;
        }
    }

    public void updateFuelPrice(double newBasePrice) {
        this.baseFuelPrice = Math.max(1.5, Math.min(5.0, newBasePrice));
    }

    public void setRouteDemand(String routeKey, double factor) {
        routeDemandFactors.put(routeKey, factor);
    }

    public void setPortCongestion(String portId, double fee) {
        portCongestionFees.put(portId, fee);
    }

    public void triggerMarketEvent(String eventType) {
        switch (eventType) {
            case "FUEL_CRISIS":
                baseFuelPrice *= 1.5;
                fuelVolatility = 0.2;
                break;
            case "PEAK_SEASON":
                for (String key : routeDemandFactors.keySet()) {
                    routeDemandFactors.put(key, routeDemandFactors.get(key) * 1.3);
                }
                break;
            case "PORT_CONGESTION":
                for (String portId : portCongestionFees.keySet()) {
                    portCongestionFees.put(portId, portCongestionFees.get(portId) + 10);
                }
                break;
        }
    }

    public double getBaseFuelPrice() { return baseFuelPrice; }
    public double getFuelVolatility() { return fuelVolatility; }
    public Map<String, Double> getRouteDemandFactors() { return routeDemandFactors; }
    public Map<String, Double> getPortCongestionFees() { return portCongestionFees; }
}
