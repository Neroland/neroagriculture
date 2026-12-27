package za.co.neroland.neroagriculture.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import za.co.neroland.neroagriculture.menu.AreaMachineMenu;
import za.co.neroland.nerolandcore.client.UpgradeSlotTooltip;

/**
 * Texture-free screen for the Planter / Harvester / Fertiliser Applicator (all one block entity): a 3x3
 * seed/output grid, three upgrade slots, an energy gauge, and a readout of the current mode and working
 * range — replacing the chat status line.
 */
public final class AreaMachineScreen extends AbstractContainerScreen<AreaMachineMenu> {
    private static final int HULL = 0xFFE6ECF0;
    private static final int HULL_HI = 0xFFF3F7FA;
    private static final int EDGE = 0xFF59656F;
    private static final int DIVIDER = 0xFFB4C0C8;
    private static final int WELL = 0xFF9AA6AE;
    private static final int WELL_EDGE = 0xFF3A444C;
    private static final int TROUGH = 0xFF2A343C;
    private static final int ACCENT = 0xFF78C860;
    private static final int TEXT = 0xFF1E2C34;
    private static final int MUTED = 0xFF5E707C;

    private static final String[] MODES = {"Planting", "Harvesting", "Applying"};

    @org.jetbrains.annotations.Nullable private net.minecraft.core.BlockPos machinePos;

    // Gauge hover tooltips: areas registered as the bars draw, rates measured from the synced values
    // over the last ~20 client ticks (no packet needed).
    private final GaugeTooltips.Hover hover = new GaugeTooltips.Hover();
    private final GaugeMath.RateWindow energyWindow = new GaugeMath.RateWindow();

    public AreaMachineScreen(AreaMachineMenu menu, Inventory inventory, Component title) {
        //? if >=26.1 {
        super(menu, inventory, title, 176, 166);
        //?} else {
        /*super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
        *///?}
        titleLabelX = 8;
        inventoryLabelX = 8;
    }

    //? if <26.1 {
    /*// Before 26.1 the panel is the container background (renderBg); render() then draws the slots, labels
    // and tooltip on top, which 26.x does inside extractContents.
    @Override protected void renderBg(GuiGraphicsExtractor g, float partialTick, int mouseX, int mouseY) {
        extractContents(g, mouseX, mouseY, partialTick);
    }

    @Override public void render(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        if (!UpgradeSlotTooltip.show(g, font, upgradeHintSlot(), mouseX, mouseY)) {
            hover.emit(g, font, mouseX, mouseY, hoveredSlot, width);
        }
        this.renderTooltip(g, mouseX, mouseY);
    }

    *///?}
    //? if >=26.4 {
    @Override
    public void extractContents(GuiGraphicsExtractor g) {
        int mouseX = g.mouseX();
        int mouseY = g.mouseY();
        float partialTick = g.partialTicks();
    //?} else if >=26.1 {
    /*@Override
    public void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
    *///?} else {
    /*public void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
    *///?}
        int x = leftPos;
        int y = topPos;
        int w = imageWidth;
        int h = imageHeight;
        long tick = GaugeTooltips.gameTick();
        hover.clear();
        energyWindow.sample(tick, menu.energyStored());

        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, EDGE);
        g.fill(x, y, x + w, y + h, HULL);
        g.fill(x, y, x + w, y + 17, HULL_HI);
        g.fill(x + 7, y + 15, x + w - 7, y + 16, ACCENT);
        g.fill(x + 7, y + 16, x + w - 7, y + 17, DIVIDER);
        g.fill(x + 7, y + 71, x + w - 7, y + 72, DIVIDER);

        for (Slot slot : menu.slots) {
            if (slot.x < 0 || slot.y < 0) continue;
            int sx = x + slot.x;
            int sy = y + slot.y;
            g.fill(sx - 1, sy - 1, sx + 17, sy + 17, WELL_EDGE);
            g.fill(sx, sy, sx + 16, sy + 16, WELL);
        }

