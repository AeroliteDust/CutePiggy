package net.cutepiggy.client;

import net.cutepiggy.CutePiggyMod;
import net.cutepiggy.entity.CutePiggyEntity;
import net.cutepiggy.init.ModEntities;
import net.cutepiggy.network.TrustFill;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = CutePiggyMod.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class PiggyClient {
    private PiggyClient() {}

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ModList.get().getModContainerById(CutePiggyMod.ID).orElseThrow().registerExtensionPoint(
                    ConfigScreenHandler.ConfigScreenFactory.class,
                    () -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> new PiggyConfigScreen(parent)));
            TrustFill.setClientReceiver(data -> {
                var level = Minecraft.getInstance().level;
                if (level != null && level.getEntity(data.entity()) instanceof CutePiggyEntity pig) {
                    pig.setTrustFill(data.percent());
                }
            });
        });
    }

    @SubscribeEvent
    public static void reload(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((net.minecraft.server.packs.resources.ResourceManagerReloadListener)TrustHeart::reload);
    }

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(PiggyRenderer.BODY, () -> PiggyModel.layer(false));
        event.registerLayerDefinition(PiggyRenderer.SADDLE, () -> PiggyModel.layer(true));
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.CUTE_PIGGY.get(), PiggyRenderer::new);
    }
}
