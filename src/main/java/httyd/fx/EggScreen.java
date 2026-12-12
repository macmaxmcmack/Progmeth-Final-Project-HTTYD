package httyd.fx;

import httyd.model.GameRules;
import httyd.model.dragon.DragonSpecies;
import httyd.model.dragon.OwnedDragon;
import java.util.ArrayList;
import java.util.List;
import javafx.animation.AnimationTimer;
import javafx.geometry.Insets;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

/**
 * The egg screen: the player pays coins, the egg shakes and cracks, and a random dragon hatches.
 */
public class EggScreen extends ScreenPane {
    // what the egg animation is doing now
    private static final int IDLE = 0;
    private static final int SHAKING = 1;
    private static final int FLASH = 2;
    private static final int REVEALED = 3;

    private static final int SHAKE_MILLIS = 2000;
    private static final int FLASH_MILLIS = 350;
    private static final double STAGE_W = 520;
    private static final double STAGE_H = 624;

    private final Canvas stage = new Canvas(STAGE_W, STAGE_H);
    private final DragonDetailPane detail;
    private final RetroButton openButton = new RetroButton("");
    private final RetroButton multiButton = new RetroButton("");
    private final AnimationTimer timer;
    private int phase = IDLE;
    private long phaseStart;
    private int lastCrack;
    private List<OwnedDragon> hatched = new ArrayList<>();
    private List<DragonSpecies> newSpecies = new ArrayList<>();
    private int selectedIndex;

