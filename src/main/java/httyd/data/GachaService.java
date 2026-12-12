package httyd.data;

import httyd.model.dragon.DragonSpecies;
import httyd.model.dragon.OwnedDragon;
import httyd.model.dragon.Tier;
import java.util.List;
import java.util.Random;

/**
 * The dragon egg: rolls a species by rarity.
 */
public class GachaService {
    private final DragonRepository repository;
    private final Random random;

    /**
     * @param repository the species database
     * @param random     the random source
     */
    public GachaService(DragonRepository repository, Random random) {
        this.repository = repository;
        this.random = random;
    }

    /**
     * Works out the relative weight of every species. The weight of a species is its tier weight
     * divided by the number of species of that tier, so a tier is as common as its weight says.
     */
    private double[] weights(int rarityPercent) {
        List<DragonSpecies> all = repository.all();
        double[] weights = new double[all.size()];
        for (int i = 0; i < all.size(); i++) {
            Tier tier = all.get(i).getTier();
            int sameTier = 0;
            for (DragonSpecies other : all) {
                if (other.getTier() == tier) {
                    sameTier++;
                }
            }
            double weight = tier.getDropWeight() / (double) sameTier;
            boolean rare = tier == Tier.S || tier == Tier.A;
            if (rare) {
                weights[i] = weight * rarityPercent / 100.0;
            } else {
                weights[i] = weight * 100.0 / rarityPercent;
            }
        }
        return weights;
    }

    /**
     * Picks a species.
     *
     * @param rarityPercent 100 for normal rates; above 100 favours S and A tiers, below 100 favours B and C
     * @return the species
     */
    public DragonSpecies pickSpecies(int rarityPercent) {
        List<DragonSpecies> all = repository.all();
        double[] weights = weights(rarityPercent);
        double total = 0;
        for (double w : weights) {
            total += w;
        }
        double roll = random.nextDouble() * total;
        for (int i = 0; i < weights.length; i++) {
            roll -= weights[i];
            if (roll < 0) {
                return all.get(i);
            }
        }
        return all.get(all.size() - 1);
    }

    /**
     * Hatches a dragon from an egg.
     *
     * @param id the id for the new dragon
     * @return the new dragon
     */
    public OwnedDragon rollDragon(int id) {
        return new OwnedDragon(id, pickSpecies(100));
    }

    /** @return the repository */
    public DragonRepository getRepository() {
        return repository;
    }

    /** @return the random */
    public Random getRandom() {
        return random;
    }
}
