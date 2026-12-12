package httyd.fx;

import httyd.model.dragon.OwnedDragon;
import httyd.model.item.ItemType;
import httyd.model.player.Difficulty;
import java.util.List;

/**
 * The player's choices before a match: the team, the items and the bot difficulty.
 */
public class MatchSetup {
    private final List<OwnedDragon> team;
    private final List<ItemType> items;
    private final Difficulty difficulty;

    /**
     * @param team       the dragons in battle order
     * @param items      the chosen trainer items
     * @param difficulty the bot difficulty
     */
    public MatchSetup(List<OwnedDragon> team, List<ItemType> items, Difficulty difficulty) {
        this.team = team;
        this.items = items;
        this.difficulty = difficulty;
    }

    /** @return the dragons in battle order */
    public List<OwnedDragon> getTeam() {
        return team;
    }

    /** @return the chosen trainer items */
    public List<ItemType> getItems() {
        return items;
    }

    /** @return the bot difficulty */
    public Difficulty getDifficulty() {
        return difficulty;
    }
}
