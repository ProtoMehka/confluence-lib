package com.crypticlife.confluencelib;

import com.crypticlife.confluencelib.internal.DecayTicker;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;

@Mod(ConfluenceLib.MODID)
public class ConfluenceLib {

    public static final String MODID = "confluencelib";

    public ConfluenceLib() {
        MinecraftForge.EVENT_BUS.register(new DecayTicker());
    }
}
