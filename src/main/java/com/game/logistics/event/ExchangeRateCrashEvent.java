package com.game.logistics.event;

import com.game.logistics.model.*;
import com.game.logistics.system.*;

public class ExchangeRateCrashEvent extends GameEvent {
    private double exchangeRateMultiplier;
    private double originalExchangeRate;
    private String affectedCurrency;

    public ExchangeRateCrashEvent(String id, String name, String description,
                                   int durationDays, double severity, String affectedCurrency) {
        super(id, name, description, durationDays, severity, EventType.EXCHANGE_RATE_CRASH);
        this.affectedCurrency = affectedCurrency;
        this.exchangeRateMultiplier = 1.0 - severity * 0.4;
    }

    @Override
    public void applyEffect(GameEventContext context) {
        Player player = context.getPlayer();
        originalExchangeRate = player.getExchangeRate();
        
        double newExchangeRate = originalExchangeRate * exchangeRateMultiplier;
        player.setExchangeRate(newExchangeRate);

        DynamicPricingSystem pricing = context.getPricingSystem();
        pricing.updateFuelPrice(pricing.getBaseFuelPrice() * (1 + severity * 0.3));

        for (Shipment shipment : player.getActiveShipments()) {
            double newCost = shipment.getTotalCost() * exchangeRateMultiplier;
            shipment.setTotalCost(newCost);
        }
    }

    @Override
    public void removeEffect(GameEventContext context) {
        Player player = context.getPlayer();
        player.setExchangeRate(originalExchangeRate);
    }

    public double getExchangeRateMultiplier() { return exchangeRateMultiplier; }
    public String getAffectedCurrency() { return affectedCurrency; }
}
