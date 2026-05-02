package com.game.logistics.event;

import com.game.logistics.model.*;
import com.game.logistics.system.*;
import java.util.List;

public class ExtremeWeatherEvent extends GameEvent {
    private List<Route> affectedRoutes;
    private List<Port> affectedPorts;

    public ExtremeWeatherEvent(String id, String name, String description, 
                                int durationDays, double severity,
                                List<Route> affectedRoutes, List<Port> affectedPorts) {
        super(id, name, description, durationDays, severity, EventType.EXTREME_WEATHER);
        this.affectedRoutes = affectedRoutes;
        this.affectedPorts = affectedPorts;
    }

    @Override
    public void applyEffect(GameEventContext context) {
        LogisticsSystem logistics = context.getLogisticsSystem();
        Player player = context.getPlayer();

        for (Route route : affectedRoutes) {
            route.setWeatherDisrupted(true);
            route.setWeatherMultiplier(1.0 + severity * 0.8);
        }

        for (Port port : affectedPorts) {
            port.setEfficiency(port.getEfficiency() * (1 - severity * 0.3));
        }

        for (Shipment shipment : player.getActiveShipments()) {
            if (isShipmentAffected(shipment)) {
                shipment.setStatus(Shipment.ShipmentStatus.DELAYED);
            }
        }
    }

    @Override
    public void removeEffect(GameEventContext context) {
        for (Route route : affectedRoutes) {
            route.setWeatherDisrupted(false);
            route.setWeatherMultiplier(1.0);
        }

        for (Port port : affectedPorts) {
            port.setEfficiency(port.getEfficiency() / (1 - severity * 0.3));
        }

        Player player = context.getPlayer();
        for (Shipment shipment : player.getActiveShipments()) {
            if (shipment.getStatus() == Shipment.ShipmentStatus.DELAYED) {
                shipment.setStatus(Shipment.ShipmentStatus.IN_TRANSIT);
            }
        }
    }

    private boolean isShipmentAffected(Shipment shipment) {
        Route shipmentRoute = shipment.getRoute();
        for (Route affectedRoute : affectedRoutes) {
            if (routesOverlap(shipmentRoute, affectedRoute)) {
                return true;
            }
        }

        Port shipLocation = shipment.getCurrentLocation();
        for (Port port : affectedPorts) {
            if (shipLocation.getId().equals(port.getId())) {
                return true;
            }
        }

        return false;
    }

    private boolean routesOverlap(Route r1, Route r2) {
        return r1.getOrigin().getId().equals(r2.getOrigin().getId()) &&
               r1.getDestination().getId().equals(r2.getDestination().getId());
    }

    public List<Route> getAffectedRoutes() { return affectedRoutes; }
    public List<Port> getAffectedPorts() { return affectedPorts; }
}
