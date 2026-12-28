package za.co.neroland.neroagriculture.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import za.co.neroland.neroagriculture.kitchen.KitchenMenu;

/** The frame, slots and mouse handling the kitchen's screens share. */
abstract class KitchenScreen<M extends KitchenMenu> extends AbstractContainerScreen<M> {
    protected final GaugeTooltips.Hover hover = new GaugeTooltips.Hover();
    /** Where the inventory's own slots begin, for the label above them. */
    private final int inventoryTop;

    protected KitchenScreen(M menu, Inventory inventory, Component title, int width, int height) {
        //? if >=26.1 {
        super(menu, inventory, title, width, height);
        //?} else {
        /*super(menu, inventory, title);
        this.imageWidth = width;
        this.imageHeight = height;
        *///?}
        titleLabelX = 8;
        inventoryLabelX = 8;
        inventoryTop = height - 82;
        inventoryLabelY = inventoryTop - 11;
    }

    /** Draws what is special about this screen; {@code x} and {@code y} are its top left corner. */
    protected abstract void draw(GuiGraphicsExtractor g, int x, int y, int mouseX, int mouseY);

    /** A click at a place on the screen; true when it was used. */
    protected boolean click(double mouseX, double mouseY) { return false; }

    protected void press(int button) {
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, button);
        }
    }

    private void frame(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        hover.clear();
        KitchenLook.panel(g, leftPos, topPos, imageWidth, imageHeight);
        g.fill(leftPos + 7, topPos + inventoryTop - 14, leftPos + 169, topPos + inventoryTop - 13, KitchenLook.DIVIDER);
        for (Slot slot : menu.slots) {
            if (!slot.isActive()) continue;
            int x = leftPos + slot.x;
            int y = topPos + slot.y;
            g.fill(x - 1, y - 1, x + 17, y + 17, KitchenLook.WELL_EDGE);
            g.fill(x, y, x + 16, y + 16, KitchenLook.WELL);
        }
        draw(g, leftPos, topPos, mouseX, mouseY);
    }

    //? if <26.1 {
    /*@Override protected void renderBg(GuiGraphicsExtractor g, float partialTick, int mouseX, int mouseY) {
        frame(g, mouseX, mouseY);
    }

    @Override public void render(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        hover.emit(g, font, mouseX, mouseY, hoveredSlot, width);
        this.renderTooltip(g, mouseX, mouseY);
    }

    *///?}
    //? if >=26.4 {
    @Override public void extractContents(GuiGraphicsExtractor g) {
        frame(g, g.mouseX(), g.mouseY());
        super.extractContents(g);
        net.minecraft.client.gui.components.inventory.SlotWidget widget = getHoveredSlot();
        hover.emit(g, font, g.mouseX(), g.mouseY(), widget == null ? null : widget.slot(), width);
    }
    //?} else if >=26.1 {
    /*@Override public void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        frame(g, mouseX, mouseY);
        super.extractContents(g, mouseX, mouseY, partialTick);
        hover.emit(g, font, mouseX, mouseY, hoveredSlot, width);
    }
    *///?}

    //? if >=26.4 {
    @Override protected void extractLabels(GuiGraphicsExtractor g) {
    //?} else {
    /*@Override protected void extractLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) {
    *///?}
        g.text(font, title, titleLabelX, titleLabelY, KitchenLook.TEXT, false);
        g.text(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, KitchenLook.MUTED, false);
    }

    //? if >=1.21.9 {
    @Override public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        return click(event.x(), event.y()) || super.mouseClicked(event, doubleClick);
    }
    //?} else {
    /*@Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return click(mouseX, mouseY) || super.mouseClicked(mouseX, mouseY, button);
    }
    *///?}
}
