package fr.protosrv.confluencelib.api;

import fr.protosrv.confluencelib.impl.ConfluenceAPIImpl;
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

    /** Symmetric to {@link #contribute}, for mechanics that lower a gauge (distinct from the
     * passive per-day decay, which applies automatically with no player action). Never drops the
     * level below 0. */
    void reduce(Team team, ResourceLocation gaugeId, float amount);

    /** Zeroes the level, clears contributed sources, and clears the notified flag. */
    void resetGauge(Team team, ResourceLocation gaugeId);
}
