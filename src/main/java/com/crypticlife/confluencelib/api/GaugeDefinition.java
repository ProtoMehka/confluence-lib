package com.crypticlife.confluencelib.api;

import net.minecraft.resources.ResourceLocation;

public final class GaugeDefinition {

    private final ResourceLocation id;
    private final float threshold;
    private final int minDistinctSources;
    private final float decayPerDay;

    private GaugeDefinition(Builder builder) {
        this.id = builder.id;
        this.threshold = builder.threshold;
        this.minDistinctSources = builder.minDistinctSources;
        this.decayPerDay = builder.decayPerDay;
    }

    public ResourceLocation getId() {
        return id;
    }

    public float getThreshold() {
        return threshold;
    }

    public int getMinDistinctSources() {
        return minDistinctSources;
    }

    public float getDecayPerDay() {
        return decayPerDay;
    }

    public static Builder builder(ResourceLocation id) {
        return new Builder(id);
    }

    public static final class Builder {

        private final ResourceLocation id;
        private float threshold = 0f;
        private int minDistinctSources = 1;
        private float decayPerDay = 0f;

        private Builder(ResourceLocation id) {
            this.id = id;
        }

        public Builder threshold(float threshold) {
            this.threshold = threshold;
            return this;
        }

        public Builder minDistinctSources(int minDistinctSources) {
            this.minDistinctSources = minDistinctSources;
            return this;
        }

        /** Amount subtracted from the gauge level per Minecraft day. 0 (default) disables decay. */
        public Builder decayPerDay(float decayPerDay) {
            this.decayPerDay = decayPerDay;
            return this;
        }

        public GaugeDefinition build() {
            return new GaugeDefinition(this);
        }

        /** Convenience for {@code ConfluenceAPI.get().registerGauge(build())}. */
        public GaugeDefinition register() {
            GaugeDefinition definition = build();
            ConfluenceAPI.get().registerGauge(definition);
            return definition;
        }
    }
}
