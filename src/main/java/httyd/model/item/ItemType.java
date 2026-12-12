package httyd.model.item;

import httyd.model.dragon.Stat;

/**
 * The five kinds of trainer item a player can pack. Each kind is a fixed object made once in this
 * class, so kinds can be compared with {@code ==}.
 */
public final class ItemType {
    /** Heals HP. */
    public static final ItemType ARCTIC_CHAR = new ItemType(0, "Fresh Arctic Char");
    /** Reloads shots. */
    public static final ItemType FIRE_GEL = new ItemType(1, "Monstrous Fire Gel");
    /** Raises Attack. */
    public static final ItemType DRAGON_ROOT = new ItemType(2, "Dragon Root Extract");
    /** Raises Defense. */
    public static final ItemType IRON_DUST = new ItemType(3, "Gronckle Iron Dust");
    /** Removes status effects. */
    public static final ItemType DRAGON_NIP = new ItemType(4, "Dragon Nip");

    private final int index;
    private final String name;

    private ItemType(int index, String name) {
        this.index = index;
        this.name = name;
    }

    /** @return all five kinds */
    public static ItemType[] all() {
        return new ItemType[] {ARCTIC_CHAR, FIRE_GEL, DRAGON_ROOT, IRON_DUST, DRAGON_NIP};
    }

    /** @return 0 to 4, the position in {@link #all()} */
    public int getIndex() {
        return index;
    }

    /** @return the item's name */
    public String getName() {
        return name;
    }

    /**
     * Makes a new item of this kind (each match gets fresh items).
     *
     * @return the item
     */
    public Item create() {
        if (this == ARCTIC_CHAR) {
            return new HealItem(name, name, 30);
        } else if (this == FIRE_GEL) {
            return new ReloadItem(name, name, 3);
        } else if (this == DRAGON_ROOT) {
            return new BuffItem(name, name, Stat.ATK, 20, 2);
        } else if (this == IRON_DUST) {
            return new BuffItem(name, name, Stat.DEF, 25, 2);
        } else {
            return new CleanseItem(name, name);
        }
    }

    @Override
    public String toString() {
        return name;
    }
}
