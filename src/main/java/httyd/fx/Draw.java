package httyd.fx;

import java.util.ArrayList;
import java.util.List;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

/**
 * Small drawing helpers shared by the screens that paint onto a {@link javafx.scene.canvas.Canvas}.
 */
public final class Draw {
    private Draw() {
    }

    /**
     * Splits text into lines that fit a width, breaking between words and at newline characters.
     * The measure is a parameter so the method can be tested without a real font.
     *
     * @param text    the text
     * @param measure gives the width in pixels of a string
     * @param width   the maximum line width in pixels
     * @return the lines
     */
    public static List<String> wrap(String text, TextMeasure measure, double width) {
        List<String> lines = new ArrayList<>();
        for (String paragraph : text.split("\n", -1)) {
            String line = "";
            for (String word : paragraph.split(" ")) {
                if (!line.isEmpty() && measure.width(line + " " + word) > width) {
                    lines.add(line);
                    line = word;
                } else if (line.isEmpty()) {
                    line = word;
                } else {
                    line = line + " " + word;
                }
            }
            lines.add(line);
        }
        return lines;
    }

    /**
     * Measures the width of a string in a font.
     *
     * @param font the font
     * @param text the string
     * @return the width in pixels
     */
    public static double width(Font font, String text) {
        Text t = new Text(text);
        t.setFont(font);
        return t.getLayoutBounds().getWidth();
    }

    /**
     * Draws wrapped text with the current font and fill of the context.
     *
     * @param g          the graphics context
     * @param text       the text
     * @param x          left edge
     * @param y          baseline of the first line
     * @param width      maximum line width
     * @param lineHeight distance between baselines
     * @return the y of the baseline after the last line
     */
    public static double wrapped(GraphicsContext g, String text, double x, double y, double width, double lineHeight) {
        Font font = g.getFont();
        double cursor = y;
        for (String line : wrap(text, s -> width(font, s), width)) {
            g.fillText(line, x, cursor);
            cursor += lineHeight;
        }
        return cursor;
    }

    /**
     * Draws text centred on an x position.
     *
     * @param g    the graphics context
     * @param text the text
     * @param cx   the centre
     * @param y    the baseline
     */
    public static void centered(GraphicsContext g, String text, double cx, double y) {
        g.fillText(text, cx - width(g.getFont(), text) / 2, y);
    }

    /**
     * Draws text with a hard dark shadow.
     *
     * @param g      the graphics context
     * @param text   the text
     * @param x      left edge
     * @param y      baseline
     * @param color  the text colour
     */
    public static void shadowed(GraphicsContext g, String text, double x, double y, Color color) {
        g.setFill(Theme.INK);
        g.fillText(text, x + 3, y + 3);
        g.setFill(color);
        g.fillText(text, x, y);
    }

    /**
     * Draws a small label with a coloured background, using the current font.
     *
     * @param g      the graphics context
     * @param text   the label
     * @param x      left edge
     * @param y      top edge
     * @param height the height of the chip
     * @param face   the background colour
     * @param ink    the text colour
     * @return the width of the chip
     */
    public static double chip(GraphicsContext g, String text, double x, double y, double height, Color face, Color ink) {
        double w = width(g.getFont(), text) + 14;
        g.setFill(Theme.INK);
        g.fillRect(x, y, w, height);
        g.setFill(face);
        g.fillRect(x + 2, y + 2, w - 4, height - 4);
        g.setFill(ink);
        // the baseline sits about 72% of the way down the text line
        g.fillText(text, x + 7, y + height / 2 + g.getFont().getSize() * 0.36);
        return w;
    }

    /**
     * Draws a horizontal bar with a dark frame.
     *
     * @param g     the graphics context
     * @param x     left edge
     * @param y     top edge
     * @param w     width
     * @param h     height
     * @param ratio how full the bar is, 0 to 1
     * @param color the fill colour
     */
    public static void bar(GraphicsContext g, double x, double y, double w, double h, double ratio, Color color) {
        g.setFill(Theme.INK);
        g.fillRect(x, y, w, h);
        g.setFill(Theme.rgb(0x39425A));
        g.fillRect(x + 2, y + 2, w - 4, h - 4);
        double fill = Math.round((w - 4) * Math.max(0, Math.min(1, ratio)));
        if (fill > 0) {
            g.setFill(color);
            g.fillRect(x + 2, y + 2, fill, h - 4);
            g.setFill(Theme.mix(color, Color.WHITE, 0.35));
            g.fillRect(x + 2, y + 2, fill, Math.max(1, (h - 4) / 3));
        }
    }

    /**
     * Draws a picture, mirrored if it should face left. The pictures in the resources all face right.
     *
     * @param g         the graphics context
     * @param image     the picture
     * @param x         left edge
     * @param y         top edge
     * @param faceRight false to mirror the picture
     */
    public static void image(GraphicsContext g, Image image, double x, double y, boolean faceRight) {
        if (faceRight) {
            g.drawImage(image, x, y);
        } else {
            // a negative width draws the picture from right to left
            g.drawImage(image, x + image.getWidth(), y, -image.getWidth(), image.getHeight());
        }
    }
}
