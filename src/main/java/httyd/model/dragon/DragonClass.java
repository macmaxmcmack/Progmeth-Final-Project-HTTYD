package httyd.model.dragon;

/**
 * The three dragon classes. Each class is a fixed object made once in this class (the constructor
 * is private), so classes can be compared with {@code ==}.
 */
public final class DragonClass {
    /** Strike class: lightning and plasma dragons. */
    public static final DragonClass STRIKE = new DragonClass(0, "Strike", 0xF2C94C);
    /** Stoker class: fire dragons. */
    public static final DragonClass STOKER = new DragonClass(1, "Stoker", 0xE5533D);
    /** Tidal class: water and ice dragons. */
    public static final DragonClass TIDAL = new DragonClass(2, "Tidal", 0x3B8FD9);

    private final int index;
    private final String name;
    private final int colorRgb;

    private DragonClass(int index, String name, int colorRgb) {
        this.index = index;
        this.name = name;
        this.colorRgb = colorRgb;
    }

    /** @return all three classes */
    public static DragonClass[] all() {
        return new DragonClass[] {STRIKE, STOKER, TIDAL};
    }

    /**
     * Finds a class by its name, as written in dragons.csv.
     *
     * @param text for example "Strike" (upper or lower case)
     * @return the class
     * @throws IllegalArgumentException if the name is unknown
     */
    public static DragonClass parse(String text) {
        for (DragonClass c : all()) {
            if (c.name.equalsIgnoreCase(text.trim())) {
                return c;
            }
        }
        throw new IllegalArgumentException("unknown dragon class " + text);
    }

    /** @return 0 to 2, the position in {@link #all()} */
    public int getIndex() {
        return index;
    }

    /** @return the name, for example "Strike" */
    public String getEnglishName() {
        return name;
    }

    /** @return the name shown in the game */
    public String getDisplayName() {
        return name;
    }

    /** @return the colour of the class as 0xRRGGBB */
    public int getColorRgb() {
        return colorRgb;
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
