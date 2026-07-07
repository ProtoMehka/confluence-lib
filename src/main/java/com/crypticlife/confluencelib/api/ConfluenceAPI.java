package com.crypticlife.confluencelib.api;

import com.crypticlife.confluencelib.impl.ConfluenceAPIImpl;
import dev.ftb.mods.ftbteams.api.Team;
import net.minecraft.resources.ResourceLocation;

/**
 * Entry point for consumer mods. A gauge must be registered once via {@link #registerGauge}
 * before any team can contribute to it or query it.
 */
public interface ConfluenceAPI {

    static ConfluenceAPI get() {
        return ConfluenceAPIImpl.INSTANCE;
    }

    void registerGauge(GaugeDefinition definition);

    Gauge getGauge(Team team, ResourceLocation gaugeId);

    void contribute(Team team, ResourceLocation gaugeId, ResourceLocation sourceId, float amount);
}
