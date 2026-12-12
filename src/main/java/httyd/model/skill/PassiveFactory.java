package httyd.model.skill;

import httyd.model.dragon.Stat;

/**
 * Creates a fresh {@link PassiveSkill} object for one battle from the compact specification in
 * the dragon database, e.g. {@code REFLECT_DMG:15}. Passives keep their own counters, so every
 * dragon in every battle must get its own instance.
 */
public final class PassiveFactory {

    private PassiveFactory() {
    }

    /**
     * Builds a passive.
     *
     * @param spec        the specification text
     * @param name        English name
     * @param description description
     * @return a new passive instance
     * @throws IllegalArgumentException if the code is unknown
     */
    public static PassiveSkill create(String spec, String name, String description) {
        if (spec == null || spec.trim().isEmpty() || spec.equalsIgnoreCase("NONE")) {
            return new Passives.NoPassive();
        }
        String[] p = spec.split(":");
        String n = name;
        String d = description;
        String code = p[0].toUpperCase();
        if (code.equals("DODGE")) {
            return new Passives.DodgeUp(n, d, num(p, 1), (int) num(p, 2));
        } else if (code.equals("REFLECT_DMG")) {
            return new Passives.ReflectDamage(n, d, num(p, 1));
        } else if (code.equals("REFLECT_ATK")) {
            return new Passives.ReflectAttack(n, d, num(p, 1));
        } else if (code.equals("CONDUCTOR")) {
            return new Passives.Conductor(n, d, (int) num(p, 1));
        } else if (code.equals("CRIT_RESIST")) {
            return new Passives.CritResist(n, d, num(p, 1));
        } else if (code.equals("AURA")) {
            return new Passives.Aura(n, d, Stat.valueOf(p[1].toUpperCase()), num(p, 2));
        } else if (code.equals("SPARKS")) {
            return new Passives.SparksJet(n, d, (int) num(p, 1), (int) num(p, 2));
        } else if (code.equals("DEF_STACK")) {
            return new Passives.DefStack(n, d, (int) num(p, 1), (int) num(p, 2));
        } else if (code.equals("REDUCE_ALL")) {
            return new Passives.DamageReduction(n, d, num(p, 1));
        } else if (code.equals("LAZY")) {
            return new Passives.LazySlumber(n, d, num(p, 1));
        } else if (code.equals("NEVER_DODGED")) {
            return new Passives.NeverDodged(n, d);
        } else if (code.equals("LOWHP_DEF")) {
            return new Passives.LowHpDefense(n, d, (int) num(p, 1), num(p, 2));
        } else if (code.equals("FASTER_ATK")) {
            return new Passives.FasterAttack(n, d, (int) num(p, 1));
        } else if (code.equals("TYPELESS_CRIT")) {
            return new Passives.TypelessCrit(n, d, num(p, 1));
        } else if (code.equals("IMMUNE")) {
            return new Passives.DebuffImmunity(n, d, Stat.valueOf(p[1].toUpperCase()));
        } else if (code.equals("POISON_SIG")) {
            return new Passives.PoisonSignature(n, d, num(p, 1), (int) num(p, 2));
        } else if (code.equals("FLAT")) {
            return new Passives.FlatBonus(n, d, Stat.valueOf(p[1].toUpperCase()), (int) num(p, 2));
        } else if (code.equals("DMG_UP")) {
            return new Passives.DamageUp(n, d, num(p, 1));
        } else if (code.equals("SURVIVE")) {
            return new Passives.SurviveOnce(n, d);
        }
        throw new IllegalArgumentException("Unknown passive: " + spec);
    }

    private static double num(String[] parts, int index) {
        return index < parts.length ? Double.parseDouble(parts[index]) : 0;
    }
}
