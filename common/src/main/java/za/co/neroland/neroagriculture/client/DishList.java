package za.co.neroland.neroagriculture.client;

import java.util.List;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** A list of dishes that scrolls with the mouse wheel. */
final class DishList {
    static final int ROW_HEIGHT = 13;

    /** One line: what it says and whether it can be read clearly. */
    record Row(String text, boolean known) { }

    private final int rows;
    private int x;
    private int y;
    private int width;
    private int first;
    private int size;

    DishList(int rows) { this.rows = rows; }

    void draw(GuiGraphicsExtractor g, Font font, int x, int y, int width, List<Row> lines, int picked, int mouseX, int mouseY) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.size = lines.size();
        this.first = Math.max(0, Math.min(first, size - rows));
        int bar = size > rows ? 5 : 0;
        for (int i = 0; i < rows && first + i < size; i++) {
            Row line = lines.get(first + i);
            int top = y + i * ROW_HEIGHT;
            boolean hovered = row(mouseX, mouseY) == first + i;
            g.fill(x, top, x + width - bar, top + ROW_HEIGHT - 1, first + i == picked ? KitchenLook.ROW_PICKED
                    : hovered ? KitchenLook.ROW_HOVER : KitchenLook.ROW);
            g.text(font, net.minecraft.network.chat.Component.literal(KitchenLook.fit(font, line.text(), width - bar - 6)),
                    x + 3, top + 2, line.known() ? KitchenLook.TEXT : KitchenLook.MUTED, false);
        }
        if (bar > 0) {
            int height = rows * ROW_HEIGHT - 1;
            int thumb = Math.max(8, height * rows / size);
            int at = y + (height - thumb) * first / (size - rows);
            g.fill(x + width - 4, y, x + width, y + height, KitchenLook.DIVIDER);
            g.fill(x + width - 4, at, x + width, at + thumb, KitchenLook.EDGE);
        }
    }

    /** The line under the mouse, or -1. */
    int row(double mouseX, double mouseY) {
        if (!KitchenLook.inside(mouseX, mouseY, x, y, width - (size > rows ? 5 : 0), rows * ROW_HEIGHT)) return -1;
        int row = first + (int) (mouseY - y) / ROW_HEIGHT;
        return row < size ? row : -1;
    }

    boolean scrolled(double mouseX, double mouseY, double amount) {
        if (!KitchenLook.inside(mouseX, mouseY, x, y, width, rows * ROW_HEIGHT)) return false;
        first = Math.max(0, Math.min(first - (int) Math.signum(amount), size - rows));
        return true;
    }
}
