package httyd.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import httyd.model.dragon.DragonClass;
import httyd.model.dragon.DragonSpecies;
import httyd.model.dragon.OwnedDragon;
import httyd.model.dragon.Stat;
import httyd.model.dragon.Tier;
import httyd.model.skill.Move;
import httyd.model.skill.MoveKind;
import httyd.support.TestData;
import java.util.ArrayList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OwnedDragonTest {
    private DragonSpecies species;

    @BeforeEach
    void setUp() {
        species = TestData.species("t", DragonClass.STRIKE, 80, 90, 70, 60, 0.1, 6, "NONE", "NONE", "NONE");
    }

    @Test
    void battleHpIsBaseHpTimesThree() {
        OwnedDragon d = TestData.owned(1, species);
        assertEquals(80, d.getStat(Stat.HP));
        assertEquals(240, d.getBattleHp());
    }

    @Test
    void statsAndShotsComeFromTheSpecies() {
        OwnedDragon d = TestData.owned(1, species);
        assertEquals(90, d.getStat(Stat.ATK));
        assertEquals(70, d.getStat(Stat.DEF));
        assertEquals(60, d.getStat(Stat.SPD));
        assertEquals(6, d.getShotLimit());
    }

    @Test
    void saveStringIsIdAndSpecies() {
        assertEquals("7,t", TestData.owned(7, species).toSaveString());
    }

    @Test
    void rarerTierSortsFirstThenNameThenId() {
        DragonSpecies rare = speciesOfTier("zz", Tier.S);
        DragonSpecies common = speciesOfTier("aa", Tier.C);
        OwnedDragon rareDragon = new OwnedDragon(5, rare);
        OwnedDragon commonDragon = new OwnedDragon(1, common);
        assertTrue(rareDragon.compareTo(commonDragon) < 0);
        assertTrue(commonDragon.compareTo(rareDragon) > 0);
        // same species: the lower id comes first
        assertTrue(new OwnedDragon(1, rare).compareTo(new OwnedDragon(2, rare)) < 0);
    }

    private static DragonSpecies speciesOfTier(String id, Tier tier) {
        Move plain = new Move("Bite", "", MoveKind.TYPELESS, 1.0, false, new ArrayList<>());
        return new DragonSpecies(id, id, DragonClass.STRIKE, tier, 80, 80, 80, 80, 0.1, 3,
                plain, plain, plain, "Test passive", "", "NONE");
    }
}
