package httyd.battle;

/**
 * One thing that happened in the battle. The engine produces these and the GUI draws them.
 */
public class BattleEvent {
    private final EventType type;
    private final Side side;
    private final String text;
    private final int value;

    /**
     * @param type  what kind of event it is
     * @param side  the side the event is about, or {@code null} for general messages
     * @param text  the message to show
     * @param value an amount such as damage or healing, otherwise 0
     */
    public BattleEvent(EventType type, Side side, String text, int value) {
        this.type = type;
        this.side = side;
        this.text = text;
        this.value = value;
    }

    /** @return what kind of event it is */
    public EventType getType() {
        return type;
    }

    /** @return the side the event is about, or {@code null} */
    public Side getSide() {
        return side;
    }

    /** @return the message to show */
    public String getText() {
        return text;
    }

    /** @return the amount such as damage or healing, otherwise 0 */
    public int getValue() {
        return value;
    }
}
