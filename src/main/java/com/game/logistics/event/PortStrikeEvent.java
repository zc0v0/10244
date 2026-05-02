package com.game.logistics.event;

import com.game.logistics.model.*;
import com.game.logistics.system.*;
import java.util.List;

public class PortStrikeEvent extends GameEvent {
    private Port affectedPort;
    private double originalEfficiency;

    public PortStrikeEvent(String id, String name, String description,
                           int durationDays, double severity, Port affectedPort) {
        super(id, name, description, durationDays, severity, EventType.PORT_STRIKE);
        this.affectedPort = affectedPort;
        this.originalEfficiency = affectedPort.getEfficiency();
    }

    @Override
    public void applyEffect(GameEventContext context) {
        affectedPort.setOnStrike(true);
        affectedPort.setEfficiency(originalEfficiency * (1 - severity * 0.7));

        Player player = context.getPlayer();
        for (Shipment shipment : player.getActiveShipments()) {
            if (isShipmentAtPort(shipment, affectedPort)) {
                shipment.setStatus(Shipment.ShipmentStatus.DELAYED);
            }
        }
    }

    @Override
    public void removeEffect(GameEventContext context) {
        affectedPort.setOnStrike(false);
        affectedPort.setEfficiency(originalEfficiency);

        Player player = context.getPlayer();
        for (Shipment shipment : player.getActiveShipments()) {
            if (isShipmentAtPort(shipment, affectedPort) && 
                shipment.getStatus() == Shipment.ShipmentStatus.DELAYED) {
                shipment.setStatus(Shipment.ShipmentStatus.AT_PORT);
            }
        }
    }

    private boolean isShipmentAtPort(Shipment shipment, Port port) {
        Port currentLocation = shipment.getCurrentLocation();
        return currentLocation != null && currentLocation.getId().equals(port.getId());
    }

    public Port getAffectedPort() { return affectedPort; }
}
