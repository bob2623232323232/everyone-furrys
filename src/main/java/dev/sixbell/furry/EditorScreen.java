package dev.sixbell.furry;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class EditorScreen extends Screen {
    private boolean editingTail = false;
    private int selected = 0;

    public EditorScreen() {
        super(Text.literal("Ears and tail"));
    }

    private Look look() {
        return FurryClient.mine;
    }

    private List<Look.Box> boxes() {
        return editingTail ? look().tailBoxes : look().earBoxes;
    }

    private String style() {
        return editingTail ? look().tail : look().ears;
    }

    private void button(String label, int x, int y, int w, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> {
            action.run();
            clearAndInit();
        }).dimensions(x, y, w, 20).build());
    }

    @Override
    protected void init() {
        Look look = look();
        int x = 10;
        button(editingTail ? "Editing: Tail" : "Editing: Ears", x, 25, 150, () -> {
            editingTail = !editingTail;
            selected = 0;
        });
        button("Style: " + style(), x, 49, 150, this::nextStyle);
        button("Main color", x, 73, 73, () -> look.main = nextColor(look.main));
        button("Inner color", x + 77, 73, 73, () -> look.accent = nextColor(look.accent));
        button("Size -", x, 97, 73, () -> resize(-.1f));
        button("Size +", x + 77, 97, 73, () -> resize(.1f));
        button("Wag: " + (look.wag ? "on" : "off"), x, 121, 150, () -> look.wag = !look.wag);
        button("Done", x, height - 28, 150, this::close);

        if (!style().equals("custom")) return;
        int right = width - 160;
        List<Look.Box> boxes = boxes();
        selected = Math.max(0, Math.min(selected, boxes.size() - 1));
        button("Add box", right, 25, 73, () -> {
            if (boxes.size() < Look.MAX_BOXES) {
                boxes.add(new Look.Box(editingTail ? -1 : 2, 0, 0, 2, 2, 2, false));
                selected = boxes.size() - 1;
            }
        });
        button("Delete box", right + 77, 25, 73, () -> {
            if (!boxes.isEmpty()) boxes.remove(selected);
        });
        if (boxes.isEmpty()) return;
        button("Box " + (selected + 1) + "/" + boxes.size(), right, 49, 73,
                () -> selected = (selected + 1) % boxes.size());
        Look.Box box = boxes.get(selected);
        button(box.accent ? "Inner color" : "Main color", right + 77, 49, 73, () -> box.accent = !box.accent);

        String[] names = {"Side", "Up", "Back", "Width", "Height", "Depth"};
        for (int i = 0; i < names.length; i++) {
            int field = i;
            int y = 73 + i * 22;
            button(names[i] + " -", right, y, 73, () -> nudge(box, field, -.5f));
            button(names[i] + " +", right + 77, y, 73, () -> nudge(box, field, .5f));
        }
    }

    private void nextStyle() {
        List<String> styles = Arrays.asList(Look.STYLES);
        String next = styles.get((styles.indexOf(style()) + 1) % styles.size());
        // Start a custom shape from the previous preset instead of from nothing.
        if (next.equals("custom") && boxes().isEmpty()) {
            List<Look.Box> start = new ArrayList<>();
            for (Look.Box b : editingTail ? look().tailShape() : look().ear()) {
                start.add(new Look.Box(b.x, b.y, b.z, b.w, b.h, b.d, b.accent));
            }
            boxes().addAll(start);
        }
        if (editingTail) look().tail = next;
        else look().ears = next;
    }

    private static int nextColor(int current) {
        for (int i = 0; i < Look.COLORS.length; i++) {
            if (Look.COLORS[i] == current) return Look.COLORS[(i + 1) % Look.COLORS.length];
        }
        return Look.COLORS[0];
    }

    private void resize(float by) {
        if (editingTail) look().tailScale = Math.max(.5f, Math.min(2f, look().tailScale + by));
        else look().earScale = Math.max(.5f, Math.min(2f, look().earScale + by));
    }

    private static void nudge(Look.Box b, int field, float by) {
        switch (field) {
            case 0 -> b.x = Math.max(-16, Math.min(16, b.x + by));
            case 1 -> b.y = Math.max(-16, Math.min(16, b.y + by));
            case 2 -> b.z = Math.max(-16, Math.min(16, b.z + by));
            case 3 -> b.w = Math.max(.5f, Math.min(16, b.w + by));
            case 4 -> b.h = Math.max(.5f, Math.min(16, b.h + by));
            default -> b.d = Math.max(.5f, Math.min(16, b.d + by));
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 8, 0xFFFFFFFF);
        if (client.player != null) {
            InventoryScreen.drawEntity(context, width / 2 - 60, 30, width / 2 + 60, height - 30,
                    60, 0.0625f, mouseX, mouseY, client.player);
        }
    }

    @Override
    public void close() {
        FurryClient.save();
        FurryClient.share();
        super.close();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
