package httyd.fx;

import static httyd.fx.Theme.darker;
import static httyd.fx.Theme.rgb;

import httyd.model.field.BattlefieldType;
import java.util.Random;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * Draws the backdrops of the seven battlefields with simple shapes on a {@link GraphicsContext}.
 * Every backdrop is designed on a small 240 x 135 grid and then scaled to the size asked for.
 */
public final class BackgroundFactory {
    /** Width of the design grid. */
    public static final int BASE_W = 240;
    /** Height of the design grid. */
    public static final int BASE_H = 135;

    private BackgroundFactory() {
    }

    /**
     * Draws the backdrop of a battlefield into a rectangle.
     *
     * @param g    where to draw
     * @param type the battlefield
     * @param x    left edge
     * @param y    top edge
     * @param w    width
     * @param h    height
     */
    public static void draw(GraphicsContext g, BattlefieldType type, double x, double y, double w, double h) {
        g.save();
        g.translate(x, y);
        g.scale(w / BASE_W, h / BASE_H);
        // the same seed every time, so the random details (stars, grass...) never jump around
        Random r = new Random(type.ordinal() * 99L + 5);
        switch (type) {
            case THUNDERSTORM_PEAK:
                thunder(g, r);
                break;
            case VOLCANO_CRATER:
                volcano(g, r);
                break;
            case DEEP_CAVE:
                cave(g, r);
                break;
            case DEEP_FOREST:
                forest(g, r);
                break;
            case TOXIC_RUINS:
                ruins(g, r);
                break;
            case OPEN_OCEAN:
                ocean(g, r);
                break;
            default:
                plains(g, r);
                break;
        }
        g.restore();
    }

    /** Fills a rectangle with colour bands that go from {@code top} to {@code bottom}. */
    private static void gradient(GraphicsContext g, double y, double h, Color top, Color bottom) {
        int bands = 12;
        for (int i = 0; i < bands; i++) {
            g.setFill(top.interpolate(bottom, i / (double) (bands - 1)));
            g.fillRect(0, y + h * i / bands, BASE_W, h / bands + 1);
        }
    }

    private static void sky(GraphicsContext g, Color top, Color bottom, int horizon) {
        gradient(g, 0, horizon, top, bottom);
    }

    private static void ground(GraphicsContext g, Color top, Color bottom, int horizon) {
        gradient(g, horizon, BASE_H - horizon, top, bottom);
        g.setFill(darker(top, 0.25));
        g.fillRect(0, horizon, BASE_W, 1);
    }

    /** The two ovals the dragons stand on. */
    private static void platforms(GraphicsContext g, Color top) {
        g.setFill(darker(top, 0.35));
        g.fillOval(140, 62, 90, 20);
        g.fillOval(10, 100, 120, 28);
        g.setFill(top);
        g.fillOval(143, 62, 84, 16);
        g.fillOval(14, 100, 112, 23);
    }

    private static void cloud(GraphicsContext g, int x, int y, Color c) {
        g.setFill(c);
        g.fillRect(x, y, 26, 5);
        g.fillRect(x + 4, y - 3, 14, 4);
        g.fillRect(x + 12, y + 4, 16, 3);
    }

    private static void plains(GraphicsContext g, Random r) {
        sky(g, rgb(0x6EC1F0), rgb(0xD8F0FF), 70);
        cloud(g, 30, 18, Color.WHITE);
        cloud(g, 150, 30, Color.WHITE);
        g.setFill(rgb(0x8FD07A));
        g.fillOval(-30, 52, 150, 40);
        g.fillOval(100, 48, 180, 50);
        ground(g, rgb(0x6BBF5A), rgb(0x3F8E3C), 68);
        g.setFill(rgb(0x4F9E49));
        for (int i = 0; i < 40; i++) {
            g.fillRect(r.nextInt(BASE_W), 72 + r.nextInt(60), 2, 2);
        }
        platforms(g, rgb(0x93D86A));
    }

    private static void thunder(GraphicsContext g, Random r) {
        sky(g, rgb(0x2A2F55), rgb(0x6F76A8), 80);
        cloud(g, 10, 20, rgb(0x4C5380));
        cloud(g, 90, 12, rgb(0x3C4270));
        cloud(g, 170, 26, rgb(0x4C5380));
        g.setFill(rgb(0x4A4F66));
        g.fillPolygon(new double[] {-10, 60, 120, 190, 250}, new double[] {82, 40, 64, 30, 82}, 5);
        g.setFill(rgb(0x6A708C));
        g.fillPolygon(new double[] {60, 72, 52}, new double[] {40, 56, 56}, 3);
        g.setFill(Theme.GOLD);
        for (int i = 0; i < 3; i++) {
            int x = 40 + i * 70 + r.nextInt(20);
            g.fillPolygon(new double[] {x, x + 6, x + 2, x + 8, x - 2, x + 2, x - 4},
                    new double[] {4, 4, 20, 20, 44, 26, 26}, 7);
        }
        ground(g, rgb(0x5A5F78), rgb(0x2F3347), 80);
        platforms(g, rgb(0x7A809C));
    }

