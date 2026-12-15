package com.chinaex123.elementum_valence.api.machine;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.common.network.SetMachineConfigPagePayload;
import com.chinaex123.elementum_valence.common.network.SetMachineIOModePayload;
import com.chinaex123.elementum_valence.common.network.ToggleAutoEjectPayload;
import com.chinaex123.elementum_valence.common.network.ToggleAutoPullPayload;
import com.chinaex123.elementum_valence.common.util.machine.IOMode;
import com.chinaex123.elementum_valence.common.util.machine.IOType;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import java.util.List;

/**
 * 机器配置窗口
 * <p>
 * 显示机器支持的 IO 类型页签、六面 IO 模式按钮与自动输出开关。
 */
public class MachineConfigOverlay {
    private static final Identifier GUI_TEXTURE = ElementumValence.id("textures/gui/config/config_gui.png");
    private static final Identifier TAB_TEXTURE = ElementumValence.id("textures/gui/config/config_tab.png");
    private static final Identifier TAB_SELECTED_TEXTURE = ElementumValence.id("textures/gui/config/config_tab_hovered.png");
    private static final Identifier MODE_BUTTON_TEXTURE = ElementumValence.id("textures/gui/config/mode_button.png");
    private static final Identifier MODE_BUTTON_INPUT_TEXTURE = ElementumValence.id("textures/gui/config/mode_button_input.png");
    private static final Identifier MODE_BUTTON_OUTPUT_TEXTURE = ElementumValence.id("textures/gui/config/mode_button_output.png");
    private static final Identifier MODE_BUTTON_BOTH_TEXTURE = ElementumValence.id("textures/gui/config/mode_button_double_sided.png");
    private static final Identifier MODE_BUTTON_NO_CLICKING_TEXTURE = ElementumValence.id("textures/gui/config/mode_button_no_clicking.png");
    private static final Identifier CLOSE_NORMAL = ElementumValence.id("textures/gui/slot/close_button.png");
    private static final Identifier CLOSE_HOVERED = ElementumValence.id("textures/gui/slot/close_button_hovered.png");
    private static final Identifier POPUP_NORMAL = ElementumValence.id("textures/gui/slot/auto_eject.png");
    private static final Identifier POPUP_HOVERED = ElementumValence.id("textures/gui/slot/auto_eject_hovered.png");
    private static final Identifier PULL_NORMAL = ElementumValence.id("textures/gui/slot/auto_pull.png");
    private static final Identifier PULL_HOVERED = ElementumValence.id("textures/gui/slot/auto_pull_hovered.png");

    private static final int WINDOW_WIDTH = 156;
    private static final int WINDOW_HEIGHT = 135;
    private static final int GUI_WIDTH = 176;
    private static final int TITLE_HEIGHT = 18;
    private static final int TAB_SIZE = 22;
    private static final int TAB_X = 8;
    private static final int BUTTON_SIZE = 22;
    private static final int BUTTON_OFFSET_X = 0;
    private static final int BUTTON_OFFSET_Y = -5;

    private static final int CLOSE_SIZE = 12;
    private static final int CLOSE_X = 5;
    private static final int CLOSE_Y = 5;

    private static final int POPUP_SIZE = 12;
    private static final int POPUP_X = CLOSE_X + 14;
    private static final int POPUP_Y = CLOSE_Y;
    private static final int PULL_X = POPUP_X + POPUP_SIZE + 2;

    private static final int[][] DIRECTION_BUTTON = {
            {67, 46},
            {67, 90},
            {67, 68},
            {44, 90},
            {44, 68},
            {90, 68}
    };
    private static final int TEXT_DARK = 0xFF303030;
    private static final int TEXT_LIGHT = 0xFFFFFFFF;

    private boolean open;
    private boolean dragging;
    private int dragOffsetX;
    private int dragOffsetY;
    private int windowX = 10;
    private int windowY = 8;
    private int page;
    private IOType selectedType = IOType.ENERGY;

    public boolean isOpen() {
        return this.open;
    }

    public boolean contains(int leftPos, int topPos, double mouseX, double mouseY) {
        if (!this.open) {
            return false;
        }
        int x = leftPos + this.windowX;
        int y = Math.max(0, topPos + this.windowY);
        return mouseX >= x && mouseX < x + WINDOW_WIDTH && mouseY >= y && mouseY < y + WINDOW_HEIGHT;
    }

