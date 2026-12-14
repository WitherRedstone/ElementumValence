package com.chinaex123.elementum_valence.api.machine;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.common.network.SetRedstoneModePayload;
import com.chinaex123.elementum_valence.common.util.AmountFormat;
import com.chinaex123.elementum_valence.common.util.machine.IOType;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;

/**
 * 所有机器界面的通用基类。
 */
public abstract class AbstractMachineScreen<T extends AbstractMachineMenu> extends AbstractContainerScreen<T> {

    protected static final Identifier ENERGY_TEXTURE = ElementumValence.id("textures/gui/slot/energy_filled.png");
    protected static final Identifier PROGRESS_TEXTURE = ElementumValence.id("textures/gui/slot/progress_filled.png");

    protected static final int CONFIG_X = -26;
    protected static final int CONFIG_Y = 0;
    protected static final int ENERGY_TEXTURE_HEIGHT = 58;
    protected static final int FLUID_COLOR = 0xFF3F76E4;

    protected final Identifier texture;
    protected final MachineConfigOverlay config = new MachineConfigOverlay();
    protected final UpgradeConfigOverlay upgradeConfig = new UpgradeConfigOverlay();
    protected ConfigButton configButton;
    protected UpgradeConfigButton upgradeConfigButton;
    protected RedstoneModeButton redstoneButton;
    private Slot upgradeClickSlot;

    public record Rect(int x, int y, int width, int height) {
    }

    protected AbstractMachineScreen(T menu, Inventory playerInventory, Component title,
                                    Identifier texture, int imageWidth, int imageHeight) {
        super(menu, playerInventory, title, imageWidth, imageHeight);
        this.texture = texture;
    }

    protected abstract Rect energyBar();

    protected abstract Rect progressBar();

    protected abstract Rect fluidBar();

