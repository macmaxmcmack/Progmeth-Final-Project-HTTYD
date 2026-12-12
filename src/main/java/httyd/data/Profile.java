package httyd.data;

import httyd.battle.BattleEngine;
import httyd.model.GameRules;
import httyd.model.dragon.OwnedDragon;
import java.util.ArrayList;
import java.util.List;

/**
 * Everything the player owns: coins, the dragon collection and the win/loss record.
 */
public class Profile {
    /** Coins given to a new player. */
    public static final int STARTING_COINS = 100;
    /** Number of free starter dragons. */
    public static final int STARTER_DRAGONS = 3;
    private static final int WIN_REWARD = 60;
    private static final int DRAW_REWARD = 25;
    private static final int LOSS_REWARD = 20;

    private int coins;
    private int nextId;
    private int wins;
    private int losses;
    private int draws;
    private final List<OwnedDragon> dragons = new ArrayList<>();

    /** Creates an empty profile; use {@link #createNew} for a new player. */
    public Profile() {
        this.nextId = 1;
    }

    /**
     * Creates a new player's profile with starter coins and three free dragons.
     *
     * @param gacha the egg service
     * @return the profile
     */
    public static Profile createNew(GachaService gacha) {
        Profile profile = new Profile();
        profile.coins = STARTING_COINS;
        for (int i = 0; i < STARTER_DRAGONS; i++) {
            profile.add(gacha.rollDragon(profile.nextId++));
        }
        return profile;
    }

    /** @return the coins */
    public int getCoins() {
        return coins;
    }

    /** @param coins the new amount, not negative */
    public void setCoins(int coins) {
        this.coins = Math.max(0, coins);
    }

    /** @return number of wins */
    public int getWins() {
        return wins;
    }

    /** @return number of losses */
    public int getLosses() {
        return losses;
    }

    /** @return number of draws */
    public int getDraws() {
        return draws;
    }

    /**
     * Restores the win/loss record from a save file.
     *
     * @param wins   wins
     * @param losses losses
     * @param draws  draws
     */
    public void setRecord(int wins, int losses, int draws) {
        this.wins = wins;
        this.losses = losses;
        this.draws = draws;
    }

    /** @return the next free dragon id */
    public int getNextId() {
        return nextId;
    }

    /** @param nextId the next free dragon id (used when loading) */
    public void setNextId(int nextId) {
        this.nextId = nextId;
    }

    /** @return a copy of the collection, so callers cannot change it */
    public List<OwnedDragon> getDragons() {
        return new ArrayList<>(dragons);
    }

    /**
     * Adds a dragon to the collection.
     *
     * @param dragon the dragon
     */
    public void add(OwnedDragon dragon) {
        dragons.add(dragon);
        nextId = Math.max(nextId, dragon.getId() + 1);
    }

    /**
     * Finds a dragon by id.
     *
     * @param id the dragon id
     * @return the dragon, or {@code null} if it is not in the collection
     */
    public OwnedDragon find(int id) {
        for (OwnedDragon d : dragons) {
            if (d.getId() == id) {
                return d;
            }
        }
        return null;
    }

    /** @return true if the player can pay for an egg */
    public boolean canAffordEgg() {
        return coins >= GameRules.EGG_PRICE;
    }

    /**
     * Pays for an egg and adds the dragon that hatches.
     *
     * @param gacha the egg service
     * @return the new dragon
     * @throws IllegalStateException if the player has too few coins
     */
    public OwnedDragon buyEgg(GachaService gacha) {
        if (!canAffordEgg()) {
            throw new IllegalStateException("not enough coins");
        }
        coins -= GameRules.EGG_PRICE;
        OwnedDragon dragon = gacha.rollDragon(nextId++);
        dragons.add(dragon);
        return dragon;
    }

    /**
     * @param count how many eggs
     * @return true if the player can pay for that many eggs at once
     */
    public boolean canAffordEggs(int count) {
        return count > 0 && coins >= GameRules.EGG_PRICE * count;
    }

    /**
     * Pays for several eggs at once and adds all the dragons that hatch. Either all of them are
     * bought or none (when the coins are not enough).
     *
     * @param gacha the egg service
     * @param count how many eggs to open
     * @return the new dragons, in the order they hatched
     * @throws IllegalStateException if the player has too few coins
     */
    public List<OwnedDragon> buyEggs(GachaService gacha, int count) {
        if (!canAffordEggs(count)) {
            throw new IllegalStateException("not enough coins");
        }
        List<OwnedDragon> hatched = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            hatched.add(buyEgg(gacha));
        }
        return hatched;
    }

    /**
     * Records the result of a match and pays the coin reward.
     *
     * @param outcome the outcome from the player's point of view
     * @return the coins earned
     */
    public int recordResult(int outcome) {
        int reward;
        if (outcome == BattleEngine.OUTCOME_PLAYER_WIN) {
            wins++;
            reward = WIN_REWARD;
        } else if (outcome == BattleEngine.OUTCOME_OPPONENT_WIN) {
            losses++;
            reward = LOSS_REWARD;
        } else {
            draws++;
            reward = DRAW_REWARD;
        }
        coins += reward;
        return reward;
    }

    /** @param wins the new wins */
    public void setWins(int wins) {
        this.wins = wins;
    }

    /** @param losses the new losses */
    public void setLosses(int losses) {
        this.losses = losses;
    }

    /** @param draws the new draws */
    public void setDraws(int draws) {
        this.draws = draws;
    }
}
