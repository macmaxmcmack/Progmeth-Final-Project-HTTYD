package httyd.model.skill;

import httyd.battle.BattleLog;
import httyd.battle.Combatant;
import httyd.model.dragon.Stat;
import java.util.ArrayList;
import java.util.List;

/**
 * Base class of all passives. It stores the name and the description, and gives every hook of
 * {@link PassiveSkill} a neutral body ("do nothing"). A concrete passive extends this class and
 * overrides only the hooks it needs.
 */
public abstract class AbstractPassive implements PassiveSkill {
    private final String name;
    private final String description;

    /**
     * @param name        English name
     * @param description description
     */
    protected AbstractPassive(String name, String description) {
        this.name = name;
        this.description = description;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public void onSwitchIn(Combatant self, BattleLog log) {
    }

    @Override
    public void onTurnStart(Combatant self, BattleLog log) {
    }

    @Override
    public double dodgeBonus(Combatant self) {
        return 0;
    }

    @Override
    public double flatStatBonus(Combatant self, Combatant foe, Stat stat) {
        return 0;
    }

    @Override
    public double statMultiplierOnOpponent(Stat stat) {
        return 1.0;
    }

    @Override
    public double outgoingDamageMultiplier(MoveKind kind) {
        return 1.0;
    }

    @Override
    public double incomingDamageMultiplier(MoveKind kind, boolean crit) {
        return 1.0;
    }

    @Override
    public double critChanceBonus(MoveKind kind) {
        return 0;
    }

    @Override
    public boolean attacksIgnoreDodge() {
        return false;
    }

    @Override
    public boolean immuneToDebuff(Stat stat) {
        return false;
    }

    @Override
    public List<MoveEffect> extraEffects(MoveKind kind) {
        return new ArrayList<>();
    }

    @Override
    public void onMoveUsed(Combatant self, MoveKind kind, BattleLog log) {
    }

    @Override
    public void onAttacked(Combatant self, Combatant attacker, int damage, MoveKind kind, BattleLog log) {
    }

    @Override
    public boolean preventFaint(Combatant self) {
        return false;
    }
}
