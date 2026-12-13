package httyd.model.skill;

import httyd.battle.BattleLog;
import httyd.battle.Combatant;
import httyd.battle.DotType;
import httyd.model.dragon.Stat;
import java.util.ArrayList;
import java.util.List;

/**
 * The concrete passive abilities. Each one is a small subclass of {@link AbstractPassive}; the
 * dragon database only chooses which one to use and with which numbers.
 */
public final class Passives {

    private Passives() {
    }

    /** Gains a short Atk bonus every time the owner is hit (Skrill). */
    public static class Conductor extends AbstractPassive {
        private final int flat;

        /**
         * Creates the passive.
         *
         * @param n    the passive name
         * @param d    the passive description
         * @param flat the flat stat bonus
         */
        public Conductor(String n, String d, int flat) {
            super(n, d);
            this.flat = flat;
        }

        @Override
        public void onAttacked(Combatant self, Combatant attacker, int damage, MoveKind kind, BattleLog log) {
            self.addModifier(Stat.ATK, 0, flat, 1, false);
            log.status(self, self.getName() + " charges lightning! Attack increased");
        }

        /** @return the flat */
        public int getFlat() {
            return flat;
        }
    }

    /** Permanently lowers one stat of the opposing dragon. */
    public static class Aura extends AbstractPassive {
        private final Stat stat;
        private final double percent;

        /**
         * Creates the passive.
         *
         * @param n       the passive name
         * @param d       the passive description
         * @param stat    the stat it affects
         * @param percent the percentage
         */
        public Aura(String n, String d, Stat stat, double percent) {
            super(n, d);
            this.stat = stat;
            this.percent = percent;
        }

        @Override
        public double statMultiplierOnOpponent(Stat other) {
            return other == stat ? 1.0 - percent / 100.0 : 1.0;
        }

        /** @return the stat */
        public Stat getStat() {
            return stat;
        }

        /** @return the percent */
        public double getPercent() {
            return percent;
        }
    }

    /** Gains Def every time the owner is hit, up to a limit. */
    public static class DefStack extends AbstractPassive {
        private final int flat;
        private final int maxTotal;
        private int total;

        /**
         * Creates the passive.
         *
         * @param n        the passive name
         * @param d        the passive description
         * @param flat     the flat stat bonus
         * @param maxTotal the most Defense it can gain
         */
        public DefStack(String n, String d, int flat, int maxTotal) {
            super(n, d);
            this.flat = flat;
            this.maxTotal = maxTotal;
        }

        @Override
        public void onAttacked(Combatant self, Combatant attacker, int damage, MoveKind kind, BattleLog log) {
            int gain = flat;
            if (total + gain <= maxTotal + 1) {
                total += gain;
                self.addModifier(Stat.DEF, 0, gain, -1, true);
            }
        }

        /** @return the flat */
        public int getFlat() {
            return flat;
        }

        /** @return the maxTotal */
        public int getMaxTotal() {
            return maxTotal;
        }

        /** @return the total */
        public int getTotal() {
            return total;
        }
    }

    /** Reduces all damage the owner receives. */
    public static class DamageReduction extends AbstractPassive {
        private final double percent;

        /**
         * Creates the passive.
         *
         * @param n       the passive name
         * @param d       the passive description
         * @param percent the percentage
         */
        public DamageReduction(String n, String d, double percent) {
            super(n, d);
            this.percent = percent;
        }

        @Override
        public double incomingDamageMultiplier(MoveKind kind) {
            return 1.0 - percent / 100.0;
        }

        /** @return the percent */
        public double getPercent() {
            return percent;
        }
    }

    /** The owner's attacks can never be dodged. */
    public static class NeverDodged extends AbstractPassive {
        /**
         * Creates the passive.
         *
         * @param n the passive name
         * @param d the passive description
         */
        public NeverDodged(String n, String d) {
            super(n, d);
        }

        @Override
        public boolean attacksIgnoreDodge() {
            return true;
        }
    }

    /** Flat Def bonus while the owner has low HP. */
    public static class LowHpDefense extends AbstractPassive {
        private final int flat;
        private final double thresholdPercent;

        /**
         * Creates the passive.
         *
         * @param n                the passive name
         * @param d                the passive description
         * @param flat             the flat stat bonus
         * @param thresholdPercent the HP percentage that turns it on
         */
        public LowHpDefense(String n, String d, int flat, double thresholdPercent) {
            super(n, d);
            this.flat = flat;
            this.thresholdPercent = thresholdPercent;
        }

