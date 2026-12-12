package httyd.battle;

/**
 * The kinds of {@link BattleEvent}, as number constants. The battle screen uses a {@code switch}
 * on these numbers to choose the animation and sound for each event.
 */
public final class EventType {
    /** Plain text. */
    public static final int MESSAGE = 0;
    /** A dragon lost HP. */
    public static final int DAMAGE = 1;
    /** A critical hit. */
    public static final int CRIT = 2;
    /** An attack was dodged. */
    public static final int DODGE = 3;
    /** A dragon got HP back. */
    public static final int HEAL = 4;
    /** A status effect or buff changed. */
    public static final int STATUS = 5;
    /** A dragon fainted. */
    public static final int FAINT = 6;
    /** A new dragon entered the battle. */
    public static final int SWITCH_IN = 7;
    /** The battlefield changed. */
    public static final int FIELD = 8;
    /** An item was used. */
    public static final int ITEM = 9;
    /** A dragon rested. */
    public static final int REST = 10;
    /** Damage was reflected back. */
    public static final int REFLECT = 11;
    /** The match ended. */
    public static final int END = 12;

    private EventType() {
    }
}
