package fr.protosrv.confluencelib.impl;

import fr.protosrv.confluencelib.api.ConfluenceAPI;
import fr.protosrv.confluencelib.api.Gauge;
import fr.protosrv.confluencelib.api.GaugeDefinition;
import fr.protosrv.confluencelib.api.GaugeThresholdClearedEvent;
import fr.protosrv.confluencelib.api.GaugeThresholdReachedEvent;
import dev.ftb.mods.ftbteams.api.Team;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ConfluenceAPIImpl implements ConfluenceAPI {

    public static final ConfluenceAPIImpl INSTANCE = new ConfluenceAPIImpl();

    private static final String ROOT_KEY = "confluencelib";

    private final Map<ResourceLocation, GaugeDefinition> definitions = new LinkedHashMap<>();

    private ConfluenceAPIImpl() {
    }

    public Map<ResourceLocation, GaugeDefinition> getDefinitions() {
        return Collections.unmodifiableMap(definitions);
    }

    @Override
    public void registerGauge(GaugeDefinition definition) {
        definitions.put(definition.getId(), definition);
    }

    @Override
    public Gauge getGauge(Team team, ResourceLocation gaugeId) {
        GaugeDefinition definition = requireDefinition(gaugeId);
        return new GaugeImpl(gaugeTag(team, gaugeId, false), definition);
    }

    @Override
    public void contribute(Team team, ResourceLocation gaugeId, ResourceLocation sourceId, float amount) {
        GaugeDefinition definition = requireDefinition(gaugeId);
        CompoundTag gaugeTag = gaugeTag(team, gaugeId, true);

        gaugeTag.putFloat(GaugeImpl.LEVEL_KEY, gaugeTag.getFloat(GaugeImpl.LEVEL_KEY) + amount);

        ListTag sources = gaugeTag.getList(GaugeImpl.SOURCES_KEY, Tag.TAG_STRING);
        String sourceString = sourceId.toString();
        boolean alreadyContributed = false;
        for (int i = 0; i < sources.size(); i++) {
            if (sources.getString(i).equals(sourceString)) {
                alreadyContributed = true;
                break;
            }
        }
        if (!alreadyContributed) {
            sources.add(StringTag.valueOf(sourceString));
            gaugeTag.put(GaugeImpl.SOURCES_KEY, sources);
        }

        updateNotifiedFlagAndMaybePost(team, gaugeId, definition, gaugeTag);
    }

    @Override
    public void resetGauge(Team team, ResourceLocation gaugeId) {
        requireDefinition(gaugeId);
        CompoundTag gaugeTag = gaugeTag(team, gaugeId, true);
        boolean wasNotified = gaugeTag.getBoolean(GaugeImpl.NOTIFIED_KEY);
        gaugeTag.putFloat(GaugeImpl.LEVEL_KEY, 0f);
        gaugeTag.put(GaugeImpl.SOURCES_KEY, new ListTag());
        gaugeTag.putBoolean(GaugeImpl.NOTIFIED_KEY, false);
        team.markDirty();
        if (wasNotified) {
            MinecraftForge.EVENT_BUS.post(new GaugeThresholdClearedEvent(team, gaugeId));
        }
    }

    @Override
    public void reduce(Team team, ResourceLocation gaugeId, float amount) {
        GaugeDefinition definition = requireDefinition(gaugeId);
        CompoundTag gaugeTag = gaugeTag(team, gaugeId, true);
        float level = gaugeTag.getFloat(GaugeImpl.LEVEL_KEY);
        gaugeTag.putFloat(GaugeImpl.LEVEL_KEY, Math.max(0f, level - amount));
        updateNotifiedFlagAndMaybePost(team, gaugeId, definition, gaugeTag);
    }

    /** Called by the decay ticker only; not part of the public API. */
    public void applyDecay(Team team, GaugeDefinition definition, float amount) {
        CompoundTag extraData = team.getExtraData();
        if (!extraData.contains(ROOT_KEY)) {
            return;
        }
        CompoundTag root = extraData.getCompound(ROOT_KEY);
        String key = definition.getId().toString();
        if (!root.contains(key)) {
            return;
        }
        CompoundTag gaugeTag = root.getCompound(key);
        float level = gaugeTag.getFloat(GaugeImpl.LEVEL_KEY);
        if (level <= 0f) {
            return;
        }
        gaugeTag.putFloat(GaugeImpl.LEVEL_KEY, Math.max(0f, level - amount));

        updateNotifiedFlagAndMaybePost(team, definition.getId(), definition, gaugeTag);
    }

    private void updateNotifiedFlagAndMaybePost(Team team, ResourceLocation gaugeId, GaugeDefinition definition, CompoundTag gaugeTag) {
        GaugeImpl gauge = new GaugeImpl(gaugeTag, definition);
        boolean reached = gauge.isThresholdReached();
        boolean alreadyNotified = gaugeTag.getBoolean(GaugeImpl.NOTIFIED_KEY);

        if (reached && !alreadyNotified) {
            gaugeTag.putBoolean(GaugeImpl.NOTIFIED_KEY, true);
            team.markDirty();
            MinecraftForge.EVENT_BUS.post(new GaugeThresholdReachedEvent(team, gaugeId, gauge.getContributedSources()));
        } else if (!reached && alreadyNotified) {
            gaugeTag.putBoolean(GaugeImpl.NOTIFIED_KEY, false);
            team.markDirty();
            MinecraftForge.EVENT_BUS.post(new GaugeThresholdClearedEvent(team, gaugeId));
        } else {
            team.markDirty();
        }
    }

    private GaugeDefinition requireDefinition(ResourceLocation gaugeId) {
        GaugeDefinition definition = definitions.get(gaugeId);
        if (definition == null) {
            throw new IllegalArgumentException("Unknown Confluence gauge: " + gaugeId
                    + " (register it first via ConfluenceAPI#registerGauge)");
        }
        return definition;
    }

    private CompoundTag gaugeTag(Team team, ResourceLocation gaugeId, boolean create) {
        CompoundTag extraData = team.getExtraData();
        boolean hadRoot = extraData.contains(ROOT_KEY);
        CompoundTag root = extraData.getCompound(ROOT_KEY);

        String key = gaugeId.toString();
        boolean hadGauge = root.contains(key);
        CompoundTag gaugeTag = root.getCompound(key);

        if (create && (!hadRoot || !hadGauge)) {
            root.put(key, gaugeTag);
            extraData.put(ROOT_KEY, root);
        }

        return gaugeTag;
    }
}
