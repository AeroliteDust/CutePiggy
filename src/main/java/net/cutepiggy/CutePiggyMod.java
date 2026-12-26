package net.cutepiggy;

import net.cutepiggy.configuration.BalanceSettings;
import net.cutepiggy.configuration.VisualSettings;
import net.cutepiggy.entity.PiggyEvents;
import net.cutepiggy.init.ModEntities;
import net.cutepiggy.init.ModItems;
import net.cutepiggy.network.TrustFill;
import net.cutepiggy.world.PiggySpawns;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(CutePiggyMod.ID)
public final class CutePiggyMod {
    public static final String ID = "cute_piggy";

    public CutePiggyMod(FMLJavaModLoadingContext context) {
        var modBus = context.getModEventBus();
        context.registerConfig(ModConfig.Type.CLIENT, VisualSettings.SPEC);
        context.registerConfig(ModConfig.Type.SERVER, BalanceSettings.SPEC);
        ModEntities.register(modBus);
        ModItems.register(modBus);
        PiggySpawns.register(modBus);
        TrustFill.register();
        PiggyEvents.register(MinecraftForge.EVENT_BUS);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ID, path);
    }
}
