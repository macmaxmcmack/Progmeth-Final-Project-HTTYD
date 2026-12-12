package httyd.battle;

import httyd.model.GameRules;
import httyd.model.dragon.OwnedDragon;
import httyd.model.dragon.Stat;
import httyd.model.field.Battlefield;
import httyd.model.field.BattlefieldType;
import httyd.model.item.Item;
import httyd.model.player.Player;
import httyd.model.skill.Move;
import httyd.model.skill.MoveEffect;
import httyd.model.skill.MoveKind;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The rules of the game without any user interface. The engine is a state machine: it waits for
 * an action of the side whose turn it is, resolves it and returns the list of events that
 * happened. The GUI only draws those events, and the unit tests run whole battles through it.
 */
public class BattleEngine {

    /** Phase: waiting for the side whose turn it is to act. */
    public static final int PHASE_WAITING_ACTION = 0;
    /** Phase: a fainted dragon must be replaced before the match goes on. */
    public static final int PHASE_WAITING_REPLACEMENT = 1;
    /** Phase: the match is over. */
    public static final int PHASE_FINISHED = 2;

    /** Outcome: the player won. */
    public static final int OUTCOME_PLAYER_WIN = 0;
    /** Outcome: the opponent won. */
    public static final int OUTCOME_OPPONENT_WIN = 1;
    /** Outcome: nobody won. */
    public static final int OUTCOME_DRAW = 2;

    /** End reason: one side has no dragons left. */
    public static final int END_KNOCKOUT = 0;
    /** End reason: one side gave up. */
    public static final int END_FORFEIT = 1;
    /** End reason: the action limit was reached. */
    public static final int END_TURN_LIMIT = 2;
    /** Value of the outcome and end reason while the match is still running. */
    public static final int NOT_FINISHED = -1;

    // index 0 is Side.PLAYER and index 1 is Side.OPPONENT (their getIndex() numbers)
    private final Player[] players = new Player[2]; //array of players size of 2
    private final List<List<Combatant>> teams = new ArrayList<>(); //init 2 teams of dragons on each sides
    private final int[] activeIndex = new int[2]; //
    private final Battlefield field;
    private final BattleLog log = new BattleLog();
    private final Random random;
    private final List<Side> pendingReplacement = new ArrayList<>();

    private Side current;
    private int phase = PHASE_WAITING_ACTION;
    private int outcome = NOT_FINISHED;
    private int endReason = NOT_FINISHED;
    private int actionCount;
    private boolean started;

    /**
     * Creates a match.
     *
     * @param player    the human side
     * @param opponent  the other side
     * @param fieldType the battlefield drawn for this match
     * @param random    the random source (a seeded one makes the match repeatable)
     */
    public BattleEngine(Player player, Player opponent, BattlefieldType fieldType, Random random) {
        players[Side.PLAYER.getIndex()] = player;
        players[Side.OPPONENT.getIndex()] = opponent;
        this.field = new Battlefield(fieldType);
        this.random = random;
        for (Side side : Side.all()) {
            List<Combatant> list = new ArrayList<>();
            for (OwnedDragon d : players[side.getIndex()].getTeam()) {
                list.add(new Combatant(side, d));
            }
            teams.add(list);
            activeIndex[side.getIndex()] = 0;
        }
    }

    // ------------------------------------------------------------------ queries

    /** @return the current phase */
    public int getPhase() {
        return phase;
    }

    /** @return the side whose turn it is (or whose turn comes after the replacements) */
    public Side getCurrentSide() {
        return current;
    }

    /** @return the outcome, or {@code null} while the match is running */
    public int getOutcome() {
        return outcome;
    }

    /** @return the reason the match ended, or {@code null} */
    public int getEndReason() {
        return endReason;
    }

    /** @return the battlefield state */
    public Battlefield getBattlefield() {
        return field;
    }

    /** @return number of actions performed so far */
    public int getActionCount() {
        return actionCount;
    }

    /**
     * @param side the side
     * @return the participant of that side
     */
    public Player getPlayer(Side side) {
        return players[side.getIndex()];
    }

    /**
     * @param side the side
     * @return all three dragons of that side, fainted or not
     */
    public List<Combatant> getTeam(Side side) {
        return new ArrayList<>(teams.get(side.getIndex()));
    }

    /**
     * @param side the side
     * @return the dragon on the field
     */
    public Combatant getActive(Side side) {
        return teams.get(side.getIndex()).get(activeIndex[side.getIndex()]);
    }

