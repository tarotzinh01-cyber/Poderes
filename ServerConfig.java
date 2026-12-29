package com.elementalmastery.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class ServerConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue RESET_ON_CHANGE;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        RESET_ON_CHANGE = builder
                .comment("Apagar abates e poderes quando o elemento muda")
                .define("resetOnElementChange", true);
        SPEC = builder.build();
    }

    private ServerConfig() {}
}
