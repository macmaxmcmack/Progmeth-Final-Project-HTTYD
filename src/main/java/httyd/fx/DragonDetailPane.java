package httyd.fx;

import httyd.data.DragonRepository;
import httyd.model.GameRules;
import httyd.model.dragon.DragonClass;
import httyd.model.dragon.DragonSpecies;
import httyd.model.dragon.OwnedDragon;
import httyd.model.dragon.Stat;
import httyd.model.skill.Move;
import httyd.model.skill.MoveKind;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

/**
 * The full information card of one dragon: picture, class, tier, stats, passive skill and the
 * three moves.
 */
public class DragonDetailPane extends Canvas {
    private static final double W = 430;
    private static final double H = 560;

    private final int[] maxBase = new int[Stat.all().length];
    private OwnedDragon dragon;
    private String hint = "Select a dragon to see its details";

    /**
     * @param repository used to scale the stat bars against the strongest species
     */
    public DragonDetailPane(DragonRepository repository) {
        super(W, H);
        for (DragonSpecies species : repository.all()) {
            for (Stat stat : Stat.all()) {
                maxBase[stat.getIndex()] = Math.max(maxBase[stat.getIndex()], species.getBase(stat));
            }
        }
        redraw();
    }

    /** @param dragon the dragon to show, or {@code null} to show the hint text */
    public void setDragon(OwnedDragon dragon) {
        this.dragon = dragon;
        redraw();
    }

    /** @param hint the text shown when no dragon is selected */
    public void setHint(String hint) {
        this.hint = hint;
        redraw();
    }

    private void redraw() {
        GraphicsContext g = getGraphicsContext2D();
        g.setImageSmoothing(false);
        g.setFill(Theme.INK);
        g.fillRect(0, 0, W, H);
        g.setFill(Theme.PAPER);
        g.fillRect(4, 4, W - 8, H - 8);
        if (dragon == null) {
            g.setFill(Theme.INK);
            g.setFont(Theme.font(18, false));
            Draw.centered(g, hint, W / 2, H / 2);
            return;
        }
        DragonSpecies species = dragon.getSpecies();
        DragonClass dragonClass = species.getDragonClass();
        Color classColor = Theme.rgb(dragonClass.getColorRgb());

        // header band with the sprite
        g.setFill(Theme.mix(classColor, Theme.PAPER, 0.55));
        g.fillRect(4, 4, W - 8, 150);
        Image sprite = SpriteFactory.dragon(species, 3);
        g.drawImage(sprite, 14, 156 - sprite.getHeight());

        double x = 170;
        g.setFill(Theme.INK);
        g.setFont(Theme.font(22, true));
        g.fillText(species.getName(), x, 36);
        g.setFont(Theme.font(14, true));
        double cx = x;
        cx += Draw.chip(g, dragonClass.getDisplayName(), cx, 46, 22, classColor, Color.WHITE) + 6;
        Draw.chip(g, "Tier " + species.getTier().getLabel(), cx, 46, 22, Theme.PAPER_DARK, Theme.INK);

        // stats
        double y = 176;
        for (Stat stat : Stat.all()) {
            g.setFill(Theme.INK);
            g.setFont(Theme.font(14, true));
            g.fillText(stat.getDisplayName(), 16, y + 14);
            int value = dragon.getStat(stat);
            double ratio = value / (double) maxBase[stat.getIndex()];
            Draw.bar(g, 130, y, 170, 18, ratio, barColor(stat));
            g.setFill(Theme.INK);
            String valueText = String.valueOf(value);
            if (stat == Stat.HP) {
                valueText = value + " (x" + GameRules.HP_SCALE + " = " + dragon.getBattleHp() + ")";
            }
            g.fillText(valueText, 308, y + 14);
            y += 36;
        }
        g.setFill(Theme.INK);
        g.setFont(Theme.font(13, false));
        g.fillText("Signature shots: " + dragon.getShotLimit() + "   Crit rate: "
                + Math.round(species.getCritRate() * 100) + "%", 16, y + 6);
        y += 18;

        // passive
        g.setFill(Theme.mix(Theme.PAPER, Theme.INK, 0.12));
        g.fillRect(10, y, W - 20, 68);
        g.setFill(Theme.INK);
        g.setFont(Theme.font(14, true));
        g.fillText("Passive: " + species.getPassiveName(), 16, y + 20);
        g.setFont(Theme.font(13, false));
        Draw.wrapped(g, species.getPassiveDescription(), 16, y + 40, W - 36, 18);
        y += 76;

        // moves
        for (MoveKind kind : MoveKind.all()) {
            Move move = species.getMove(kind);
            g.setFont(Theme.font(13, true));
            g.setFill(kind == MoveKind.ULTIMATE ? Theme.ACCENT
                    : kind == MoveKind.SIGNATURE ? Theme.ACCENT_2 : Theme.rgb(0x555555));
            g.fillText(kind.getDisplayName() + ": " + move.getName(), 16, y + 14);
            g.setFill(Theme.INK);
            g.setFont(Theme.font(12, false));
            y = Draw.wrapped(g, move.getDescription(), 16, y + 31, W - 36, 16) - 6;
        }
    }

    private static Color barColor(Stat stat) {
        if (stat == Stat.HP) {
            return Theme.HP_GOOD;
        } else if (stat == Stat.ATK) {
            return Theme.ACCENT;
        } else if (stat == Stat.DEF) {
            return Theme.ACCENT_2;
        } else {
            return Theme.GOLD;
        }
    }

    /** @return the maxBase */
    public int[] getMaxBase() {
        return maxBase;
    }

    /** @return the dragon */
    public OwnedDragon getDragon() {
        return dragon;
    }

    /** @return the hint */
    public String getHint() {
        return hint;
    }
}
