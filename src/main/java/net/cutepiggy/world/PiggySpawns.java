package net.cutepiggy.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.cutepiggy.CutePiggyMod;
import net.cutepiggy.init.ModEntities;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Read the local pig weight once, after biome spawn additions and removals. */
public record PiggySpawns(int normalPercent, int cherryPercent, int minGroup, int maxGroup)
        implements BiomeModifier {
    private static final MapCodec<PiggySpawns> CODEC = RecordCodecBuilder.<PiggySpawns>mapCodec(b -> b.group(
            Codec.intRange(0, 1000).fieldOf("normal_percent").forGetter(PiggySpawns::normalPercent),
            Codec.intRange(0, 1000).fieldOf("cherry_percent").forGetter(PiggySpawns::cherryPercent),
            Codec.intRange(1, 16).fieldOf("min_group").forGetter(PiggySpawns::minGroup),
            Codec.intRange(1, 16).fieldOf("max_group").forGetter(PiggySpawns::maxGroup)
    ).apply(b, PiggySpawns::new)).validate(s -> s.minGroup <= s.maxGroup
            ? DataResult.success(s) : DataResult.error(() -> "min_group exceeds max_group"));

    public static void register(IEventBus bus) {
        var types = DeferredRegister.create(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, CutePiggyMod.ID);
        types.register("relative_pig_spawns", () -> CODEC);
        types.register(bus);
    }

    @Override public MapCodec<PiggySpawns> codec() { return CODEC; }

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase != Phase.MODIFY) return;
        int percent = biome.is(Biomes.CHERRY_GROVE) ? cherryPercent : normalPercent;
        if (percent == 0) return;
        var spawns = builder.getMobSpawnSettings();
        int pigWeight = 0;
        for (var entry : spawns.getSpawner(MobCategory.CREATURE).getList()) {
            if (entry.value().type() == ModEntities.CUTE_PIGGY.get()) return;
            if (entry.value().type() == EntityType.PIG) pigWeight += entry.weight();
        }
        if (pigWeight <= 0) return;
        int weight = Math.max(1, Math.round(pigWeight * (percent / 100F)));
        spawns.addSpawn(MobCategory.CREATURE, weight,
                new SpawnerData(ModEntities.CUTE_PIGGY.get(), minGroup, maxGroup));
    }
}
