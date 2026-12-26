package net.cutepiggy;

import net.cutepiggy.configuration.BalanceSettings;
import net.cutepiggy.entity.PiggyEvents;
import net.cutepiggy.init.ModEntities;
import net.cutepiggy.init.ModItems;
import net.cutepiggy.network.TrustFill;
import net.cutepiggy.world.PiggySpawns;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(CutePiggyMod.ID)
public final class CutePiggyMod {
    public static final String ID = "cute_piggy";

    public CutePiggyMod(IEventBus modBus, ModContainer container) {
        BalanceSettings.register(container);
        ModEntities.register(modBus);
        ModItems.register(modBus);
        PiggySpawns.register(modBus);
        modBus.addListener(TrustFill::register);
        PiggyEvents.register(NeoForge.EVENT_BUS);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ID, path);
    }
}
