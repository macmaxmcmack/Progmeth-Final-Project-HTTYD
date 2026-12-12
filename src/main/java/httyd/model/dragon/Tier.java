package httyd.model.dragon;

/**
 * Rarity tier of a dragon species: C (most common), B, A or S (rarest).
 * <p>
 * There are exactly four tiers. Each one is a {@code public static final} object made once in this
 * class, and the constructor is private, so no other code can make a fifth tier. Because only these
 * four objects exist, tiers can be compared with {@code ==} (for example {@code tier == Tier.S}).
 */
public final class Tier {
    /** Most common tier. */
    public static final Tier C = new Tier(0, "C", 45);
    /** Common tier. */
    public static final Tier B = new Tier(1, "B", 30);
    /** Rare tier. */
    public static final Tier A = new Tier(2, "A", 18);
    /** Rarest tier. */
    public static final Tier S = new Tier(3, "S", 7);

    private final int index;
    private final String label;
    private final int dropWeight;

    private Tier(int index, String label, int dropWeight) {
        this.index = index;
        this.label = label;
        this.dropWeight = dropWeight;
    }

    /** @return all tiers from most common to rarest */
    public static Tier[] all() {
        return new Tier[] {C, B, A, S};
    }

    /**
     * Finds a tier by its letter.
     *
     * @param text "C", "B", "A" or "S"
     * @return the tier
     * @throws IllegalArgumentException if the letter is unknown
     */
    public static Tier parse(String text) {
        for (Tier t : all()) {
            if (t.label.equals(text.trim().toUpperCase())) {
                return t;
            }
        }
        throw new IllegalArgumentException("unknown tier " + text);
    }

    /** @return 0 for C up to 3 for S, so a higher number is rarer */
    public int getIndex() {
        return index;
    }

    /** @return the letter shown in the game */
    public String getLabel() {
        return label;
    }

    /** @return the chance (in percent) that an egg hatches a dragon of this tier */
    public int getDropWeight() {
        return dropWeight;
    }

    @Override
    public String toString() {
        return label;
    }
}