    private static void volcano(GraphicsContext g, Random r) {
        sky(g, rgb(0x5B1D1D), rgb(0xE8693A), 78);
        g.setFill(rgb(0x3A1D18));
        g.fillPolygon(new double[] {20, 80, 160, 220}, new double[] {86, 30, 30, 86}, 4);
        g.setFill(rgb(0xFF9A2E));
        g.fillRect(84, 28, 72, 5);
        g.setFill(rgb(0xFFD24A));
        for (int i = 0; i < 25; i++) {
            g.fillRect(70 + r.nextInt(100), 6 + r.nextInt(24), 2, 3);
        }
        ground(g, rgb(0x7A3426), rgb(0x3D1A14), 78);
        g.setFill(rgb(0xFF7A2A));
        for (int i = 0; i < 6; i++) {
            g.fillRect(r.nextInt(BASE_W), 90 + r.nextInt(40), 14 + r.nextInt(14), 2);
        }
        platforms(g, rgb(0x9A5A3A));
    }

    private static void cave(GraphicsContext g, Random r) {
        gradient(g, 0, BASE_H, rgb(0x1E1B26), rgb(0x4A4152));
        g.setFill(rgb(0x38323F));
        for (int i = 0; i < 12; i++) {
            int x = i * 22 + r.nextInt(10);
            int len = 14 + r.nextInt(26);
            g.fillPolygon(new double[] {x, x + 10, x + 5}, new double[] {0, 0, len}, 3);
        }
        g.setFill(rgb(0x6FC3FF));
        for (int i = 0; i < 9; i++) {
            g.fillRect(r.nextInt(BASE_W), 40 + r.nextInt(40), 2, 2);
        }
        ground(g, rgb(0x6B6275), rgb(0x2E2A36), 82);
        platforms(g, rgb(0x8C8497));
    }

    private static void forest(GraphicsContext g, Random r) {
        sky(g, rgb(0x2E6B4A), rgb(0xA7D98A), 74);
        for (int i = 0; i < 9; i++) {
            int x = i * 28 - 6 + r.nextInt(8);
            g.setFill(rgb(0x5B3B22));
            g.fillRect(x + 8, 30, 8, 60);
            g.setFill(rgb(0x2F8A3F));
            g.fillOval(x - 4, 6 + r.nextInt(12), 32, 34);
            g.setFill(rgb(0x3FA64F));
            g.fillOval(x, 10, 20, 20);
        }
        ground(g, rgb(0x4C8C3A), rgb(0x264F22), 76);
        platforms(g, rgb(0x6FB052));
    }

    private static void ruins(GraphicsContext g, Random r) {
        sky(g, rgb(0x3A2A4F), rgb(0x9AD06A), 80);
        g.setFill(rgb(0x4A3A5E));
        for (int i = 0; i < 6; i++) {
            int x = i * 40 + r.nextInt(12);
            int h = 30 + r.nextInt(30);
            g.fillRect(x, 80 - h, 14, h);
            g.fillRect(x + 4, 80 - h - 6, 6, 6);
        }
        g.setFill(rgb(0xB8E986));
        for (int i = 0; i < 5; i++) {
            g.fillRect(r.nextInt(BASE_W - 40), 60 + r.nextInt(24), 40, 3);
        }
        ground(g, rgb(0x586B3E), rgb(0x2A3320), 80);
        platforms(g, rgb(0x7B9158));
    }

    private static void ocean(GraphicsContext g, Random r) {
        sky(g, rgb(0x4FA7E8), rgb(0xCDEBFF), 58);
        cloud(g, 40, 16, Color.WHITE);
        cloud(g, 160, 26, Color.WHITE);
        gradient(g, 58, BASE_H - 58, rgb(0x2C7FCB), rgb(0x123F7A));
        g.setFill(rgb(0xCDEBFF));
        for (int i = 0; i < 40; i++) {
            g.fillRect(r.nextInt(BASE_W), 62 + r.nextInt(70), 6 + r.nextInt(6), 1);
        }
        g.setFill(rgb(0x8D7A5A));
        g.fillOval(140, 64, 90, 18);
        g.fillOval(10, 102, 120, 26);
        g.setFill(rgb(0xC8B27E));
        g.fillOval(144, 64, 82, 14);
        g.fillOval(14, 102, 112, 21);
    }
}
