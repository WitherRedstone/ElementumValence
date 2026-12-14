package com.chinaex123.elementum_valence.client.machine;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.client.menu.MachineConfigMenu;
import com.chinaex123.elementum_valence.common.util.machine.IOMode;
import com.chinaex123.elementum_valence.common.util.machine.IOType;
import com.chinaex123.elementum_valence.common.network.SetMachineConfigPagePayload;
import com.chinaex123.elementum_valence.common.network.SetMachineIOModePayload;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import java.util.EnumMap;


public class MachineConfigScreen extends AbstractContainerScreen<MachineConfigMenu> {
    private static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger();
    private static final Identifier UPGRADE_GUI = ElementumValence.id("textures/gui/slot/upgrade_gui.png");

    private static final int WIDTH = 156;
    private static final int HEIGHT = 135;
    private static final int TITLE_HEIGHT = 14;
    private static final int TAB_SIZE = 14;
    private static final int TAB_X = 3;
    private static final int TAB_Y = 16;

    private static final int BUTTON_SIZE = 22;

    private static final int PAGE_ITEM = 0;
    private static final int PAGE_ENERGY = 1;
    private static final int PAGE_FLUID = 2;
    private static final int PAGE_GAS = 3;
    private static final int PAGE_UPGRADE = 4;

    private static final int BG_COLOR = 0xFFC6C6C6;
    private static final int BORDER_COLOR = 0xFF555555;
    private static final int TITLE_COLOR = 0xFF3F3F3F;
    private static final int TAB_COLOR = 0xFF8B8B8B;
    private static final int TAB_HOVER_COLOR = 0xFFA0A0A0;
    private static final int TAB_SELECTED_COLOR = 0xFF6E6E6E;
    private static final int TEXT_COLOR = 0xFF303030;
    private static final int TEXT_LIGHT = 0xFFFFFFFF;

    private static final int[][] DIRECTION_BUTTON = {
            {67, 46},
            {67, 90},
            {67, 68},
            {44, 90},
            {44, 68},
            {90, 68}
    };

    private int page = PAGE_ITEM;
    private final EnumMap<IOType, EnumMap<Direction, IOMode>> localModes = new EnumMap<>(IOType.class);
    private boolean dragging;
    private double dragOffsetX;
    private double dragOffsetY;

