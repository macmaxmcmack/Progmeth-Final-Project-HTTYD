package httyd.battle;

import httyd.model.dragon.DragonClass;

/**
 * The elemental advantage table. Every class beats two classes, loses to two classes and is
 * neutral against the rest, so there is no strongest class. An elemental move that hits a
 * weakness deals 25% more damage; one that hits a resistance deals 20% less.
 *
 * <pre>
 * Strike &gt; Boulder, Tidal      Tracker &gt; Boulder, Strike
 * Boulder &gt; Sharp, Mystery     Tidal &gt; Stoker, Tracker
 * Sharp &gt; Stoker, Strike       Mystery &gt; Sharp, Tidal
 * Stoker &gt; Tracker, Mystery
 * </pre>
 */
public final class TypeChart {
    /** Multiplier when the attacker's class is strong against the defender's. */
    public static final double ADVANTAGE = 1.25;
    /** Multiplier when the attacker's class is weak against the defender's. */
    public static final double DISADVANTAGE = 0.8;

    /**
     * Tells whether one class is strong against another.
     *
     * @param attacker the class of the attacking dragon
     * @param defender the class of the defending dragon
     * @return true if the attacker has the type advantage
     */
    public static boolean beats(DragonClass attacker, DragonClass defender) {
        if (attacker == DragonClass.STRIKE) {
            return defender == DragonClass.BOULDER || defender == DragonClass.TIDAL;
        } else if (attacker == DragonClass.BOULDER) {
            return defender == DragonClass.SHARP || defender == DragonClass.MYSTERY;
        } else if (attacker == DragonClass.SHARP) {
            return defender == DragonClass.STOKER || defender == DragonClass.STRIKE;
        } else if (attacker == DragonClass.STOKER) {
            return defender == DragonClass.TRACKER || defender == DragonClass.MYSTERY;
        } else if (attacker == DragonClass.TRACKER) {
            return defender == DragonClass.BOULDER || defender == DragonClass.STRIKE;
        } else if (attacker == DragonClass.TIDAL) {
            return defender == DragonClass.STOKER || defender == DragonClass.TRACKER;
        } else {
            return defender == DragonClass.SHARP || defender == DragonClass.TIDAL;
        }
    }

    private TypeChart() {
    }

    /**
     * Returns the damage multiplier of an elemental move.
     *
     * @param attacker the class of the attacking dragon
     * @param defender the class of the defending dragon
     * @return 1.25, 0.8 or 1.0
     */
    public static double multiplier(DragonClass attacker, DragonClass defender) {
        if (beats(attacker, defender)) {
            return ADVANTAGE;
        }
        if (beats(defender, attacker)) {
            return DISADVANTAGE;
        }
        return 1.0;
    }
}