        @Override
        public double flatStatBonus(Combatant self, Combatant foe, Stat stat) {
            boolean low = self.getCurrentHp() * 100.0 < self.getMaxHp() * thresholdPercent;
            return stat == Stat.DEF && low ? flat : 0;
        }

        /** @return the flat */
        public int getFlat() {
            return flat;
        }

        /** @return the thresholdPercent */
        public double getThresholdPercent() {
            return thresholdPercent;
        }
    }

    /** Flat Atk bonus when the owner is faster than the opponent. */
    public static class FasterAttack extends AbstractPassive {
        private final int flat;

        /**
         * Creates the passive.
         *
         * @param n    the passive name
         * @param d    the passive description
         * @param flat the flat stat bonus
         */
        public FasterAttack(String n, String d, int flat) {
            super(n, d);
            this.flat = flat;
        }

        @Override
        public double flatStatBonus(Combatant self, Combatant foe, Stat stat) {
            if (stat == Stat.ATK && foe != null
                    && self.getBaseStat(Stat.SPD) > foe.getBaseStat(Stat.SPD)) {
                return flat;
            }
            return 0;
        }

        /** @return the flat */
        public int getFlat() {
            return flat;
        }
    }

    /** Immune to reductions of one stat. */
    public static class DebuffImmunity extends AbstractPassive {
        private final Stat stat;

        /**
         * Creates the passive.
         *
         * @param n    the passive name
         * @param d    the passive description
         * @param stat the stat it affects
         */
        public DebuffImmunity(String n, String d, Stat stat) {
            super(n, d);
            this.stat = stat;
        }

        @Override
        public boolean immuneToDebuff(Stat other) {
            return other == stat;
        }

        /** @return the stat */
        public Stat getStat() {
            return stat;
        }
    }

    /** Every Signature move of the owner also poisons the target. */
    public static class PoisonSignature extends AbstractPassive {
        private final double percent;
        private final int turns;

        /**
         * Creates the passive.
         *
         * @param n       the passive name
         * @param d       the passive description
         * @param percent the percentage
         * @param turns   how many turns the poison lasts
         */
        public PoisonSignature(String n, String d, double percent, int turns) {
            super(n, d);
            this.percent = percent;
            this.turns = turns;
        }

        @Override
        public List<MoveEffect> extraEffects(MoveKind kind) {
            List<MoveEffect> result = new ArrayList<>();
            if (kind == MoveKind.SIGNATURE) {
                result.add(new DotEffect(DotType.POISON, percent, turns));
            }
            return result;
        }

        /** @return the percent */
        public double getPercent() {
            return percent;
        }

        /** @return the turns */
        public int getTurns() {
            return turns;
        }
    }

    /** A permanent flat bonus to one stat. */
    public static class FlatBonus extends AbstractPassive {
        private final Stat stat;
        private final int flat;

        /**
         * Creates the passive.
         *
         * @param n    the passive name
         * @param d    the passive description
         * @param stat the stat it affects
         * @param flat the flat stat bonus
         */
        public FlatBonus(String n, String d, Stat stat, int flat) {
            super(n, d);
            this.stat = stat;
            this.flat = flat;
        }

        @Override
        public double flatStatBonus(Combatant self, Combatant foe, Stat other) {
            return other == stat ? flat : 0;
        }

        /** @return the stat */
        public Stat getStat() {
            return stat;
        }

        /** @return the flat */
        public int getFlat() {
            return flat;
        }
    }

    /** The owner deals more damage with every attack. */
    public static class DamageUp extends AbstractPassive {
        private final double percent;

        /**
         * Creates the passive.
         *
         * @param n       the passive name
         * @param d       the passive description
         * @param percent the percentage
         */
        public DamageUp(String n, String d, double percent) {
            super(n, d);
            this.percent = percent;
        }

        @Override
        public double outgoingDamageMultiplier(MoveKind kind) {
            return 1.0 + percent / 100.0;
        }

        /** @return the percent */
        public double getPercent() {
            return percent;
        }
    }

    /** Survives one lethal hit with 1 HP. */
    public static class SurviveOnce extends AbstractPassive {
        private boolean used;

        /**
         * Creates the passive.
         *
         * @param n the passive name
         * @param d the passive description
         */
        public SurviveOnce(String n, String d) {
            super(n, d);
        }

        @Override
        public boolean preventFaint(Combatant self) {
            if (used) {
                return false;
            }
            used = true;
            return true;
        }

        /** @return the used */
        public boolean isUsed() {
            return used;
        }
    }

    /** A passive that does nothing; used when the database has no passive for a dragon. */
    public static class NoPassive extends AbstractPassive {
        /**
         * Creates the passive.
         */
        public NoPassive() {
            super("-", "No special ability");
        }
    }
}