    public void open(AbstractMachineMenu menu) {
        this.open = true;
        this.dragging = false;
        this.page = 0;
        this.selectedType = menu.getSupportedTypes().getFirst();
        this.windowX = (GUI_WIDTH - WINDOW_WIDTH) / 2;
        this.windowY = 8;
        this.sendPage(menu, 0);
    }

    public void close(AbstractMachineMenu menu) {
        this.open = false;
        this.dragging = false;
        this.sendPage(menu, -1);
    }

    private void sendPage(AbstractMachineMenu menu, int page) {
        ClientPacketDistributor.sendToServer(new SetMachineConfigPagePayload(menu.getBlockPos(), page));
    }

    public void render(GuiGraphicsExtractor graphics, AbstractMachineMenu menu, int leftPos, int topPos,
                       int mouseX, int mouseY) {
        if (!this.open) {
            return;
        }
        int x = leftPos + this.windowX;
        int y = Math.max(0, topPos + this.windowY);

        graphics.blit(RenderPipelines.GUI_TEXTURED, GUI_TEXTURE, x, y, 0.0F, 0.0F,
                WINDOW_WIDTH, WINDOW_HEIGHT, WINDOW_WIDTH, WINDOW_HEIGHT);

        Component title = Component.translatable("gui.elementum_valence.config.title");
        int titleX = x + (WINDOW_WIDTH - Minecraft.getInstance().font.width(title)) / 2;
        graphics.text(Minecraft.getInstance().font, title, titleX, y + 6, TEXT_DARK, false);

        this.renderTabs(graphics, menu, x, y, mouseX, mouseY);
        this.renderCloseButton(graphics, x, y, mouseX, mouseY);
        this.renderPopupButton(graphics, menu, x, y, mouseX, mouseY);
        this.renderDirectionButtons(graphics, menu, x, y, mouseX, mouseY);
    }

