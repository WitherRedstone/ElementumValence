package com.chinaex123.elementum_valence.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public class EVServerConfig {
    public static final ModConfigSpec SPEC;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.comment("通用配置").push("Common Config");
//        FREEZABLE_WHITELIST = builder
//                .comment("冻结白名单：非空时只有名单内的生物能被冻成冰雕；黑名单优先，留空表示不限制")
//                .comment("Freeze Whitelist: When non-empty, only mobs on this list can be",
//                        "frozen into ice statues. The blacklist takes priority;",
//                        "leave empty for no restriction."
//                )
//                .defineList("freezable_whitelist", List.of(), o -> o instanceof String);
        builder.pop();

        SPEC = builder.build();
    }
}
