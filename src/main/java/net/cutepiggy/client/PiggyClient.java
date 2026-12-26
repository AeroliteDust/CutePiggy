package net.cutepiggy.client;

import net.cutepiggy.CutePiggyMod;
import net.cutepiggy.configuration.VisualSettings;
import net.cutepiggy.init.ModEntities;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = CutePiggyMod.ID, dist = Dist.CLIENT)
public final class PiggyClient {
    public PiggyClient(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, VisualSettings.SPEC);
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modBus.addListener(PiggyClient::layers);
        modBus.addListener(PiggyClient::renderers);
    }

    private static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(PiggyRenderer.BODY, () -> PiggyModel.layer(false));
        event.registerLayerDefinition(PiggyRenderer.SADDLE, () -> PiggyModel.layer(true));
    }

    private static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.CUTE_PIGGY.get(), PiggyRenderer::new);
    }
}