    /**
     * @param side the side
     * @return how many dragons of that side have not fainted
     */
    public int remaining(Side side) {
        int count = 0;
        for (Combatant c : teams.get(side.getIndex())) {
            if (!c.isFainted()) {
                count++;
            }
        }
        return count;
    }

    /** @return the sides that must still choose a replacement dragon */
    public List<Side> getPendingReplacements() {
        return new ArrayList<>(pendingReplacement);
    }

    /**
     * Tells whether an action is legal right now.
     *
     * @param side   the side that wants to act
     * @param action the action
     * @return true if the action can be performed
     */
    public boolean canPerform(Side side, BattleAction action) {
        if (phase != PHASE_WAITING_ACTION || side != current) {
            return false;
        }
        Combatant me = getActive(side);
        if (action instanceof BattleAction.Attack) {
            MoveKind kind = ((BattleAction.Attack) action).getKind();
            if (kind == MoveKind.SIGNATURE) {
                return me.getShots() > 0;
            }
            if (kind == MoveKind.ULTIMATE) {
                return me.isUltimateReady();
            }
            return true;
        }
        if (action instanceof BattleAction.UseItem) {
            int index = ((BattleAction.UseItem) action).getBagIndex();
            List<Item> bag = players[side.getIndex()].getBag();
            return index >= 0 && index < bag.size() && bag.get(index).isUseful(me);
        }
        // Rest
        return me.getShots() < me.getMaxShots();
    }

    // ------------------------------------------------------------------ flow

    /**
     * Starts the match: the leading dragons enter and the faster one moves first.
     *
     * @return the opening events
     */
    public List<BattleEvent> start() {
        if (started) {
            throw new IllegalStateException("already started");
        }
        started = true;
        log.message("The battle begins at " + field.getCurrentField().getDisplayName());
        sendOut(Side.PLAYER, 0);
        sendOut(Side.OPPONENT, 0);
        double playerSpeed = getActive(Side.PLAYER).effectiveStat(Stat.SPD, getActive(Side.OPPONENT), field);
        double opponentSpeed = getActive(Side.OPPONENT).effectiveStat(Stat.SPD, getActive(Side.PLAYER), field);
        Side first;
        if (playerSpeed > opponentSpeed) {
            first = Side.PLAYER;
        } else if (opponentSpeed > playerSpeed) {
            first = Side.OPPONENT;
        } else if (random.nextBoolean()) {
            first = Side.PLAYER;
        } else {
            first = Side.OPPONENT;
        }
        log.message(getActive(first).getName() + " is faster and moves first!");
        beginTurn(first);
        return log.drain();
    }

    /**
     * Performs the action of the side whose turn it is.
     *
     * @param action the action
     * @return the events that happened
     * @throws IllegalStateException if the action is not legal now
     */
    public List<BattleEvent> perform(BattleAction action) {
        if (!canPerform(current, action)) {
            throw new IllegalStateException("illegal action " + action + " for " + current + " in " + phase);
        }
        Side actor = current;
        Combatant me = getActive(actor);
        Combatant foe = getActive(actor.other());
        actionCount++;
        boolean terrainShifted = false;

        if (action instanceof BattleAction.Attack) {
            terrainShifted = attack(me, foe, ((BattleAction.Attack) action).getKind()); // returns true if ultimate changes the terrain
        } else if (action instanceof BattleAction.UseItem) {
            int index = ((BattleAction.UseItem) action).getBagIndex();
            Item item = players[actor.getIndex()].getBag().remove(index);
            log.add(EventType.ITEM, actor, players[actor.getIndex()].getName() + " uses " + item.getDisplayName(), 0);
            item.use(me, log);
        } else { //rest
            int added = me.addShots(GameRules.REST_RELOAD_SHOTS);
            log.add(EventType.REST, actor, me.getName() + " rests and reloads +" + added, added);
        }

        if (!me.isFainted()) {
            me.endOwnTurn(log);
        }
        if (!terrainShifted && field.endAction()) {
            log.add(EventType.FIELD, null, "The field returns to " + field.getCurrentField().getDisplayName(), 0);
        }
        resolveKnockouts(actor);
        return log.drain();
    }

