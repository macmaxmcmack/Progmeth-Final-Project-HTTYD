package httyd.fx;

import httyd.battle.BattleAction;
import httyd.battle.BattleEngine;
import httyd.battle.BattleEvent;
import httyd.battle.BattleSession;
import httyd.battle.Combatant;
import httyd.battle.Side;
import httyd.battle.TypeChart;
import httyd.model.GameRules;
import httyd.model.field.BattlefieldType;
import httyd.model.item.Item;
import httyd.model.skill.Move;
import httyd.model.skill.MoveKind;
import java.util.ArrayList;
import java.util.List;
import javafx.animation.AnimationTimer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

/**
 * The battle screen. It shows the arena, a message box and the command buttons, and plays the events
 * returned by the {@link BattleSession} one after another.
 */
public class BattleScreen extends ScreenPane {
    private enum UiState { ANIMATING, CHOOSING, ITEMS, REPLACING, FINISHED }

    private static final int BOT_THINK_MILLIS = 650;
    private static final double COMMAND_W = 400;
    private static final double COMMAND_H = 230;
    private static final Color PURPLE = Theme.rgb(0xB34CD6);

    private final Arena arena = new Arena();
    private final MessageBox messageBox = new MessageBox(Arena.WIDTH - 28 - 12 - COMMAND_W, COMMAND_H);
    private final StackPane commandArea = new StackPane();
    private final VBox itemsPanel = new VBox(8);
    private final VBox replacePanel = new VBox(8);
    private final GridPane mainPanel = new GridPane();
    private final VBox waitPanel = new VBox(10);
    private final VBox resultPanel = new VBox(8);

    private final RetroButton attackButton = new RetroButton("Basic Attack", Theme.ACCENT);
    private final RetroButton signatureButton = new RetroButton("Signature", Theme.ACCENT_2);
    private final RetroButton ultimateButton = new RetroButton("Ultimate", PURPLE);
    private final RetroButton itemButton = new RetroButton("Items", Theme.darker(Theme.GOLD, 0.3));
    private final RetroButton restButton = new RetroButton("Rest & Reload", Theme.rgb(0x5A6FD6));
    private final RetroButton forfeitButton = new RetroButton("Forfeit", Theme.rgb(0x7A4A4A));

    private final AnimationTimer timer;
    private final List<BattleEvent> queue = new ArrayList<>();

    private MatchSetup setup;
    private BattleSession session;
    private BattleEngine engine;
    private UiState state = UiState.ANIMATING;
    private boolean eventActive;
    private double holdLeft;
    private double delayLeft;
    private Runnable afterDelay;
    private boolean fastForward;
    private boolean rewarded;
    private boolean running;
    private long lastTick;

