package httyd.model.skill;

import httyd.battle.AttackContext;

/**
 * Base class of all move effects. Every hook of {@link MoveEffect} does nothing here; a concrete
 * effect extends this class and overrides only the hooks it needs.
 */
public abstract class BaseMoveEffect implements MoveEffect {

    /** Only subclasses create effects. */
    protected BaseMoveEffect() {
    }

    @Override
    public void onUse(AttackContext ctx) {
    }

    @Override
    public void afterHit(AttackContext ctx) {
    }
}
