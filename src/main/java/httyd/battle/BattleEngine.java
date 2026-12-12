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

    /** The state of the match. */
    public enum Phase { WAITING_ACTION, WAITING_REPLACEMENT, FINISHED }

    /** The result of a finished match. */
    public enum Outcome { PLAYER_WIN, OPPONENT_WIN, DRAW }

    /** Why the match ended. */
    public enum EndReason { KNOCKOUT, FORFEIT, TURN_LIMIT }

    // index 0 is Side.PLAYER and index 1 is Side.OPPONENT (their ordinal() numbers)
    private final Player[] players = new Player[2];
    private final List<List<Combatant>> teams = new ArrayList<>();
    private final int[] activeIndex = new int[2];
    private final Battlefield field;
    private final BattleLog log = new BattleLog();
    private final Random random;
    private final List<Side> pendingReplacement = new ArrayList<>();

    private Side current;
    private Phase phase = Phase.WAITING_ACTION;
    private Outcome outcome;
    private EndReason endReason;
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
        players[Side.PLAYER.ordinal()] = player;
        players[Side.OPPONENT.ordinal()] = opponent;
        this.field = new Battlefield(fieldType);
        this.random = random;
        for (Side side : Side.values()) {
            List<Combatant> list = new ArrayList<>();
            for (OwnedDragon d : players[side.ordinal()].getTeam()) {
                list.add(new Combatant(side, d));
            }
            teams.add(list);
            activeIndex[side.ordinal()] = 0;
        }
    }

    // ------------------------------------------------------------------ queries

    /** @return the current phase */
    public Phase getPhase() {
        return phase;
    }

    /** @return the side whose turn it is (or whose turn comes after the replacements) */
    public Side getCurrentSide() {
        return current;
    }

    /** @return the outcome, or {@code null} while the match is running */
    public Outcome getOutcome() {
        return outcome;
    }

    /** @return the reason the match ended, or {@code null} */
    public EndReason getEndReason() {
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
        return players[side.ordinal()];
    }

    /**
     * @param side the side
     * @return all three dragons of that side, fainted or not
     */
    public List<Combatant> getTeam(Side side) {
        return new ArrayList<>(teams.get(side.ordinal()));
    }

    /**
     * @param side the side
     * @return the dragon on the field
     */
    public Combatant getActive(Side side) {
        return teams.get(side.ordinal()).get(activeIndex[side.ordinal()]);
    }

    /**
     * @param side the side
     * @return how many dragons of that side have not fainted
     */
    public int remaining(Side side) {
        int count = 0;
        for (Combatant c : teams.get(side.ordinal())) {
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
        if (phase != Phase.WAITING_ACTION || side != current) {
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
            List<Item> bag = players[side.ordinal()].getBag();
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
        me.getPassive().onTurnStart(me, log);
        boolean terrainShifted = false;

        if (action instanceof BattleAction.Attack) {
            terrainShifted = attack(me, foe, ((BattleAction.Attack) action).getKind());
        } else if (action instanceof BattleAction.UseItem) {
            int index = ((BattleAction.UseItem) action).getBagIndex();
            Item item = players[actor.ordinal()].getBag().remove(index);
            log.add(EventType.ITEM, actor, players[actor.ordinal()].getName() + " uses " + item.getDisplayName(), 0);
            item.use(me, log);
        } else {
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
        if (phase != Phase.WAITING_REPLACEMENT || !pendingReplacement.contains(side)) {
            throw new IllegalStateException(side + " does not need a replacement");
        }
        if (index < 0 || index >= teams.get(side.ordinal()).size() || teams.get(side.ordinal()).get(index).isFainted()) {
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
        if (phase != Phase.FINISHED) {
            log.message(players[side.ordinal()].getName() + " gives up");
            if (side == Side.PLAYER) {
                finish(Outcome.OPPONENT_WIN, EndReason.FORFEIT);
            } else {
                finish(Outcome.PLAYER_WIN, EndReason.FORFEIT);
            }
        }
        return log.drain();
    }

    // ------------------------------------------------------------------ internals

    private void beginTurn(Side side) {
        current = side;
        phase = Phase.WAITING_ACTION;
    }

    private void sendOut(Side side, int index) {
        activeIndex[side.ordinal()] = index;
        Combatant dragon = teams.get(side.ordinal()).get(index);
        log.add(EventType.SWITCH_IN, side, players[side.ordinal()].getName() + " sends out " + dragon.getName() + "!", index);
        dragon.getPassive().onSwitchIn(dragon, log);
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
            e.modifyAttack(ctx);
        }
        for (MoveEffect e : effects) {
            e.onUse(ctx);
        }

        if (move.getPower() > 0) {
            resolveDamage(ctx, effects, kind);
        }
        me.getPassive().onMoveUsed(me, kind, log);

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

        if (!ctx.isSureHit() && !me.getPassive().attacksIgnoreDodge()) {
            double speedDodge = DamageCalculator.speedDodgePercent(
                    me.effectiveStat(Stat.SPD, foe, field), foe.effectiveStat(Stat.SPD, me, field));
            double chance = DamageCalculator.totalDodgePercent(speedDodge, foe.getDodgeBonus());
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

        int hits = ctx.getHits();
        for (int i = 0; i < hits && !foe.isFainted() && !me.isFainted(); i++) {
            double attack = me.effectiveStat(Stat.ATK, foe, field);
            double defense = foe.effectiveStat(Stat.DEF, me, field) * (1.0 - ctx.getPierce());
            double critChance = me.getSpecies().getCritRate()
                    + me.getPassive().critChanceBonus(kind) + ctx.getCritBonus();
            boolean crit = ctx.isForcedCrit() || random.nextDouble() < critChance;

            double power = move.getPower();
            if (hits > 1) {
                power = power * 1.2 / hits;
            }
            double multiplier = typeMultiplier
                    * me.getPassive().outgoingDamageMultiplier(kind)
                    * foe.getPassive().incomingDamageMultiplier(kind, crit);
            if (crit) {
                multiplier *= GameRules.CRIT_MULTIPLIER;
            }
            int damage = DamageCalculator.toDamage(DamageCalculator.baseDamage(attack, defense) * power * multiplier);

            int dealt = foe.takeDamage(damage);
            ctx.addDamage(dealt);
            if (crit) {
                ctx.markCrit();
            }
            log.damage(foe, dealt, crit);
            foe.gainCharge();
            foe.getPassive().onAttacked(foe, me, dealt, kind, log);
        }
        if (!foe.isFainted()) {
            for (MoveEffect e : effects) {
                e.afterHit(ctx);
            }
        }
    }

    private void resolveKnockouts(Side actor) {
        List<Side> fainted = new ArrayList<>();
        for (Side side : Side.values()) {
            Combatant active = getActive(side);
            if (active.isFainted()) {
                fainted.add(side);
                log.add(EventType.FAINT, side, active.getName() + " fainted!", 0);
            }
        }
        boolean playerOut = remaining(Side.PLAYER) == 0;
        boolean opponentOut = remaining(Side.OPPONENT) == 0;
        if (playerOut && opponentOut) {
            finish(Outcome.DRAW, EndReason.KNOCKOUT);
            return;
        }
        if (playerOut) {
            finish(Outcome.OPPONENT_WIN, EndReason.KNOCKOUT);
            return;
        }
        if (opponentOut) {
            finish(Outcome.PLAYER_WIN, EndReason.KNOCKOUT);
            return;
        }
        if (actionCount >= GameRules.MAX_ACTIONS) {
            log.message("Turn limit reached. The winner is decided by remaining HP");
            double playerHp = hpRatio(Side.PLAYER);
            double opponentHp = hpRatio(Side.OPPONENT);
            if (Math.abs(playerHp - opponentHp) < 1e-9) {
                finish(Outcome.DRAW, EndReason.TURN_LIMIT);
            } else if (playerHp > opponentHp) {
                finish(Outcome.PLAYER_WIN, EndReason.TURN_LIMIT);
            } else {
                finish(Outcome.OPPONENT_WIN, EndReason.TURN_LIMIT);
            }
            return;
        }
        current = actor.other();
        if (fainted.isEmpty()) {
            beginTurn(current);
        } else {
            phase = Phase.WAITING_REPLACEMENT;
            pendingReplacement.addAll(fainted);
        }
    }

    private double hpRatio(Side side) {
        double sum = 0;
        for (Combatant c : teams.get(side.ordinal())) {
            sum += (double) c.getCurrentHp() / c.getMaxHp();
        }
        return sum;
    }

    private void finish(Outcome result, EndReason reason) {
        phase = Phase.FINISHED;
        outcome = result;
        endReason = reason;
        pendingReplacement.clear();
        String text;
        if (result == Outcome.PLAYER_WIN) {
            text = "The player wins!";
        } else if (result == Outcome.OPPONENT_WIN) {
            text = "The player is defeated";
        } else {
            text = "It's a draw!";
        }
        log.add(EventType.END, null, text, 0);
    }
}