    /**
     * Sends a new dragon after the previous one fainted.
     *
     * @param side  the side that chooses
     * @param index index in the team of a dragon that has not fainted
     * @return the events
     * @throws IllegalStateException    if the side does not have to choose now
     * @throws IllegalArgumentException if the dragon cannot fight
     */
    public List<BattleEvent> chooseReplacement(Side side, int index) {
        if (phase != PHASE_WAITING_REPLACEMENT || !pendingReplacement.contains(side)) {
            throw new IllegalStateException(side + " does not need a replacement");
        }
        if (index < 0 || index >= teams.get(side.getIndex()).size() || teams.get(side.getIndex()).get(index).isFainted()) {
            throw new IllegalArgumentException("that dragon cannot fight");
        }
        sendOut(side, index);
        pendingReplacement.remove(side);
        if (pendingReplacement.isEmpty()) {
            beginTurn(current);
        }
        return log.drain();
    }

    /**
     * A side gives up.
     *
     * @param side the side that gives up
     * @return the events
     */
    public List<BattleEvent> forfeit(Side side) {
        if (phase != PHASE_FINISHED) {
            log.message(players[side.getIndex()].getName() + " gives up");
            if (side == Side.PLAYER) {
                finish(OUTCOME_OPPONENT_WIN, END_FORFEIT);
            } else {
                finish(OUTCOME_PLAYER_WIN, END_FORFEIT);
            }
        }
        return log.drain();
    }

    // ------------------------------------------------------------------ internals

    private void beginTurn(Side side) {
        current = side;
        phase = PHASE_WAITING_ACTION;
    }

    private void sendOut(Side side, int index) {
        activeIndex[side.getIndex()] = index;
        Combatant dragon = teams.get(side.getIndex()).get(index);
        log.add(EventType.SWITCH_IN, side, players[side.getIndex()].getName() + " sends out " + dragon.getName() + "!", index);
    }

    /** Resolves an attack. @return true if the terrain was shifted by an Ultimate. */
    private boolean attack(Combatant me, Combatant foe, MoveKind kind) {
        Move move = me.getSpecies().getMove(kind);
        if (kind == MoveKind.SIGNATURE) {
            me.spendShot();
        }
        if (kind == MoveKind.ULTIMATE) {
            me.resetCharge();
        } else {
            me.gainCharge();
        }
        log.message(me.getName() + " uses " + move.getName() + "!");

        AttackContext ctx = new AttackContext(me, foe, move, field, log, random);
        List<MoveEffect> effects = new ArrayList<>(move.getEffects());
        effects.addAll(me.getPassive().extraEffects(kind));
        for (MoveEffect e : effects) {
            e.onUse(ctx);
        }

        if (move.getPower() > 0) {
            resolveDamage(ctx, effects, kind);
        }

        if (kind == MoveKind.ULTIMATE && move.isElemental()) {
            BattlefieldType home = BattlefieldType.homeOf(me.getDragonClass());
            field.shiftTo(home);
            log.add(EventType.FIELD, null,
                    "The field changes to " + home.getDisplayName() + " for " + GameRules.TERRAIN_SHIFT_TURNS + " turns", 0);
            return true;
        }
        return false;
    }

    private void resolveDamage(AttackContext ctx, List<MoveEffect> effects, MoveKind kind) {
        Combatant me = ctx.getAttacker();
        Combatant foe = ctx.getDefender();
        Move move = ctx.getMove();

        if (!me.getPassive().attacksIgnoreDodge()) {
            double chance = DamageCalculator.speedDodgePercent(
                    me.effectiveStat(Stat.SPD, foe, field), foe.effectiveStat(Stat.SPD, me, field));
            if (random.nextDouble() * 100.0 < chance) {
                ctx.setDodged(true);
                log.dodge(foe);
                return;
            }
        }

        double typeMultiplier = 1.0;
        if (move.isElemental()) {
            typeMultiplier = TypeChart.multiplier(me.getDragonClass(), foe.getDragonClass());
        }
        if (typeMultiplier > 1.0) {
            log.message("Type advantage! Damage increased");
        } else if (typeMultiplier < 1.0) {
            log.message("Type disadvantage... Damage reduced");
        }

        double attack = me.effectiveStat(Stat.ATK, foe, field);
        double defense = foe.effectiveStat(Stat.DEF, me, field);
        boolean crit = random.nextDouble() < me.getSpecies().getCritRate();
        double multiplier = typeMultiplier
                * me.getPassive().outgoingDamageMultiplier(kind)
                * foe.getPassive().incomingDamageMultiplier(kind);
        if (crit) {
            multiplier *= GameRules.CRIT_MULTIPLIER;
        }
        int damage = DamageCalculator.toDamage(DamageCalculator.baseDamage(attack, defense) * move.getPower() * multiplier);

        int dealt = foe.takeDamage(damage);
        ctx.addDamage(dealt);
        if (crit) {
            ctx.markCrit();
        }
        log.damage(foe, dealt, crit);
        foe.gainCharge();
        foe.getPassive().onAttacked(foe, me, dealt, kind, log);
        if (!foe.isFainted()) {
            for (MoveEffect e : effects) {
                e.afterHit(ctx);
            }
        }
    }

