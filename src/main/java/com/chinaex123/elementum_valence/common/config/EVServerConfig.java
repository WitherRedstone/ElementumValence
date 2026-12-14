package com.chinaex123.elementum_valence.common.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public class EVServerConfig {
    public static final ModConfigSpec SPEC;

    /** 物质合金炉 FE 上限。 */
    public static final ModConfigSpec.IntValue ALLOY_FORGE_ENERGY_CAPACITY;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.comment("机器配置").push("machines");

        builder.comment("物质合金炉").push("material_alloy_forge");
        ALLOY_FORGE_ENERGY_CAPACITY = builder
                .comment("初始 FE 上限")
                .comment("Initial FE Cap")
                .defineInRange("energy_capacity", 1_0000, 1000, 10_0000_0000);
        builder.pop();

        builder.pop();

        SPEC = builder.build();
    }
}
