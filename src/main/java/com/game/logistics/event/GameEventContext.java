package com.game.logistics.event;

import com.game.logistics.model.*;
import com.game.logistics.system.*;

public class GameEventContext {
    private LogisticsSystem logisticsSystem;
    private DynamicPricingSystem pricingSystem;
    private RiskSystem riskSystem;
    private Player player;

    public GameEventContext(LogisticsSystem logisticsSystem, DynamicPricingSystem pricingSystem,
                            RiskSystem riskSystem, Player player) {
        this.logisticsSystem = logisticsSystem;
        this.pricingSystem = pricingSystem;
        this.riskSystem = riskSystem;
        this.player = player;
    }

    public LogisticsSystem getLogisticsSystem() { return logisticsSystem; }
    public DynamicPricingSystem getPricingSystem() { return pricingSystem; }
    public RiskSystem getRiskSystem() { return riskSystem; }
    public Player getPlayer() { return player; }
}