    /**
     * @param window  the game window
     * @param context the shared game objects
     */
    public EggScreen(GameWindow window, GameContext context) {
        super(window, context);
        detail = new DragonDetailPane(getContext().getRepository());
        detail.setHint("The hatched dragon will appear here");
        getContent().setTop(header("Hatch a Dragon Egg", "Main Menu", () -> getWindow().showMenu()));

        openButton.setFixedSize(210, 54);
        openButton.setFont(Theme.font(16, true));
        openButton.setOnAction(e -> openEggs(1));
        multiButton.setFixedSize(210, 54);
        multiButton.setFont(Theme.font(16, true));
        multiButton.setOnAction(e -> openEggs(GameRules.MULTI_EGG_COUNT));
        HBox buttons = new HBox(10, openButton, multiButton);
        VBox right = new VBox(10, detail, buttons);

        stage.setOnMouseClicked(e -> pickHatched(e.getX(), e.getY()));
        HBox center = new HBox(20, stage, right);
        center.setPadding(new Insets(6, 24, 20, 24));
        BorderPane.setMargin(center, Insets.EMPTY);
        getContent().setCenter(center);

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                tick();
                paint();
            }
        };
    }

    @Override
    public void onShow() {
        phase = IDLE;
        phaseStart = System.currentTimeMillis();
        hatched = new ArrayList<>();
        detail.setHint("The hatched dragon will appear here");
        detail.setDragon(null);
        refreshButton();
        timer.start();
    }

    @Override
    public void onHide() {
        timer.stop();
    }

    private void refreshButton() {
        boolean idle = phase == IDLE || phase == REVEALED;
        openButton.setDisable(!idle || !getContext().getProfile().canAffordEgg());
        multiButton.setDisable(!idle || !getContext().getProfile().canAffordEggs(GameRules.MULTI_EGG_COUNT));
        openButton.setText("Open Egg  (" + GameRules.EGG_PRICE + ")");
        multiButton.setText("Open " + GameRules.MULTI_EGG_COUNT + " Eggs  ("
                + GameRules.EGG_PRICE * GameRules.MULTI_EGG_COUNT + ")");
    }

    private void openEggs(int count) {
        if (!getContext().getProfile().canAffordEggs(count)) {
            return;
        }
        List<DragonSpecies> before = new ArrayList<>();
        for (OwnedDragon d : getContext().getProfile().getDragons()) {
            before.add(d.getSpecies());
        }
        hatched = getContext().getProfile().buyEggs(getContext().getGacha(), count);
        newSpecies = new ArrayList<>();
        for (OwnedDragon d : hatched) {
            if (!before.contains(d.getSpecies()) && !newSpecies.contains(d.getSpecies())) {
                newSpecies.add(d.getSpecies());
            }
        }
        selectedIndex = bestIndex();
        getContext().save();
        getContext().getSound().play(SoundPlayer.CLICK);
        detail.setDragon(null);
        detail.setHint("Hatching...");
        phase = SHAKING;
        phaseStart = System.currentTimeMillis();
        lastCrack = 0;
        refreshButton();
    }

    /** The rarest dragon of the batch is shown first. */
    private int bestIndex() {
        int best = 0;
        for (int i = 1; i < hatched.size(); i++) {
            if (hatched.get(i).getSpecies().getTier().getIndex() > hatched.get(best).getSpecies().getTier().getIndex()) {
                best = i;
            }
        }
        return best;
    }

    // cells of the result view when several eggs were opened: three in the first row, the rest below
    private static final double CELL_W = 160;
    private static final double CELL_H = 188;

    private double cellX(int i, int count) {
        int row = i / 3;
        int inRow = Math.min(3, count - row * 3);
        return (STAGE_W - inRow * CELL_W) / 2 + (i % 3) * CELL_W;
    }

    private double cellY(int i) {
        return 120 + (i / 3) * (CELL_H + 14);
    }

    private void pickHatched(double x, double y) {
        if (phase != REVEALED || hatched.size() < 2) {
            return;
        }
        for (int i = 0; i < hatched.size(); i++) {
            double cx = cellX(i, hatched.size());
            double cy = cellY(i);
            if (x >= cx && x < cx + CELL_W - 8 && y >= cy && y < cy + CELL_H) {
                selectedIndex = i;
                getContext().getSound().play(SoundPlayer.CLICK);
                detail.setDragon(hatched.get(i));
                return;
            }
        }
    }

    private void tick() {
        long elapsed = System.currentTimeMillis() - phaseStart;
        if (phase == SHAKING) {
            // the egg cracks a little more every half second
            int crack = 3;
            if (elapsed < 600) {
                crack = 0;
            } else if (elapsed < 1100) {
                crack = 1;
            } else if (elapsed < 1600) {
                crack = 2;
            }
            if (crack != lastCrack) {
                lastCrack = crack;
                getContext().getSound().play(SoundPlayer.EGG_CRACK);
            }
            if (elapsed >= SHAKE_MILLIS) {
                phase = FLASH;
                phaseStart = System.currentTimeMillis();
                getContext().getSound().play(SoundPlayer.EGG_OPEN);
            }
        } else if (phase == FLASH && elapsed >= FLASH_MILLIS) {
            phase = REVEALED;
            phaseStart = System.currentTimeMillis();
            detail.setDragon(hatched.get(selectedIndex));
            refreshButton();
        }
    }

    private void drawCell(GraphicsContext g, int i) {
        OwnedDragon d = hatched.get(i);
        double x = cellX(i, hatched.size());
        double y = cellY(i);
        double w = CELL_W - 8;
        boolean chosen = i == selectedIndex;
        g.setFill(chosen ? Theme.GOLD : Theme.INK);
        g.fillRect(x, y, w, CELL_H);
        g.setFill(Theme.PAPER);
        g.fillRect(x + 4, y + 4, w - 8, CELL_H - 8);
        g.setFill(Theme.rgb(d.getSpecies().getDragonClass().getColorRgb()));
        g.fillRect(x + 4, y + 4, w - 8, 6);
        Image sprite = SpriteFactory.dragon(d.getSpecies(), 3);
        g.drawImage(sprite, Math.round(x + (w - sprite.getWidth()) / 2), y + 14);
        g.setFill(Theme.INK);
        g.setFont(Theme.font(14, true));
        String name = d.getSpecies().getShortName();
        g.fillText(name, Math.max(x + 6, x + (w - Draw.width(g.getFont(), name)) / 2), y + 146);
        g.setFont(Theme.font(12, true));
        Draw.chip(g, "Tier " + d.getSpecies().getTier().getLabel(), x + 8, y + 156, 20, Theme.PAPER_DARK, Theme.INK);
        if (newSpecies.contains(d.getSpecies())) {
            Draw.chip(g, "NEW!", x + 8, y + 14, 18, Theme.rgb(0x2E9E52), Color.WHITE);
        }
    }

    private void paint() {
        GraphicsContext g = stage.getGraphicsContext2D();
        g.setImageSmoothing(false);
        double w = STAGE_W;
        double h = STAGE_H;
        g.setFill(Theme.INK);
        g.fillRect(0, 0, w, h);
        g.setFill(Theme.rgb(0x2E3850));
        g.fillRect(4, 4, w - 8, h - 8);
        long now = System.currentTimeMillis();
        long elapsed = now - phaseStart;

        double cx = w / 2;
        double cy = h / 2 - 20;
        g.setFill(Color.rgb(255, 230, 140, 8 / 255.0));
        for (int r = 220; r > 40; r -= 20) {
            g.fillOval(cx - r, cy - r, r * 2, r * 2);
        }
        g.setFill(Color.rgb(0, 0, 0, 80 / 255.0));
        g.fillOval(cx - 110, cy + 150, 220, 40);

        if (phase == IDLE || phase == SHAKING) {
            int crack = phase == SHAKING ? lastCrack : 0;
            double amplitude = phase == SHAKING ? 4 + 14.0 * Math.min(1, elapsed / (double) SHAKE_MILLIS) : 0;
            double dx = Math.round(Math.sin(now / (phase == SHAKING ? 28.0 : 400.0)) * amplitude);
            double dy = phase == IDLE ? Math.round(Math.sin(now / 300.0) * 6) : 0;
            // the egg is 22 x 28 units, drawn 10 times bigger
            SpriteFactory.drawEgg(g, Math.round(cx - 110 + dx), Math.round(cy - 140 + dy), 10, crack);
        } else if (phase == FLASH) {
            double alpha = Math.max(0, 1 - elapsed / (double) FLASH_MILLIS);
            g.setFill(Color.rgb(255, 255, 255, alpha));
            g.fillRect(4, 4, w - 8, h - 8);
        } else if (hatched.size() == 1) {
            OwnedDragon one = hatched.get(0);
            Image sprite = SpriteFactory.dragon(one.getSpecies(), 7);
            double bob = Math.round(Math.sin(now / 250.0) * 5);
            g.drawImage(sprite, Math.round(cx - sprite.getWidth() / 2), Math.round(cy - sprite.getHeight() / 2 + bob));
            g.setFont(Theme.font(30, true));
            String name = one.getSpecies().getName() + "!";
            Draw.shadowed(g, name, cx - Draw.width(g.getFont(), name) / 2, 60, Theme.GOLD);
            if (newSpecies.contains(one.getSpecies())) {
                g.setFont(Theme.font(16, true));
                Draw.chip(g, "NEW!", cx - 30, 74, 26, Theme.rgb(0x2E9E52), Color.WHITE);
            }
        } else if (!hatched.isEmpty()) {
            g.setFont(Theme.font(26, true));
            Draw.shadowed(g, hatched.size() + " dragons hatched!", 24, 62, Theme.GOLD);
            g.setFont(Theme.font(13, false));
            g.setFill(Theme.PAPER);
            g.fillText("Click a dragon to see its details", 24, 90);
            for (int i = 0; i < hatched.size(); i++) {
                drawCell(g, i);
            }
        }
        g.setFont(Theme.font(16, true));
        g.setFill(Theme.PAPER);
        g.fillText("Your coins: " + getContext().getProfile().getCoins(), 20, h - 18);
    }

    /** @return the stage */
    public Canvas getStage() {
        return stage;
    }

    /** @return the detail */
    public DragonDetailPane getDetail() {
        return detail;
    }

    /** @return the openButton */
    public RetroButton getOpenButton() {
        return openButton;
    }

    /** @return the multiButton */
    public RetroButton getMultiButton() {
        return multiButton;
    }

    /** @return the timer */
    public AnimationTimer getTimer() {
        return timer;
    }

    /** @return the phase */
    public int getPhase() {
        return phase;
    }

    /** @param phase the new phase */
    public void setPhase(int phase) {
        this.phase = phase;
    }

    /** @return the phaseStart */
    public long getPhaseStart() {
        return phaseStart;
    }

    /** @param phaseStart the new phaseStart */
    public void setPhaseStart(long phaseStart) {
        this.phaseStart = phaseStart;
    }

    /** @return the lastCrack */
    public int getLastCrack() {
        return lastCrack;
    }

    /** @param lastCrack the new lastCrack */
    public void setLastCrack(int lastCrack) {
        this.lastCrack = lastCrack;
    }

    /** @return the hatched */
    public List<OwnedDragon> getHatched() {
        return hatched;
    }

    /** @param hatched the new hatched */
    public void setHatched(List<OwnedDragon> hatched) {
        this.hatched = hatched;
    }

    /** @return the newSpecies */
    public List<DragonSpecies> getNewSpecies() {
        return newSpecies;
    }

    /** @param newSpecies the new newSpecies */
    public void setNewSpecies(List<DragonSpecies> newSpecies) {
        this.newSpecies = newSpecies;
    }

    /** @return the selectedIndex */
    public int getSelectedIndex() {
        return selectedIndex;
    }

    /** @param selectedIndex the new selectedIndex */
    public void setSelectedIndex(int selectedIndex) {
        this.selectedIndex = selectedIndex;
    }
}
