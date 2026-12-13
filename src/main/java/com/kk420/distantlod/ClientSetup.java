package com.kk420.distantlod;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;

/** Client-only registration. Kept in its own class so a dedicated server never loads client code. */
final class ClientSetup {
    private ClientSetup() {}

    static void init(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, LodConfig.SPEC);
        modBus.addListener(LodConfig::onLoad);
        modBus.addListener(LodConfig::onReload);
        NeoForge.EVENT_BUS.addListener(MobBudget::onClientTick);
    }
}
