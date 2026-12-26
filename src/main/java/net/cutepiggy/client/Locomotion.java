package net.cutepiggy.client;

import net.cutepiggy.entity.PigAction;
import net.cutepiggy.entity.PiggyGait;
import net.minecraft.util.Mth;

/** The clock provides one continuous phase, even when transitioning between gaits. */
final class Locomotion {
    private Locomotion() {}

    private static float ease(float value, float start, float end) {
        float t = Mth.clamp((value - start) / (end - start), 0F, 1F);
        return t * t * (3F - 2F * t);
    }

    // Mix over the size-aware gait. Keep sleep seams at full weight and hold the final death pose.
    static void pose(PigRig rig, Motion action, float elapsed, float age, float phase, float speed, float[] offsets) {
        if (action == Motion.IDLE) {
            sample(rig, age, phase, speed, offsets);
            return;
        }
        float weight = switch (action) {
            case DEATH, SLEEP -> 1F;
            case SLEEP_IN -> ease(elapsed, 0, 3);
            case SLEEP_OUT -> ease(action.ticks - elapsed, 0, 3);
            default -> {
                int duration = action == Motion.SNIFF ? PigAction.SNIFF.ticks : action.ticks;
                yield ease(Math.min(elapsed, duration - elapsed), 0, 3);
            }
        };
        if (weight < 1F) {
            sample(rig, age, phase, speed, offsets);
            for (int i = 0; i < offsets.length; i++) offsets[i] *= 1F - weight;
        }
        rig.blend(action, elapsed, weight, offsets);
    }

    // The walk cycle eases the hoof at both ends of a step. Retiming each half-cycle
    // makes the planted foot move more uniformly without extending its reach.
    static float walkPhase(float phase) {
        float half = phase < .5F ? 0 : 1;
        float t = phase*2 - half;
        return .5F * (half + t + .9F*t*(1-t)*(1-2*t));
    }

    static void sample(PigRig rig, float age, float phase, float speed, float[] offsets) {
        float moving = PiggyGait.moving(speed);
        float running = PiggyGait.running(speed);
        rig.blend(Motion.IDLE, age, 1F - moving, offsets);
        if (moving == 0) return;
        rig.blend(Motion.WALK, walkPhase(phase) * Motion.WALK.ticks, moving * (1F - running), offsets);
        rig.blend(Motion.RUN, phase * Motion.RUN.ticks, moving * running, offsets);

        // Each hoof is 3 units below its pivot, with half-depth 1.5.
        // Only lift a corner crossing the floor. Leave reach, pitch and other actions untouched.
        for (int i = 0; i < rig.bones().size(); i++) {
            int parent = rig.bones().get(i).parent();
            if (parent < 0 || !rig.bones().get(parent).name().equals("leg")) continue;
            int j = 9*i;
            float pitch = offsets[j+3];
            float limit = (float)(3*(1-Math.cos(pitch)) - 1.5*Math.abs(Math.sin(pitch)));
            offsets[j+1] = Math.min(offsets[j+1], limit);
        }
    }
}
