package net.cutepiggy.init;

import net.cutepiggy.CutePiggyMod;
import net.cutepiggy.entity.CutePiggyEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    private static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, CutePiggyMod.ID);

    public static final DeferredHolder<EntityType<?>, EntityType<CutePiggyEntity>> CUTE_PIGGY =
            ENTITIES.register("cute_piggy", () -> EntityType.Builder.of(CutePiggyEntity::new, MobCategory.CREATURE)
                    // The saddle sits 14.14 model units above the ground. The entity scales this anchor.
                    .sized(0.9F, 0.9F).passengerAttachments(14.14F / 16F).clientTrackingRange(10)
                    .build(CutePiggyMod.id("cute_piggy").toString()));

    private ModEntities() {}

    public static void register(IEventBus modBus) {
        ENTITIES.register(modBus);
        modBus.addListener(ModEntities::placements);
        modBus.addListener(ModEntities::createAttributes);
    }

    private static void createAttributes(EntityAttributeCreationEvent event) {
        event.put(CUTE_PIGGY.get(), Pig.createAttributes().build());
    }

    private static void placements(RegisterSpawnPlacementsEvent event) {
        event.register(CUTE_PIGGY.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Animal::checkAnimalSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }
}
