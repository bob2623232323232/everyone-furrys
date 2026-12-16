package dev.sixbell.furry;

import com.google.gson.Gson;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** One player's ears and tail. Sent between players as JSON. */
public class Look {
    public static final int MAX_BOXES = 24;
    public static final int MAX_JSON = 8192;
    public static final String[] STYLES = {"cat", "fox", "wolf", "bunny", "custom", "none"};
    public static final int[] COLORS = {
        0xF2F2F2, 0x222222, 0x7A7A7A, 0x6B4226, 0xC68642, 0xE8751A, 0xF5D6A0,
        0xD93636, 0xF28CB8, 0x9B59D0, 0x3B6FE0, 0x35C4D7, 0x3DBB5A, 0xF2D33D
    };
    private static final Gson GSON = new Gson();

    public String ears = "cat";
    public String tail = "cat";
    public int main = 0xE8751A;
    public int accent = 0xF2F2F2;
    public float earScale = 1f;
    public float tailScale = 1f;
    public boolean wag = true;
    public List<Box> earBoxes = new ArrayList<>();
    public List<Box> tailBoxes = new ArrayList<>();

    /** Pixels. x = sideways, y = up, z = backwards. */
    public static class Box {
        public float x, y, z, w, h, d;
        public boolean accent;

        public Box(float x, float y, float z, float w, float h, float d, boolean accent) {
            this.x = x; this.y = y; this.z = z;
            this.w = w; this.h = h; this.d = d;
            this.accent = accent;
        }
    }

    private static Box box(float x, float y, float z, float w, float h, float d, boolean accent) {
        return new Box(x, y, z, w, h, d, accent);
    }

    /** One ear (the right side); the renderer mirrors it. */
    public List<Box> ear() {
        return switch (ears) {
            case "cat" -> List.of(box(1, 0, -1, 3, 2, 1, false), box(2, 2, -1, 2, 1, 1, false),
                    box(3, 3, -1, 1, 1, 1, false), box(1.5f, 0, -1.2f, 2, 2, .2f, true));
            case "fox" -> List.of(box(1, 0, -1, 4, 2, 1, false), box(2, 2, -1, 3, 2, 1, false),
                    box(3, 4, -1, 1, 1, 1, true), box(2, 0, -1.2f, 2, 3, .2f, true));
            case "wolf" -> List.of(box(1.5f, 0, -1, 3, 3, 1, false), box(2.5f, 3, -1, 2, 2, 1, false),
                    box(2, .5f, -1.2f, 2, 2.5f, .2f, true));
            case "bunny" -> List.of(box(1, 0, -1, 2, 7, 1, false), box(1.5f, 1, -1.2f, 1, 5, .2f, true));
            case "custom" -> earBoxes;
            default -> List.of();
        };
    }

    public List<Box> tailShape() {
        return switch (tail) {
            case "cat" -> List.of(box(-1, -1, 0, 2, 2, 5, false), box(-1, -1, 4, 2, 5, 2, false),
                    box(-1, 4, 4, 2, 2, 2, true));
            case "fox" -> List.of(box(-1, -1, 0, 2, 2, 3, false), box(-2, -3, 3, 4, 4, 6, false),
                    box(-1.5f, -2.5f, 9, 3, 3, 3, true));
            case "wolf" -> List.of(box(-1, -2, 0, 2, 3, 3, false), box(-1.5f, -5, 2, 3, 4, 4, false),
                    box(-1, -8, 4, 2, 3, 3, true));
            case "bunny" -> List.of(box(-2, -2, 0, 4, 4, 3, true));
            case "custom" -> tailBoxes;
            default -> List.of();
        };
    }

    public String toJson() {
        return GSON.toJson(this);
    }

    /** Returns null for anything broken or oversized. */
    public static Look fromJson(String json) {
        if (json == null || json.length() > MAX_JSON) return null;
        try {
            Look look = GSON.fromJson(json, Look.class);
            if (look == null || look.ears == null || look.tail == null) return null;
            look.earScale = clamp(look.earScale, .5f, 2f);
            look.tailScale = clamp(look.tailScale, .5f, 2f);
            look.earBoxes = clean(look.earBoxes);
            look.tailBoxes = clean(look.tailBoxes);
            return look;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static List<Box> clean(List<Box> in) {
        List<Box> out = new ArrayList<>();
        if (in == null) return out;
        for (Box b : in) {
            if (b == null || out.size() >= MAX_BOXES) continue;
            b.x = clamp(b.x, -16, 16); b.y = clamp(b.y, -16, 16); b.z = clamp(b.z, -16, 16);
            b.w = clamp(b.w, .2f, 16); b.h = clamp(b.h, .2f, 16); b.d = clamp(b.d, .2f, 16);
            out.add(b);
        }
        return out;
    }

    private static float clamp(float v, float min, float max) {
        return Float.isFinite(v) ? Math.max(min, Math.min(max, v)) : min;
    }

    /** What a player without their own look gets: varied, but stable per player. */
    public static Look random(UUID id) {
        Look look = new Look();
        int hash = id.hashCode() & 0x7fffffff;
        look.ears = look.tail = STYLES[hash % 4];
        look.main = COLORS[(hash / 4) % COLORS.length];
        look.accent = look.main == 0xF2F2F2 ? 0xF28CB8 : 0xF2F2F2;
        return look;
    }
}
