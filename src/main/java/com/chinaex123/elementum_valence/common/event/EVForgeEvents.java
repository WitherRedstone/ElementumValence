package com.chinaex123.elementum_valence.common.event;

import com.chinaex123.elementum_core.init.ECCapabilities;
import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.api.energy.BlockItemEnergyHandler;
import com.chinaex123.elementum_valence.api.energy.EnergyBlockItems;
import com.chinaex123.elementum_valence.api.fluid.FluidBlockItems;
import com.chinaex123.elementum_valence.api.gas.GasBlockItems;
import com.chinaex123.elementum_valence.api.machine.AbstractMachineBlockEntity;
import com.chinaex123.elementum_valence.common.blockentity.machine.EnergyCellBlockEntity;
import com.chinaex123.elementum_valence.common.blockentity.machine.FluidTankBlockEntity;
import com.chinaex123.elementum_valence.common.blockentity.machine.GasTankBlockEntity;
import com.chinaex123.elementum_valence.common.compat.jei.EVRecipeCache;
import com.chinaex123.elementum_valence.common.compat.mek.MekEnergyCompat;
import com.chinaex123.elementum_valence.common.init.EVBlockEntities;
import com.chinaex123.elementum_valence.common.init.EVItems;
import com.chinaex123.elementum_valence.common.item.BatteryItem;
import com.chinaex123.elementum_valence.common.util.machine.IOMode;
import com.chinaex123.elementum_valence.common.util.machine.IOType;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

