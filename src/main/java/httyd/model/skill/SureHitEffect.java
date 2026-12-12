package httyd.model.skill;

import httyd.battle.AttackContext;

/** The move can never be dodged. */
public class SureHitEffect extends BaseMoveEffect {
    @Override
    public void modifyAttack(AttackContext ctx) {
        ctx.setSureHit(true);
    }
}
