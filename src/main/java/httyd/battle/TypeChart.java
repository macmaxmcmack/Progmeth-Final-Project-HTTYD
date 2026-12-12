package httyd.battle;

import httyd.model.dragon.DragonClass;

/**
 * The type triangle. Each class beats one class and loses to the other, like rock-paper-scissors,
 * so there is no strongest class. An elemental move that hits a weakness deals 1.5 times the
 * damage; one that hits a resistance deals 0.67 times the damage.
 *
 * <pre>
 * Strike (lightning) &gt; Tidal (water) &gt; Stoker (fire) &gt; Strike
 * </pre>
 */
public final class TypeChart {
    /** Multiplier when the attacker's class is strong against the defender's. */
    public static final double ADVANTAGE = 1.5;
    /** Multiplier when the attacker's class is weak against the defender's. */
    public static final double DISADVANTAGE = 0.67;

    /**
     * Tells whether one class is strong against another.
     *
     * @param attacker the class of the attacking dragon
     * @param defender the class of the defending dragon
     * @return true if the attacker has the type advantage
     */
    public static boolean beats(DragonClass attacker, DragonClass defender) {
        // the type triangle: Strike beats Tidal, Tidal beats Stoker, Stoker beats Strike
        if (attacker == DragonClass.STRIKE) {
            return defender == DragonClass.TIDAL;
        } else if (attacker == DragonClass.TIDAL) {
            return defender == DragonClass.STOKER;
        } else {
            return defender == DragonClass.STRIKE;
        }
    }

    private TypeChart() {
    }

    /**
     * Returns the damage multiplier of an elemental move.
     *
     * @param attacker the class of the attacking dragon
     * @param defender the class of the defending dragon
     * @return 1.5, 0.67 or 1.0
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
