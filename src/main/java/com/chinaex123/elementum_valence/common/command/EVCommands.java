package com.chinaex123.elementum_valence.common.command;

import com.chinaex123.elementum_core.api.radiation.ECRadiationManager;
import com.chinaex123.elementum_valence.ElementumValence;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.Permissions;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(modid = ElementumValence.MODID)
public class EVCommands {

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("elementum_valence")
                .then(Commands.literal("radiation")
                        .then(Commands.literal("leak")
                                .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                                .then(Commands.argument("msvh", DoubleArgumentType.doubleArg(0.0, 1000.0))
                                        .executes(ctx -> {
                                            var source = ctx.getSource();
                                            BlockPos pos = BlockPos.containing(source.getPosition());
                                            double msvh = DoubleArgumentType.getDouble(ctx, "msvh");
                                            ECRadiationManager.leak(source.getLevel(), pos, msvh, 20 * 60 * 5);
                                            source.sendSuccess(() -> Component.literal(
                                                    "已生成辐射泄漏源：" + msvh + " mSv/h（5 分钟）"), false);
                                            return 1;
                                        })))
                        .then(Commands.literal("clear")
                                .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                                .executes(ctx -> {
                                    var source = ctx.getSource();
                                    ECRadiationManager.clear(source.getLevel());
                                    source.sendSuccess(() -> Component.literal("已清除辐射泄漏源"), false);
                                    return 1;
                                }))));
    }
}