    /**
     * @param window  the game window
     * @param context the shared game objects
     */
    public BattleScreen(GameWindow window, GameContext context) {
        super(window, context);
        arena.setOnMouseClicked(e -> skipCurrent());
        messageBox.setOnMouseClicked(e -> skipCurrent());
        content.setCenter(arena);

        buildCommandArea();
        commandArea.setMinSize(COMMAND_W, COMMAND_H);
        commandArea.setPrefSize(COMMAND_W, COMMAND_H);
        commandArea.setMaxSize(COMMAND_W, COMMAND_H);
        HBox bottom = new HBox(12, messageBox, commandArea);
        bottom.setPadding(new Insets(8, 14, 12, 14));
        bottom.setPrefHeight(250);
        content.setBottom(bottom);

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                tick(now);
            }
        };
    }

    // ------------------------------------------------------------------ setup

    private void buildCommandArea() {
        mainPanel.setHgap(8);
        mainPanel.setVgap(8);
        RetroButton[] buttons = {attackButton, signatureButton, ultimateButton, itemButton, restButton, forfeitButton};
        for (int i = 0; i < buttons.length; i++) {
            RetroButton b = buttons[i];
            b.setFont(Theme.font(16, true));
            b.setFixedSize((COMMAND_W - 8) / 2, 70);
            mainPanel.add(b, i % 2, i / 2);
        }
        attackButton.setOnAction(e -> doAttack(MoveKind.TYPELESS));
        signatureButton.setOnAction(e -> doAttack(MoveKind.SIGNATURE));
        ultimateButton.setOnAction(e -> doAttack(MoveKind.ULTIMATE));
        itemButton.setOnAction(e -> showItems());
        restButton.setOnAction(e -> perform(new BattleAction.Rest()));
        forfeitButton.setOnAction(e -> forfeit());
        moveHint(attackButton, MoveKind.TYPELESS);
        moveHint(signatureButton, MoveKind.SIGNATURE);
        moveHint(ultimateButton, MoveKind.ULTIMATE);
        hint(itemButton, "Use one item from your bag. It costs your whole turn.");
        hint(restButton, "Skip attacking this turn and regain +" + GameRules.REST_RELOAD_SHOTS + " shots");
        hint(forfeitButton, "Give up and end the battle now");

        Label label = new Label("Battling...\nClick the message box to skip one message at a time");
        label.setTextFill(Theme.PAPER);
        label.setFont(Theme.font(15, false));
        label.setTextAlignment(TextAlignment.CENTER);
        label.setWrapText(true);
        label.setMaxWidth(COMMAND_W);
        RetroButton skip = new RetroButton("Skip >>", Theme.ACCENT_2);
        skip.setFixedSize(160, 46);
        skip.setOnAction(e -> fastForward = true);
        waitPanel.setAlignment(Pos.CENTER);
        waitPanel.getChildren().addAll(label, skip);

        itemsPanel.setAlignment(Pos.CENTER);
        replacePanel.setAlignment(Pos.CENTER);

        RetroButton again = new RetroButton("Play Again", Theme.ACCENT);
        again.setFixedSize(COMMAND_W, 60);
        again.setOnAction(e -> window.showFieldSelect(setup));
        RetroButton menu = new RetroButton("Main Menu", Theme.ACCENT_2);
        menu.setFixedSize(COMMAND_W, 60);
        menu.setOnAction(e -> window.showMenu());
        resultPanel.setAlignment(Pos.CENTER);
        resultPanel.getChildren().addAll(again, menu);

        commandArea.getChildren().addAll(mainPanel, waitPanel, itemsPanel, replacePanel, resultPanel);
    }

    private void showCard(Node card) {
        for (Node n : commandArea.getChildren()) {
            n.setVisible(n == card);
        }
    }

    /** Shows a fixed help text while the mouse is over the button. */
    private void hint(RetroButton button, String text) {
        button.setOnMouseEntered(e -> {
            if (state == UiState.CHOOSING) {
                messageBox.showPrompt(text);
            }
        });
        restorePromptOnExit(button);
    }

    /** Shows the description of a move while the mouse is over its button. */
    private void moveHint(RetroButton button, MoveKind kind) {
        button.setOnMouseEntered(e -> {
            if (state == UiState.CHOOSING) {
                messageBox.showPrompt(describe(kind));
            }
        });
        restorePromptOnExit(button);
    }

    private void restorePromptOnExit(RetroButton button) {
        button.setOnMouseExited(e -> {
            if (state == UiState.CHOOSING) {
                messageBox.showPrompt(prompt());
            }
        });
    }

    /**
     * Prepares a new match.
     *
     * @param setup   the player's choices
     * @param session the battle
     * @param field   the battlefield
     */
    public void prepare(MatchSetup setup, BattleSession session, BattlefieldType field) {
        this.setup = setup;
        this.session = session;
        this.engine = session.getEngine();
        queue.clear();
        eventActive = false;
        holdLeft = 0;
        delayLeft = 0;
        afterDelay = null;
        fastForward = false;
        rewarded = false;
        arena.reset(engine, field);
        messageBox.clear();
        state = UiState.ANIMATING;
        showCard(waitPanel);
    }

    /** Starts the match: plays the opening events. */
    public void begin() {
        lastTick = System.nanoTime();
        running = true;
        timer.start();
        enqueue(session.start());
    }

    @Override
    public void onHide() {
        running = false;
        timer.stop();
    }

    // ------------------------------------------------------------------ event playback

    private void enqueue(List<BattleEvent> events) {
        state = UiState.ANIMATING;
        showCard(waitPanel);
        queue.addAll(events);
    }

    private void tick(long now) {
        if (!running) {
            return;
        }
        double dt = (now - lastTick) / 1_000_000.0;
        lastTick = now;
        dt = Math.min(dt, 100);
        arena.advance(dt);
        if (state != UiState.ANIMATING) {
            messageBox.advance(dt);
        }

        if (state == UiState.ANIMATING) {
            if (eventActive) {
                if (fastForward) {
                    messageBox.revealAll();
                }
                messageBox.advance(dt);
                if (messageBox.isRevealed()) {
                    holdLeft -= dt;
                    if (holdLeft <= 0) {
                        eventActive = false;
                    }
                }
            }
            if (!eventActive) {
                if (!queue.isEmpty()) {
                    startEvent(queue.remove(0));
                } else if (afterDelay != null) {
                    delayLeft -= dt;
                    if (delayLeft <= 0 || fastForward) {
                        Runnable run = afterDelay;
                        afterDelay = null;
                        run.run();
                    }
                } else {
                    onQueueDrained();
                }
            }
        }
        messageBox.redraw();
    }

    private void skipCurrent() {
        if (state == UiState.ANIMATING && eventActive) {
            if (!messageBox.isRevealed()) {
                messageBox.revealAll();
            } else {
                holdLeft = 0;
            }
        }
    }

    private void startEvent(BattleEvent e) {
        eventActive = true;
        messageBox.push(e.getText());
        if (fastForward) {
            holdLeft = 40;
        } else {
            holdLeft = holdFor(e);
        }
        SoundPlayer sound = context.getSound();
        Side side = e.getSide();
        int value = e.getValue();
        switch (e.getType()) {
            case MESSAGE:
                for (Side s : Side.values()) {
                    Combatant c = engine.getActive(s);
                    if (c != null && e.getText().startsWith(c.getName() + " uses ")) {
                        arena.lunge(s);
                        sound.play(SoundPlayer.Sound.CLICK);
                    }
                }
                break;
            case DAMAGE:
            case REFLECT:
                arena.changeHp(side, -value);
                arena.floatText(side, "-" + value, Theme.rgb(0xFF5A4D), 30);
                sound.play(SoundPlayer.Sound.HIT);
                break;
            case CRIT:
                arena.changeHp(side, -value);
                arena.floatText(side, "-" + value + "!", Theme.rgb(0xFFD23C), 40);
                sound.play(SoundPlayer.Sound.CRIT);
                break;
            case DODGE:
                arena.dodge(side);
                arena.floatText(side, "Dodged!", Theme.rgb(0x7FD6FF), 30);
                sound.play(SoundPlayer.Sound.DODGE);
                break;
            case HEAL:
                arena.changeHp(side, value);
                arena.floatText(side, "+" + value, Theme.rgb(0x66E07A), 30);
                sound.play(SoundPlayer.Sound.HEAL);
                break;
            case STATUS:
                sound.play(SoundPlayer.Sound.STATUS);
                break;
            case FAINT:
                arena.faint(side);
                sound.play(SoundPlayer.Sound.FAINT);
                break;
            case SWITCH_IN:
                arena.sendOut(side, engine.getTeam(side).get(value));
                sound.play(SoundPlayer.Sound.EGG_OPEN);
                break;
            case FIELD:
                arena.setField(engine.getBattlefield().getCurrentField());
                sound.play(SoundPlayer.Sound.ULTIMATE);
                break;
            case ITEM:
                sound.play(SoundPlayer.Sound.HEAL);
                break;
            case REST:
                sound.play(SoundPlayer.Sound.CLICK);
                break;
            default:
                break;
        }
    }

    /** @return how long an event stays on screen, in milliseconds */
    private double holdFor(BattleEvent e) {
        switch (e.getType()) {
            case MESSAGE:
                return 520;
            case CRIT:
                return 800;
            case STATUS:
            case ITEM:
            case REST:
                return 600;
            case FAINT:
                return 1000;
            case SWITCH_IN:
                return 750;
            case FIELD:
                return 850;
            case END:
                return 900;
            default:
                // DAMAGE, REFLECT, HEAL, DODGE
                return 650;
        }
    }

    private void onQueueDrained() {
        arena.syncWithEngine();
        if (engine.getPhase() == BattleEngine.Phase.FINISHED) {
            finishMatch();
        } else if (session.playerMustReplace()) {
            showReplacement();
        } else if (session.botHasDecision()) {
            afterDelay = () -> enqueue(session.advanceBot());
            delayLeft = BOT_THINK_MILLIS;
        } else {
            startPlayerTurn();
        }
    }

    // ------------------------------------------------------------------ the player's turn

    private String prompt() {
        return "What will " + engine.getActive(Side.PLAYER).getName() + " do?";
    }

    private void startPlayerTurn() {
        fastForward = false;
        state = UiState.CHOOSING;
        refreshCommands();
        messageBox.showPrompt(prompt());
        showCard(mainPanel);
    }

    private void refreshCommands() {
        Combatant me = engine.getActive(Side.PLAYER);
        attackButton.setDisable(!engine.canPerform(Side.PLAYER, new BattleAction.Attack(MoveKind.TYPELESS)));
        signatureButton.setText("Signature " + me.getShots() + "/" + me.getMaxShots());
        signatureButton.setDisable(!engine.canPerform(Side.PLAYER, new BattleAction.Attack(MoveKind.SIGNATURE)));
        ultimateButton.setText("Ultimate " + me.getUltimateCharge() + "/" + GameRules.ULTIMATE_CHARGE_NEEDED);
        ultimateButton.setDisable(!engine.canPerform(Side.PLAYER, new BattleAction.Attack(MoveKind.ULTIMATE)));
        boolean anyItem = false;
        int bag = engine.getPlayer(Side.PLAYER).getBag().size();
        for (int i = 0; i < bag; i++) {
            if (engine.canPerform(Side.PLAYER, new BattleAction.UseItem(i))) {
                anyItem = true;
            }
        }
        itemButton.setText("Items (" + bag + ")");
        itemButton.setDisable(!anyItem);
        restButton.setDisable(!engine.canPerform(Side.PLAYER, new BattleAction.Rest()));
    }

    private String describe(MoveKind kind) {
        Combatant me = engine.getActive(Side.PLAYER);
        Combatant foe = engine.getActive(Side.OPPONENT);
        Move move = me.getSpecies().getMove(kind);
        StringBuilder text = new StringBuilder(move.getName()).append(" - ").append(move.getDescription());
        if (move.isElemental()) {
            double mult = TypeChart.multiplier(me.getDragonClass(), foe.getDragonClass());
            if (mult > 1) {
                text.append("  [Type advantage x").append(mult).append("]");
            } else if (mult < 1) {
                text.append("  [Type disadvantage x").append(mult).append("]");
            }
        }
        return text.toString();
    }

    private void doAttack(MoveKind kind) {
        perform(new BattleAction.Attack(kind));
    }

    private void perform(BattleAction action) {
        if (state != UiState.CHOOSING && state != UiState.ITEMS) {
            return;
        }
        context.getSound().play(SoundPlayer.Sound.CLICK);
        enqueue(session.playerAction(action));
    }

    private void showItems() {
        state = UiState.ITEMS;
        itemsPanel.getChildren().clear();
        List<Item> bag = engine.getPlayer(Side.PLAYER).getBag();
        for (int i = 0; i < bag.size(); i++) {
            Item item = bag.get(i);
            int index = i;
            RetroButton b = new RetroButton(item.getDisplayName(), Theme.darker(Theme.GOLD, 0.3));
            b.setFont(Theme.font(16, true));
            b.setFixedSize(COMMAND_W, 62);
            b.setDisable(!engine.canPerform(Side.PLAYER, new BattleAction.UseItem(index)));
            b.setOnAction(e -> perform(new BattleAction.UseItem(index)));
            b.setOnMouseEntered(e -> messageBox.showPrompt(item.getDescription()));
            b.setOnMouseExited(e -> messageBox.showPrompt("Choose an item to use"));
            itemsPanel.getChildren().add(b);
        }
        RetroButton back = new RetroButton("Back", Theme.ACCENT_2);
        back.setFixedSize(COMMAND_W, 62);
        back.setOnAction(e -> {
            state = UiState.CHOOSING;
            messageBox.showPrompt(prompt());
            showCard(mainPanel);
        });
        itemsPanel.getChildren().add(back);
        messageBox.showPrompt("Choose an item to use");
        showCard(itemsPanel);
    }

    private void forfeit() {
        if (Dialogs.confirm(window.getStage(), "Forfeit?", "If you forfeit, you lose the match immediately.",
                "Forfeit", "Keep Fighting")) {
            enqueue(engine.forfeit(Side.PLAYER));
        }
    }

    private void showReplacement() {
        state = UiState.REPLACING;
        replacePanel.getChildren().clear();
        List<Combatant> team = engine.getTeam(Side.PLAYER);
        for (int i = 0; i < team.size(); i++) {
            Combatant c = team.get(i);
            if (c.isFainted()) {
                continue;
            }
            int index = i;
            RetroButton b = new RetroButton(c.getName() + "  HP " + c.getCurrentHp() + "/" + c.getMaxHp(),
                    Theme.darker(Theme.rgb(c.getDragonClass().getColorRgb()), 0.3));
            b.setFont(Theme.font(16, true));
            b.setFixedSize(COMMAND_W, 62);
            b.setOnAction(e -> {
                context.getSound().play(SoundPlayer.Sound.CLICK);
                enqueue(session.playerReplacement(index));
            });
            replacePanel.getChildren().add(b);
        }
        messageBox.showPrompt("Your dragon fainted! Choose the next one to send out");
        showCard(replacePanel);
    }

    // ------------------------------------------------------------------ end of the match

    private void finishMatch() {
        state = UiState.FINISHED;
        BattleEngine.Outcome outcome = engine.getOutcome();
        int reward = 0;
        if (!rewarded) {
            rewarded = true;
            reward = context.getProfile().recordResult(outcome);
            context.save();
        }
        String title;
        Color color;
        if (outcome == BattleEngine.Outcome.PLAYER_WIN) {
            title = "Victory!";
            color = Theme.GOLD;
            context.getSound().play(SoundPlayer.Sound.WIN);
        } else if (outcome == BattleEngine.Outcome.OPPONENT_WIN) {
            title = "Defeat";
            color = Theme.rgb(0xFF6B5E);
            context.getSound().play(SoundPlayer.Sound.LOSE);
        } else {
            title = "Draw";
            color = Theme.PAPER;
            context.getSound().play(SoundPlayer.Sound.LOSE);
        }
        arena.setBanner(title, color);
        messageBox.push(title + "  " + reasonText(outcome) + "\nYou earned " + reward + " coins (balance: "
                + context.getProfile().getCoins() + ")");
        showCard(resultPanel);
    }

    private String reasonText(BattleEngine.Outcome outcome) {
        BattleEngine.EndReason reason = engine.getEndReason();
        if (reason == null) {
            return "";
        }
        if (reason == BattleEngine.EndReason.FORFEIT) {
            return "You forfeited";
        }
        if (reason == BattleEngine.EndReason.TURN_LIMIT) {
            return "Reached " + GameRules.MAX_ACTIONS + " actions; decided by remaining HP";
        }
        if (outcome == BattleEngine.Outcome.DRAW) {
            return "The last dragons fainted at the same time";
        }
        if (outcome == BattleEngine.Outcome.PLAYER_WIN) {
            return "You defeated all of the bot's dragons";
        }
        return "All of your dragons fainted";
    }
}
