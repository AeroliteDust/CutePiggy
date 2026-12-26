package net.cutepiggy.entity;

/** Transient activity ids shared through the entity data tracker. */
public enum PigAction {
    WALLOW(60, true), PET(50, true), HAPPY(26, false),
    NONE(0, false), SIT(94, false), DIG(54, false), MUD_ROLL(60, false),
    SHAKE(30, false), SNIFF(18, true), SLEEP_IN(30, false),
    SLEEP(0, false), SLEEP_OUT(29, true), STAY(0, false), STAND(19, false);

    private static final PigAction[] WIRE = values();
    public final int ticks;
    final boolean social;

    PigAction(int ticks, boolean social) {
        this.ticks = ticks;
        this.social = social;
    }

    public static PigAction decode(int id) {
        return id >= 0 && id < WIRE.length ? WIRE[id] : NONE;
    }

    public boolean touch() {
        return this == WALLOW || this == PET;
    }
}
