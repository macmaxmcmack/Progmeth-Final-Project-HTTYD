package httyd.model.dragon;

/**
 * One of the four stats of a dragon. Like {@link Tier}, the four stats are fixed objects made once
 * in this class, so they can be compared with {@code ==}.
 */
public final class Stat {
    /** Hit points. */
    public static final Stat HP = new Stat(0, "HP", "HP");
    /** Attack. */
    public static final Stat ATK = new Stat(1, "ATK", "Attack");
    /** Defense. */
    public static final Stat DEF = new Stat(2, "DEF", "Defense");
    /** Speed. */
    public static final Stat SPD = new Stat(3, "SPD", "Speed");

    private final int index;
    private final String code;
    private final String displayName;

    private Stat(int index, String code, String displayName) {
        this.index = index;
        this.code = code;
        this.displayName = displayName;
    }

    /** @return all four stats */
    public static Stat[] all() {
        return new Stat[] {HP, ATK, DEF, SPD};
    }

    /**
     * Finds a stat by its short code, as written in dragons.csv.
     *
     * @param text "HP", "ATK", "DEF" or "SPD" (upper or lower case)
     * @return the stat
     * @throws IllegalArgumentException if the code is unknown
     */
    public static Stat parse(String text) {
        for (Stat s : all()) {
            if (s.code.equals(text.trim().toUpperCase())) {
                return s;
            }
        }
        throw new IllegalArgumentException("unknown stat " + text);
    }

    /** @return 0 to 3, the position in {@link #all()} */
    public int getIndex() {
        return index;
    }

    /** @return the short code, for example "ATK" */
    public String getCode() {
        return code;
    }

    /** @return the full name, for example "Attack" */
    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return code;
    }
}
