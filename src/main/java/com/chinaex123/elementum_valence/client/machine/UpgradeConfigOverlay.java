package com.chinaex123.elementum_valence.client.machine;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.client.menu.MaterialAlloyForgeMenu;
import com.chinaex123.elementum_valence.network.SetMachineConfigPagePayload;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

public class UpgradeConfigOverlay {
    private static final Identifier TEXTURE = ElementumValence.id("textures/gui/config/upgrade_gui.png");
    private static final Identifier CLOSE_NORMAL = ElementumValence.id("textures/gui/slot/close_button.png");
    private static final Identifier CLOSE_HOVERED = ElementumValence.id("textures/gui/slot/close_button_hovered.png");

    public static final int WINDOW_WIDTH = 80;
    public static final int WINDOW_HEIGHT = 62;

    public static final int SLOT_X = 14;
    public static final int SLOT_Y = 14;
    public static final int SLOT_SIZE = 16;
    public static final int SLOT_STEP = 18;
    private static final int SLOT_COLUMNS = 3;

    private static final int CLOSE_SIZE = 12;
    private static final int CLOSE_X = WINDOW_WIDTH - 14;
    private static final int CLOSE_Y = 3;

    private boolean open;
    private boolean dragging;
    private int dragOffsetX;
    private int dragOffsetY;
    private int windowX = 10;
    private int windowY = 8;

    public boolean isOpen() {
        return this.open;
    }

    public void open(MaterialAlloyForgeMenu menu) {
        this.open = true;
        this.dragging = false;
        this.windowX = 10;
        this.windowY = 8;
        this.sendPage(menu, 4);
    }

    public void close(MaterialAlloyForgeMenu menu) {
        if (!this.open) {
            return;
        }
        this.open = false;
        this.sendPage(menu, -1);
    }

    private void sendPage(MaterialAlloyForgeMenu menu, int page) {
        ClientPacketDistributor.sendToServer(new SetMachineConfigPagePayload(menu.getBlockPos(), page));
    }

    public int getSlotScreenX(int leftPos, int index) {
        return leftPos + this.windowX + SLOT_X + (index % SLOT_COLUMNS) * SLOT_STEP;
    }

    public boolean contains(int leftPos, int topPos, double mouseX, double mouseY) {
        if (!this.open) {
            return false;
        }
        int x = leftPos + this.windowX;
        int y = Math.max(0, topPos + this.windowY);
        return mouseX >= x && mouseX < x + WINDOW_WIDTH && mouseY >= y && mouseY < y + WINDOW_HEIGHT;
    }

    public int getSlotScreenY(int topPos, int index) {
        return Math.max(0, topPos + this.windowY) + SLOT_Y + (index / SLOT_COLUMNS) * SLOT_STEP;
    }

    public void render(GuiGraphicsExtractor graphics, int leftPos, int topPos, int mouseX, int mouseY) {
        if (!this.open) {
            return;
        }
        int x = leftPos + this.windowX;
        int y = Math.max(0, topPos + this.windowY);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0.0F, 0.0F,
                WINDOW_WIDTH, WINDOW_HEIGHT, WINDOW_WIDTH, WINDOW_HEIGHT);
        this.renderCloseButton(graphics, x, y, mouseX, mouseY);
    }

    private void renderCloseButton(GuiGraphicsExtractor graphics, int x, int y, int mouseX, int mouseY) {
        int closeX = x + CLOSE_X;
        int closeY = y + CLOSE_Y;
        boolean hovered = mouseX >= closeX && mouseX < closeX + CLOSE_SIZE
                && mouseY >= closeY && mouseY < closeY + CLOSE_SIZE;
        graphics.blit(RenderPipelines.GUI_TEXTURED, hovered ? CLOSE_HOVERED : CLOSE_NORMAL,
                closeX, closeY, 0.0F, 0.0F, CLOSE_SIZE, CLOSE_SIZE, CLOSE_SIZE, CLOSE_SIZE);
    }

    public boolean mouseClicked(MaterialAlloyForgeMenu menu, double mouseX, double mouseY, int button,
                                int leftPos, int topPos) {
        if (!this.open) {
            return false;
        }
        int x = leftPos + this.windowX;
        int y = Math.max(0, topPos + this.windowY);
        int mx = (int) mouseX;
        int my = (int) mouseY;
        if (mx < x || mx >= x + WINDOW_WIDTH || my < y || my >= y + WINDOW_HEIGHT) {
            return false;
        }
        if (mx >= x + CLOSE_X && mx < x + CLOSE_X + CLOSE_SIZE
                && my >= y + CLOSE_Y && my < y + CLOSE_Y + CLOSE_SIZE) {
            this.close(menu);
            return true;
        }
        if (my < y + 10) {
            this.dragging = true;
            this.dragOffsetX = mx - x;
            this.dragOffsetY = my - y;
            return true;
        }
        return false;
    }

    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY, int leftPos, int topPos) {
        if (!this.open || !this.dragging) {
            return false;
        }
        this.windowX = (int) mouseX - leftPos - this.dragOffsetX;
        this.windowY = (int) mouseY - topPos - this.dragOffsetY;
        return true;
    }

    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (!this.open || !this.dragging) {
            return false;
        }
        this.dragging = false;
        return true;
    }

    public boolean keyPressed(boolean escape, MaterialAlloyForgeMenu menu) {
        if (!this.open) {
            return false;
        }
        if (escape) {
            this.close(menu);
            return true;
        }
        return false;
    }
}
