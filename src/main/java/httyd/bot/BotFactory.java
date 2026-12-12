package httyd.bot;

import httyd.data.DragonRepository;
import httyd.data.GachaService;
import httyd.model.dragon.DragonSpecies;
import httyd.model.dragon.OwnedDragon;
import httyd.model.field.BattlefieldType;
import httyd.model.item.Item;
import httyd.model.item.ItemType;
import httyd.model.player.BotPlayer;
import httyd.model.player.Difficulty;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Builds a computer opponent: its deck, its items, its strategy and its favourite battlefield.
 */
public final class BotFactory {

    private BotFactory() {
    }

    /**
     * Creates a bot opponent.
     *
     * @param difficulty the difficulty
     * @param repository the species database
     * @param random     the random source
     * @return a bot with a random deck of three different dragons and two items
     */
    public static BotPlayer create(Difficulty difficulty, DragonRepository repository, Random random) {
        GachaService gacha = new GachaService(repository, random);
        List<OwnedDragon> team = new ArrayList<>();
        int id = 1000;
        while (team.size() < 3) {
            DragonSpecies species = gacha.pickSpecies(difficulty.getRarityPercent());
            if (hasSpecies(team, species)) {
                continue; // the three dragons must be different
            }
            team.add(new OwnedDragon(id++, species));
        }
        List<ItemType> types = new ArrayList<>();
        for (ItemType type : ItemType.values()) {
            types.add(type);
        }
        List<Item> bag = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            bag.add(types.remove(random.nextInt(types.size())).create());
        }
        BotStrategy strategy;
        if (difficulty == Difficulty.EASY) {
            strategy = new RandomBotStrategy();
        } else if (difficulty == Difficulty.NORMAL) {
            strategy = new GreedyBotStrategy();
        } else {
            strategy = new SmartBotStrategy();
        }
        return new BotPlayer(strategy.getName(), team, bag, strategy, difficulty);
    }

    /**
     * Lets the bot pick one battlefield: the home field of its first dragon, or a random one.
     *
     * @param bot    the bot
     * @param random the random source
     * @return the chosen battlefield
     */
    public static BattlefieldType pickField(BotPlayer bot, Random random) {
        if (random.nextInt(100) < 60) {
            return BattlefieldType.homeOf(bot.getTeam().get(0).getSpecies().getDragonClass());
        }
        BattlefieldType[] all = BattlefieldType.values();
        return all[random.nextInt(all.length)];
    }

    private static boolean hasSpecies(List<OwnedDragon> team, DragonSpecies species) {
        for (OwnedDragon d : team) {
            if (d.getSpecies() == species) {
                return true;
            }
        }
        return false;
    }
}
