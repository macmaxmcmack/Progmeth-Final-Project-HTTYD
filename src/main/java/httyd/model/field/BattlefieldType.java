package httyd.model.field;

import httyd.model.dragon.DragonClass;
import httyd.model.dragon.Stat;

/**
 * The seven battlefields. Each one buffs some dragon classes and debuffs others.
 */
public enum BattlefieldType {
    PLAINS("Open Plains", "Plains",
            "No buffs or debuffs. A pure test of skill",
            new DragonClass[0], 0, 0, 0, new DragonClass[0], Stat.ATK, 0),
    THUNDERSTORM_PEAK("Thunderstorm Peak", "Thunderstorm Peak",
            "Strike: Atk +15%, Spd +10% | Boulder: Def -10%",
            new DragonClass[] {DragonClass.STRIKE}, 0.15, 0, 0.10,
            new DragonClass[] {DragonClass.BOULDER}, Stat.DEF, -0.10),
    VOLCANO_CRATER("Volcano Crater", "Volcano Crater",
            "Stoker: Atk +15%, Spd +10% | Tidal: Def -10%",
            new DragonClass[] {DragonClass.STOKER}, 0.15, 0, 0.10,
            new DragonClass[] {DragonClass.TIDAL}, Stat.DEF, -0.10),
    DEEP_CAVE("Deep Cave", "Deep Cave",
            "Boulder: Atk +15%, Def +15% | Sharp: Spd -10%",
            new DragonClass[] {DragonClass.BOULDER}, 0.15, 0.15, 0,
            new DragonClass[] {DragonClass.SHARP}, Stat.SPD, -0.10),
    DEEP_FOREST("Deep Forest", "Deep Forest",
            "Tracker & Sharp: Atk +15%, Spd +10% | Boulder: Spd -10%",
            new DragonClass[] {DragonClass.TRACKER, DragonClass.SHARP}, 0.15, 0, 0.10,
            new DragonClass[] {DragonClass.BOULDER}, Stat.SPD, -0.10),
    TOXIC_RUINS("Toxic Ruins", "Toxic Ruins",
            "Mystery: Atk +15%, Spd +10% | Sharp: Def -10%",
            new DragonClass[] {DragonClass.MYSTERY}, 0.15, 0, 0.10,
            new DragonClass[] {DragonClass.SHARP}, Stat.DEF, -0.10),
    OPEN_OCEAN("Open Ocean", "Open Ocean",
            "Tidal: Atk +15%, Spd +10% | Stoker: Atk -10%",
            new DragonClass[] {DragonClass.TIDAL}, 0.15, 0, 0.10,
            new DragonClass[] {DragonClass.STOKER}, Stat.ATK, -0.10);

    private final String displayName;
    private final String englishName;
    private final String description;
    private final DragonClass[] buffed;
    private final double buffAtk;
    private final double buffDef;
    private final double buffSpd;
    private final DragonClass[] debuffed;
    private final Stat debuffStat;
    private final double debuffValue;

    BattlefieldType(String displayName, String englishName, String description,
                    DragonClass[] buffed, double buffAtk, double buffDef, double buffSpd,
                    DragonClass[] debuffed, Stat debuffStat, double debuffValue) {
        this.displayName = displayName;
        this.englishName = englishName;
        this.description = description;
        this.buffed = buffed;
        this.buffAtk = buffAtk;
        this.buffDef = buffDef;
        this.buffSpd = buffSpd;
        this.debuffed = debuffed;
        this.debuffStat = debuffStat;
        this.debuffValue = debuffValue;
    }

    /** @return true if the class is in the array */
    private static boolean contains(DragonClass[] classes, DragonClass dragonClass) {
        for (DragonClass c : classes) {
            if (c == dragonClass) {
                return true;
            }
        }
        return false;
    }

    /** @return display name */
    public String getDisplayName() {
        return displayName;
    }

    /** @return English name */
    public String getEnglishName() {
        return englishName;
    }

    /** @return description of the buffs and debuffs */
    public String getDescription() {
        return description;
    }

    /**
     * Returns the multiplier this battlefield applies to a stat of a dragon class.
     *
     * @param dragonClass the class of the dragon
     * @param stat        the stat (HP is never changed)
     * @return a multiplier such as 1.15 or 0.9; 1.0 when unaffected
     */
    public double multiplier(DragonClass dragonClass, Stat stat) {
        double bonus = 0;
        if (contains(buffed, dragonClass)) {
            if (stat == Stat.ATK) {
                bonus += buffAtk;
            } else if (stat == Stat.DEF) {
                bonus += buffDef;
            } else if (stat == Stat.SPD) {
                bonus += buffSpd;
            }
        }
        if (contains(debuffed, dragonClass) && debuffStat == stat) {
            bonus += debuffValue;
        }
        return 1.0 + bonus;
    }

    /**
     * Returns the home battlefield of a dragon class, used by the Ultimate terrain shift.
     *
     * @param dragonClass the class
     * @return the home battlefield
     */
    public static BattlefieldType homeOf(DragonClass dragonClass) {
        switch (dragonClass) {
            case STRIKE:
                return THUNDERSTORM_PEAK;
            case STOKER:
                return VOLCANO_CRATER;
            case BOULDER:
                return DEEP_CAVE;
            case TRACKER:
            case SHARP:
                return DEEP_FOREST;
            case MYSTERY:
                return TOXIC_RUINS;
            default: // TIDAL
                return OPEN_OCEAN;
        }
    }
}