    private void renderTabs(GuiGraphicsExtractor graphics, AbstractMachineMenu menu, int x, int y, int mouseX, int mouseY) {
        List<IOType> types = menu.getSupportedTypes();
        for (int i = 0; i < types.size(); i++) {
            int tabY = y + TITLE_HEIGHT + 4 + i * (TAB_SIZE + 2);
            boolean selected = this.page == i;
            Identifier texture = selected ? TAB_SELECTED_TEXTURE : TAB_TEXTURE;
            graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x + TAB_X, tabY, 0.0F, 0.0F, TAB_SIZE, TAB_SIZE, TAB_SIZE, TAB_SIZE);
            Component label = this.tabLabel(types.get(i));
            int labelX = x + TAB_X + (TAB_SIZE - Minecraft.getInstance().font.width(label)) / 2;
            int labelY = tabY + (TAB_SIZE - Minecraft.getInstance().font.lineHeight) / 2 + 1;
            graphics.text(Minecraft.getInstance().font, label, labelX, labelY, TEXT_LIGHT, false);
            if (this.inRect(mouseX, mouseY, x + TAB_X, tabY, TAB_SIZE, TAB_SIZE)) {
                graphics.setComponentTooltipForNextFrame(Minecraft.getInstance().font, List.of(label), mouseX, mouseY);
            }
        }
    }

    private void renderCloseButton(GuiGraphicsExtractor graphics, int x, int y, int mouseX, int mouseY) {
        int closeX = x + CLOSE_X;
        int closeY = y + CLOSE_Y;
        boolean hovered = this.inRect(mouseX, mouseY, closeX, closeY, CLOSE_SIZE, CLOSE_SIZE);
        graphics.blit(RenderPipelines.GUI_TEXTURED, hovered ? CLOSE_HOVERED : CLOSE_NORMAL,
                closeX, closeY, 0.0F, 0.0F, CLOSE_SIZE, CLOSE_SIZE, CLOSE_SIZE, CLOSE_SIZE);
    }

    private void renderPopupButton(GuiGraphicsExtractor graphics, AbstractMachineMenu menu, int x, int y,
                                   int mouseX, int mouseY) {
        int popupX = x + POPUP_X;
        int popupY = y + POPUP_Y;
        boolean hovered = this.inRect(mouseX, mouseY, popupX, popupY, POPUP_SIZE, POPUP_SIZE);
        boolean active = menu.getAutoEject();
        graphics.blit(RenderPipelines.GUI_TEXTURED, hovered || active ? POPUP_HOVERED : POPUP_NORMAL,
                popupX, popupY, 0.0F, 0.0F, POPUP_SIZE, POPUP_SIZE, POPUP_SIZE, POPUP_SIZE);
        if (hovered) {
            Component label = Component.translatable(active
                    ? "gui.elementum_valence.config.auto_eject.on"
                    : "gui.elementum_valence.config.auto_eject.off");
            graphics.setComponentTooltipForNextFrame(Minecraft.getInstance().font, List.of(label), mouseX, mouseY);
        }
        this.renderPullButton(graphics, menu, x, y, mouseX, mouseY);
    }

    private void renderPullButton(GuiGraphicsExtractor graphics, AbstractMachineMenu menu, int x, int y,
                                  int mouseX, int mouseY) {
        int pullX = x + PULL_X;
        int pullY = y + POPUP_Y;
        boolean hovered = this.inRect(mouseX, mouseY, pullX, pullY, POPUP_SIZE, POPUP_SIZE);
        boolean active = menu.getAutoPull();
        graphics.blit(RenderPipelines.GUI_TEXTURED, hovered || active ? PULL_HOVERED : PULL_NORMAL,
                pullX, pullY, 0.0F, 0.0F, POPUP_SIZE, POPUP_SIZE, POPUP_SIZE, POPUP_SIZE);
        if (hovered) {
            Component label = Component.translatable(active
                    ? "gui.elementum_valence.config.auto_pull.on"
                    : "gui.elementum_valence.config.auto_pull.off");
            graphics.setComponentTooltipForNextFrame(Minecraft.getInstance().font, List.of(label), mouseX, mouseY);
        }
    }

    private void renderDirectionButtons(GuiGraphicsExtractor graphics, AbstractMachineMenu menu, int x, int y,
                                        int mouseX, int mouseY) {
        for (int i = 0; i < 6; i++) {
            int bx = DIRECTION_BUTTON[i][0];
            int by = DIRECTION_BUTTON[i][1];
            Direction direction = this.directionAt(menu, i);
            IOMode mode = menu.getMode(this.selectedType, direction);
            boolean hovered = this.inRect(mouseX, mouseY, x + bx + BUTTON_OFFSET_X, y + by + BUTTON_OFFSET_Y, BUTTON_SIZE, BUTTON_SIZE);
            boolean locked = menu.isModeLocked(this.selectedType, direction);
            Identifier texture = locked && mode == IOMode.NONE ? MODE_BUTTON_NO_CLICKING_TEXTURE : switch (mode) {
                case NONE -> MODE_BUTTON_TEXTURE;
                case INPUT -> MODE_BUTTON_INPUT_TEXTURE;
                case OUTPUT -> MODE_BUTTON_OUTPUT_TEXTURE;
                case BOTH -> MODE_BUTTON_BOTH_TEXTURE;
            };
            graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x + bx + BUTTON_OFFSET_X, y + by + BUTTON_OFFSET_Y, 0.0F, 0.0F,
                    BUTTON_SIZE, BUTTON_SIZE, BUTTON_SIZE, BUTTON_SIZE);
            if (hovered) {
                graphics.fill(x + bx + BUTTON_OFFSET_X, y + by + BUTTON_OFFSET_Y,
                        x + bx + BUTTON_OFFSET_X + BUTTON_SIZE, y + by + BUTTON_OFFSET_Y + BUTTON_SIZE, 0x30FFFFFF);
            }
            if (hovered) {
                Component dirName = this.directionLabel(i);
                Component modeName = Component.translatable(
                        "gui.elementum_valence.io_mode." + mode.name().toLowerCase());
                graphics.setComponentTooltipForNextFrame(Minecraft.getInstance().font,
                        List.of(dirName, modeName), mouseX, mouseY);
            }
        }
    }

    private Direction directionAt(AbstractMachineMenu menu, int index) {
        Direction front = menu.getFacing();
        if (!front.getAxis().isHorizontal()) {
            front = Direction.NORTH;
        }
        return switch (index) {
            case 0 -> Direction.UP;
            case 1 -> Direction.DOWN;
            case 2 -> front;
            case 3 -> front.getOpposite();
            case 4 -> front.getClockWise();
            default -> front.getCounterClockWise();
        };
    }

    private Component directionLabel(int index) {
        return switch (index) {
            case 0 -> Component.translatable("gui.elementum_valence.direction.up");
            case 1 -> Component.translatable("gui.elementum_valence.direction.down");
            case 2 -> Component.translatable("gui.elementum_valence.direction.front");
            case 3 -> Component.translatable("gui.elementum_valence.direction.back");
            case 4 -> Component.translatable("gui.elementum_valence.direction.left");
            default -> Component.translatable("gui.elementum_valence.direction.right");
        };
    }

    private Component tabLabel(IOType type) {
        return switch (type) {
            case ITEM -> Component.translatable("gui.elementum_valence.config.item");
            case FLUID -> Component.translatable("gui.elementum_valence.config.fluid");
            case GAS -> Component.translatable("gui.elementum_valence.config.gas");
            case ENERGY -> Component.translatable("gui.elementum_valence.config.energy");
        };
    }

    public boolean mouseClicked(AbstractMachineMenu menu, double mouseX, double mouseY, int button,
                                int leftPos, int topPos) {
        if (!this.open) {
            return false;
        }
        int x = leftPos + this.windowX;
        int y = Math.max(0, topPos + this.windowY);
        int right = x + WINDOW_WIDTH;
        int bottom = y + WINDOW_HEIGHT;
        int mx = (int) mouseX;
        int my = (int) mouseY;

        if (mx < x || mx >= right || my < y || my >= bottom) {
            return false;
        }

        if (this.inRect(mx, my, x + CLOSE_X, y + CLOSE_Y, CLOSE_SIZE, CLOSE_SIZE)) {
            this.close(menu);
            return true;
        }

        if (this.inRect(mx, my, x + POPUP_X, y + POPUP_Y, POPUP_SIZE, POPUP_SIZE)) {
            ClientPacketDistributor.sendToServer(new ToggleAutoEjectPayload(menu.getBlockPos()));
            playClick();
            return true;
        }

        if (this.inRect(mx, my, x + PULL_X, y + POPUP_Y, POPUP_SIZE, POPUP_SIZE)) {
            ClientPacketDistributor.sendToServer(new ToggleAutoPullPayload(menu.getBlockPos()));
            playClick();
            return true;
        }

        if (my < y + TITLE_HEIGHT) {
            this.dragging = true;
            this.dragOffsetX = mx - x;
            this.dragOffsetY = my - y;
            return true;
        }

        List<IOType> types = menu.getSupportedTypes();
        for (int i = 0; i < types.size(); i++) {
            int tabY = y + TITLE_HEIGHT + 4 + i * (TAB_SIZE + 2);
            if (this.inRect(mx, my, x + TAB_X, tabY, TAB_SIZE, TAB_SIZE)) {
                this.page = i;
                this.selectedType = types.get(i);
                playClick();
                this.sendPage(menu, i);
                return true;
            }
        }

        for (int i = 0; i < 6; i++) {
            int bx = DIRECTION_BUTTON[i][0];
            int by = DIRECTION_BUTTON[i][1];
            if (this.inRect(mx, my, x + bx + BUTTON_OFFSET_X, y + by + BUTTON_OFFSET_Y, BUTTON_SIZE, BUTTON_SIZE)) {
                Direction direction = this.directionAt(menu, i);
                if (menu.isModeLocked(this.selectedType, direction)) {
                    return true;
                }
                if (button != InputConstants.MOUSE_BUTTON_LEFT && button != InputConstants.MOUSE_BUTTON_RIGHT) {
                    return true;
                }
                IOMode current = menu.getMode(this.selectedType, direction);
                IOMode next = button == InputConstants.MOUSE_BUTTON_RIGHT ? current.previous() : current.cycle();
                playClick();
                ClientPacketDistributor.sendToServer(new SetMachineIOModePayload(
                        menu.getBlockPos(), this.selectedType.ordinal(),
                        direction.ordinal(), next.ordinal()));
                return true;
            }
        }
        return true;
    }

    private static void playClick() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY,
                                int leftPos, int topPos) {
        if (!this.open || !this.dragging) {
            return false;
        }
        this.windowX = (int) mouseX - leftPos - this.dragOffsetX;
        this.windowX = Math.clamp(this.windowX, -WINDOW_WIDTH + 30, 120);
        this.windowY = (int) mouseY - topPos - this.dragOffsetY;
        this.windowY = Math.clamp(this.windowY, -WINDOW_HEIGHT, 120);
        return true;
    }

    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (!this.open || !this.dragging) {
            return false;
        }
        this.dragging = false;
        return true;
    }

    public boolean keyPressed(boolean escape, AbstractMachineMenu menu) {
        if (!this.open) {
            return false;
        }
        if (escape) {
            this.close(menu);
            return true;
        }
        return false;
    }

    private boolean inRect(int mx, int my, int x, int y, int width, int height) {
        return mx >= x && mx < x + width && my >= y && my < y + height;
    }
}
