package za.co.neroland.neroagriculture.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import za.co.neroland.neroagriculture.content.SpeciesVariant;
import za.co.neroland.neroagriculture.food.BuiltinFoods;
import za.co.neroland.neroagriculture.food.FoodDefinition;
import za.co.neroland.neroagriculture.kitchen.MealIngredient;
import za.co.neroland.neroagriculture.registry.ModDataComponents;
import za.co.neroland.neroagriculture.registry.ModItems;

/** Colours and small drawings the kitchen's screens share. */
final class KitchenLook {
    static final int HULL = 0xFFE6ECF0;
    static final int HULL_HI = 0xFFF3F7FA;
    static final int EDGE = 0xFF59656F;
    static final int DIVIDER = 0xFFB4C0C8;
    static final int WELL = 0xFF9AA6AE;
    static final int WELL_EDGE = 0xFF3A444C;
    static final int TROUGH = 0xFF2A343C;
    static final int ACCENT = 0xFFE08A3C;
    static final int TEXT = 0xFF1E2C34;
    static final int MUTED = 0xFF5E707C;
    static final int WARN = 0xFFB0522E;
    static final int GOOD = 0xFF2F7D3A;
    static final int ROW = 0xFFD6DFE5;
    static final int ROW_HOVER = 0xFFC3D0D8;
    static final int ROW_PICKED = 0xFFF6D3AE;

    private KitchenLook() { }

    static void panel(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, EDGE);
        g.fill(x, y, x + w, y + h, HULL);
        g.fill(x, y, x + w, y + 17, HULL_HI);
        g.fill(x + 7, y + 15, x + w - 7, y + 16, ACCENT);
    }

    static void button(GuiGraphicsExtractor g, Font font, int x, int y, int w, int h, String text, boolean hovered) {
        g.fill(x, y, x + w, y + h, EDGE);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, hovered ? ROW_HOVER : ROW);
        g.text(font, Component.literal(text), x + (w - font.width(text)) / 2, y + (h - 8) / 2, TEXT, false);
    }

    static boolean inside(double mouseX, double mouseY, int x, int y, int w, int h) {
        return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
    }

    static void item(GuiGraphicsExtractor g, ItemStack stack, int x, int y) {
        //? if >=26.1 {
        g.item(stack, x, y);
        //?} else {
        /*g.renderItem(stack, x, y);
        *///?}
    }

    /** The text, cut with an ellipsis where it would run over {@code width}. */
    static String fit(Font font, String text, int width) {
        if (font.width(text) <= width) return text;
        return font.plainSubstrByWidth(text, Math.max(0, width - font.width("..."))) + "...";
    }

    /** What stands for an ingredient on screen; a tag shows each of its items in turn. */
    static ItemStack stack(MealIngredient line) {
        return switch (line.kind()) {
            case SPECIES -> {
                boolean alien = BuiltinFoods.definitions().stream()
                        .anyMatch(food -> food.id().equals(line.id()) && food.kind() == FoodDefinition.Kind.ALIEN);
                ItemStack stack = new ItemStack(alien ? ModItems.ALIEN_PRODUCE.get() : ModItems.ENGINEERED_FOOD.get());
                ModDataComponents.SPECIES_VARIANT.set(stack, SpeciesVariant.of(line.id()));
                yield stack;
            }
            case ITEM -> new ItemStack(BuiltInRegistries.ITEM.getValue(line.id()));
            case TAG -> {
                List<Item> items = new ArrayList<>();
                BuiltInRegistries.ITEM.getTagOrEmpty(TagKey.create(Registries.ITEM, line.id()))
                        .forEach(holder -> items.add(holder.value()));
                yield items.isEmpty() ? ItemStack.EMPTY
                        : new ItemStack(items.get((int) (GaugeTooltips.gameTick() / 30 % items.size())));
            }
        };
    }

    static Component name(MealIngredient line) {
        ItemStack stack = stack(line);
        return stack.isEmpty() ? Component.literal(line.id().toString()) : stack.getHoverName();
    }
}
