package com.chinaex123.elementum_valence.common.mixin.client;

import com.chinaex123.elementum_valence.client.creative.EVCreativeTabSectionButton;
import com.chinaex123.elementum_valence.common.init.EVCreativeModeTabs;
import com.chinaex123.elementum_valence.common.init.EVCreativeSections;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.CreativeModeTab;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(CreativeModeInventoryScreen.class)
public abstract class EVCreativeSectionButtonsMixin extends AbstractContainerScreen<CreativeModeInventoryScreen.ItemPickerMenu> {

    @Shadow
    private static CreativeModeTab selectedTab;

    @Shadow
    @Final
    private boolean displayOperatorCreativeTab;

    @Unique
    private final List<EVCreativeTabSectionButton> EV$sectionButtons = new ArrayList<>();

    protected EVCreativeSectionButtonsMixin(CreativeModeInventoryScreen.ItemPickerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Inject(method = "selectTab", at = @At("HEAD"))
    private void EV$buildSectionButtons(CreativeModeTab tab, CallbackInfo ci) {
        for (EVCreativeTabSectionButton button : this.EV$sectionButtons) {
            this.removeWidget(button);
        }
        this.EV$sectionButtons.clear();

        String tabId = EVCreativeModeTabs.tabIdOf(tab);
        if (tabId == null) {
            return;
        }

        List<EVCreativeSections.Section> sections = EVCreativeSections.sections(tabId);
        for (int i = 0; i < sections.size(); i++) {
            final int index = i;
            EVCreativeTabSectionButton button = new EVCreativeTabSectionButton(
                    this.leftPos - 27 - (i / 4) * 28,
                    this.topPos + 10 + (i % 4) * 28,
                    tabId, index, sections.get(i),
                    b -> this.EV$onSectionPressed(tabId, index));
            this.EV$sectionButtons.add(button);
            this.addRenderableWidget(button);
        }
    }

    @Unique
    private void EV$onSectionPressed(String tabId, int index) {
        if (net.minecraft.client.Minecraft.getInstance().options.keyShift.isDown()) {
            EVCreativeSections.toggleSection(tabId, index);
        } else {
            EVCreativeSections.selectSection(tabId, index);
        }

        Minecraft minecraft = this.minecraft;
        if (minecraft.player == null) {
            return;
        }
        CreativeModeTab.ItemDisplayParameters parameters = new CreativeModeTab.ItemDisplayParameters(
                minecraft.player.connection.enabledFeatures(),
                minecraft.player.canUseGameMasterBlocks() && this.displayOperatorCreativeTab,
                minecraft.player.level().registryAccess());
        selectedTab.buildContents(parameters);
        ((EVCreativeModeInventoryScreenInvoker) this).EV$refreshCurrentTabContents(selectedTab.getDisplayItems());
    }
}
