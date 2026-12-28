package za.co.neroland.neroagriculture.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import za.co.neroland.neroagriculture.menu.ConverterStatus;
import za.co.neroland.neroagriculture.menu.ProcessorMenu;

/**
 * Texture-free screen shared by the Bioreactor, Biofuel Converter and Fertiliser Processor —
 * input slot(s) → progress arrow → output, with an energy gauge. The two converters also show their
 * output tank and, beside the inventory label, why they are idle.
 */
public final class ProcessorScreen extends AbstractContainerScreen<ProcessorMenu> {
    private static final int HULL = 0xFFE6ECF0;
    private static final int HULL_HI = 0xFFF3F7FA;
    private static final int EDGE = 0xFF59656F;
    private static final int DIVIDER = 0xFFB4C0C8;
    private static final int WELL = 0xFF9AA6AE;
    private static final int WELL_EDGE = 0xFF3A444C;
    private static final int TROUGH = 0xFF2A343C;
    private static final int PROGRESS = 0xFF78C860;
    private static final int ACCENT = 0xFF78C860;
    private static final int TEXT = 0xFF1E2C34;
    private static final int MUTED = 0xFF5E707C;
    private static final int WARN = 0xFFB0522E;
    private static final int BIOFUEL = 0xFFC9A23A;

    // Gauge hover tooltips: areas registered as the bars draw, rates measured from the synced values
    // over the last ~20 client ticks (no packet needed).
    private final GaugeTooltips.Hover hover = new GaugeTooltips.Hover();
    private final GaugeMath.RateWindow energyWindow = new GaugeMath.RateWindow();
    private final GaugeMath.RateWindow progressWindow = new GaugeMath.RateWindow(300);
    private final GaugeMath.RateWindow tankWindow = new GaugeMath.RateWindow();

    public ProcessorScreen(ProcessorMenu menu, Inventory inventory, Component title) {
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
        hover.emit(g, font, mouseX, mouseY, hoveredSlot, width);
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
        int permille = menu.maxProgress() <= 0 ? 0 : menu.progress() * 1000 / menu.maxProgress();
        if (permille > 0) progressWindow.sample(tick, permille); else progressWindow.reset();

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

        // labelled energy gauge (synced as a fraction of the live capacity — see menu.GaugeData)
        Gauges.bar(g, font, x + 8, y + 18, x + 168, "Energy", menu.energy(),
                za.co.neroland.neroagriculture.menu.GaugeData.SCALE, Gauges.ENERGY);
        hover.add(x + 8, y + 18, x + 168, y + 28, lines -> GaugeTooltips.energy(lines, menu.energyStored(), menu.energyCapacity(),
                energyWindow.perTick()));

        // progress arrow between inputs and output
        g.fill(x + 88, y + 37, x + 112, y + 39, TROUGH);
        int progressWidth = menu.maxProgress() <= 0 ? 0 : Math.min(24, menu.progress() * 24 / menu.maxProgress());
        if (progressWidth > 0) g.fill(x + 88, y + 37, x + 88 + progressWidth, y + 39, PROGRESS);
        hover.add(x + 88, y + 34, x + 112, y + 42, lines -> GaugeTooltips.progress(lines, GaugeTooltips.progressTitle(), permille > 0, permille,
                progressWindow.perTick(), null));

        if (menu.fluidKind() != ConverterStatus.FLUID_NONE) {
            // Converters: the output tank takes the bottom bar (the arrow above already shows progress),
            // so a player can see the fluid being made and whether it is leaving.
            tankWindow.sample(tick, menu.fluidStored());
            Component name = tankName();
            String label = name.getString() + " " + menu.fluidStored() + "/" + menu.fluidCapacity() + " mB";
            Gauges.bar(g, font, x + 8, y + 56, x + 168, label, menu.fluid(),
                    za.co.neroland.neroagriculture.menu.GaugeData.SCALE,
                    menu.fluidKind() == ConverterStatus.FLUID_BIOFUEL ? BIOFUEL : Gauges.NUTRIENT);
            hover.add(x + 8, y + 56, x + 168, y + 66, lines -> GaugeTooltips.tank(lines, name, menu.fluidStored(),
                    menu.fluidCapacity(), tankWindow.perTick()));
        } else {
            // labelled work bar under the machine row
            Gauges.bar(g, font, x + 8, y + 56, x + 168, "Progress", menu.progress(),
                    Math.max(1, menu.maxProgress()), Gauges.PROGRESS);
            hover.add(x + 8, y + 56, x + 168, y + 66, lines -> GaugeTooltips.progress(lines, GaugeTooltips.progressTitle(), permille > 0, permille,
                    progressWindow.perTick(), null));
        }

        //? if >=26.4 {
        super.extractContents(g);
        net.minecraft.client.gui.components.inventory.SlotWidget hoveredWidget = getHoveredSlot();
        hover.emit(g, font, mouseX, mouseY, hoveredWidget == null ? null : hoveredWidget.slot(), width);
        //?} else if >=26.1 {
        /*super.extractContents(g, mouseX, mouseY, partialTick);
        hover.emit(g, font, mouseX, mouseY, hoveredSlot, width);
        *///?}
    }

    //? if >=26.4 {
    @Override protected void extractLabels(GuiGraphicsExtractor g) {
    //?} else {
    /*@Override protected void extractLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) {
    *///?}
        g.text(font, title, titleLabelX, titleLabelY, TEXT, false);
        g.text(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, MUTED, false);
        if (menu.fluidKind() != ConverterStatus.FLUID_NONE) {
            Component status = Component.translatable(statusKey(menu.status()));
            int color = menu.status() == ConverterStatus.STATUS_RUNNING ? ACCENT : WARN;
            g.text(font, status, imageWidth - 8 - font.width(status), inventoryLabelY, color, false);
        }
    }

    private Component tankName() {
        return Component.translatable(menu.fluidKind() == ConverterStatus.FLUID_BIOFUEL
                ? "screen.neroagriculture.tank.biofuel" : "screen.neroagriculture.tank.nutrient");
    }

    static String statusKey(int status) {
        String name = switch (status) {
            case ConverterStatus.STATUS_NO_INPUT -> "no_input";
            case ConverterStatus.STATUS_TANK_FULL -> "tank_full";
            case ConverterStatus.STATUS_WASTE_FULL -> "waste_full";
            case ConverterStatus.STATUS_NO_POWER -> "no_power";
            case ConverterStatus.STATUS_WRONG_FLUID -> "wrong_fluid";
            default -> "running";
        };
        return "screen.neroagriculture.converter." + name;
    }
}
