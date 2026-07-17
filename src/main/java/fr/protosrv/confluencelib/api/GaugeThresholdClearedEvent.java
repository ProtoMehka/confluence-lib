package fr.protosrv.confluencelib.api;

import dev.ftb.mods.ftbteams.api.Team;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.Event;

/**
 * Symmetric to {@link GaugeThresholdReachedEvent} — posted once when a gauge drops back below
 * its threshold after having crossed it (whether via {@link ConfluenceAPI#reduce} or decay).
 * Crossing back up again later posts {@link GaugeThresholdReachedEvent} a second time.
 */
public class GaugeThresholdClearedEvent extends Event {

    public final Team team;
    public final ResourceLocation gaugeId;

    public GaugeThresholdClearedEvent(Team team, ResourceLocation gaugeId) {
        this.team = team;
        this.gaugeId = gaugeId;
    }
}
