package net.cutepiggy.configuration;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class VisualSettings {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue SNIFF = B.define("sniff", true);
    public static final ModConfigSpec.BooleanValue SHAKE = B.define("shake", true);
    public static final ModConfigSpec.BooleanValue HAPPY = B.define("happy", true);
    public static final ModConfigSpec.BooleanValue SLEEP = B.define("sleep", true);
    public static final ModConfigSpec.BooleanValue DIG = B.define("dig", true);
    public static final ModConfigSpec.BooleanValue SIT = B.define("sit", true);
    public static final ModConfigSpec.BooleanValue WALLOW = B.define("wallow", true);
    public static final ModConfigSpec.BooleanValue PET = B.define("pet", true);
    public static final ModConfigSpec.BooleanValue HEARTS = B.define("hearts", true);
    public static final ModConfigSpec SPEC = B.build();

    private VisualSettings() {}
}
