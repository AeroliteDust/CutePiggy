package net.cutepiggy.client;

import java.util.Locale;

enum Motion {
    IDLE(50), WALK(20), RUN(12), WALLOW(60), DEATH(18), SNIFF(46), HAPPY(26),
    SHAKE(30), DIG(54), SIT(94), PET(50), SLEEP_IN(30), SLEEP(114), SLEEP_OUT(29);

    final int ticks;
    final String key;

    Motion(int ticks) {
        this.ticks = ticks;
        key = name().toLowerCase(Locale.ROOT);
    }

    boolean isSleep() {
        return this == SLEEP_IN || this == SLEEP || this == SLEEP_OUT;
    }
}
