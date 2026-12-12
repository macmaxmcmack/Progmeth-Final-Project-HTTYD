package httyd.model.skill;

/**
 * The three kinds of move every dragon has. Each kind is a fixed object made once in this class,
 * so kinds can be compared with {@code ==}.
 */
public final class MoveKind {
    /** The basic attack: no element, unlimited use. */
    public static final MoveKind TYPELESS = new MoveKind(0, "Basic Attack");
    /** The signature move: costs one shot. */
    public static final MoveKind SIGNATURE = new MoveKind(1, "Signature");
    /** The ultimate: needs a full charge. */
    public static final MoveKind ULTIMATE = new MoveKind(2, "Ultimate");

    private final int index;
    private final String displayName;

    private MoveKind(int index, String displayName) {
        this.index = index;
        this.displayName = displayName;
    }

    /** @return the three kinds */
    public static MoveKind[] all() {
        return new MoveKind[] {TYPELESS, SIGNATURE, ULTIMATE};
    }

    /** @return 0 to 2, the position in {@link #all()} */
    public int getIndex() {
        return index;
    }

    /** @return the name shown on the button */
    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
