package httyd.model.player;

/**
 * Bot difficulty. Each level is a fixed object made once in this class, so levels can be compared
 * with {@code ==}.
 */
public final class Difficulty {
    /** Easy bot. */
    public static final Difficulty EASY = new Difficulty(0, "Easy", 60);
    /** Normal bot. */
    public static final Difficulty NORMAL = new Difficulty(1, "Normal", 100);
    /** Hard bot. */
    public static final Difficulty HARD = new Difficulty(2, "Hard", 160);

    private final int index;
    private final String displayName;
    private final int rarityPercent;

    private Difficulty(int index, String displayName, int rarityPercent) {
        this.index = index;
        this.displayName = displayName;
        this.rarityPercent = rarityPercent;
    }

    /** @return the three levels from easy to hard */
    public static Difficulty[] all() {
        return new Difficulty[] {EASY, NORMAL, HARD};
    }

    /** @return 0 to 2, the position in {@link #all()} */
    public int getIndex() {
        return index;
    }

    /** @return the name shown in the game */
    public String getDisplayName() {
        return displayName;
    }

    /** @return how much the chance of rare dragons is scaled, in percent (100 = normal egg odds) */
    public int getRarityPercent() {
        return rarityPercent;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
