package httyd.fx;

import httyd.model.dragon.OwnedDragon;
import javafx.scene.Cursor;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

/**
 * A small card showing one owned dragon. It can be selected and can carry a number badge (the place in
 * the team).
 */
public class DragonTile extends Canvas {
    /** Width of a tile. */
    public static final int WIDTH = 160;
    /** Height of a tile. */
    public static final int HEIGHT = 142;

    private final OwnedDragon dragon;
    private boolean selected;
    private boolean hovered;
    private boolean dimmed;
    private int badge;

    /**
     * @param dragon  the dragon to show
     * @param onClick called when the tile is clicked, may be {@code null}
     */
    public DragonTile(OwnedDragon dragon, Runnable onClick) {
        super(WIDTH, HEIGHT);
        this.dragon = dragon;
        setCursor(Cursor.HAND);
        setOnMouseEntered(e -> {
            hovered = true;
            redraw();
        });
        setOnMouseExited(e -> {
            hovered = false;
            redraw();
        });
        setOnMouseClicked(e -> {
            if (onClick != null) {
                onClick.run();
            }
        });
        redraw();
    }

    /** @return the dragon on this tile */
    public OwnedDragon getDragon() {
        return dragon;
    }

    /** @param selected true to draw the highlighted frame */
    public void setSelected(boolean selected) {
        this.selected = selected;
        redraw();
    }

    /** @param dimmed true to draw the tile faded (it cannot be chosen now) */
    public void setDimmed(boolean dimmed) {
        this.dimmed = dimmed;
        redraw();
    }

    /** @param badge the place number to show in the corner, 0 for none */
    public void setBadge(int badge) {
        this.badge = badge;
        redraw();
    }

    private void redraw() {
        GraphicsContext g = getGraphicsContext2D();
        g.setImageSmoothing(false);
        double w = WIDTH;
        double h = HEIGHT;
        Color classColor = Theme.rgb(dragon.getSpecies().getDragonClass().getColorRgb());
        g.clearRect(0, 0, w, h);
        g.setFill(selected ? Theme.GOLD : Theme.INK);
        g.fillRect(0, 0, w, h);
        g.setFill(hovered ? Theme.mix(Theme.PAPER, Color.WHITE, 0.5) : Theme.PAPER);
        double inset = selected ? 5 : 3;
        g.fillRect(inset, inset, w - 2 * inset, h - 2 * inset);
        g.setFill(classColor);
        g.fillRect(3, 3, w - 6, 6);

        Image sprite = SpriteFactory.dragon(dragon.getSpecies(), 2);
        g.drawImage(sprite, Math.round((w - sprite.getWidth()) / 2), 12);

        g.setFill(Theme.INK);
        g.setFont(Theme.font(15, true));
        String name = dragon.getSpecies().getShortName();
        g.fillText(name, Math.max(6, (w - Draw.width(g.getFont(), name)) / 2), 105);

        g.setFont(Theme.font(12, false));
        String className = dragon.getSpecies().getDragonClass().getDisplayName();
        g.fillText(className, 8, 126);
        String tier = dragon.getSpecies().getTier().getLabel();
        g.setFont(Theme.font(12, true));
        double chipW = Draw.width(g.getFont(), tier) + 14;
        Draw.chip(g, tier, w - chipW - 6, 114, 18, Theme.PAPER_DARK, Theme.INK);
        if (badge > 0) {
            g.setFill(Theme.INK);
            g.fillOval(5, 12, 26, 26);
            g.setFill(Theme.ACCENT);
            g.fillOval(7, 14, 22, 22);
            g.setFill(Color.WHITE);
            g.setFont(Theme.font(16, true));
            Draw.centered(g, String.valueOf(badge), 18, 31);
        }
        if (dimmed) {
            g.setFill(Color.rgb(40, 44, 58, 150 / 255.0));
            g.fillRect(0, 0, w, h);
        }
    }

    /** @return the selected */
    public boolean isSelected() {
        return selected;
    }



    /** @return the dimmed */
    public boolean isDimmed() {
        return dimmed;
    }

    /** @return the badge */
    public int getBadge() {
        return badge;
    }

    /** @return the hovered */
    public boolean isHovered() {
        return hovered;
    }

    /** @param hovered the new hovered */
    public void setHovered(boolean hovered) {
        this.hovered = hovered;
    }
}
