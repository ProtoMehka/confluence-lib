package com.crypticlife.confluencelib.api;

import net.minecraft.resources.ResourceLocation;

import java.util.Set;

public interface Gauge {

    float getLevel();

    Set<ResourceLocation> getContributedSources();

    boolean isThresholdReached();
}
