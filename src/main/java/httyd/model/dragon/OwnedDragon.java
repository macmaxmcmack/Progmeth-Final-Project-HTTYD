package httyd.model.dragon;

import httyd.model.GameRules;

/**
 * A dragon that belongs to the player: one species plus a unique id. It is the persistent part;
 * the temporary battle state lives in {@code httyd.battle.Combatant}.
 */
public final class OwnedDragon implements Comparable<OwnedDragon> {
    private final int id;
    private final DragonSpecies species;

    /**
     * Creates an owned dragon.
     *
     * @param id      unique id within the collection
     * @param species the species
     */
    public OwnedDragon(int id, DragonSpecies species) {
        this.id = id;
        this.species = species;
    }

    /** @return the unique id */
    public int getId() {
        return id;
    }

    /** @return the species */
    public DragonSpecies getSpecies() {
        return species;
    }

    /**
     * Returns the value of a stat (HP before the battle scale).
     *
     * @param stat the stat
     * @return the stat value
     */
    public int getStat(Stat stat) {
        return species.getBase(stat);
    }

    /** @return the HP the dragon has in a battle */
    public int getBattleHp() {
        return getStat(Stat.HP) * GameRules.HP_SCALE;
    }

    /** @return the number of Signature shots */
    public int getShotLimit() {
        return species.getShotLimit();
    }

    /**
     * Serialises this dragon into one line of the save file.
     *
     * @return text such as {@code 3,toothless}
     */
    public String toSaveString() {
        return id + "," + species.getId();
    }

    /**
     * Sort order of the collection: the rarest tier first, then by species name, then by id.
     *
     * @param other the dragon to compare with
     * @return negative if this dragon comes first, positive if it comes after
     */
    @Override
    public int compareTo(OwnedDragon other) {
        // tier index goes C=0, B=1, A=2, S=3, so a higher index is rarer
        int byTier = other.species.getTier().getIndex() - species.getTier().getIndex();
        if (byTier != 0) {
            return byTier;
        }
        int byName = species.getName().compareTo(other.species.getName());
        if (byName != 0) {
            return byName;
        }
        return id - other.id;
    }

    @Override
    public String toString() {
        return species.getShortName() + " #" + id;
    }
}
