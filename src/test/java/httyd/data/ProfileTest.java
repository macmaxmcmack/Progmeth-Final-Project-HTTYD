package httyd.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import httyd.battle.BattleEngine;
import httyd.model.GameRules;
import httyd.model.dragon.OwnedDragon;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ProfileTest {
    private DragonRepository repo;
    private GachaService gacha;
    private Profile profile;

    @BeforeEach
    void setUp() {
        repo = DragonRepository.loadDefault();
        gacha = new GachaService(repo, new Random(3));
        profile = Profile.createNew(gacha);
    }

    @Test
    void newProfileHasCoinsAndStarterDragons() {
        assertEquals(Profile.STARTING_COINS, profile.getCoins());
        assertEquals(Profile.STARTER_DRAGONS, profile.getDragons().size());
    }

    @Test
    void buyingAnEggCostsCoinsAndAddsADragon() {
        int before = profile.getDragons().size();
        OwnedDragon d = profile.buyEgg(gacha);
        assertEquals(Profile.STARTING_COINS - GameRules.EGG_PRICE, profile.getCoins());
        assertEquals(before + 1, profile.getDragons().size());
        assertNotNull(profile.find(d.getId()));
    }

    @Test
    void cannotBuyWithoutCoins() {
        profile.setCoins(10);
        assertFalse(profile.canAffordEgg());
        assertThrows(IllegalStateException.class, () -> profile.buyEgg(gacha));
    }

    @Test
    void buyingSeveralEggsCostsTheSumAndAddsEveryDragon() {
        profile.setCoins(1000);
        int before = profile.getDragons().size();
        List<OwnedDragon> hatched = profile.buyEggs(gacha, GameRules.MULTI_EGG_COUNT);
        assertEquals(GameRules.MULTI_EGG_COUNT, hatched.size());
        assertEquals(1000 - GameRules.EGG_PRICE * GameRules.MULTI_EGG_COUNT, profile.getCoins());
        assertEquals(before + GameRules.MULTI_EGG_COUNT, profile.getDragons().size());
        List<Integer> ids = new ArrayList<>();
        for (OwnedDragon d : hatched) {
            assertFalse(ids.contains(d.getId()), "duplicate id " + d.getId());
            ids.add(d.getId());
        }
    }

    @Test
    void buyingSeveralEggsIsAllOrNothing() {
        profile.setCoins(GameRules.EGG_PRICE * 5 - 1);
        int before = profile.getDragons().size();
        assertFalse(profile.canAffordEggs(5));
        assertThrows(IllegalStateException.class, () -> profile.buyEggs(gacha, 5));
        assertEquals(GameRules.EGG_PRICE * 5 - 1, profile.getCoins());
        assertEquals(before, profile.getDragons().size());
    }

    @Test
    void idsNeverRepeat() {
        profile.setCoins(1000);
        int a = profile.buyEgg(gacha).getId();
        int b = profile.buyEgg(gacha).getId();
        assertTrue(a != b);
    }

    @Test
    void findReturnsNullForAnUnknownId() {
        assertNull(profile.find(9999));
    }

    @Test
    void getDragonsReturnsACopy() {
        List<OwnedDragon> copy = profile.getDragons();
        copy.clear();
        assertEquals(Profile.STARTER_DRAGONS, profile.getDragons().size());
    }

    @Test
    void resultsPayCoinsAndCountRecord() {
        profile.setCoins(0);
        assertEquals(100, profile.recordResult(BattleEngine.OUTCOME_PLAYER_WIN));
        assertEquals(25, profile.recordResult(BattleEngine.OUTCOME_OPPONENT_WIN));
        assertEquals(50, profile.recordResult(BattleEngine.OUTCOME_DRAW));
        assertEquals(175, profile.getCoins());
        assertEquals(1, profile.getWins());
        assertEquals(1, profile.getLosses());
        assertEquals(1, profile.getDraws());
    }
}