    public MachineConfigScreen(MachineConfigMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, WIDTH, HEIGHT);
    }

    @Override
    protected void init() {
        super.init();
        this.localModes.clear();
        for (IOType type : IOType.values()) {
            EnumMap<Direction, IOMode> modes = new EnumMap<>(Direction.class);
            for (Direction direction : Direction.values()) {
                modes.put(direction, this.menu.getMode(type, direction));
            }
            this.localModes.put(type, modes);
        }
        this.titleLabelX = -1000;
        this.titleLabelY = -1000;
        this.inventoryLabelX = -1000;
        this.inventoryLabelY = -1000;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        this.extractWindow(graphics);
    }

    private void extractWindow(GuiGraphicsExtractor graphics) {
        int x = this.leftPos;
        int y = this.topPos;
        graphics.fill(x, y, x + WIDTH, y + HEIGHT, BG_COLOR);
        graphics.fill(x, y, x + WIDTH, y + 1, BORDER_COLOR);
        graphics.fill(x, y + HEIGHT - 1, x + WIDTH, y + HEIGHT, BORDER_COLOR);
        graphics.fill(x, y, x + 1, y + HEIGHT, BORDER_COLOR);
        graphics.fill(x + WIDTH - 1, y, x + WIDTH, y + HEIGHT, BORDER_COLOR);
        graphics.fill(x + 1, y + 1, x + WIDTH - 1, y + TITLE_HEIGHT, 0xFF9C9C9C);
        graphics.fill(x + 1, y + TITLE_HEIGHT - 1, x + WIDTH - 1, y + TITLE_HEIGHT, BORDER_COLOR);
    }

    @Override
    public void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        if (this.page == PAGE_UPGRADE) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, UPGRADE_GUI,
                    this.leftPos + 24, this.topPos + 16, 0.0F, 0.0F, 28, 82, 28, 82);
        }
        super.extractContents(graphics, mouseX, mouseY, partialTick);

        int x = mouseX - this.leftPos;
        int y = mouseY - this.topPos;

        Component pageTitle = switch (this.page) {
            case PAGE_ENERGY -> Component.translatable("gui.elementum_valence.io_type.energy");
            case PAGE_FLUID -> Component.translatable("gui.elementum_valence.io_type.fluid");
            case PAGE_GAS -> Component.translatable("gui.elementum_valence.io_type.gas");
            case PAGE_UPGRADE -> Component.translatable("gui.elementum_valence.config.upgrade");
            default -> Component.translatable("gui.elementum_valence.io_type.item");
        };
        graphics.text(this.font, pageTitle,
                this.leftPos + (WIDTH - this.font.width(pageTitle)) / 2,
                this.topPos + 3, TITLE_COLOR, false);

        for (int i = 0; i <= PAGE_UPGRADE; i++) {
            boolean selected = this.page == i;
            int tx = TAB_X;
            int ty = TAB_Y + i * TAB_SIZE;
            boolean hovered = this.inRect(x, y, tx, ty, TAB_SIZE, TAB_SIZE);
            graphics.fill(this.leftPos + tx, this.topPos + ty,
                    this.leftPos + tx + TAB_SIZE, this.topPos + ty + TAB_SIZE,
                    selected ? TAB_SELECTED_COLOR : (hovered ? TAB_HOVER_COLOR : TAB_COLOR));
            graphics.text(this.font, tabLabel(i), this.leftPos + tx + 3, this.topPos + ty + 3,
                    TEXT_LIGHT, false);
        }
        int closeY = TAB_Y + 5 * TAB_SIZE;
        boolean closeHovered = this.inRect(x, y, TAB_X, closeY, TAB_SIZE, TAB_SIZE);
        graphics.fill(this.leftPos + TAB_X, this.topPos + closeY,
                this.leftPos + TAB_X + TAB_SIZE, this.topPos + closeY + TAB_SIZE,
                closeHovered ? TAB_HOVER_COLOR : TAB_COLOR);
        graphics.text(this.font, Component.literal("X"), this.leftPos + TAB_X + 4,
                this.topPos + closeY + 3, TEXT_LIGHT, false);

        if (this.page == PAGE_UPGRADE) {
            graphics.text(this.font, Component.translatable("gui.elementum_valence.config.upgrade.hint"),
                    this.leftPos + 58, this.topPos + 20, TEXT_COLOR, false);
        } else {
            this.renderDirectionButtons(graphics, x, y);
        }
    }

    private void renderDirectionButtons(GuiGraphicsExtractor graphics, int x, int y) {
        for (int i = 0; i < 6; i++) {
            int bx = DIRECTION_BUTTON[i][0];
            int by = DIRECTION_BUTTON[i][1];
            IOMode mode = this.localModes.get(this.selectedType()).get(directionAt(i));
            boolean hovered = this.inRect(x, y, bx, by, BUTTON_SIZE, BUTTON_SIZE);
            int accent = modeColor(mode);
            int color = hovered ? brighten(darken(accent)) : darken(accent);
            graphics.fill(this.leftPos + bx, this.topPos + by,
                    this.leftPos + bx + BUTTON_SIZE, this.topPos + by + BUTTON_SIZE, color);
            graphics.fill(this.leftPos + bx, this.topPos + by,
                    this.leftPos + bx + BUTTON_SIZE, this.topPos + by + 2, accent);
        }
    }

    private Direction directionAt(int index) {
        Direction front = this.menu.getFacing();
        return switch (index) {
            case 0 -> Direction.UP;
            case 1 -> Direction.DOWN;
            case 2 -> front;
            case 3 -> front.getOpposite();
            case 4 -> front.getCounterClockWise();
            default -> front.getClockWise();
        };
    }

    private static int darken(int argb) {
        int r = (argb >> 16 & 0xFF) / 2;
        int g = (argb >> 8 & 0xFF) / 2;
        int b = (argb & 0xFF) / 2;
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    private static int brighten(int argb) {
        int r = Math.min(255, ((argb >> 16) & 0xFF) + 30);
        int g = Math.min(255, ((argb >> 8) & 0xFF) + 30);
        int b = Math.min(255, (argb & 0xFF) + 30);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    private IOType selectedType() {
        return switch (this.page) {
            case PAGE_ENERGY -> IOType.ENERGY;
            case PAGE_FLUID -> IOType.FLUID;
            case PAGE_GAS -> IOType.GAS;
            default -> IOType.ITEM;
        };
    }

    private Component tabLabel(int page) {
        return switch (page) {
            case PAGE_ENERGY -> Component.translatable("gui.elementum_valence.config.energy");
            case PAGE_FLUID -> Component.translatable("gui.elementum_valence.config.fluid");
            case PAGE_GAS -> Component.translatable("gui.elementum_valence.config.gas");
            case PAGE_UPGRADE -> Component.translatable("gui.elementum_valence.config.upgrade");
            default -> Component.translatable("gui.elementum_valence.config.item");
        };
    }

    private int modeColor(IOMode mode) {
        if (this.selectedType() == IOType.ENERGY && mode != IOMode.NONE) {
            return 0xFF55C855;
        }
        return switch (mode) {
            case NONE -> 0xFF8A8A8A;
            case INPUT -> 0xFFE04040;
            case OUTPUT -> 0xFF4060E0;
            case BOTH -> 0xFFE0A030;
        };
    }

    private boolean inRect(int x, int y, int bx, int by, int width, int height) {
        return x >= bx && x < bx + width && y >= by && y < by + height;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        LOGGER.info("[cfg-click] button={} x={} y={} left={} top={} page={}",
                event.button(), event.x(), event.y(), this.leftPos, this.topPos, this.page);
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT || event.button() == InputConstants.MOUSE_BUTTON_RIGHT || event.button() == InputConstants.MOUSE_BUTTON_MIDDLE) {
            int x = (int) event.x() - this.leftPos;
            int y = (int) event.y() - this.topPos;

            if (y >= 0 && y < TITLE_HEIGHT && x >= 0 && x < WIDTH) {
                this.dragging = true;
                this.dragOffsetX = event.x() - this.leftPos;
                this.dragOffsetY = event.y() - this.topPos;
                return true;
            }
            int closeY = TAB_Y + 5 * TAB_SIZE;
            if (this.inRect(x, y, TAB_X, closeY, TAB_SIZE, TAB_SIZE)) {
                this.onClose();
                return true;
            }
            for (int i = 0; i <= PAGE_UPGRADE; i++) {
                if (this.inRect(x, y, TAB_X, TAB_Y + i * TAB_SIZE, TAB_SIZE, TAB_SIZE)) {
                    this.page = i;
                    this.menu.setPage(i);
                    ClientPacketDistributor.sendToServer(new SetMachineConfigPagePayload(this.menu.getBlockPos(), i));
                    return true;
                }
            }
            if (this.page != PAGE_UPGRADE) {
                IOType type = this.selectedType();
                for (int i = 0; i < 6; i++) {
                    int bx = DIRECTION_BUTTON[i][0];
                    int by = DIRECTION_BUTTON[i][1];
                    if (this.inRect(x, y, bx, by, BUTTON_SIZE, BUTTON_SIZE)) {
                        Direction direction = this.directionAt(i);
                        IOMode next = this.localModes.get(type).get(direction).cycle();
                        this.localModes.get(type).put(direction, next);
                        ClientPacketDistributor.sendToServer(new SetMachineIOModePayload(
                                this.menu.getBlockPos(), type.ordinal(),
                                direction.ordinal(), next.ordinal()));
                        return true;
                    }
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (this.dragging) {
            this.leftPos = (int) (event.x() - this.dragOffsetX);
            this.topPos = (int) (event.y() - this.dragOffsetY);
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        this.dragging = false;
        return super.mouseReleased(event);
    }
}
