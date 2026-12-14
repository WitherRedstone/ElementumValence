package com.chinaex123.elementum_valence.common.compat.jade.block;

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
import snownee.jade.api.ui.JadeUI;
import snownee.jade.api.view.ProgressView;

import java.util.Locale;

public enum GasTankComponentProvider implements IBlockComponentProvider {
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (!data.contains(GasTankDataProvider.GAS_CAPACITY)) {
            return;
        }
        int capacity = data.getIntOr(GasTankDataProvider.GAS_CAPACITY, 0);
        int amount = data.getIntOr(GasTankDataProvider.GAS_AMOUNT, 0);
        if (data.getBooleanOr(GasTankDataProvider.CREATIVE, false) || capacity >= Integer.MAX_VALUE) {
            tooltip.add(Component.translatable("tooltip.elementum_valence.unlimited").withStyle(ChatFormatting.WHITE));
            return;
        }
        String capacityText = formatAmount(capacity) + "mB";

        float fraction = capacity > 0 ? Math.min(1.0F, amount / (float) capacity) : 0.0F;
        Component text;
        GasIconElement icon;
        if (amount <= 0) {
            text = Component.translatable("jade.elementum_valence.gas_empty", capacityText).withStyle(ChatFormatting.WHITE);
            icon = new GasIconElement(0xFFFFFF);
        } else {
            String key = data.getStringOr(GasTankDataProvider.GAS_KEY, "");
            int tint = data.getIntOr(GasTankDataProvider.GAS_TINT, 0xFFFFFF);
            text = Component.translatable(key)
                    .append(Component.literal(" " + formatAmount(amount) + "mB"))
                    .withStyle(ChatFormatting.WHITE);
            icon = new GasIconElement(tint);
        }

        tooltip.add(JadeUI.progress(new ProgressView(
                ProgressView.Part.of(fraction, icon),
                text,
                JadeUI.progressStyle().canDecrease(true),
                BoxStyle.nestedBox())));
    }

    @Override
    public Identifier getUid() {
        return ElementumValence.id("gas_tank");
    }

    private static String formatAmount(int amount) {
        return String.format(Locale.ROOT, "%,d", amount);
    }
}
