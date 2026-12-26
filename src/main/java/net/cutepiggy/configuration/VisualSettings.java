package net.cutepiggy.configuration;

import net.minecraftforge.common.ForgeConfigSpec;

public final class VisualSettings {
    private static final ForgeConfigSpec.Builder B = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.BooleanValue SNIFF = B.define("sniff", true);
    public static final ForgeConfigSpec.BooleanValue SHAKE = B.define("shake", true);
    public static final ForgeConfigSpec.BooleanValue HAPPY = B.define("happy", true);
    public static final ForgeConfigSpec.BooleanValue SLEEP = B.define("sleep", true);
    public static final ForgeConfigSpec.BooleanValue DIG = B.define("dig", true);
    public static final ForgeConfigSpec.BooleanValue SIT = B.define("sit", true);
    public static final ForgeConfigSpec.BooleanValue WALLOW = B.define("wallow", true);
    public static final ForgeConfigSpec.BooleanValue PET = B.define("pet", true);
    public static final ForgeConfigSpec.BooleanValue HEARTS = B.define("hearts", true);
    public static final ForgeConfigSpec SPEC = B.build();

    private VisualSettings() {}
}