    private void resolveKnockouts(Side actor) {
        List<Side> fainted = new ArrayList<>();
        for (Side side : Side.all()) {
            Combatant active = getActive(side);
            if (active.isFainted()) {
                fainted.add(side);
                log.add(EventType.FAINT, side, active.getName() + " fainted!", 0);
            }
        }
        boolean playerOut = remaining(Side.PLAYER) == 0;
        boolean opponentOut = remaining(Side.OPPONENT) == 0;
        if (playerOut && opponentOut) {
            finish(OUTCOME_DRAW, END_KNOCKOUT);
            return;
        }
        if (playerOut) {
            finish(OUTCOME_OPPONENT_WIN, END_KNOCKOUT);
            return;
        }
        if (opponentOut) {
            finish(OUTCOME_PLAYER_WIN, END_KNOCKOUT);
            return;
        }
        if (actionCount >= GameRules.MAX_ACTIONS) {
            log.message("Turn limit reached. The winner is decided by remaining HP");
            double playerHp = hpRatio(Side.PLAYER);
            double opponentHp = hpRatio(Side.OPPONENT);
            if (Math.abs(playerHp - opponentHp) < 1e-9) {
                finish(OUTCOME_DRAW, END_TURN_LIMIT);
            } else if (playerHp > opponentHp) {
                finish(OUTCOME_PLAYER_WIN, END_TURN_LIMIT);
            } else {
                finish(OUTCOME_OPPONENT_WIN, END_TURN_LIMIT);
            }
            return;
        }
        current = actor.other();
        if (fainted.isEmpty()) {
            beginTurn(current);
        } else {
            phase = PHASE_WAITING_REPLACEMENT;
            pendingReplacement.addAll(fainted);
        }
    }

    private double hpRatio(Side side) {
        double sum = 0;
        for (Combatant c : teams.get(side.getIndex())) {
            sum += (double) c.getCurrentHp() / c.getMaxHp();
        }
        return sum;
    }

    private void finish(int result, int reason) {
        phase = PHASE_FINISHED;
        outcome = result;
        endReason = reason;
        pendingReplacement.clear();
        String text;
        if (result == OUTCOME_PLAYER_WIN) {
            text = "The player wins!";
        } else if (result == OUTCOME_OPPONENT_WIN) {
            text = "The player is defeated";
        } else {
            text = "It's a draw!";
        }
        log.add(EventType.END, null, text, 0);
    }

    /** @return the players */
    public Player[] getPlayers() {
        return players;
    }

    /** @return the teams */
    public List<List<Combatant>> getTeams() {
        return teams;
    }

    /** @return the activeIndex */
    public int[] getActiveIndex() {
        return activeIndex;
    }

    /** @return the field */
    public Battlefield getField() {
        return field;
    }

    /** @return the log */
    public BattleLog getLog() {
        return log;
    }

    /** @return the random */
    public Random getRandom() {
        return random;
    }

    /** @return the pendingReplacement */
    public List<Side> getPendingReplacement() {
        return pendingReplacement;
    }

    /** @return the current */
    public Side getCurrent() {
        return current;
    }

    /** @param current the new current */
    public void setCurrent(Side current) {
        this.current = current;
    }

    /** @param phase the new phase */
    public void setPhase(int phase) {
        this.phase = phase;
    }

    /** @param outcome the new outcome */
    public void setOutcome(int outcome) {
        this.outcome = outcome;
    }

    /** @param endReason the new endReason */
    public void setEndReason(int endReason) {
        this.endReason = endReason;
    }

    /** @param actionCount the new actionCount */
    public void setActionCount(int actionCount) {
        this.actionCount = actionCount;
    }

    /** @return the started */
    public boolean isStarted() {
        return started;
    }

    /** @param started the new started */
    public void setStarted(boolean started) {
        this.started = started;
    }
}