@EventBusSubscriber(modid = ElementumValence.MODID)
public final class EVForgeEvents {

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Energy.BLOCK, EVBlockEntities.MATERIAL_ALLOY_FORGE.get(), EVForgeEvents::machineEnergyHandler);
        event.registerBlockEntity(Capabilities.Item.BLOCK, EVBlockEntities.MATERIAL_ALLOY_FORGE.get(), AbstractMachineBlockEntity::itemHandler);
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, EVBlockEntities.MATERIAL_ALLOY_FORGE.get(), AbstractMachineBlockEntity::fluidHandler);
        event.registerBlockEntity(ECCapabilities.GAS, EVBlockEntities.MATERIAL_ALLOY_FORGE.get(), AbstractMachineBlockEntity::gasHandler);
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, EVBlockEntities.FLUID_TANK.get(), AbstractMachineBlockEntity::fluidHandler);
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, EVBlockEntities.CREATIVE_FLUID_TANK.get(), AbstractMachineBlockEntity::fluidHandler);
        event.registerBlockEntity(ECCapabilities.GAS, EVBlockEntities.GAS_TANK.get(), AbstractMachineBlockEntity::gasHandler);
        event.registerBlockEntity(ECCapabilities.GAS, EVBlockEntities.CREATIVE_GAS_TANK.get(), AbstractMachineBlockEntity::gasHandler);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, EVBlockEntities.ENERGY_CELL.get(), EVForgeEvents::machineEnergyHandler);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, EVBlockEntities.CREATIVE_ENERGY_CELL.get(), EVForgeEvents::machineEnergyHandler);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, EVBlockEntities.SOLAR_PANEL.get(), EVForgeEvents::machineEnergyHandler);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, EVBlockEntities.LARGE_SOLAR_PANEL.get(), EVForgeEvents::machineEnergyHandler);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, EVBlockEntities.HYDRO_GENERATOR.get(), EVForgeEvents::machineEnergyHandler);
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, EVBlockEntities.HYDRO_GENERATOR.get(), AbstractMachineBlockEntity::fluidHandler);
        event.registerItem(Capabilities.Energy.ITEM, (stack, access) ->
                new BlockItemEnergyHandler(stack, EVBlockEntities.ENERGY_CELL.get(), () -> (long) EnergyCellBlockEntity.defaultCapacity()), EVItems.ENERGY_CELL.get());
        event.registerItem(Capabilities.Energy.ITEM, (stack, access) ->
                new BlockItemEnergyHandler(stack, EVBlockEntities.CREATIVE_ENERGY_CELL.get(), () -> (long) Integer.MAX_VALUE), EVItems.CREATIVE_ENERGY_CELL.get());
        EnergyBlockItems.register(EVItems.ENERGY_CELL.get(), EVBlockEntities.ENERGY_CELL.get(), () -> (long) EnergyCellBlockEntity.defaultCapacity());
        EnergyBlockItems.register(EVItems.CREATIVE_ENERGY_CELL.get(), EVBlockEntities.CREATIVE_ENERGY_CELL.get(), () -> (long) Integer.MAX_VALUE);
        FluidBlockItems.register(event, EVBlockEntities.FLUID_TANK.get(), () -> (long) FluidTankBlockEntity.defaultCapacity(), EVItems.FLUID_TANK.get());
        FluidBlockItems.register(event, EVBlockEntities.CREATIVE_FLUID_TANK.get(), () -> (long) Integer.MAX_VALUE, EVItems.CREATIVE_FLUID_TANK.get());
        GasBlockItems.register(event, EVBlockEntities.GAS_TANK.get(), () -> (long) GasTankBlockEntity.defaultCapacity(), EVItems.GAS_TANK.get());
        GasBlockItems.register(event, EVBlockEntities.CREATIVE_GAS_TANK.get(), () -> (long) Integer.MAX_VALUE, EVItems.CREATIVE_GAS_TANK.get());

        event.registerItem(Capabilities.Energy.ITEM,
                (stack, access) -> ((BatteryItem) stack.getItem()).createEnergyHandler(access),
                EVItems.LITHIUM_ION_BATTERY.get(),
                EVItems.TRITIUM_BATTERY.get(),
                EVItems.RADIOISOTOPE_BATTERY.get(),
                EVItems.FLUORIDE_ION_BATTERY.get(),
                EVItems.QUANTUM_BATTERY.get(),
                EVItems.CREATIVE_BATTERY.get());

        event.registerBlockEntity(Capabilities.Energy.BLOCK, EVBlockEntities.ENERGY_PIPE.get(), (pipe, side) -> pipe);
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, EVBlockEntities.FLUID_PIPE.get(), (pipe, side) -> pipe);
        event.registerBlockEntity(Capabilities.Item.BLOCK, EVBlockEntities.ITEM_PIPE.get(), (pipe, side) -> pipe);
        event.registerBlockEntity(ECCapabilities.GAS, EVBlockEntities.GAS_PIPE.get(), (pipe, side) -> pipe);

        if (ModList.get().isLoaded("mekanism")) {
            MekEnergyCompat.init(event);
        }
    }

    private static EnergyHandler machineEnergyHandler(AbstractMachineBlockEntity machine, Direction side) {
        if (side == null) {
            return machine;
        }
        IOMode mode = machine.getIOMode(side, IOType.ENERGY);
        return new EnergyHandler() {
            @Override
            public long getAmountAsLong() {
                return machine.getAmountAsLong();
            }

            @Override
            public long getCapacityAsLong() {
                return machine.getCapacityAsLong();
            }

            @Override
            public int insert(int amount, TransactionContext transaction) {
                return mode == IOMode.INPUT || mode == IOMode.BOTH ? machine.insert(amount, transaction) : 0;
            }

            @Override
            public int extract(int amount, TransactionContext transaction) {
                return mode == IOMode.OUTPUT || mode == IOMode.BOTH ? machine.extract(amount, transaction) : 0;
            }
        };
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof ItemEntity itemEntity) {
            ItemStack stack = itemEntity.getItem();
            if (stack.getItem() instanceof BatteryItem battery && !battery.isFull(stack)) {
                battery.recharge(stack);
            }
        }
    }

    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        EVRecipeCache.update(event.getPlayerList().getServer().getRecipeManager().getRecipes());
    }

}
