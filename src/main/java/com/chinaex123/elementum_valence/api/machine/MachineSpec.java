package com.chinaex123.elementum_valence.api.machine;

/**
 * 机器规格：声明一台机器的容量与槽位配置。
 * <p>
 * 所有机器通过构造传入本规格，能力（能量/流体/气体）与槽位数量即可自动适配。
 *
 * @param energyCapacity   能量上限（FE）
 * @param fluidCapacity    流体罐容量（mB），0 表示该机器没有流体罐
 * @param gasCapacity      气体罐容量（mB），0 表示该机器没有气体罐
 * @param inputSlots       输入槽数量
 * @param outputSlots      输出槽数量
 * @param upgradeSlots     升级模块槽数量
 * @param energySlot       是否有物品 FE 充能槽
 * @param energySlotOutput 充能槽是否支持把机器 FE 输出到物品（false 只支持物品→机器）
 */
public record MachineSpec(
        int energyCapacity,
        int fluidCapacity,
        int gasCapacity,
        int inputSlots,
        int outputSlots,
        int upgradeSlots,
        boolean energySlot,
        boolean energySlotOutput) {

    public static final int DEFAULT_UPGRADE_SLOTS = 6;

    public boolean hasFluid() {
        return this.fluidCapacity > 0;
    }

    public boolean hasGas() {
        return this.gasCapacity > 0;
    }

    public boolean hasEnergySlot() {
        return this.energySlot;
    }

    public boolean hasEnergySlotOutput() {
        return this.energySlot && this.energySlotOutput;
    }

    public int totalSlots() {
        return this.inputSlots + this.outputSlots;
    }
}
