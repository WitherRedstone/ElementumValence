package com.chinaex123.elementum_valence.common.mixin.client;

import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.Collection;

@Mixin(CreativeModeInventoryScreen.class)
public interface EVCreativeModeInventoryScreenInvoker {

    @Invoker("refreshCurrentTabContents")
    void EV$refreshCurrentTabContents(Collection<ItemStack> items);
}
