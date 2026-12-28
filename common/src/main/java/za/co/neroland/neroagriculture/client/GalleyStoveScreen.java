package za.co.neroland.neroagriculture.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import za.co.neroland.neroagriculture.kitchen.ClientMealCatalog;
import za.co.neroland.neroagriculture.kitchen.CookbookItem;
import za.co.neroland.neroagriculture.kitchen.GalleyStoveBlockEntity;
import za.co.neroland.neroagriculture.kitchen.GalleyStoveMenu;
import za.co.neroland.neroagriculture.kitchen.KnownMeals;
import za.co.neroland.neroagriculture.kitchen.MealDefinition;
import za.co.neroland.neroagriculture.kitchen.MealIngredient;
import za.co.neroland.neroagriculture.menu.GaugeData;

/** The Galley Stove: ingredients on the left, the finished dish in the middle, the Cookbook's dishes on the right. */
final class GalleyStoveScreen extends KitchenScreen<GalleyStoveMenu> {
    private static final int LIST_X = 180;
    private static final int LIST_Y = 34;
    private static final int LIST_WIDTH = 100;

    private final DishList list = new DishList(10);
    private final GaugeMath.RateWindow energyWindow = new GaugeMath.RateWindow();
    /** The dish behind each line of the list, by its place among all dishes; -1 lets the stove decide. */
    private List<Integer> dishes = List.of();

    GalleyStoveScreen(GalleyStoveMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 288, 180);
    }

    @Override protected void draw(GuiGraphicsExtractor g, int x, int y, int mouseX, int mouseY) {
        energyWindow.sample(GaugeTooltips.gameTick(), menu.energyStored());
        Gauges.bar(g, font, x + 8, y + 19, x + 168, Component.translatable("screen.neroagriculture.kitchen.energy").getString(),
                menu.energy(), GaugeData.SCALE, Gauges.ENERGY);
        hover.add(x + 8, y + 19, x + 168, y + 29, lines -> GaugeTooltips.energy(lines, menu.energyStored(),
                menu.energyCapacity(), energyWindow.perTick()));
        hint(x + 73, y + 51, "wrap");
        hint(x + 151, y + 51, "book");

        g.fill(x + 70, y + 41, x + 110, y + 45, KitchenLook.TROUGH);
        g.fill(x + 70, y + 41, x + 70 + 40 * menu.progress() / GaugeData.SCALE, y + 45, KitchenLook.ACCENT);

        int status = menu.status();
        MealDefinition cooking = dish(menu.cooking());
        Component line = status == GalleyStoveBlockEntity.STATUS_COOKING && cooking != null
                ? Component.translatable("screen.neroagriculture.stove.cooking", CookbookItem.dishName(cooking.id()))
                : Component.translatable("screen.neroagriculture.stove.status." + statusKey(status));
        g.text(font, Component.literal(KitchenLook.fit(font, line.getString(), 158)), x + 8, y + 73,
                status == GalleyStoveBlockEntity.STATUS_COOKING ? KitchenLook.GOOD
                        : status == GalleyStoveBlockEntity.STATUS_IDLE ? KitchenLook.MUTED : KitchenLook.WARN, false);
        hover.add(x + 8, y + 72, x + 168, y + 82, lines -> {
            lines.add(line);
            lines.add(Component.translatable("screen.neroagriculture.stove.counters", menu.counters()));
        });
        drawList(g, x, y, mouseX, mouseY);
    }

    private void hint(int x, int y, String key) {
        hover.add(x, y, x + 18, y + 18,
                lines -> lines.add(Component.translatable("screen.neroagriculture.stove.slot." + key)));
    }

    private void drawList(GuiGraphicsExtractor g, int x, int y, int mouseX, int mouseY) {
        KnownMeals known = menu.known();
        List<Integer> shown = new ArrayList<>();
        List<DishList.Row> rows = new ArrayList<>();
        shown.add(-1);
        rows.add(new DishList.Row(Component.translatable("screen.neroagriculture.stove.any").getString(), true));
        List<MealDefinition> all = ClientMealCatalog.meals();
        for (int i = 0; i < all.size(); i++) {
            if (!known.knows(all.get(i).id())) continue;
            shown.add(i);
            rows.add(new DishList.Row(CookbookItem.dishName(all.get(i).id()).getString(), true));
        }
        dishes = shown;
        g.text(font, Component.translatable("screen.neroagriculture.stove.dishes"), x + LIST_X, y + 21, KitchenLook.MUTED, false);
        list.draw(g, font, x + LIST_X, y + LIST_Y, LIST_WIDTH, rows, shown.indexOf(menu.picked()), mouseX, mouseY);
        int row = list.row(mouseX, mouseY);
        if (row >= 0) {
            hover.add(x + LIST_X, y + LIST_Y, x + LIST_X + LIST_WIDTH, y + imageHeight, lines -> describe(lines, dish(shown.get(row))));
        }
    }

    private static void describe(List<Component> lines, MealDefinition meal) {
        if (meal == null) {
            lines.add(Component.translatable("screen.neroagriculture.stove.any.tip"));
            return;
        }
        lines.add(CookbookItem.dishName(meal.id()));
        for (MealIngredient line : meal.ingredients()) {
            lines.add(Component.translatable("screen.neroagriculture.cookbook.line", line.count(), KitchenLook.name(line)));
        }
        lines.add(Component.translatable("screen.neroagriculture.cookbook.serves", meal.serves()));
    }

    private static MealDefinition dish(int index) {
        List<MealDefinition> all = ClientMealCatalog.meals();
        return index < 0 || index >= all.size() ? null : all.get(index);
    }

    private static String statusKey(int status) {
        return switch (status) {
            case GalleyStoveBlockEntity.STATUS_COOKING -> "cooking";
            case GalleyStoveBlockEntity.STATUS_NO_POWER -> "no_power";
            case GalleyStoveBlockEntity.STATUS_OUTPUT_FULL -> "output_full";
            case GalleyStoveBlockEntity.STATUS_MISSING -> "missing";
            case GalleyStoveBlockEntity.STATUS_NO_WRAPS -> "no_wraps";
            case GalleyStoveBlockEntity.STATUS_NO_DISH -> "no_dish";
            default -> "idle";
        };
    }

    @Override protected boolean click(double mouseX, double mouseY) {
        int row = list.row(mouseX, mouseY);
        if (row < 0 || row >= dishes.size()) return false;
        press(dishes.get(row) + 1);
        return true;
    }

    @Override public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return list.scrolled(mouseX, mouseY, scrollY) || super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }
}
