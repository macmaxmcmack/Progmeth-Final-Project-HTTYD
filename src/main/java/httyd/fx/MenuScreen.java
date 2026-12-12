package httyd.fx;

import httyd.data.Profile;
import httyd.model.dragon.DragonSpecies;
import httyd.model.field.BattlefieldType;
import javafx.animation.AnimationTimer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

/**
 * The main menu: a title, three flying dragons and the main buttons.
 */
public final class MenuScreen extends ScreenPane {
    private static final double[] XS = {150, 860, 512};
    private static final double[] YS = {260, 300, 18};

    private final RetroButton soundButton = new RetroButton("Sound: On", Theme.ACCENT_2);
    private final Label info = new Label();
    private final Pane flyers = new Pane();
    private final ImageView[] dragons = new ImageView[3];
    private final AnimationTimer animation;
    private DragonSpecies[] showcase;

    /**
     * @param window  the game window
     * @param context the shared game objects
     */
    public MenuScreen(GameWindow window, GameContext context) {
        super(window, context, false);

        Canvas backdrop = new Canvas(GameWindow.WIDTH, GameWindow.HEIGHT);
        BackgroundFactory.draw(backdrop.getGraphicsContext2D(), BattlefieldType.THUNDERSTORM_PEAK,
                0, 0, GameWindow.WIDTH, GameWindow.HEIGHT);
        Rectangle dim = new Rectangle(GameWindow.WIDTH, GameWindow.HEIGHT, Color.rgb(10, 14, 30, 120 / 255.0));

        flyers.setMouseTransparent(true);
        flyers.setMinSize(GameWindow.WIDTH, GameWindow.HEIGHT);
        flyers.setPrefSize(GameWindow.WIDTH, GameWindow.HEIGHT);
        flyers.setMaxSize(GameWindow.WIDTH, GameWindow.HEIGHT);

        Label title = new Label("DRAGON BATTLE");
        title.setFont(Theme.font(92, true));
        title.setTextFill(Theme.GOLD);
        title.setEffect(new DropShadow(0, 6, 6, Theme.INK));
        Label subtitle = new Label("A HOW TO TRAIN YOUR DRAGON GAME");
        subtitle.setFont(Theme.mono(28));
        subtitle.setTextFill(Color.WHITE);
        info.setFont(Theme.font(16, true));
        info.setTextFill(Theme.PAPER);
        VBox heading = new VBox(0, title, subtitle, info);
        heading.setAlignment(Pos.TOP_CENTER);
        heading.setPickOnBounds(false);
        heading.setPadding(new Insets(150, 0, 0, 0));

        VBox buttons = new VBox(0,
                button("Battle a Bot", Theme.ACCENT, () -> getWindow().showTeamSelect()),
                button("Hatch a Dragon Egg", Theme.GOLD.darker(), () -> getWindow().showEgg()),
                button("Dragon Collection", Theme.ACCENT_2, () -> getWindow().showCollection()),
                button("How to Play", Theme.rgb(0x5A6FD6), () -> getWindow().showHowTo()));
        soundButton.setFixedSize(300, 44);
        soundButton.setOnAction(e -> toggleSound());
        VBox.setMargin(soundButton, new Insets(10, 0, 10, 0));
        buttons.getChildren().add(soundButton);
        buttons.getChildren().add(button("Quit", Theme.rgb(0x7A4A4A), () -> getWindow().quit()));
        buttons.setAlignment(Pos.BOTTOM_CENTER);
        buttons.setPickOnBounds(false);
        buttons.setPadding(new Insets(0, 0, 40, 0));

        StackPane layers = new StackPane(backdrop, dim, flyers, heading, buttons);
        layers.setAlignment(Pos.TOP_LEFT);
        StackPane.setAlignment(heading, Pos.TOP_CENTER);
        StackPane.setAlignment(buttons, Pos.BOTTOM_CENTER);
        getContent().setCenter(layers);

        animation = new AnimationTimer() {
            @Override
            public void handle(long now) {
                double tick = now / 1_000_000_000.0 * 1.5;
                for (int i = 0; i < dragons.length; i++) {
                    if (dragons[i] != null) {
                        dragons[i].setTranslateY(Math.round(Math.sin(tick + i * 1.7) * 10));
                    }
                }
            }
        };
    }

    private RetroButton button(String text, Color color, Runnable action) {
        RetroButton b = new RetroButton(text, color);
        b.setFixedSize(300, 44);
        b.setOnAction(e -> {
            getContext().getSound().play(SoundPlayer.CLICK);
            action.run();
        });
        return b;
    }

    private void toggleSound() {
        SoundPlayer sound = getContext().getSound();
        sound.setMuted(!sound.isMuted());
        if (!sound.isMuted()) {
            sound.startMusic();
            sound.play(SoundPlayer.CLICK);
        }
        refreshTexts();
    }

    private void refreshTexts() {
        soundButton.setText(getContext().getSound().isMuted() ? "Sound: Off" : "Sound: On");
        Profile profile = getContext().getProfile();
        info.setText("Coins " + profile.getCoins() + "   |   Wins " + profile.getWins()
                + "  Losses " + profile.getLosses() + "  Draws " + profile.getDraws()
                + "   |   Dragons " + profile.getDragons().size());
    }

    @Override
    public void onShow() {
        refreshTexts();
        if (showcase == null) {
            showcase = new DragonSpecies[] {getContext().getRepository().byId("toothless"),
                    getContext().getRepository().byId("bewilderbeast"),
                    getContext().getRepository().byId("stormfly")};
            for (int i = 0; i < showcase.length; i++) {
                Image img = SpriteFactory.dragon(showcase[i], i == 2 ? 3 : 6);
                ImageView view = new ImageView(img);
                if (i == 1) {
                    view.setScaleX(-1); // mirror the middle dragon so it faces the others
                }
                view.setSmooth(false);
                view.setLayoutX(XS[i] - img.getWidth() / 2);
                view.setLayoutY(YS[i]);
                dragons[i] = view;
                flyers.getChildren().add(view);
            }
        }
        animation.start();
    }

    @Override
    public void onHide() {
        animation.stop();
    }

    /** @return the soundButton */
    public RetroButton getSoundButton() {
        return soundButton;
    }

    /** @return the info */
    public Label getInfo() {
        return info;
    }

    /** @return the flyers */
    public Pane getFlyers() {
        return flyers;
    }

    /** @return the dragons */
    public ImageView[] getDragons() {
        return dragons;
    }

    /** @return the animation */
    public AnimationTimer getAnimation() {
        return animation;
    }

    /** @return the showcase */
    public DragonSpecies[] getShowcase() {
        return showcase;
    }

    /** @param showcase the new showcase */
    public void setShowcase(DragonSpecies[] showcase) {
        this.showcase = showcase;
    }
}
