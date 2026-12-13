package com.kk420.distantlod;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;

/**
 * NarrowLOD by NarrowT.
 * Loads on both sides: the falling-block settler runs wherever the world runs (singleplayer or dedicated server),
 * the rendering tweaks only on the client.
 */
@Mod(DistantLOD.MOD_ID)
public final class DistantLOD {
    public static final String MOD_ID = "narrowlod";

    public DistantLOD(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, ServerConfig.SPEC);
        modBus.addListener(ServerConfig::onLoad);
        modBus.addListener(ServerConfig::onReload);
        NeoForge.EVENT_BUS.addListener(FallingBlockSettler::onEntityJoin);
        NeoForge.EVENT_BUS.addListener(FallingBlockSettler::onLevelTick);
        NeoForge.EVENT_BUS.addListener(FallingBlockSettler::onServerStopped);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientSetup.init(modBus, container);
        }
    }
}
