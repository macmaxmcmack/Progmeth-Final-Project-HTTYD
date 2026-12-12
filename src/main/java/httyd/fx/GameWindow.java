package httyd.fx;

import httyd.battle.BattleSession;
import httyd.model.field.BattlefieldType;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.StackPane;
import javafx.stage.Screen;
import javafx.stage.Stage;

/**
 * The main window. The game is laid out in a fixed 1024 x 720 area that is scaled to fit the window,
 * so it fits small laptop screens and stays sharp on big ones. Each screen is created once and
 * swapped into that area when it is needed.
 */
public final class GameWindow {
    /** Logical width of the game area. */
    public static final double WIDTH = 1024;
    /** Logical height of the game area. */
    public static final double HEIGHT = 720;

    private final Stage stage;
    private final GameContext context;
    private final StackPane area = new StackPane();
    private final MenuScreen menu;
    private final EggScreen egg;
    private final CollectionScreen collection;
    private final TeamSelectScreen teamSelect;
    private final FieldSelectScreen fieldSelect;
    private final BattleScreen battle;
    private final HowToScreen howTo;
    private ScreenPane current;

    /**
     * @param stage   the JavaFX stage
     * @param context the shared game objects
     */
    public GameWindow(Stage stage, GameContext context) {
        this.stage = stage;
        this.context = context;

        area.setMinSize(WIDTH, HEIGHT);
        area.setPrefSize(WIDTH, HEIGHT);
        area.setMaxSize(WIDTH, HEIGHT);
        StackPane viewport = new StackPane(area);
        viewport.setAlignment(Pos.CENTER);
        viewport.setBackground(new Background(new BackgroundFill(Theme.INK, CornerRadii.EMPTY, null)));

        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        double fit = Math.min(1.0, Math.min((screen.getHeight() - 70) / HEIGHT, (screen.getWidth() - 20) / WIDTH));
        Scene scene = new Scene(viewport, WIDTH * fit, HEIGHT * fit);
        Runnable rescale = () -> {
            double s = Math.min(scene.getWidth() / WIDTH, scene.getHeight() / HEIGHT);
            area.setScaleX(s);
            area.setScaleY(s);
        };
        scene.widthProperty().addListener((o, a, b) -> rescale.run());
        scene.heightProperty().addListener((o, a, b) -> rescale.run());
        rescale.run();

        stage.setTitle("HTTYD Dragon Battle");
        stage.setScene(scene);
        stage.setMinWidth(480);
        stage.setMinHeight(340);

        menu = new MenuScreen(this, context);
        egg = new EggScreen(this, context);
        collection = new CollectionScreen(this, context);
        teamSelect = new TeamSelectScreen(this, context);
        fieldSelect = new FieldSelectScreen(this, context);
        battle = new BattleScreen(this, context);
        howTo = new HowToScreen(this, context);
    }

    /**
     * Swaps a screen into the game area. Works for every screen because they all extend
     * {@link ScreenPane} (polymorphism: each one has its own {@code onShow} and {@code onHide}).
     *
     * @param next the screen to show
     */
    private void show(ScreenPane next) {
        if (current != null) {
            current.onHide();
        }
        current = next;
        area.getChildren().setAll(next);
        next.onShow();
    }

    /** Shows the main menu and starts the music. */
    public void showMenu() {
        show(menu);
        context.getSound().startMusic();
    }

    /** Shows the egg hatching screen. */
    public void showEgg() {
        show(egg);
    }

    /** Shows the collection screen. */
    public void showCollection() {
        show(collection);
    }

    /** Shows the team selection screen. */
    public void showTeamSelect() {
        show(teamSelect);
    }

    /**
     * Shows the battlefield selection screen.
     *
     * @param setup the team, items and difficulty chosen so far
     */
    public void showFieldSelect(MatchSetup setup) {
        fieldSelect.prepare(setup);
        show(fieldSelect);
    }

    /**
     * Starts a battle.
     *
     * @param setup   the team, items and difficulty
     * @param session the prepared battle
     * @param field   the battlefield that was drawn
     */
    public void startBattle(MatchSetup setup, BattleSession session, BattlefieldType field) {
        battle.prepare(setup, session, field);
        show(battle);
        battle.begin();
    }

    /** Shows the how-to-play screen. */
    public void showHowTo() {
        show(howTo);
    }

    /** Closes the game. */
    public void quit() {
        context.getSound().stopMusic();
        Platform.exit();
    }

    /** @return the stage */
    public Stage getStage() {
        return stage;
    }

    /** @return the context */
    public GameContext getContext() {
        return context;
    }

    /** @return the area */
    public StackPane getArea() {
        return area;
    }

    /** @return the menu */
    public MenuScreen getMenu() {
        return menu;
    }

    /** @return the egg */
    public EggScreen getEgg() {
        return egg;
    }

    /** @return the collection */
    public CollectionScreen getCollection() {
        return collection;
    }

    /** @return the teamSelect */
    public TeamSelectScreen getTeamSelect() {
        return teamSelect;
    }

    /** @return the fieldSelect */
    public FieldSelectScreen getFieldSelect() {
        return fieldSelect;
    }

    /** @return the battle */
    public BattleScreen getBattle() {
        return battle;
    }

    /** @return the howTo */
    public HowToScreen getHowTo() {
        return howTo;
    }

    /** @return the current */
    public ScreenPane getCurrent() {
        return current;
    }

    /** @param current the new current */
    public void setCurrent(ScreenPane current) {
        this.current = current;
    }
}
