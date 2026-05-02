package com.game.logistics.system;

import com.game.logistics.model.*;
import java.util.*;

public class LogisticsSystem {
    private List<Port> allPorts;
    private List<Route> allRoutes;
    private Map<String, List<Route>> portRoutes;
    private DynamicPricingSystem pricingSystem;

    public LogisticsSystem() {
        this.allPorts = new ArrayList<>();
        this.allRoutes = new ArrayList<>();
        this.portRoutes = new HashMap<>();
        this.pricingSystem = new DynamicPricingSystem();
    }

    public void addPort(Port port) {
        allPorts.add(port);
        portRoutes.put(port.getId(), new ArrayList<>());
    }

    public void addRoute(Route route) {
        allRoutes.add(route);
        portRoutes.get(route.getOrigin().getId()).add(route);
    }

    public Route findBestRoute(Port origin, Port destination, Cargo cargo) {
        List<Route> availableRoutes = findAllRoutes(origin, destination);
        if (availableRoutes.isEmpty()) {
            return null;
        }

        Cargo.ShipmentPriority priority = cargo.getPriority();
        boolean isUrgent = priority == Cargo.ShipmentPriority.URGENT || 
                          priority == Cargo.ShipmentPriority.HIGH;
        
        Route bestRoute = null;
        double bestScore = Double.MAX_VALUE;

        for (Route route : availableRoutes) {
            if (route.isWeatherDisrupted() && isUrgent) {
                continue;
            }
            if (route.getOrigin().isOnStrike() || route.getDestination().isOnStrike()) {
                continue;
            }

            double score = evaluateRoute(route, cargo, isUrgent);
            if (score < bestScore) {
                bestScore = score;
                bestRoute = route;
            }
        }

        return bestRoute;
    }

    private double evaluateRoute(Route route, Cargo cargo, boolean isUrgent) {
        double cost = pricingSystem.calculateRouteCost(route, cargo);
        double duration = route.getTotalDuration();
        
        double costWeight = isUrgent ? 0.3 : 0.6;
        double durationWeight = isUrgent ? 0.7 : 0.4;

        double normalizedCost = cost / 10000;
        double normalizedDuration = duration / 30;

        return (normalizedCost * costWeight) + (normalizedDuration * durationWeight);
    }

    public List<Route> findAllRoutes(Port origin, Port destination) {
        List<Route> directRoutes = portRoutes.getOrDefault(origin.getId(), new ArrayList<>())
                .stream()
                .filter(r -> r.getDestination().getId().equals(destination.getId()))
                .toList();

        if (!directRoutes.isEmpty()) {
            return new ArrayList<>(directRoutes);
        }

        List<Route> indirectRoutes = findIndirectRoutes(origin, destination);
        return indirectRoutes;
    }

    private List<Route> findIndirectRoutes(Port origin, Port destination) {
        List<Route> result = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        
        findRoutesDFS(origin, destination, visited, new ArrayList<>(), result);
        
        return result;
    }

    private void findRoutesDFS(Port current, Port target, Set<String> visited, 
                                List<Route> currentPath, List<Route> result) {
        if (current.getId().equals(target.getId())) {
            if (!currentPath.isEmpty()) {
                Route combinedRoute = combineRoutes(currentPath);
                result.add(combinedRoute);
            }
            return;
        }

        visited.add(current.getId());

        for (Route route : portRoutes.getOrDefault(current.getId(), new ArrayList<>())) {
            Port nextPort = route.getDestination();
            if (!visited.contains(nextPort.getId())) {
                currentPath.add(route);
                findRoutesDFS(nextPort, target, visited, currentPath, result);
                currentPath.remove(currentPath.size() - 1);
            }
        }

        visited.remove(current.getId());
    }

    private Route combineRoutes(List<Route> routes) {
        if (routes.size() == 1) {
            return routes.get(0);
        }

        Port origin = routes.get(0).getOrigin();
        Port destination = routes.get(routes.size() - 1).getDestination();
        Route combined = new Route(
            "ROUTE-COMBINED-" + System.currentTimeMillis(),
            origin.getName() + " via " + routes.size() + " ports to " + destination.getName(),
            origin,
            destination
        );

        for (int i = 0; i < routes.size() - 1; i++) {
            combined.addIntermediatePort(routes.get(i).getDestination());
        }

        double totalCost = 0;
        double totalDistance = 0;
        for (Route route : routes) {
            totalCost += route.getBaseCostPerContainer();
            totalDistance += route.getBaseDistance();
        }

        combined.setBaseCostPerContainer(totalCost * 1.15);
        combined.setBaseDistance(totalDistance);
        combined.setBaseDuration(combined.calculateBaseDuration());

        return combined;
    }

    public Shipment createShipment(Cargo cargo, Route route, String shipmentId) {
        Shipment shipment = new Shipment(shipmentId, cargo, route);
        double cost = pricingSystem.calculateRouteCost(route, cargo);
        shipment.setTotalCost(cost);
        return shipment;
    }

    public List<Port> getAllPorts() { return allPorts; }
    public List<Route> getAllRoutes() { return allRoutes; }
    public DynamicPricingSystem getPricingSystem() { return pricingSystem; }

    public Port getPortById(String id) {
        return allPorts.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .orElse(null);
    }
}