    protected void renderMachineContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
        this.titleLabelY = 6;
        Component inventoryLabel = Component.translatable("container.inventory");
        this.inventoryLabelX = 6 + (40 - this.font.width(inventoryLabel)) / 2;
        this.inventoryLabelY = 72 + (14 - this.font.lineHeight) / 2;
        this.configButton = new ConfigButton(this.leftPos + CONFIG_X, this.topPos + CONFIG_Y,
                button -> this.config.open(this.menu));
        this.addRenderableWidget(this.configButton);
        this.upgradeConfigButton = new UpgradeConfigButton(this.leftPos + CONFIG_X, this.topPos + CONFIG_Y + 28,
                button -> this.upgradeConfig.open(this.menu));
        this.addRenderableWidget(this.upgradeConfigButton);
        this.redstoneButton = new RedstoneModeButton(
                this.leftPos + CONFIG_X, this.topPos + this.imageHeight - 26,
                this.menu::getRedstoneMode,
                mode -> {
                    int count = RedstoneMode.values().length;
                    ClientPacketDistributor.sendToServer(new SetRedstoneModePayload(
                            this.menu.getBlockPos(), Math.floorMod(mode.ordinal() + 1, count)));
                },
                mode -> {
                    int count = RedstoneMode.values().length;
                    ClientPacketDistributor.sendToServer(new SetRedstoneModePayload(
                            this.menu.getBlockPos(), Math.floorMod(mode.ordinal() - 1, count)));
                });
        this.addRenderableWidget(this.redstoneButton);
    }

    @Override
    public void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, this.texture, this.leftPos, this.topPos,
                0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
        this.configButton.setActive(this.config.isOpen());
        this.upgradeConfigButton.setActive(this.upgradeConfig.isOpen());
        if (this.config.isOpen() || this.upgradeConfig.isOpen()) {
            super.extractContents(graphics, -1000, -1000, partialTick);
        } else {
            super.extractContents(graphics, mouseX, mouseY, partialTick);
        }
        this.renderMachineContents(graphics, mouseX, mouseY, partialTick);
        this.renderEnergyBar(graphics);
        this.renderProgressBar(graphics);
        this.renderFluidBar(graphics);
        this.renderTooltips(graphics, mouseX, mouseY);
    }

    protected void renderWindowOverlays(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        this.config.render(graphics, this.menu, this.leftPos, this.topPos, mouseX, mouseY);
        this.upgradeConfig.render(graphics, this.leftPos, this.topPos, mouseX, mouseY);
        if (this.upgradeConfig.isOpen()) {
            for (int i = 0; i < 6; i++) {
                Slot upgradeSlot = this.menu.slots.get(this.menu.getUpgradeSlotIndex() + i);
                int sx = this.upgradeConfig.getSlotScreenX(this.leftPos, i);
                int sy = this.upgradeConfig.getSlotScreenY(this.topPos, i);
                boolean hovered = mouseX >= sx && mouseX < sx + 16 && mouseY >= sy && mouseY < sy + 16;
                graphics.pose().pushMatrix();
                graphics.pose().translate(sx - upgradeSlot.x, sy - upgradeSlot.y);
                if (hovered) {
                    graphics.blitSprite(RenderPipelines.GUI_TEXTURED,
                            Identifier.withDefaultNamespace("container/slot_highlight_back"),
                            upgradeSlot.x - 4, upgradeSlot.y - 4, 24, 24);
                }
                this.extractSlot(graphics, upgradeSlot, mouseX, mouseY);
                if (hovered) {
                    graphics.blitSprite(RenderPipelines.GUI_TEXTURED,
                            Identifier.withDefaultNamespace("container/slot_highlight_front"),
                            upgradeSlot.x - 4, upgradeSlot.y - 4, 24, 24);
                }
                graphics.pose().popMatrix();
            }
        }
    }

    protected void renderEnergyBar(GuiGraphicsExtractor graphics) {
        Rect rect = this.energyBar();
        if (rect == null) {
            return;
        }
        int energy = this.menu.getEnergy();
        int maxEnergy = this.menu.getMaxEnergy();
        if (maxEnergy <= 0 || energy <= 0) {
            return;
        }
        int filled = (int) (rect.height() * (energy / (double) maxEnergy));
        if (filled <= 0) {
            return;
        }
        int srcHeight = (int) Math.ceil(ENERGY_TEXTURE_HEIGHT * (filled / (double) rect.height()));
        srcHeight = Math.min(ENERGY_TEXTURE_HEIGHT, srcHeight);
        int srcY = ENERGY_TEXTURE_HEIGHT - srcHeight;
        int destY = rect.y() + rect.height() - filled;
        graphics.blit(RenderPipelines.GUI_TEXTURED, ENERGY_TEXTURE,
                this.leftPos + rect.x(), this.topPos + destY,
                0.0F, (float) srcY,
                rect.width(), filled, rect.width(), ENERGY_TEXTURE_HEIGHT);
    }

    protected void renderProgressBar(GuiGraphicsExtractor graphics) {
        Rect rect = this.progressBar();
        if (rect == null) {
            return;
        }
        int progress = this.menu.getProgress();
        int maxProgress = this.menu.getMaxProgress();
        if (maxProgress <= 0 || progress <= 0) {
            return;
        }
        int filled = (int) (rect.width() * (progress / (double) maxProgress));
        if (filled <= 0) {
            return;
        }
        graphics.blit(RenderPipelines.GUI_TEXTURED, PROGRESS_TEXTURE,
                this.leftPos + rect.x(), this.topPos + rect.y(),
                0.0F, 0.0F,
                filled, rect.height(), rect.width(), rect.height());
    }

    protected void renderFluidBar(GuiGraphicsExtractor graphics) {
        Rect rect = this.fluidBar();
        if (rect == null || !this.menu.supports(IOType.FLUID)) {
            return;
        }
        FluidStack fluid = this.menu.getFluidStack();
        if (fluid.isEmpty()) {
            return;
        }
        int capacity = this.menu.getFluidCapacity();
        if (capacity <= 0) {
            return;
        }
        int filled = (int) (rect.height() * (fluid.getAmount() / (double) capacity));
        if (filled <= 0) {
            return;
        }
        int top = this.topPos + rect.y() + rect.height() - filled;
        FluidModel model = Minecraft.getInstance().getModelManager().getFluidStateModelSet()
                .get(fluid.getFluid().defaultFluidState());
        TextureAtlasSprite sprite = model.stillMaterial().sprite();
        int color = model.fluidTintSource() != null ? model.fluidTintSource().colorAsStack(fluid) : 0xFFFFFFFF;
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite,
                this.leftPos + rect.x(), top, rect.width(), filled, color);
    }

    protected static void showItemTooltip(GuiGraphicsExtractor graphics, Font font,
                                          List<Component> lines, ItemStack item, int mouseX, int mouseY) {
        graphics.setTooltipForNextFrame(font, lines, item.getTooltipImage(), item, mouseX, mouseY,
                item.get(DataComponents.TOOLTIP_STYLE), true);
    }

    protected void renderTooltips(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (this.config.isOpen()) {
            if (!this.config.contains(this.leftPos, this.topPos, mouseX, mouseY)) {
                this.renderHoveredSlotTooltip(graphics, mouseX, mouseY);
            }
            return;
        }
        if (this.upgradeConfig.isOpen()) {
            for (int i = 0; i < 6; i++) {
                Slot slot = this.menu.slots.get(this.menu.getUpgradeSlotIndex() + i);
                int sx = this.upgradeConfig.getSlotScreenX(this.leftPos, i);
                int sy = this.upgradeConfig.getSlotScreenY(this.topPos, i);
                if (mouseX >= sx && mouseX < sx + 16 && mouseY >= sy && mouseY < sy + 16) {
                    if (slot.hasItem()) {
                        showItemTooltip(graphics, this.font, this.getTooltipFromContainerItem(slot.getItem()),
                                slot.getItem(), mouseX, mouseY);
                    }
                    return;
                }
            }
            if (!this.upgradeConfig.contains(this.leftPos, this.topPos, mouseX, mouseY)) {
                this.renderHoveredSlotTooltip(graphics, mouseX, mouseY);
            }
            return;
        }
        if (this.configButton.isHovered()) {
            graphics.setComponentTooltipForNextFrame(this.font,
                    List.of(Component.translatable("gui.elementum_valence.config.window")), mouseX, mouseY);
            return;
        }
        if (this.upgradeConfigButton.isHovered()) {
            graphics.setComponentTooltipForNextFrame(this.font,
                    List.of(Component.translatable("gui.elementum_valence.config.upgrade")), mouseX, mouseY);
            return;
        }
        if (this.hoveredSlot != null) {
            return;
        }
        int x = mouseX - this.leftPos;
        int y = mouseY - this.topPos;

        Rect energyRect = this.energyBar();
        if (energyRect != null && x >= energyRect.x() && x < energyRect.x() + energyRect.width()
                && y >= energyRect.y() && y < energyRect.y() + energyRect.height()) {
            graphics.setComponentTooltipForNextFrame(this.font, List.of(
                            Component.translatable("gui.elementum_valence.energy",
                                    AmountFormat.format(this.menu.getEnergy()), AmountFormat.format(this.menu.getMaxEnergy()))),
                    mouseX, mouseY);
            return;
        }

        Rect fluidRect = this.fluidBar();
        if (fluidRect != null && this.menu.supports(IOType.FLUID)
                && x >= fluidRect.x() && x < fluidRect.x() + fluidRect.width()
                && y >= fluidRect.y() && y < fluidRect.y() + fluidRect.height()) {
            FluidStack fluid = this.menu.getFluidStack();
            List<Component> lines = new ArrayList<>();
            if (!fluid.isEmpty()) {
                lines.add(fluid.getHoverName());
            }
            lines.add(Component.translatable("gui.elementum_valence.fluid",
                    fluid.getAmount(), this.menu.getFluidCapacity()));
            graphics.setComponentTooltipForNextFrame(this.font, lines, mouseX, mouseY);
        }
    }

    private void renderHoveredSlotTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        for (Slot slot : this.menu.slots) {
            if (slot.index >= this.menu.getUpgradeSlotIndex()
                    && slot.index < this.menu.getUpgradeSlotIndex() + 6) {
                continue;
            }
            if (!slot.hasItem()) {
                continue;
            }
            int sx = this.leftPos + slot.x;
            int sy = this.topPos + slot.y;
            if (mouseX >= sx && mouseX < sx + 18 && mouseY >= sy && mouseY < sy + 18) {
                showItemTooltip(graphics, this.font, this.getTooltipFromContainerItem(slot.getItem()),
                        slot.getItem(), mouseX, mouseY);
                return;
            }
        }
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractTooltip(graphics, mouseX, mouseY);
        if (this.config.isOpen() || this.upgradeConfig.isOpen()) {
            graphics.nextStratum();
            this.renderWindowOverlays(graphics, mouseX, mouseY);
            this.extractCarriedItem(graphics, mouseX, mouseY);
        }
    }

    public boolean isConfigOpen() {
        return this.config.isOpen();
    }

    public boolean isUpgradeOpen() {
        return this.upgradeConfig.isOpen();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (this.config.isOpen() || this.upgradeConfig.isOpen()) {
            if (this.config.mouseClicked(this.menu, event.x(), event.y(), event.button(), this.leftPos, this.topPos)) {
                return true;
            }
            if (this.upgradeConfig.mouseClicked(this.menu, event.x(), event.y(), event.button(), this.leftPos, this.topPos)) {
                return true;
            }
            if (this.upgradeConfig.isOpen()) {
                for (int i = 0; i < 6; i++) {
                    int sx = this.upgradeConfig.getSlotScreenX(this.leftPos, i);
                    int sy = this.upgradeConfig.getSlotScreenY(this.topPos, i);
                    if (event.x() >= sx && event.x() < sx + 16 && event.y() >= sy && event.y() < sy + 16) {
                        Slot slot = this.menu.slots.get(this.menu.getUpgradeSlotIndex() + i);
                        this.upgradeClickSlot = slot;
                        this.slotClicked(slot, slot.index,
                                event.button() == InputConstants.MOUSE_BUTTON_RIGHT ? 1 : 0,
                                event.hasShiftDown()
                                        ? ContainerInput.QUICK_MOVE
                                        : ContainerInput.PICKUP);
                        return true;
                    }
                }
            }
            if (this.config.contains(this.leftPos, this.topPos, event.x(), event.y())) {
                return true;
            }
            if (this.upgradeConfig.contains(this.leftPos, this.topPos, event.x(), event.y())) {
                return true;
            }
            return super.mouseClicked(event, doubleClick);
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (this.config.mouseDragged(event.x(), event.y(), event.button(), dragX, dragY, this.leftPos, this.topPos)) {
            return true;
        }
        if (this.upgradeConfig.mouseDragged(event.x(), event.y(), event.button(), dragX, dragY, this.leftPos, this.topPos)) {
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (this.upgradeClickSlot != null) {
            this.upgradeClickSlot = null;
            return true;
        }
        if (this.config.mouseReleased(event.x(), event.y(), event.button())) {
            return true;
        }
        if (this.upgradeConfig.mouseReleased(event.x(), event.y(), event.button())) {
            return true;
        }
        if ((this.config.isOpen() && this.config.contains(this.leftPos, this.topPos, event.x(), event.y()))
                || (this.upgradeConfig.isOpen() && this.upgradeConfig.contains(this.leftPos, this.topPos, event.x(), event.y()))) {
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (this.config.keyPressed(event.isEscape(), this.menu)) {
            return true;
        }
        if (this.upgradeConfig.keyPressed(event.isEscape(), this.menu)) {
            return true;
        }
        return super.keyPressed(event);
    }
}
