package httyd.battle;

import httyd.model.skill.MoveKind;

/**
 * What a side can do on its turn. Only one action is allowed per turn. There are three kinds,
 * each a subclass: {@link Attack}, {@link UseItem} and {@link Rest}.
 */
public abstract class BattleAction {

    /** Only the three subclasses create actions. */
    protected BattleAction() {
    }

    /** Attack with one of the three moves. */
    public static class Attack extends BattleAction {
        private final MoveKind kind;

        /** @param kind which move */
        public Attack(MoveKind kind) {
            this.kind = kind;
        }

        /** @return which move */
        public MoveKind getKind() {
            return kind;
        }

        @Override
        public String toString() {
            return "Attack " + kind;
        }
    }

    /** Use a trainer item from the bag. It costs the whole turn. */
    public static class UseItem extends BattleAction {
        private final int bagIndex;

        /** @param bagIndex index in the bag */
        public UseItem(int bagIndex) {
            this.bagIndex = bagIndex;
        }

        /** @return index in the bag */
        public int getBagIndex() {
            return bagIndex;
        }

        @Override
        public String toString() {
            return "UseItem " + bagIndex;
        }
    }

    /** Skip the attack and reload shots. */
    public static class Rest extends BattleAction {
        /** Creates a rest action. */
        public Rest() {
        }

        @Override
        public String toString() {
            return "Rest";
        }
    }
}
