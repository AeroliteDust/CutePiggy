package net.cutepiggy.client;

import com.google.gson.Gson;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.util.Mth;

/** Model geometry and animation tracks shared by all rendered pigs. */
record PigRig(List<Bone> bones, Map<String, Clip> clips) {
    record Box(int[] uv, float[] at, float[] size, float[] pivot, float[] rotation) {}
    record Bone(String name, int parent, float[] pivot, float[] rotation, List<Box> boxes) {}
    record Clip(int length, boolean loop, List<Track> tracks) {}

    // Each key holds tick, X, Y, Z and interpolation (0 linear, 1 Catmull–Rom).
    record Track(int bone, int channel, float[][] keys) {
        void sample(float tick, boolean loop, float weight, float[] target) {
            int last = keys.length - 1;
            int lo = 0;
            int hi = last;
            while (lo + 1 < hi) {
                int mid = (lo + hi) >>> 1;
                if (keys[mid][0] <= tick) lo = mid;
                else hi = mid;
            }
            float[] a = keys[lo], b = keys[hi];
            float u = last == 0 ? 0 : Mth.clamp((tick-a[0]) / (b[0]-a[0]), 0f, 1f);
            boolean cubic = a[4] != 0 || b[4] != 0;
            int before = lo > 0 ? lo-1 : loop && last >= 2 ? last-1 : lo;
            int after = hi < last ? hi+1 : loop && last >= 2 ? 1 : hi;
            int offset = 9*bone + 3*channel;
            for (int axis = 1; axis <= 3; axis++) {
                float v;
                if (u == 0 || u == 1) {
                    v = u == 0 ? a[axis] : b[axis];
                } else if (cubic) {
                    float p = keys[before][axis], q = keys[after][axis];
                    float x = a[axis], y = b[axis];
                    v = x + 0.5f*u*((y-p) + u*((2*p-5*x+4*y-q) + u*(3*(x-y)+q-p)));
                } else {
                    v = a[axis] + (b[axis]-a[axis])*u;
                }
                // Blend deltas around the rest pose. Scale keys are absolute in Blockbench.
                target[offset+axis-1] += weight * (channel == 2 ? v-1 : v);
            }
        }
    }

    static PigRig load() {
        String path = "/assets/cute_piggy/pig.json";
        try (var in = new InputStreamReader(Objects.requireNonNull(
                PigRig.class.getResourceAsStream(path), path), StandardCharsets.UTF_8)) {
            PigRig rig = new Gson().fromJson(in, PigRig.class);
            for (Motion motion : Motion.values()) {
                Clip clip = rig.get(motion);
                if (clip == null || clip.length() != motion.ticks) {
                    throw new IllegalStateException("Update motion duration for " + motion);
                }
            }
            return rig;
        } catch (IOException ex) {
            throw new IllegalStateException("Cannot read " + path, ex);
        }
    }

    Clip get(Motion motion) {
        return clips.get(motion.key);
    }

    void blend(Motion motion, float tick, float weight, float[] target) {
        if (weight <= 0) return;
        Clip clip = get(motion);
        float time = clip.loop ? tick % clip.length : Math.min(tick, clip.length);
        for (Track track : clip.tracks) track.sample(time, clip.loop, weight, target);
    }
}
