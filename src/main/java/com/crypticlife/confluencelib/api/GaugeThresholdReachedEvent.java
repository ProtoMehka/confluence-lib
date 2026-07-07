package com.crypticlife.confluencelib.api;

import dev.ftb.mods.ftbteams.api.Team;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.Event;

import java.util.Set;

/**
 * Posted once per threshold crossing (not repeatedly while above it). If decay is enabled and
 * the gauge later drops back below the threshold, crossing it again posts this event a second time.
 */
public class GaugeThresholdReachedEvent extends Event {

    public final Team team;
    public final ResourceLocation gaugeId;
    public final Set<ResourceLocation> contributedSources;

    public GaugeThresholdReachedEvent(Team team, ResourceLocation gaugeId, Set<ResourceLocation> contributedSources) {
        this.team = team;
        this.gaugeId = gaugeId;
        this.contributedSources = contributedSources;
    }
}