        // Middle band (between the 3x3 grid at x26..78 and the upgrade column at x152): mode, range,
        // "Show area" pill and energy — each on its own line so nothing overlaps.
        int mode = menu.mode();
        String modeName = mode >= 0 && mode < MODES.length ? MODES[mode] : "Idle";
        g.text(font, Component.literal(modeName), x + 84, y + 19, MUTED, false);
        g.text(font, Component.literal(menu.range() + "x" + menu.range() + " area"), x + 84, y + 30, MUTED, false);

        // "Show area" toggle pill — outlines the working radius in-world with hologram particles.
        int pillColor = menu.showArea() ? ACCENT : MUTED;
        g.fill(x + 84, y + 41, x + 148, y + 54, TROUGH);
        g.fill(x + 84, y + 41, x + 148, y + 42, pillColor);
        Component label = Component.translatable(menu.showArea()
                ? "screen.neroagriculture.area.hide" : "screen.neroagriculture.area.show");
        g.text(font, label, x + 116 - font.width(label) / 2, y + 45, pillColor, false);

        // Energy is synced as a fraction of the live capacity (see menu.GaugeData).
        Gauges.bar(g, font, x + 84, y + 58, x + 148, "Energy", menu.energy(),
                za.co.neroland.neroagriculture.menu.GaugeData.SCALE, Gauges.ENERGY);
        hover.add(x + 84, y + 58, x + 148, y + 68, lines -> GaugeTooltips.energy(lines, menu.energyStored(), menu.energyCapacity(),
                energyWindow.perTick()));

        //? if >=26.4 {
        super.extractContents(g);
        if (!UpgradeSlotTooltip.show(g, font, upgradeHintSlot(), mouseX, mouseY)) {
            hover.emit(g, font, mouseX, mouseY, upgradeHintSlot(), width);
        }
        //?} else if >=26.1 {
        /*super.extractContents(g, mouseX, mouseY, partialTick);
        if (!UpgradeSlotTooltip.show(g, font, upgradeHintSlot(), mouseX, mouseY)) {
            hover.emit(g, font, mouseX, mouseY, hoveredSlot, width);
        }
        *///?}
    }

    //? if >=1.21.9 {
    @Override public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
    //?} else {
    /*@Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
        net.minecraft.client.input.MouseButtonEvent event = new net.minecraft.client.input.MouseButtonEvent(mouseX, mouseY, button);
    *///?}
        if (event.x() >= leftPos + 84 && event.x() < leftPos + 148
                && event.y() >= topPos + 41 && event.y() < topPos + 54) {
            if (machinePos == null) {
                machinePos = za.co.neroland.neroagriculture.network.ClientMachineMenuPositions.poll(menu.containerId);
            }
            if (machinePos != null) {
                za.co.neroland.neroagriculture.platform.Services.NETWORK.sendToServer(
                        new za.co.neroland.neroagriculture.network.MachineActionPayload(machinePos.asLong(), 1, 0));
            }
            return true;
        }
        //? if >=1.21.9 {
        return super.mouseClicked(event, doubleClick);
        //?} else {
        /*return super.mouseClicked(mouseX, mouseY, button);
        *///?}
    }

    //? if >=26.4 {
    @Override protected void extractLabels(GuiGraphicsExtractor g) {
    //?} else {
    /*@Override protected void extractLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) {
    *///?}
        g.text(font, title, titleLabelX, titleLabelY, TEXT, false);
        g.text(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, MUTED, false);
    }

    /** The slot under the mouse, for the upgrade slot hint (26.4 keeps it behind a slot widget). */
    private Slot upgradeHintSlot() {
        //? if >=26.4 {
        net.minecraft.client.gui.components.inventory.SlotWidget widget = getHoveredSlot();
        return widget == null ? null : widget.slot();
        //?} else {
        /*return this.hoveredSlot;
        *///?}
    }
}
