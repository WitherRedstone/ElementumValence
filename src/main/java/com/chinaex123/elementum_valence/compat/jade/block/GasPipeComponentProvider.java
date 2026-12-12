package com.chinaex123.elementum_valence.compat.jade.block;

import com.chinaex123.elementum_valence.ElementumValence;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.BoxStyle;
import snownee.jade.api.ui.Element;
import snownee.jade.api.ui.JadeUI;
import snownee.jade.api.ui.ProgressStyle;
import snownee.jade.api.view.ProgressView;

import java.util.Locale;

public enum GasPipeComponentProvider implements IBlockComponentProvider {
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (!data.contains(GasPipeDataProvider.GAS_CAPACITY)) {
            return;
        }
        int capacity = data.getIntOr(GasPipeDataProvider.GAS_CAPACITY, 0);
        int amount = data.getIntOr(GasPipeDataProvider.GAS_AMOUNT, 0);
        String capacityText = formatAmount(capacity) + "mB";

        ProgressStyle style = JadeUI.progressStyle().canDecrease(false);
        BoxStyle boxStyle = BoxStyle.nestedBox();

        if (amount <= 0) {
            Element spacer = JadeUI.spacer(0, 16);
            Component text = Component.translatable("jade.elementum_valence.gas_empty", capacityText);
            tooltip.add(JadeUI.progress(new ProgressView(ProgressView.Part.of(0.0F, spacer), text, style, boxStyle)));
            return;
        }

        String key = data.getStringOr(GasPipeDataProvider.GAS_KEY, "");
        int tint = data.getIntOr(GasPipeDataProvider.GAS_TINT, 0xFFFFFF);
        Element icon = new GasIconElement(tint);
        float fraction = capacity <= 0 ? 0.0F : Math.min(1.0F, (float) amount / (float) capacity);
        Component text = Component.translatable(key).append(Component
                .literal(" " + formatAmount(amount) + " / " + capacityText)
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(JadeUI.progress(new ProgressView(ProgressView.Part.of(fraction, icon), text, style, boxStyle)));
    }

    @Override
    public Identifier getUid() {
        return ElementumValence.id("gas_pipe");
    }

    private static String formatAmount(int amount) {
        return String.format(Locale.ROOT, "%,d", amount);
    }

    static int toInt(long value) {
        return (int) Math.clamp(value, 0L, Integer.MAX_VALUE);
    }
}
