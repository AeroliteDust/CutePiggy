package net.cutepiggy.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.cutepiggy.CutePiggyMod;
import net.cutepiggy.init.ModEntities;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.ModifiableBiomeInfo;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** Read the local pig weight once, after biome spawn additions and removals. */
public record PiggySpawns(int normalPercent, int cherryPercent, int minGroup, int maxGroup)
        implements BiomeModifier {
    private static final Codec<PiggySpawns> CODEC = RecordCodecBuilder.<PiggySpawns>mapCodec(b -> b.group(
            Codec.intRange(0, 1000).fieldOf("normal_percent").forGetter(PiggySpawns::normalPercent),
            Codec.intRange(0, 1000).fieldOf("cherry_percent").forGetter(PiggySpawns::cherryPercent),
            Codec.intRange(1, 16).fieldOf("min_group").forGetter(PiggySpawns::minGroup),
            Codec.intRange(1, 16).fieldOf("max_group").forGetter(PiggySpawns::maxGroup)
    ).apply(b, PiggySpawns::new)).flatXmap(s -> s.minGroup <= s.maxGroup
            ? DataResult.success(s) : DataResult.error(() -> "min_group exceeds max_group"), DataResult::success).codec();

    public static void register(IEventBus bus) {
        var types = DeferredRegister.create(ForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, CutePiggyMod.ID);
        types.register("relative_pig_spawns", () -> CODEC);
        types.register(bus);
    }

    @Override public Codec<PiggySpawns> codec() { return CODEC; }

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase != Phase.MODIFY) return;
        int percent = biome.is(Biomes.CHERRY_GROVE) ? cherryPercent : normalPercent;
        if (percent == 0) return;
        var spawns = builder.getMobSpawnSettings();
        int pigWeight = 0;
        for (var entry : spawns.getSpawner(MobCategory.CREATURE)) {
            if (entry.type == ModEntities.CUTE_PIGGY.get()) return;
            if (entry.type == EntityType.PIG) pigWeight += entry.getWeight().asInt();
        }
        if (pigWeight <= 0) return;
        int weight = Math.max(1, Math.round(pigWeight * (percent / 100F)));
        spawns.addSpawn(MobCategory.CREATURE,
                new SpawnerData(ModEntities.CUTE_PIGGY.get(), weight, minGroup, maxGroup));
    }
}
