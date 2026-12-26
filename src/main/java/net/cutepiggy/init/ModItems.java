package net.cutepiggy.init;

import net.cutepiggy.CutePiggyMod;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CutePiggyMod.ID);

    public static final DeferredItem<DeferredSpawnEggItem> SPAWN_EGG =
            ITEMS.registerItem("cute_piggy_spawn_egg", props ->
                    new DeferredSpawnEggItem(ModEntities.CUTE_PIGGY, 0xFFFFFF, 0xFFFFFF, props));
    public static final DeferredItem<Item> PIGGY_SEAL =
            ITEMS.registerSimpleItem("piggy_seal", new Item.Properties().stacksTo(1));

    private ModItems() {}

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        modBus.addListener(ModItems::addToTabs);
    }

    private static void addToTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(CreativeModeTabs.SPAWN_EGGS)) {
            event.accept(SPAWN_EGG.get());
        } else if (event.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)) {
            event.accept(PIGGY_SEAL.get());
        }
    }
}
