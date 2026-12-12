package httyd.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import httyd.model.dragon.DragonClass;
import httyd.model.dragon.DragonSpecies;
import httyd.model.dragon.Stat;
import httyd.model.skill.MoveKind;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DragonRepositoryTest {
    private DragonRepository repo;

    @BeforeEach
    void setUp() {
        repo = DragonRepository.loadDefault();
    }

    @Test
    void containsFourteenDragons() {
        assertEquals(14, repo.size());
    }

    @Test
    void everyClassHasFourOrFiveDragons() {
        for (DragonClass c : DragonClass.all()) {
            int n = repo.byClass(c).size();
            assertTrue(n == 4 || n == 5, c.getEnglishName() + " has " + n);
        }
    }

    @Test
    void idsAreUnique() {
        List<String> ids = new ArrayList<>();
        for (DragonSpecies s : repo.all()) {
            assertFalse(ids.contains(s.getId()), "duplicate " + s.getId());
            ids.add(s.getId());
        }
    }

    @Test
    void statsAreInTheDesignedRange() {
        for (DragonSpecies s : repo.all()) {
            assertTrue(s.getBase(Stat.HP) >= 60 && s.getBase(Stat.HP) <= 99, s.getName() + " hp");
            assertTrue(s.getBase(Stat.ATK) >= 60 && s.getBase(Stat.ATK) <= 99, s.getName() + " atk");
            assertTrue(s.getBase(Stat.DEF) >= 60 && s.getBase(Stat.DEF) <= 99, s.getName() + " def");
            assertTrue(s.getBase(Stat.SPD) >= 60 && s.getBase(Stat.SPD) <= 99, s.getName() + " spd");
            assertTrue(s.getCritRate() > 0 && s.getCritRate() < 0.5, s.getName() + " crit");
            assertTrue(s.getShotLimit() > 0, s.getName() + " shots");
        }
    }

    @Test
    void everyDragonHasThreeMovesAndAWorkingPassive() {
        for (DragonSpecies s : repo.all()) {
            for (MoveKind kind : MoveKind.all()) {
                assertFalse(s.getMove(kind).getName().trim().isEmpty(), s.getName() + " " + kind);
            }
            assertEquals(MoveKind.ULTIMATE, s.getMove(MoveKind.ULTIMATE).getKind());
            assertFalse(s.createPassive().getName().trim().isEmpty());
            assertFalse(s.getPassiveDescription().trim().isEmpty());
        }
    }

    @Test
    void toothlessMatchesTheDatabase() {
        DragonSpecies t = repo.byId("toothless");
        assertEquals(DragonClass.STRIKE, t.getDragonClass());
        assertEquals(85, t.getBase(Stat.HP));
        assertEquals(95, t.getBase(Stat.ATK));
        assertEquals(98, t.getBase(Stat.SPD));
        assertEquals("Plasma Blast", t.getMove(MoveKind.SIGNATURE).getName());
        assertEquals(1, t.getMove(MoveKind.ULTIMATE).getEffects().size());
    }

    @Test
    void shortNameDropsTheBracket() {
        assertEquals("Toothless", repo.byId("toothless").getShortName());
        assertEquals("Skrill", repo.byId("skrill").getShortName());
    }

    @Test
    void unknownIdThrows() {
        assertThrows(NoSuchElementException.class, () -> repo.byId("godzilla"));
    }

    @Test
    void malformedLineIsRejected() {
        Scanner reader = new Scanner("header\nonly|three|columns\n");
        assertThrows(IllegalArgumentException.class, () -> DragonRepository.load(reader));
    }

    @Test
    void emptyFileGivesEmptyRepository() {
        DragonRepository empty = DragonRepository.load(new Scanner("header\n"));
        assertEquals(0, empty.size());
    }
}
