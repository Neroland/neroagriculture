package za.co.neroland.neroagriculture.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import za.co.neroland.neroagriculture.kitchen.ClientCounterPayee;
import za.co.neroland.neroagriculture.kitchen.ServingCounterBlockEntity;
import za.co.neroland.neroagriculture.kitchen.ServingCounterMenu;

/** The Serving Counter, as its owner sees it (stock, price, till) or as a customer does (what a dish costs). */
final class ServingCounterScreen extends KitchenScreen<ServingCounterMenu> {
    private static final int X = 70;
    /** The strip above the panel that says who gets the money, for an owner with a choice. */
    private static final int PAYEE_HEIGHT = 17;
    private static final int[] BUTTON_WIDTHS = {26, 22, 16};

    ServingCounterScreen(ServingCounterMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 180);
    }

    @Override protected void draw(GuiGraphicsExtractor g, int x, int y, int mouseX, int mouseY) {
        Component price = menu.price() == 0 || !menu.credits() && !menu.manages()
                ? Component.translatable("screen.neroagriculture.counter.free")
                : Component.translatable("screen.neroagriculture.counter.price", menu.price());
        g.text(font, price, x + X, y + 22, KitchenLook.TEXT, false);
        if (!menu.manages()) {
            int line = y + 36;
            for (var part : font.split(Component.translatable("screen.neroagriculture.counter.buy"), 98)) {
                g.text(font, part, x + X, line, KitchenLook.MUTED, false);
                line += 10;
            }
            return;
        }
        payee(g, x, y, mouseX, mouseY);
        for (int i = 0; i < ServingCounterMenu.PRICE_STEPS.length; i++) {
            int step = ServingCounterMenu.PRICE_STEPS[i];
            KitchenLook.button(g, font, x + buttonX(i), y + buttonY(i), BUTTON_WIDTHS[size(i)], 11,
                    step > 0 ? "+" + step : Integer.toString(step), over(i, mouseX, mouseY));
        }
        g.text(font, Component.translatable("screen.neroagriculture.counter.till"), x + X, y + 64, KitchenLook.MUTED, false);
        hover.add(x + X, y + 59, x + 169, y + 77,
                lines -> lines.add(Component.translatable("screen.neroagriculture.counter.till.tip")));
        g.text(font, Component.translatable("screen.neroagriculture.counter.sold", menu.sold()), x + 116, y + 87,
                KitchenLook.MUTED, false);
        if (!menu.credits()) {
            hover.add(x + X, y + 20, x + 169, y + 32,
                    lines -> lines.add(Component.translatable("screen.neroagriculture.counter.no_credits")));
        }
    }

    private void payee(GuiGraphicsExtractor g, int x, int y, int mouseX, int mouseY) {
        String company = ClientCounterPayee.company(menu.containerId);
        if (company == null) return;
        int top = y - PAYEE_HEIGHT - 2;
        g.fill(x - 1, top - 1, x + imageWidth + 1, y - 1, KitchenLook.EDGE);
        g.fill(x, top, x + imageWidth, y - 2, KitchenLook.HULL);
        Component label = Component.translatable("screen.neroagriculture.counter.paid_to");
        g.text(font, label, x + 8, top + 4, KitchenLook.MUTED, false);
        int left = 12 + font.width(label);
        String name = company.isEmpty() ? Component.translatable("screen.neroagriculture.counter.paid_to.you").getString() : company;
        KitchenLook.button(g, font, x + left, top + 2, imageWidth - left - 6, 13,
                KitchenLook.fit(font, name, imageWidth - left - 12), overPayee(mouseX, mouseY));
        hover.add(x, top, x + imageWidth, y - 2,
                lines -> lines.add(Component.translatable("screen.neroagriculture.counter.paid_to.tip")));
    }

    private boolean overPayee(double mouseX, double mouseY) {
        return ClientCounterPayee.company(menu.containerId) != null
                && KitchenLook.inside(mouseX, mouseY, leftPos, topPos - PAYEE_HEIGHT - 2, imageWidth, PAYEE_HEIGHT);
    }

    /** The largest steps sit outside: -100 -10 -1 in the first row, +1 +10 +100 below. */
    private static int size(int button) { return button < 3 ? button : 5 - button; }
    private static int buttonX(int button) {
        int x = X;
        for (int i = 0; i < size(button); i++) x += BUTTON_WIDTHS[i] + 2;
        return x;
    }
    private static int buttonY(int button) { return button < 3 ? 46 : 33; }

    private boolean over(int button, double mouseX, double mouseY) {
        return KitchenLook.inside(mouseX, mouseY, leftPos + buttonX(button), topPos + buttonY(button),
                BUTTON_WIDTHS[size(button)], 11);
    }

    @Override protected boolean click(double mouseX, double mouseY) {
        if (menu.manages()) {
            if (overPayee(mouseX, mouseY)) {
                press(ServingCounterMenu.PAYEE);
                return true;
            }
            for (int i = 0; i < ServingCounterMenu.PRICE_STEPS.length; i++) {
                if (over(i, mouseX, mouseY)) {
                    press(i);
                    return true;
                }
            }
            return false;
        }
        for (int slot = 0; slot < ServingCounterBlockEntity.DISHES; slot++) {
            var dish = menu.slots.get(slot);
            if (dish.hasItem() && KitchenLook.inside(mouseX, mouseY, leftPos + dish.x, topPos + dish.y, 16, 16)) {
                press(ServingCounterMenu.BUY + slot);
                return true;
            }
        }
        return false;
    }
}
