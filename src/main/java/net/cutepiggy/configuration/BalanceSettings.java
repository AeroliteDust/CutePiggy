package net.cutepiggy.configuration;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.electronwill.nightconfig.core.io.WritingMode;
import java.nio.file.Files;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import net.cutepiggy.CutePiggyMod;
import net.cutepiggy.configuration.PiggySize.Odds;
import net.cutepiggy.configuration.PiggySize.Tier;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Per-world settings. World restarts keep existing animals consistent with new arrivals. */
public final class BalanceSettings {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    private static final EnumMap<Tier, Stats> TIERS = new EnumMap<>(Tier.class);
    private static final Weights[][] PAIRS = new Weights[Tier.values().length][Tier.values().length];
    private static final Weights SPAWN;
    private static final ModConfigSpec.IntValue TRUST_COOLDOWN;
    private static final ModConfigSpec SPEC;

    public record Stats(ModConfigSpec.IntValue healthBonus, ModConfigSpec.DoubleValue speedFactor,
                 ModConfigSpec.IntValue extraPork, ModConfigSpec.IntValue cooldownTicks) {}

    private record Weights(ModConfigSpec.ConfigValue<List<? extends Integer>> value, Odds defaults) {
        Odds read() {
            var weights = value.get();
            if (weights.size() != 3 || weights.get(0) + weights.get(1) + weights.get(2) == 0) return defaults;
            return new Odds(weights.get(0), weights.get(1), weights.get(2));
        }
    }

    private static Weights weights(String key, Odds defaults) {
        var row = B.comment("Relative weights [normal, large, giant]. All zero uses the default row.")
                .worldRestart().defineList(List.of(key),
                        () -> List.of(defaults.normal(), defaults.large(), defaults.giant()), () -> 0,
                        element -> element instanceof Integer i && i >= 0 && i <= 1_000_000,
                        ModConfigSpec.Range.of(3, 3));
        return new Weights(row, defaults);
    }

    static {
        B.push("trust");
        TRUST_COOLDOWN = B.comment("Seconds between feeding trust gains for one player and pig, shared by all foods.")
                .worldRestart().defineInRange("feedCooldownSeconds", 3, 1, 3600);
        B.pop();
        B.push("weights");
        SPAWN = weights("spawn", PiggySize.SPAWN);
        for (var a : Tier.values()) {
            for (var b : Tier.values()) {
                if (a.ordinal() > b.ordinal()) continue;
                String key = (a.name() + "_" + b.name()).toLowerCase(Locale.ROOT);
                var row = weights(key, PiggySize.offspring(a, b));
                PAIRS[a.ordinal()][b.ordinal()] = PAIRS[b.ordinal()][a.ordinal()] = row;
            }
        }
        B.pop();
        for (var tier : Tier.values()) {
            B.push(tier.name().toLowerCase(Locale.ROOT));
            TIERS.put(tier, new Stats(
                    B.comment("Added to base health (10).").worldRestart()
                            .defineInRange("healthBonus", tier.bonusHealth, 0, 1014),
                    B.comment("Ground speed multiplier (base 0.20). Tamed riding is 10% faster than wild riding.").worldRestart()
                            .defineInRange("speedFactor", tier.speedFactor, .1D, 4D),
                    B.comment("Extra meat in an existing adult pork drop.").worldRestart()
                            .defineInRange("extraPork", tier.extraPork, 0, 63),
                    B.comment("Breeding cooldown in game ticks (20 per second).").worldRestart()
                            .defineInRange("cooldownTicks", tier.breedingCooldownTicks(6000), 1, 1_728_000)));
            B.pop();
        }
        SPEC = B.build();
    }

    public static void register(ModContainer container) {
        migrateFeedingDefault();
        container.registerConfig(ModConfig.Type.SERVER, SPEC);
    }

    // Check the generated default comment before NeoForge refreshes it on load.
    // This preserves an explicit 30-second interval in a current configuration.
    private static void migrateFeedingDefault() {
        var file = FMLPaths.CONFIGDIR.get().resolve(CutePiggyMod.ID + "-server.toml");
        if (!Files.isRegularFile(file)) return;
        try (var config = CommentedFileConfig.builder(file).sync().writingMode(WritingMode.REPLACE_ATOMIC).build()) {
            config.load();
            var key = TRUST_COOLDOWN.getPath();
            String comment = config.getComment(key);
            if (!Integer.valueOf(30).equals(config.get(key)) || comment == null
                    || comment.lines().noneMatch(line -> line.strip().equals("Default: 30"))) return;
            config.set(key, TRUST_COOLDOWN.getDefault());
            config.setComment(key, TRUST_COOLDOWN.getSpec().getComment());
            config.save();
        } catch (RuntimeException error) {
            com.mojang.logging.LogUtils.getLogger().warn("Could not update the legacy feeding interval in {}", file, error);
        }
    }

    public static long feedCooldownTicks() { return TRUST_COOLDOWN.getAsInt() * 20L; }
    public static Stats stats(float size) { return TIERS.get(PiggySize.tier(size)); }
    public static Odds spawn() { return SPAWN.read(); }
    public static Odds offspring(Tier a, Tier b) { return PAIRS[a.ordinal()][b.ordinal()].read(); }

    private BalanceSettings() {}
}
