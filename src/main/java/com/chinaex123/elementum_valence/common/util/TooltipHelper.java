package com.chinaex123.elementum_valence.common.util;

import com.chinaex123.elementum_valence.common.block.machine.EnergyCellBlock;
import com.chinaex123.elementum_valence.common.block.machine.FluidTankBlock;
import com.chinaex123.elementum_valence.common.block.machine.GasTankBlock;
import com.chinaex123.elementum_valence.common.blockentity.machine.EnergyCellBlockEntity;
import com.chinaex123.elementum_valence.common.item.BatteryItem;
import com.chinaex123.elementum_valence.common.blockentity.machine.FluidTankBlockEntity;
import com.chinaex123.elementum_valence.common.blockentity.machine.GasTankBlockEntity;
import com.chinaex123.elementum_valence.common.init.EVBlocks;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jspecify.annotations.Nullable;

import java.util.List;

public final class TooltipHelper {

    public static void addBlockInfo(ItemStack stack, List<Component> tooltip) {
        if (stack.getItem() instanceof BatteryItem battery) {
            addBatteryInfo(battery, stack, tooltip);
            return;
        }
        if (!(stack.getItem() instanceof BlockItem blockItem)) {
            return;
        }
        Block block = blockItem.getBlock();
        CompoundTag tag = blockEntityTag(stack);
        long energy = tagLong(tag, "Energy", 0L);
        int energyCapacity = tagInt(tag, "EnergyCapacity", 0);

        if (block instanceof EnergyCellBlock) {
            boolean creative = block == EVBlocks.CREATIVE_ENERGY_CELL.get();
            if (creative) {
                tooltip.add(line("tooltip.elementum_valence.energy_stored", unlimited()));
                tooltip.add(line("tooltip.elementum_valence.energy_capacity", unlimited()));
            } else {
                int capacity = Math.max(energyCapacity, EnergyCellBlockEntity.defaultCapacity());
                tooltip.add(storedLine("tooltip.elementum_valence.energy_stored",
                        amount(energy), separator(), amount(capacity), unit(" FE")));
                tooltip.add(storedLine("tooltip.elementum_valence.energy_capacity",
                        amount(capacity), unit(" FE")));
            }
            return;
        }

        if (block instanceof FluidTankBlock) {
            boolean creative = block == EVBlocks.CREATIVE_FLUID_TANK.get();
            int capacity = creative ? Integer.MAX_VALUE
                    : Math.max(tagInt(tag, "FluidCapacity", 0), FluidTankBlockEntity.defaultCapacity());
            long stored = tagLong(tag, "FluidAmount", 0L);
            Component name = fluidName(tagString(tag, "FluidId"));
            if (creative) {
                tooltip.add(nameLine(name, tagString(tag, "FluidId"), false, "tooltip.elementum_valence.fluid_stored", unlimited()));
                tooltip.add(line("tooltip.elementum_valence.energy_capacity", unlimited()));
            } else {
                tooltip.add(nameLine(name, tagString(tag, "FluidId"), false, "tooltip.elementum_valence.fluid_stored",
                        amount(stored), unit(" mB"), separator(), amount(capacity), unit(" mB")));
                tooltip.add(storedLine("tooltip.elementum_valence.energy_capacity",
                        amount(capacity), unit(" mB")));
            }
            return;
        }

        if (block instanceof GasTankBlock) {
            boolean creative = block == EVBlocks.CREATIVE_GAS_TANK.get();
            int capacity = creative ? Integer.MAX_VALUE
                    : Math.max(tagInt(tag, "GasCapacity", 0), GasTankBlockEntity.defaultCapacity());
            long stored = tagLong(tag, "GasAmount", 0L);
            Component name = gasName(tagString(tag, "GasName"));
            if (creative) {
                tooltip.add(nameLine(name, tagString(tag, "GasName"), true, "tooltip.elementum_valence.gas_stored", unlimited()));
                tooltip.add(line("tooltip.elementum_valence.energy_capacity", unlimited()));
            } else {
                tooltip.add(nameLine(name, tagString(tag, "GasName"), true, "tooltip.elementum_valence.gas_stored",
                        amount(stored), unit(" mB"), separator(), amount(capacity), unit(" mB")));
                tooltip.add(storedLine("tooltip.elementum_valence.energy_capacity",
                        amount(capacity), unit(" mB")));
            }
            return;
        }

        if (energyCapacity > 0 && energy > 0L) {
            tooltip.add(storedLine("tooltip.elementum_valence.energy_stored",
                    amount(energy), separator(), amount(energyCapacity), unit(" FE")));
        }
    }

