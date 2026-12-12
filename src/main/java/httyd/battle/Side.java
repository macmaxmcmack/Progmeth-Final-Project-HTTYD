package httyd.battle;

/**
 * One of the two sides of a battle. There are exactly two {@code Side} objects, so sides can be
 * compared with {@code ==}. {@link #getIndex()} is 0 for the player and 1 for the opponent, which
 * the engine uses as an array index.
 */
public final class Side {
    /** The human player. */
    public static final Side PLAYER = new Side(0, "PLAYER");
    /** The bot. */
    public static final Side OPPONENT = new Side(1, "OPPONENT");

    private final int index;
    private final String name;

    private Side(int index, String name) {
        this.index = index;
        this.name = name;
    }

    /** @return both sides, player first */
    public static Side[] all() {
        return new Side[] {PLAYER, OPPONENT};
    }

    /** @return 0 for the player, 1 for the opponent */
    public int getIndex() {
        return index;
    }

    /** @return the other side */
    public Side other() {
        if (this == PLAYER) {
            return OPPONENT;
        }
        return PLAYER;
    }

    @Override
    public String toString() {
        return name;
    }

    /** @return the name */
    public String getName() {
        return name;
    }
}
