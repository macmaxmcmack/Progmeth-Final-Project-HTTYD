package httyd.battle;

import static org.junit.jupiter.api.Assertions.assertEquals;

import httyd.model.dragon.DragonClass;
import org.junit.jupiter.api.Test;

class TypeChartTest {

    @Test
    void advantageAndDisadvantageAreMirrored() {
        assertEquals(1.5, TypeChart.multiplier(DragonClass.STRIKE, DragonClass.TIDAL), 1e-9);
        assertEquals(0.67, TypeChart.multiplier(DragonClass.TIDAL, DragonClass.STRIKE), 1e-9);
    }

    @Test
    void sameClassIsNeutral() {
        for (DragonClass c : DragonClass.all()) {
            assertEquals(1.0, TypeChart.multiplier(c, c), 1e-9);
        }
    }

    @Test
    void triangleGoesStrikeTidalStokerStrike() {
        assertEquals(1.5, TypeChart.multiplier(DragonClass.TIDAL, DragonClass.STOKER), 1e-9);
        assertEquals(1.5, TypeChart.multiplier(DragonClass.STOKER, DragonClass.STRIKE), 1e-9);
    }

    @Test
    void everyClassBeatsOneAndLosesToOne() {
        for (DragonClass a : DragonClass.all()) {
            int wins = 0;
            int losses = 0;
            for (DragonClass b : DragonClass.all()) {
                double m = TypeChart.multiplier(a, b);
                if (m > 1.0) {
                    wins++;
                }
                if (m < 1.0) {
                    losses++;
                }
            }
            assertEquals(1, wins, a + " wins");
            assertEquals(1, losses, a + " losses");
        }
    }
}
