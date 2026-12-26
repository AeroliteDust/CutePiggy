package net.cutepiggy.configuration;

import java.util.function.DoublePredicate;
import java.util.function.IntUnaryOperator;

/** All sizes are adult scale factors. Age is applied separately by Minecraft. */
public final class PiggySize {
    private PiggySize() {}

    static final double GROUND_SPEED = .20D;
    public static final double GROUND_FACTOR = GROUND_SPEED / .25D;

    public enum Tier {
        // Endpoints in hundredths, bonus HP, movement factor, extra pork.
        NORMAL(90, 110, 0, 1.00, 0),
        LARGE(200, 230, 14, 0.90, 2),
        GIANT(500, 600, 50, 0.80, 5);

        final int min, max, bonusHealth, extraPork;
        final double speedFactor;

        Tier(int min, int max, int bonusHealth, double speedFactor, int extraPork) {
            this.min = min;
            this.max = max;
            this.bonusHealth = bonusHealth;
            this.speedFactor = speedFactor;
            this.extraPork = extraPork;
        }

        int breedingCooldownTicks(int vanillaTicks) {
            return switch (this) {
                case NORMAL -> vanillaTicks;
                case LARGE -> vanillaTicks * 2;
                case GIANT -> vanillaTicks * 4;
            };
        }

        public float draw(IntUnaryOperator nextInt) {
            return (min + nextInt.applyAsInt(max - min + 1)) / 100F;
        }

        boolean contains(float size) {
            return size >= min / 100F && size <= max / 100F;
        }
    }

    // Default rows have 200 tickets. A server may choose a different weight total.
    public record Odds(int normal, int large, int giant) {
        public Odds {
            if (normal < 0 || large < 0 || giant < 0 || (long) normal + large + giant > Integer.MAX_VALUE
                    || normal + large + giant == 0)
                throw new IllegalArgumentException("Invalid size weights");
        }

        int total() { return normal + large + giant; }

        Tier pick(int ticket) {
            if (ticket < 0 || ticket >= total()) throw new IllegalArgumentException("Invalid ticket");
            if (ticket < normal) return Tier.NORMAL;
            return ticket < normal + large ? Tier.LARGE : Tier.GIANT;
        }
    }

    static final Odds SPAWN = new Odds(192, 7, 1);
    private static final Odds NORMAL_LARGE = new Odds(160, 38, 2);
    private static final Odds NORMAL_GIANT = new Odds(120, 74, 6);
    private static final Odds LARGE_LARGE = new Odds(70, 120, 10);
    private static final Odds LARGE_GIANT = new Odds(40, 130, 30);
    private static final Odds GIANT_GIANT = new Odds(20, 110, 70);

    static Odds offspring(Tier a, Tier b) {
        if (a.ordinal() > b.ordinal()) return offspring(b, a);
        return switch (a) {
            case NORMAL -> switch (b) {
                case NORMAL -> SPAWN;
                case LARGE -> NORMAL_LARGE;
                case GIANT -> NORMAL_GIANT;
            };
            case LARGE -> b == Tier.LARGE ? LARGE_LARGE : LARGE_GIANT;
            case GIANT -> GIANT_GIANT;
        };
    }

    public static Tier tier(float size) {
        if (Tier.GIANT.contains(size)) return Tier.GIANT;
        return Tier.LARGE.contains(size) ? Tier.LARGE : Tier.NORMAL;
    }

    public static float savedSize(float value) {
        // Missing, non-finite and out-of-band sizes must never re-roll an existing pig.
        return tier(value).contains(value) ? Math.round(value * 100F) / 100F : 1F;
    }

    public static float roll(Odds odds, IntUnaryOperator nextInt, DoublePredicate fits) {
        Tier tier = odds.pick(nextInt.applyAsInt(odds.total()));
        float size = tier.draw(nextInt);
        if (tier == Tier.GIANT && !fits.test(size)) {
            tier = Tier.LARGE;
            size = tier.draw(nextInt);
        }
        if (tier == Tier.LARGE && !fits.test(size)) return Tier.NORMAL.draw(nextInt);
        return size;
    }
}
