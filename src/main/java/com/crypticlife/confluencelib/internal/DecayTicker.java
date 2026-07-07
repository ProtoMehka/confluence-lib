package com.crypticlife.confluencelib.internal;

import com.crypticlife.confluencelib.api.GaugeDefinition;
import com.crypticlife.confluencelib.impl.ConfluenceAPIImpl;
import dev.ftb.mods.ftbteams.api.FTBTeamsAPI;
import dev.ftb.mods.ftbteams.api.Team;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Applies {@link GaugeDefinition#getDecayPerDay()} at a throttled interval instead of every tick. */
public final class DecayTicker {

    private static final int DECAY_INTERVAL_TICKS = 200;
    private static final float MINECRAFT_DAY_IN_TICKS = 24000f;

    private int ticksUntilNextDecay = DECAY_INTERVAL_TICKS;

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (--ticksUntilNextDecay > 0) {
            return;
        }
        ticksUntilNextDecay = DECAY_INTERVAL_TICKS;

        if (!FTBTeamsAPI.api().isManagerLoaded()) {
            return;
        }

        for (GaugeDefinition definition : ConfluenceAPIImpl.INSTANCE.getDefinitions().values()) {
            if (definition.getDecayPerDay() <= 0f) {
                continue;
            }
            float amount = definition.getDecayPerDay() * (DECAY_INTERVAL_TICKS / MINECRAFT_DAY_IN_TICKS);
            for (Team team : FTBTeamsAPI.api().getManager().getTeams()) {
                ConfluenceAPIImpl.INSTANCE.applyDecay(team, definition, amount);
            }
        }
    }
}
