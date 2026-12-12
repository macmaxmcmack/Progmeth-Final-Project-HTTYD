package httyd.fx;

import static httyd.fx.Theme.rgb;

import httyd.model.dragon.DragonSpecies;
import java.net.URL;
import java.util.ArrayList;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.shape.ArcType;

/**
 * Loads the dragon pictures from {@code src/main/resources/sprites/<species id>.png} and draws the
 * dragon egg. Every picture faces right; {@link Draw#image} can mirror it.
 */
public final class SpriteFactory {
    /** Width of a sprite at scale 1. */
    public static final int W = 48;
    /** Height of a sprite at scale 1. */
    public static final int H = 36;
    // pictures loaded so far: CACHE_IMAGES.get(i) belongs to CACHE_KEYS.get(i)
    private static final ArrayList<String> CACHE_KEYS = new ArrayList<>();
    private static final ArrayList<Image> CACHE_IMAGES = new ArrayList<>();

    private SpriteFactory() {
    }

    /**
     * Returns the picture of a dragon, facing right.
     *
     * @param species the species
     * @param scale   size factor: the picture is {@code 48 * scale} by {@code 36 * scale} pixels
     * @return the picture
     * @throws IllegalStateException if the picture file is missing
     */
    public static Image dragon(DragonSpecies species, int scale) {
        String key = species.getId() + "@" + scale;
        int index = CACHE_KEYS.indexOf(key);
        if (index >= 0) {
            return CACHE_IMAGES.get(index);
        }
        URL url = ClassLoader.getSystemResource("sprites/" + species.getId() + ".png");
        if (url == null) {
            throw new IllegalStateException("missing picture for " + species.getId());
        }
        // the last argument false keeps the pixels sharp when the picture is enlarged
        Image image = new Image(url.toString(), W * scale, H * scale, false, false);
        CACHE_KEYS.add(key);
        CACHE_IMAGES.add(image);
        return image;
    }

    /**
     * Draws a dragon egg.
     *
     * @param g     where to draw
     * @param x     left edge
     * @param y     top edge
     * @param scale size factor: the egg is {@code 22 * scale} by {@code 28 * scale} pixels
     * @param crack how cracked it is, 0 (whole) to 3 (about to hatch)
     */
    public static void drawEgg(GraphicsContext g, double x, double y, double scale, int crack) {
        g.save();
        g.translate(x, y);
        g.scale(scale, scale);
        g.setFill(Theme.INK);
        g.fillOval(1, 0, 19, 26);
        g.setFill(rgb(0xE9DEC0));
        g.fillOval(2, 1, 17, 24);
        g.setFill(rgb(0x7FB6A0));
        g.fillArc(2, 1, 17, 24, 200, 140, ArcType.CHORD);
        g.setFill(rgb(0xD7C79B));
        g.fillRect(5, 8, 3, 3);
        g.fillRect(12, 14, 3, 3);
        g.fillRect(7, 18, 3, 3);
        g.setStroke(Theme.INK);
        g.setLineWidth(1);
        if (crack >= 1) {
            g.strokeLine(10, 2, 12, 7);
            g.strokeLine(12, 7, 9, 10);
        }
        if (crack >= 2) {
            g.strokeLine(9, 10, 13, 14);
            g.strokeLine(13, 14, 10, 18);
        }
        if (crack >= 3) {
            g.strokeLine(6, 8, 9, 10);
            g.strokeLine(14, 10, 17, 14);
            g.strokeLine(10, 18, 14, 22);
        }
        g.restore();
    }
}
