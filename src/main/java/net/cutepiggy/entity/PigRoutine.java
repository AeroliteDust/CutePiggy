package net.cutepiggy.entity;

import static net.cutepiggy.entity.PigAction.*;

/** Per-pig decisions in game ticks. Requests start only once the scheduler accepts a goal. */
final class PigRoutine {
    record Scene(boolean safe, boolean still, boolean wet, boolean dark, boolean food,
                 boolean soil, boolean mud) {}

    private PigAction active = NONE;
    private PigAction pending = NONE;
    private int requested;
    private int started;
    private int quiet;
    private int sequence;
    private int delay;
    private int shakeUntil = -1;
    private boolean wasWet;
    private boolean sniffed;
    private int lastFood = -100;

    PigRoutine(int seed) {
        sequence = seed;
        rollDelay();
    }

    private void rollDelay() {
        sequence = sequence * 1664525 + 1013904223;
        delay = 140 + Math.floorMod(sequence >>> 8, 161);
    }

    PigAction active() { return active; }
    PigAction pending() { return pending; }
    boolean touching() { return pending.touch() || active.touch(); }
    int elapsed(int now) { return Math.max(0, now - started); }

    void request(PigAction action, int now) {
        pending = action;
        requested = now;
        quiet = 0;
        shakeUntil = -1;
    }

    void start(int now) {
        active = pending;
        pending = NONE;
        started = now;
        if (active == SNIFF) sniffed = true;
    }

    void stop() {
        active = NONE;
        quiet = 0;
    }

    void fed(int now) {
        sniffed = true;
        lastFood = now;
        cancel();
    }

    void cancel() {
        stop();
        pending = NONE;
        shakeUntil = -1;
    }

    void tick(int now, Scene s) {
        if (wasWet && !s.wet) shakeUntil = now + 24;
        wasWet = s.wet;
        if (s.food) lastFood = now;
        if (now - lastFood >= 40) sniffed = false;

        if (!s.safe || s.wet) {
            // Keep the short shore window while the pig is still landing.
            stop();
            pending = NONE;
            if (s.wet) shakeUntil = -1;
            return;
        }
        if (pending != NONE) {
            // A higher priority goal may have won. Never queue an old click behind panic.
            if (now - requested > 6 || (pending == SNIFF && !s.food)
                    || (pending == SLEEP_IN && !s.dark)
                    || (pending == DIG && !s.soil) || (pending == MUD_ROLL && !s.mud)) {
                pending = NONE;
            } else if (pending.social || (!s.food && s.still)) {
                return;
            } else {
                pending = NONE;
            }
        }

        if (active != NONE && !active.social && !s.still && elapsed(now) >= 5) {
            // Pushed out of place, for example by another mob. Yield without teleporting.
            stop();
        }
        if (active == SLEEP_IN || active == SLEEP) {
            if (s.food || !s.dark) {
                request(SLEEP_OUT, now);
            } else if (active == SLEEP_IN && elapsed(now) >= SLEEP_IN.ticks) {
                active = SLEEP;
                started = now;
            }
            return;
        }
        if (active != NONE) {
            if (elapsed(now) >= active.ticks || (active == SNIFF && !s.food)
                    || (active == DIG && !s.soil) || (active == MUD_ROLL && !s.mud)) {
                stop();
            } else if (active.social || !s.food) {
                return;
            }
        }
        if (s.food) {
            quiet = 0;
            if (!sniffed) request(SNIFF, now);
            else if (!active.social) stop();
            return;
        }
        if (!s.still) {
            quiet = 0;
            return;
        }
        quiet++;
        if (now <= shakeUntil) {
            request(SHAKE, now);
        } else if (s.dark && quiet >= 120) {
            request(SLEEP_IN, now);
        } else if (quiet >= delay) {
            rollDelay();
            if (s.mud && (sequence & 1) == 0) request(MUD_ROLL, now);
            else if (s.soil && (sequence & 2) == 0) request(DIG, now);
            else request(SIT, now);
        }
    }
}
