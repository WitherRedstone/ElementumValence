package com.chinaex123.elementum_valence.common.network;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.api.machine.AbstractMachineBlockEntity;
import com.chinaex123.elementum_valence.api.machine.RedstoneMode;
import com.chinaex123.elementum_valence.client.menu.MachineConfigMenu;
import com.chinaex123.elementum_valence.common.blockentity.machine.MaterialAlloyForgeBlockEntity;
import com.chinaex123.elementum_valence.common.util.machine.IOMode;
import com.chinaex123.elementum_valence.common.util.machine.IOType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class EVNetwork {

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(OpenMachineConfigPayload.TYPE, OpenMachineConfigPayload.STREAM_CODEC, EVNetwork::handleOpenConfig);
        registrar.playToServer(SetMachineIOModePayload.TYPE, SetMachineIOModePayload.STREAM_CODEC, EVNetwork::handleSetMode);
        registrar.playToServer(SetMachineConfigPagePayload.TYPE, SetMachineConfigPagePayload.STREAM_CODEC, EVNetwork::handleSetPage);
        registrar.playToServer(ToggleAutoEjectPayload.TYPE, ToggleAutoEjectPayload.STREAM_CODEC, EVNetwork::handleToggleAutoEject);
        registrar.playToServer(ToggleAutoPullPayload.TYPE, ToggleAutoPullPayload.STREAM_CODEC, EVNetwork::handleToggleAutoPull);
        registrar.playToServer(SetRedstoneModePayload.TYPE, SetRedstoneModePayload.STREAM_CODEC, EVNetwork::handleSetRedstoneMode);
    }

    private static void handleOpenConfig(OpenMachineConfigPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) {
            return;
        }
        BlockPos pos = payload.pos();
        if (player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > 64.0 * 64.0) {
            return;
        }
        if (player.level().getBlockEntity(pos) instanceof MaterialAlloyForgeBlockEntity forge) {
            player.openMenu(new SimpleMenuProvider(
                    (containerId, inventory, p) -> new MachineConfigMenu(containerId, inventory, forge),
                    forge.getDisplayName()));
            ElementumValence.LOGGER.info("opened machine config menu at {} for {}", pos, player.getName().getString());
        } else {
            ElementumValence.LOGGER.warn("no machine at {} when opening config", pos);
        }
    }

    private static void handleSetMode(SetMachineIOModePayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) {
            return;
        }
        if (player.level().getBlockEntity(payload.pos()) instanceof AbstractMachineBlockEntity machine) {
            IOType[] types = IOType.values();
            Direction[] directions = Direction.values();
            IOMode[] modes = IOMode.values();
            if (payload.ioType() < 0 || payload.ioType() >= types.length
                    || payload.direction() < 0 || payload.direction() >= directions.length) {
                return;
            }
            int modeOrdinal = Math.clamp(modes.length - 1, 0, payload.mode());
            IOType type = types[payload.ioType()];
            Direction direction = directions[payload.direction()];
            if (machine.isIOModeLocked(direction, type)) {
                return;
            }
            machine.setIOMode(direction, type, modes[modeOrdinal]);
            if (player.containerMenu instanceof MachineConfigMenu configMenu
                    && machine instanceof MaterialAlloyForgeBlockEntity forge) {
                configMenu.refreshFrom(forge);
            }
        }
    }

    private static void handleSetPage(SetMachineConfigPagePayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player
                && player.level().getBlockEntity(payload.pos()) instanceof AbstractMachineBlockEntity machine) {
            machine.setConfigPage(payload.page());
        }
    }

    private static void handleToggleAutoEject(ToggleAutoEjectPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player
                && player.level().getBlockEntity(payload.pos()) instanceof AbstractMachineBlockEntity machine) {
            machine.setAutoEject(!machine.isAutoEject());
        }
    }

    private static void handleToggleAutoPull(ToggleAutoPullPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player
                && player.level().getBlockEntity(payload.pos()) instanceof AbstractMachineBlockEntity machine) {
            machine.setAutoPull(!machine.isAutoPull());
        }
    }

    private static void handleSetRedstoneMode(SetRedstoneModePayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player
                && player.level().getBlockEntity(payload.pos()) instanceof AbstractMachineBlockEntity machine) {
            RedstoneMode[] modes = RedstoneMode.values();
            machine.setRedstoneMode(modes[Math.floorMod(payload.mode(), modes.length)]);
        }
    }
}
