package net.cutepiggy.entity;

import net.minecraft.util.Mth;

/** Ground running multiplier and per-entity client gait driven by distance in blocks. */
public final class PiggyGait {
    static final float RUN_MULTIPLIER = 1.20F;
    // Twice the mean travel of the front and rear hooves in the walk cycle.
    static final float WALK_CYCLE = .43F;
    static final float RUN_CYCLE = .90F;
    private static final float WALK_CADENCE_CAP = .17F;
    private float phase, advance, oldSpeed, speed;

    static float smooth(float value, float low, float high) {
        float t = Mth.clamp((value-low)/(high-low), 0F, 1F);
        return t*t*(3F-2F*t);
    }

    public static float moving(float speed) { return smooth(speed, .003F, .028F); }
    public static float running(float speed) { return smooth(speed, .079F, .127F); }

    public void tick(float distance, float scale) {
        if (!Float.isFinite(distance) || distance < 0 || distance > 1F) {
            stop();
            return;
        }
        scale = Mth.clamp(scale, .0625F, 16F);
        oldSpeed = speed;
        // Only the blend is smoothed. Interpolated horizontal travel drives the feet directly.
        float target = distance / Mth.clamp(scale, .5F, 1F);
        speed += (target-speed)*.62F;
        float stride = WALK_CYCLE + (RUN_CYCLE - WALK_CYCLE) * running(speed);
        // Allow faster footfalls at running speeds without extending the authored leg swing.
        // Unscaled travel prevents short-legged piglets from stepping too fast.
        float cap = WALK_CADENCE_CAP * (1F + (RUN_MULTIPLIER - 1F) * smooth(distance, .09F, .127F));
        advance = Math.min(cap, distance / (scale * stride));
        phase += advance;
        if (phase >= 1F) phase -= 1F;
    }

    public void stop() {
        oldSpeed = speed = advance = 0;
    }

    public float phase(float partial) {
        float value = phase - advance*(1F-partial);
        return value < 0 ? value+1F : value;
    }

    public float speed(float partial) { return oldSpeed+(speed-oldSpeed)*partial; }
}
