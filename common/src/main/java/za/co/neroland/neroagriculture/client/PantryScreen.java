package za.co.neroland.neroagriculture.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import za.co.neroland.neroagriculture.kitchen.PantryMenu;

final class PantryScreen extends KitchenScreen<PantryMenu> {
    PantryScreen(PantryMenu menu, Inventory inventory, Component title) { super(menu, inventory, title, 176, 174); }

    @Override protected void draw(GuiGraphicsExtractor g, int x, int y, int mouseX, int mouseY) { }
}
