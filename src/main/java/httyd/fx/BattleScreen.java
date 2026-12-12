package httyd.fx;

import httyd.battle.BattleAction;
import httyd.battle.BattleEngine;
import httyd.battle.BattleEvent;
import httyd.battle.BattleSession;
import httyd.battle.Combatant;
import httyd.battle.EventType;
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
    // what the screen is waiting for
    private static final int ANIMATING = 0;
    private static final int CHOOSING = 1;
    private static final int ITEMS = 2;
    private static final int REPLACING = 3;
    private static final int FINISHED = 4;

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
    private int state = ANIMATING;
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
        getContent().setCenter(arena);

        buildCommandArea();
        commandArea.setMinSize(COMMAND_W, COMMAND_H);
        commandArea.setPrefSize(COMMAND_W, COMMAND_H);
        commandArea.setMaxSize(COMMAND_W, COMMAND_H);
        HBox bottom = new HBox(12, messageBox, commandArea);
        bottom.setPadding(new Insets(8, 14, 12, 14));
        bottom.setPrefHeight(250);
        getContent().setBottom(bottom);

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
        again.setOnAction(e -> getWindow().showFieldSelect(setup));
        RetroButton menu = new RetroButton("Main Menu", Theme.ACCENT_2);
        menu.setFixedSize(COMMAND_W, 60);
        menu.setOnAction(e -> getWindow().showMenu());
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
            if (state == CHOOSING) {
                messageBox.showPrompt(text);
            }
        });
        restorePromptOnExit(button);
    }

    /** Shows the description of a move while the mouse is over its button. */
    private void moveHint(RetroButton button, MoveKind kind) {
        button.setOnMouseEntered(e -> {
            if (state == CHOOSING) {
                messageBox.showPrompt(describe(kind));
            }
        });
        restorePromptOnExit(button);
    }

    private void restorePromptOnExit(RetroButton button) {
        button.setOnMouseExited(e -> {
            if (state == CHOOSING) {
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
        state = ANIMATING;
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
        state = ANIMATING;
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
        if (state != ANIMATING) {
            messageBox.advance(dt);
        }

        if (state == ANIMATING) {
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
        if (state == ANIMATING && eventActive) {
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
        SoundPlayer sound = getContext().getSound();
        Side side = e.getSide();
        int value = e.getValue();
        switch (e.getType()) {
            case EventType.MESSAGE:
                for (Side s : Side.all()) {
                    Combatant c = engine.getActive(s);
                    if (c != null && e.getText().startsWith(c.getName() + " uses ")) {
                        arena.lunge(s);
                        sound.play(SoundPlayer.CLICK);
                    }
                }
                break;
            case EventType.DAMAGE:
                arena.changeHp(side, -value);
                arena.floatText(side, "-" + value, Theme.rgb(0xFF5A4D), 30);
                sound.play(SoundPlayer.HIT);
                break;
            case EventType.CRIT:
                arena.changeHp(side, -value);
                arena.floatText(side, "-" + value + "!", Theme.rgb(0xFFD23C), 40);
                sound.play(SoundPlayer.CRIT);
                break;
            case EventType.DODGE:
                arena.dodge(side);
                arena.floatText(side, "Dodged!", Theme.rgb(0x7FD6FF), 30);
                sound.play(SoundPlayer.DODGE);
                break;
            case EventType.HEAL:
                arena.changeHp(side, value);
                arena.floatText(side, "+" + value, Theme.rgb(0x66E07A), 30);
                sound.play(SoundPlayer.HEAL);
                break;
            case EventType.STATUS:
                sound.play(SoundPlayer.STATUS);
                break;
            case EventType.FAINT:
                arena.faint(side);
                sound.play(SoundPlayer.FAINT);
                break;
            case EventType.SWITCH_IN:
                arena.sendOut(side, engine.getTeam(side).get(value));
                sound.play(SoundPlayer.EGG_OPEN);
                break;
            case EventType.FIELD:
                arena.setField(engine.getBattlefield().getCurrentField());
                sound.play(SoundPlayer.ULTIMATE);
                break;
            case EventType.ITEM:
                sound.play(SoundPlayer.HEAL);
                break;
            case EventType.REST:
                sound.play(SoundPlayer.CLICK);
                break;
            default:
                break;
        }
    }

    /** @return how long an event stays on screen, in milliseconds */
    private double holdFor(BattleEvent e) {
        switch (e.getType()) {
            case EventType.MESSAGE:
                return 520;
            case EventType.CRIT:
                return 800;
            case EventType.STATUS:
            case EventType.ITEM:
            case EventType.REST:
                return 600;
            case EventType.FAINT:
                return 1000;
            case EventType.SWITCH_IN:
                return 750;
            case EventType.FIELD:
                return 850;
            case EventType.END:
                return 900;
            default:
                // DAMAGE, HEAL, DODGE
                return 650;
        }
    }

    private void onQueueDrained() {
        arena.syncWithEngine();
        if (engine.getPhase() == BattleEngine.PHASE_FINISHED) {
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
        state = CHOOSING;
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
        if (state != CHOOSING && state != ITEMS) {
            return;
        }
        getContext().getSound().play(SoundPlayer.CLICK);
        enqueue(session.playerAction(action));
    }

    private void showItems() {
        state = ITEMS;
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
            state = CHOOSING;
            messageBox.showPrompt(prompt());
            showCard(mainPanel);
        });
        itemsPanel.getChildren().add(back);
        messageBox.showPrompt("Choose an item to use");
        showCard(itemsPanel);
    }

    private void forfeit() {
        if (Dialogs.confirm(getWindow().getStage(), "Forfeit?", "If you forfeit, you lose the match immediately.",
                "Forfeit", "Keep Fighting")) {
            enqueue(engine.forfeit(Side.PLAYER));
        }
    }

    private void showReplacement() {
        state = REPLACING;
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
                getContext().getSound().play(SoundPlayer.CLICK);
                enqueue(session.playerReplacement(index));
            });
            replacePanel.getChildren().add(b);
        }
        messageBox.showPrompt("Your dragon fainted! Choose the next one to send out");
        showCard(replacePanel);
    }

    // ------------------------------------------------------------------ end of the match

    private void finishMatch() {
        state = FINISHED;
        int outcome = engine.getOutcome();
        int reward = 0;
        if (!rewarded) {
            rewarded = true;
            reward = getContext().getProfile().recordResult(outcome);
            getContext().save();
        }
        String title;
        Color color;
        if (outcome == BattleEngine.OUTCOME_PLAYER_WIN) {
            title = "Victory!";
            color = Theme.GOLD;
            getContext().getSound().play(SoundPlayer.WIN);
        } else if (outcome == BattleEngine.OUTCOME_OPPONENT_WIN) {
            title = "Defeat";
            color = Theme.rgb(0xFF6B5E);
            getContext().getSound().play(SoundPlayer.LOSE);
        } else {
            title = "Draw";
            color = Theme.PAPER;
            getContext().getSound().play(SoundPlayer.LOSE);
        }
        arena.setBanner(title, color);
        messageBox.push(title + "  " + reasonText(outcome) + "\nYou earned " + reward + " coins (balance: "
                + getContext().getProfile().getCoins() + ")");
        showCard(resultPanel);
    }

    private String reasonText(int outcome) {
        int reason = engine.getEndReason();
        if (reason == BattleEngine.NOT_FINISHED) {
            return "";
        }
        if (reason == BattleEngine.END_FORFEIT) {
            return "You forfeited";
        }
        if (reason == BattleEngine.END_TURN_LIMIT) {
            return "Reached " + GameRules.MAX_ACTIONS + " actions; decided by remaining HP";
        }
        if (outcome == BattleEngine.OUTCOME_DRAW) {
            return "The last dragons fainted at the same time";
        }
        if (outcome == BattleEngine.OUTCOME_PLAYER_WIN) {
            return "You defeated all of the bot's dragons";
        }
        return "All of your dragons fainted";
    }

    /** @return the arena */
    public Arena getArena() {
        return arena;
    }

    /** @return the messageBox */
    public MessageBox getMessageBox() {
        return messageBox;
    }

    /** @return the commandArea */
    public StackPane getCommandArea() {
        return commandArea;
    }

    /** @return the itemsPanel */
    public VBox getItemsPanel() {
        return itemsPanel;
    }

    /** @return the replacePanel */
    public VBox getReplacePanel() {
        return replacePanel;
    }

    /** @return the mainPanel */
    public GridPane getMainPanel() {
        return mainPanel;
    }

    /** @return the waitPanel */
    public VBox getWaitPanel() {
        return waitPanel;
    }

    /** @return the resultPanel */
    public VBox getResultPanel() {
        return resultPanel;
    }

    /** @return the attackButton */
    public RetroButton getAttackButton() {
        return attackButton;
    }

    /** @return the signatureButton */
    public RetroButton getSignatureButton() {
        return signatureButton;
    }

    /** @return the ultimateButton */
    public RetroButton getUltimateButton() {
        return ultimateButton;
    }

    /** @return the itemButton */
    public RetroButton getItemButton() {
        return itemButton;
    }

    /** @return the restButton */
    public RetroButton getRestButton() {
        return restButton;
    }

    /** @return the forfeitButton */
    public RetroButton getForfeitButton() {
        return forfeitButton;
    }

    /** @return the timer */
    public AnimationTimer getTimer() {
        return timer;
    }

    /** @return the queue */
    public List<BattleEvent> getQueue() {
        return queue;
    }

    /** @return the setup */
    public MatchSetup getSetup() {
        return setup;
    }

    /** @param setup the new setup */
    public void setSetup(MatchSetup setup) {
        this.setup = setup;
    }

    /** @return the session */
    public BattleSession getSession() {
        return session;
    }

    /** @param session the new session */
    public void setSession(BattleSession session) {
        this.session = session;
    }

    /** @return the engine */
    public BattleEngine getEngine() {
        return engine;
    }

    /** @param engine the new engine */
    public void setEngine(BattleEngine engine) {
        this.engine = engine;
    }

    /** @return the state */
    public int getState() {
        return state;
    }

    /** @param state the new state */
    public void setState(int state) {
        this.state = state;
    }

    /** @return the eventActive */
    public boolean isEventActive() {
        return eventActive;
    }

    /** @param eventActive the new eventActive */
    public void setEventActive(boolean eventActive) {
        this.eventActive = eventActive;
    }

    /** @return the holdLeft */
    public double getHoldLeft() {
        return holdLeft;
    }

    /** @param holdLeft the new holdLeft */
    public void setHoldLeft(double holdLeft) {
        this.holdLeft = holdLeft;
    }

    /** @return the delayLeft */
    public double getDelayLeft() {
        return delayLeft;
    }

    /** @param delayLeft the new delayLeft */
    public void setDelayLeft(double delayLeft) {
        this.delayLeft = delayLeft;
    }

    /** @return the afterDelay */
    public Runnable getAfterDelay() {
        return afterDelay;
    }

    /** @param afterDelay the new afterDelay */
    public void setAfterDelay(Runnable afterDelay) {
        this.afterDelay = afterDelay;
    }

    /** @return the fastForward */
    public boolean isFastForward() {
        return fastForward;
    }

    /** @param fastForward the new fastForward */
    public void setFastForward(boolean fastForward) {
        this.fastForward = fastForward;
    }

    /** @return the rewarded */
    public boolean isRewarded() {
        return rewarded;
    }

    /** @param rewarded the new rewarded */
    public void setRewarded(boolean rewarded) {
        this.rewarded = rewarded;
    }

    /** @return the running */
    public boolean isRunning() {
        return running;
    }

    /** @param running the new running */
    public void setRunning(boolean running) {
        this.running = running;
    }

    /** @return the lastTick */
    public long getLastTick() {
        return lastTick;
    }

    /** @param lastTick the new lastTick */
    public void setLastTick(long lastTick) {
        this.lastTick = lastTick;
    }
}
