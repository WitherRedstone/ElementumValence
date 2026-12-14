package com.chinaex123.elementum_valence.common.util;

import net.minecraft.network.chat.Component;

public final class EVTimeUtils {
    public static final int TICKS_PER_SECOND = 20;
    public static final int TICKS_PER_MINUTE = TICKS_PER_SECOND * 60;
    public static final int TICKS_PER_HOUR = TICKS_PER_MINUTE * 60;

    public static Component formatTicks(int ticks) {
        if (ticks < TICKS_PER_SECOND) {
            return Component.translatable("time.elementum_valence.ticks", ticks);
        }
        if (ticks < TICKS_PER_MINUTE) {
            return Component.translatable("time.elementum_valence.seconds",
                    String.format("%.1f", ticks / (double) TICKS_PER_SECOND));
        }
        if (ticks < TICKS_PER_HOUR) {
            return Component.translatable("time.elementum_valence.minutes",
                    String.format("%.1f", ticks / (double) TICKS_PER_MINUTE));
        }
        return Component.translatable("time.elementum_valence.hours",
                String.format("%.1f", ticks / (double) TICKS_PER_HOUR));
    }
}
