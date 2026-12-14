package com.chinaex123.elementum_valence.common.util;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Style;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public final class TooltipStyles {

    /** 固定标签的默认样式。 */
    public static Style labelStyle = color(ChatFormatting.GRAY);

    /** 「储能」标签样式。 */
    public static Style energyStoredLabelStyle = color(ChatFormatting.GREEN);

    /** 「容量」标签样式（储能舱、储液罐、储气罐共用）。 */
    public static Style energyCapacityLabelStyle = color(ChatFormatting.AQUA);

    /** 储液罐的回退标签「流体」样式。 */
    public static Style fluidStoredLabelStyle = color(ChatFormatting.GRAY);

    /** 储气罐的回退标签「气体」样式。 */
    public static Style gasStoredLabelStyle = color(ChatFormatting.GRAY);

    /** 流体名称的默认样式。 */
    public static Style fluidNameStyle = color(ChatFormatting.BLUE);

    /** 气体名称的默认样式。 */
    public static Style gasNameStyle = color(ChatFormatting.DARK_PURPLE);

    /** 数值（含千分位）。 */
    public static Style numberStyle = color(ChatFormatting.GRAY);

    /** 单位（FE、mB）。 */
    public static Style unitStyle = color(ChatFormatting.GRAY);

    /** 「 / 」分隔符。 */
    public static Style separatorStyle = color(ChatFormatting.DARK_GRAY);

    /** 「无限」文字。 */
    public static Style unlimitedStyle = color(ChatFormatting.GOLD);

    private static final Map<String, Style> LABEL_OVERRIDES = new HashMap<>();
    private static final Map<String, Style> FLUID_NAME_OVERRIDES = new HashMap<>();
    private static final Map<String, Style> GAS_NAME_OVERRIDES = new HashMap<>();


    public static Style color(ChatFormatting formatting) {
        return Style.EMPTY.withColor(formatting);
    }

    public static void setLabelStyle(String translationKey, Style style) {
        LABEL_OVERRIDES.put(translationKey, style);
    }

    public static void setFluidNameStyle(String fluidId, Style style) {
        FLUID_NAME_OVERRIDES.put(fluidId, style);
    }

    public static void setGasNameStyle(String translationKey, Style style) {
        GAS_NAME_OVERRIDES.put(translationKey, style);
    }

    public static Style label(String translationKey) {
        Style override = LABEL_OVERRIDES.get(translationKey);
        if (override != null) {
            return override;
        }
        return switch (translationKey) {
            case "tooltip.elementum_valence.energy_stored" -> energyStoredLabelStyle;
            case "tooltip.elementum_valence.energy_capacity" -> energyCapacityLabelStyle;
            case "tooltip.elementum_valence.fluid_stored" -> fluidStoredLabelStyle;
            case "tooltip.elementum_valence.gas_stored" -> gasStoredLabelStyle;
            default -> labelStyle;
        };
    }

    public static Style fluidName(@Nullable String fluidId) {
        return fluidId == null ? fluidNameStyle : FLUID_NAME_OVERRIDES.getOrDefault(fluidId, fluidNameStyle);
    }

    public static Style gasName(@Nullable String translationKey) {
        return translationKey == null ? gasNameStyle : GAS_NAME_OVERRIDES.getOrDefault(translationKey, gasNameStyle);
    }
}
