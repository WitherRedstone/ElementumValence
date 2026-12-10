package com.chinaex123.elementum_valence.api.machine;

import com.chinaex123.elementum_valence.ElementumValence;
import net.minecraft.resources.Identifier;

/**
 * 机器的红石控制模式。
 */
public enum RedstoneMode {
    /** 红石检测：已忽略 */
    IGNORED("redstone_ignored", "gui.elementum_valence.redstone.ignored"),
    /** 红石检测：无信号运行 */
    NO_SIGNAL("redstone_no_signal", "gui.elementum_valence.redstone.no_signal"),
    /** 红石检测：有信号运行 */
    WITH_SIGNAL("redstone_with_signal", "gui.elementum_valence.redstone.with_signal"),
    /** 红石检测：脉冲触发 */
    PULSE("redstone_pulse", "gui.elementum_valence.redstone.pulse"),
    /** 红石检测：已反转 */
    INVERTED("redstone_inverted", "gui.elementum_valence.redstone.inverted");

    private final String texture;
    private final String langKey;

    RedstoneMode(String texture, String langKey) {
        this.texture = texture;
        this.langKey = langKey;
    }

    public Identifier texture() {
        return ElementumValence.id("textures/gui/config/" + this.texture + ".png");
    }

    public String langKey() {
        return this.langKey;
    }
}
