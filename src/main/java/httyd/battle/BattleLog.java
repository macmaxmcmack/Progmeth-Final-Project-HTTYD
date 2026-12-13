package httyd.battle;

import java.util.ArrayList;
import java.util.List;

/**
 * Collects the events of a battle. The engine, the moves and the passives write to it, and the
 * GUI reads and clears it after every action.
 */
public class BattleLog {
    private final List<BattleEvent> events = new ArrayList<>();

    /** Creates an empty log. */
    public BattleLog() {
    }

    /**
     * Adds a general message.
     *
     * @param text the message
     */
    public void message(String text) {
        add(EventType.MESSAGE, null, text, 0);
    }

    /**
     * Adds a status message about a dragon.
     *
     * @param who  the dragon the message is about
     * @param text the message
     */
    public void status(Combatant who, String text) {
        add(EventType.STATUS, who.getSide(), text, 0);
    }

    /**
     * Adds a damage event for the victim.
     *
     * @param victim the dragon that was hit
     * @param amount the damage dealt
     * @param crit   true if it was a critical hit
     */
    public void damage(Combatant victim, int amount, boolean crit) {
        add(crit ? EventType.CRIT : EventType.DAMAGE, victim.getSide(),
                victim.getName() + " takes " + amount + " damage" + (crit ? " (critical hit!)" : ""), amount);
    }

    /**
     * Adds a healing event.
     *
     * @param who    the dragon that healed
     * @param amount the HP restored
     */
    public void heal(Combatant who, int amount) {
        add(EventType.HEAL, who.getSide(), who.getName() + " recovers " + amount + " HP", amount);
    }

    /**
     * Adds a dodge event.
     *
     * @param defender the dragon that dodged
     */
    public void dodge(Combatant defender) {
        add(EventType.DODGE, defender.getSide(), defender.getName() + " dodged the attack!", 0);
    }

    /**
     * Adds an event of any type.
     *
     * @param type  one of the {@link EventType} constants
     * @param side  the side the event belongs to, or null for both
     * @param text  the message shown to the player
     * @param value a number for the GUI, such as the damage
     */
    public void add(int type, Side side, String text, int value) {
        events.add(new BattleEvent(type, side, text, value));
    }

    /**
     * Removes and returns all collected events.
     *
     * @return the events in the order they happened
     */
    public List<BattleEvent> drain() {
        List<BattleEvent> copy = new ArrayList<>(events);
        events.clear();
        return copy;
    }

    /** @return the events */
    public List<BattleEvent> getEvents() {
        return events;
    }
}
