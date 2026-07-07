package com.crypticlife.confluencelib.impl;

import com.crypticlife.confluencelib.api.Gauge;
import com.crypticlife.confluencelib.api.GaugeDefinition;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;

import java.util.LinkedHashSet;
import java.util.Set;

final class GaugeImpl implements Gauge {

    static final String LEVEL_KEY = "level";
    static final String SOURCES_KEY = "sources";
    static final String NOTIFIED_KEY = "notified";

    private final CompoundTag tag;
    private final GaugeDefinition definition;

    GaugeImpl(CompoundTag tag, GaugeDefinition definition) {
        this.tag = tag;
        this.definition = definition;
    }

    @Override
    public float getLevel() {
        return tag.getFloat(LEVEL_KEY);
    }

    @Override
    public Set<ResourceLocation> getContributedSources() {
        Set<ResourceLocation> sources = new LinkedHashSet<>();
        ListTag list = tag.getList(SOURCES_KEY, Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            sources.add(ResourceLocation.parse(list.getString(i)));
        }
        return sources;
    }

    @Override
    public boolean isThresholdReached() {
        return getLevel() >= definition.getThreshold()
                && getContributedSources().size() >= definition.getMinDistinctSources();
    }
}
