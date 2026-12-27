package za.co.neroland.neroagriculture.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import za.co.neroland.neroagriculture.kitchen.ClientMealCatalog;
import za.co.neroland.neroagriculture.kitchen.CookbookItem;
import za.co.neroland.neroagriculture.kitchen.KitchenItems;
import za.co.neroland.neroagriculture.kitchen.KnownMeals;
import za.co.neroland.neroagriculture.kitchen.MealDefinition;
import za.co.neroland.neroagriculture.kitchen.MealItem;
import za.co.neroland.neroagriculture.kitchen.MealEffects;
import za.co.neroland.neroagriculture.kitchen.MealIngredient;

/** The Cookbook: every dish there is, with the recipe of those the book knows and a hint for the rest. */
final class CookbookScreen extends Screen {
    private static final int WIDTH = 272;
    private static final int HEIGHT = 186;
    private static final int PAGE_X = 126;

    private final KnownMeals known;
    private final DishList list = new DishList(12);
    private int picked;
    private int left;
    private int top;

    private CookbookScreen(KnownMeals known) {
        super(Component.translatable("item.neroagriculture.cookbook"));
        this.known = known;
    }

    static void open(ItemStack book) {
        //? if >=26.2 {
        Minecraft.getInstance().gui.setScreen(new CookbookScreen(CookbookItem.known(book)));
        //?} else {
        /*Minecraft.getInstance().setScreen(new CookbookScreen(CookbookItem.known(book)));
        *///?}
    }

    @Override protected void init() {
        left = (width - WIDTH) / 2;
        top = (height - HEIGHT) / 2;
    }

    @Override public boolean isPauseScreen() { return false; }

    private void draw(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        List<MealDefinition> all = ClientMealCatalog.meals();
        KitchenLook.panel(g, left, top, WIDTH, HEIGHT);
        g.text(font, title, left + 8, top + 5, KitchenLook.TEXT, false);
        long found = all.stream().filter(meal -> known.knows(meal.id())).count();
        Component count = Component.translatable("screen.neroagriculture.cookbook.found", found, all.size());
        g.text(font, count, left + WIDTH - 8 - font.width(count), top + 5, KitchenLook.MUTED, false);
        if (all.isEmpty()) return;
        picked = Math.min(picked, all.size() - 1);
        List<DishList.Row> rows = new ArrayList<>();
        for (MealDefinition meal : all) {
            boolean knows = known.knows(meal.id());
            rows.add(new DishList.Row(knows ? CookbookItem.dishName(meal.id()).getString()
                    : Component.translatable("screen.neroagriculture.cookbook.unknown").getString(), knows));
        }
        list.draw(g, font, left + 8, top + 22, PAGE_X - 14, rows, picked, mouseX, mouseY);
        page(g, all.get(picked), left + PAGE_X, top + 22);
    }

    private void page(GuiGraphicsExtractor g, MealDefinition meal, int x, int y) {
        int pageWidth = WIDTH - PAGE_X - 8;
        g.fill(x, y, x + pageWidth, y + 156, KitchenLook.HULL_HI);
        if (!known.knows(meal.id())) {
            text(g, Component.translatable("screen.neroagriculture.cookbook.unknown.title"), x + 5, y + 6, pageWidth - 10, KitchenLook.TEXT);
            text(g, Component.translatable(meal.hintKey()), x + 5, y + 22, pageWidth - 10, KitchenLook.MUTED);
            return;
        }
        ItemStack dish = KitchenItems.result(meal, false);
        KitchenLook.item(g, dish, x + 4, y + 4);
        int line = Math.max(y + 24, text(g, CookbookItem.dishName(meal.id()), x + 24, y + 8, pageWidth - 28, KitchenLook.TEXT));
        for (MealIngredient part : meal.ingredients()) {
            KitchenLook.item(g, KitchenLook.stack(part), x + 4, line);
            Component name = Component.translatable("screen.neroagriculture.cookbook.line", part.count(), KitchenLook.name(part));
            g.text(font, Component.literal(KitchenLook.fit(font, name.getString(), pageWidth - 28)), x + 24, line + 4,
                    KitchenLook.TEXT, false);
            line += 17;
        }
        line = text(g, Component.translatable("screen.neroagriculture.cookbook.serves", meal.serves()), x + 5, line + 3,
                pageWidth - 10, KitchenLook.MUTED);
        if (dish.getItem() instanceof MealItem item) {
            List<Component> effects = new ArrayList<>();
            MealEffects.describe(item.meal(), false, effects::add);
            for (Component effect : effects) line = text(g, effect, x + 5, line, pageWidth - 10, KitchenLook.GOOD);
        }
    }

    /** Draws wrapped text and returns where the next line goes. */
    private int text(GuiGraphicsExtractor g, Component text, int x, int y, int width, int colour) {
        for (var part : font.split(Component.literal(text.getString()), width)) {
            g.text(font, part, x, y, colour, false);
            y += 10;
        }
        return y;
    }

    private boolean click(double mouseX, double mouseY) {
        int row = list.row(mouseX, mouseY);
        if (row < 0) return false;
        picked = row;
        return true;
    }

    @Override public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return list.scrolled(mouseX, mouseY, scrollY) || super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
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

    // The world stays visible behind the book.
    //? if >=26.4 {
    @Override public void extractBackground(GuiGraphicsExtractor g) { }

    @Override public void extractRenderState(GuiGraphicsExtractor g) {
        draw(g, g.mouseX(), g.mouseY());
        super.extractRenderState(g);
    }
    //?} else if >=26.1 {
    /*@Override public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) { }

    @Override public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        draw(g, mouseX, mouseY);
        super.extractRenderState(g, mouseX, mouseY, partialTick);
    }
    *///?} else if >=1.20.2 {
    /*@Override public void renderBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) { }

    @Override public void render(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        draw(g, mouseX, mouseY);
        super.render(g, mouseX, mouseY, partialTick);
    }
    *///?} else {
    /*@Override public void render(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        draw(g, mouseX, mouseY);
        super.render(g, mouseX, mouseY, partialTick);
    }
    *///?}
}