    private static void addBatteryInfo(BatteryItem battery, ItemStack stack, List<Component> tooltip) {
        if (battery.isCreative()) {
            tooltip.add(line("tooltip.elementum_valence.energy_stored", unlimited()));
            tooltip.add(line("tooltip.elementum_valence.energy_capacity", unlimited()));
            return;
        }
        long capacity = battery.getCapacity();
        long stored = battery.getStored(stack);
        tooltip.add(storedLine("tooltip.elementum_valence.energy_stored",
                amount(stored), separator(), amount(capacity), unit(" FE")));
        tooltip.add(storedLine("tooltip.elementum_valence.energy_capacity", amount(capacity), unit(" FE")));
        if (battery.getRechargePerTick() > 0) {
            tooltip.add(storedLine("tooltip.elementum_valence.battery_recharge",
                    amount(battery.getRechargePerTick()), separator(), unit("tick")));
        }
    }

    private static MutableComponent nameLine(@Nullable Component name, @Nullable String nameKey, boolean gas,
                                            String fallbackKey, Component... parts) {
        Style labelStyle = TooltipStyles.label(fallbackKey);
        MutableComponent line = Component.empty()
                .append((name == null ? Component.translatable(fallbackKey) : name.copy())
                        .withStyle(name == null ? labelStyle
                                : (gas ? TooltipStyles.gasName(nameKey) : TooltipStyles.fluidName(nameKey))))
                .append(Component.literal(": ").withStyle(labelStyle));
        for (Component part : parts) {
            line.append(part);
        }
        return line;
    }

    private static Component storedLine(String labelKey, Component... parts) {
        Style labelStyle = TooltipStyles.label(labelKey);
        MutableComponent line = Component.empty()
                .append(Component.translatable(labelKey).withStyle(labelStyle))
                .append(Component.literal(": ").withStyle(labelStyle));
        for (Component part : parts) {
            line.append(part);
        }
        return line;
    }

    private static Component line(String labelKey, Component value) {
        return storedLine(labelKey, value);
    }

    private static Component amount(long value) {
        return Component.literal(AmountFormat.format(value)).withStyle(TooltipStyles.numberStyle);
    }

    private static Component separator() {
        return Component.literal(" / ").withStyle(TooltipStyles.separatorStyle);
    }

    private static Component unit(String unit) {
        return Component.literal(unit).withStyle(TooltipStyles.unitStyle);
    }

    private static Component unlimited() {
        return Component.translatable("tooltip.elementum_valence.unlimited").withStyle(TooltipStyles.unlimitedStyle);
    }

    private static @Nullable Component fluidName(@Nullable String fluidId) {
        if (fluidId == null || fluidId.isEmpty()) {
            return null;
        }
        Identifier location = Identifier.tryParse(fluidId);
        if (location == null) {
            return null;
        }
        return BuiltInRegistries.FLUID.get(location)
                .map(holder -> holder.value())
                .filter(fluid -> fluid != Fluids.EMPTY)
                .map(fluid -> (Component) new FluidStack(fluid, 1).getHoverName())
                .orElse(null);
    }

    private static @Nullable Component gasName(@Nullable String translationKey) {
        if (translationKey == null || translationKey.isEmpty()) {
            return null;
        }
        return Component.translatable(translationKey);
    }

    private static long tagLong(@Nullable CompoundTag tag, String key, long fallback) {
        return tag == null ? fallback : tag.getLongOr(key, fallback);
    }

    private static int tagInt(@Nullable CompoundTag tag, String key, int fallback) {
        return tag == null ? fallback : tag.getIntOr(key, fallback);
    }

    private static @Nullable String tagString(@Nullable CompoundTag tag, String key) {
        return tag == null ? null : tag.getStringOr(key, "");
    }

    private static @Nullable CompoundTag blockEntityTag(ItemStack stack) {
        TypedEntityData<BlockEntityType<?>> data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        return data == null ? null : data.getUnsafe();
    }
}
