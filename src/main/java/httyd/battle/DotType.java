package httyd.battle;

/**
 * A damage-over-time status: burning or poison. The two kinds are fixed objects made once in this
 * class, so they can be compared with {@code ==}.
 */
public final class DotType {
    /** Fire damage over time. */
    public static final DotType BURN = new DotType(0, "Burning");
    /** Poison damage over time. */
    public static final DotType POISON = new DotType(1, "Poisoned");

    private final int index;
    private final String displayName;

    private DotType(int index, String displayName) {
        this.index = index;
        this.displayName = displayName;
    }

    /** @return both kinds */
    public static DotType[] all() {
        return new DotType[] {BURN, POISON};
    }

    /** @return 0 for burn, 1 for poison */
    public int getIndex() {
        return index;
    }

    /** @return the name shown in the game */
    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
