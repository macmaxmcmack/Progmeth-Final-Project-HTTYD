# Design Notes (for the report and for presentation Q&A)

## 1. Architecture overview

Three layers, so the rules can be tested without opening a window:

| Layer | Packages | Responsibility | Depends on GUI? |
|---|---|---|---|
| Data / rules | `model.*`, `data` | Dragons, moves, passives, items, fields, players, profile, saving, egg hatching | No |
| Engine | `battle`, `bot` | `BattleEngine` runs the match and returns a list of `BattleEvent`s; bots decide through `BotStrategy` | No |
| Presentation | `fx`, `app` | JavaFX plays the `BattleEvent`s one by one as animations | n/a |

The GUI never computes rules. The player presses a button, `BattleSession.playerAction(...)` returns a
`List<BattleEvent>`, and `BattleScreen` plays them one at a time (typewriter text, HP bar, sounds) with an
`AnimationTimer`. Then the bot moves via `advanceBot()`.

## 2. Only course content

The code uses only what 2110215 teaches: classes and objects, inheritance, abstract classes, interfaces (constants
and abstract methods only), `static final` constants, `ArrayList` and arrays, static nested and inner classes, lambdas for event
handlers, `Comparable`, threads with `Platform.runLater`, `AnimationTimer`, JavaFX layouts and `Canvas` built in
code with inline `setStyle`, images and sounds loaded with `ClassLoader.getSystemResource`, `Scanner` for files,
and JUnit 5.

So there are no enums, records, sealed types, streams, `Optional`, method references, `switch` arrows, `var`,
`HashMap` / `Set`, CSS files or `Timeline`.

**Fixed sets of values without `enum`.** A small fixed set such as the four tiers is written as a normal class:

```java
public final class Tier {
    public static final Tier C = new Tier(0, "C", 45);
    public static final Tier B = new Tier(1, "B", 30);
    public static final Tier A = new Tier(2, "A", 18);
    public static final Tier S = new Tier(3, "S", 7);

    private Tier(int index, String label, int dropWeight) { ... }  // private: nobody can make a 5th tier
    public static Tier[] all() { return new Tier[] {C, B, A, S}; }
    public int getIndex() { return index; }
}
```

Because the constructor is `private`, these are the only `Tier` objects that exist, so `==` works
(`tier == Tier.S`). `getIndex()` gives each value a number 0, 1, 2 ..., which is used as an array index where something
belongs to each value (for example `Combatant.dots` has one slot per `DotType`). The same pattern is used for
`Stat`, `DragonClass`, `MoveKind`, `Difficulty`, `ItemType`, `Side`, `DotType` and `BattlefieldType`.
Lists of states that carry no data (`EventType`, `BattleEngine.PHASE_...`, `SoundPlayer.CLICK` ...) are plain
`public static final int` constants.

## 3. OOP against the grading rubric

### Inheritance (6)
| Example | Explanation |
|---|---|
| `Item` (abstract) -> `HealItem`, `ReloadItem`, `BuffItem`, `CleanseItem` | The base stores the name and description; each child defines what `use()` does |
| `Player` -> `BotPlayer` | A bot *is* a player that also has a `BotStrategy` and a `Difficulty`; it overrides `isBot()` |
| `AbstractPassive` -> `Passives.Conductor`, `DamageUp`, `SurviveOnce` ... (13 classes) | The base gives every hook a neutral body; each child overrides only the hooks it needs |
| `BaseMoveEffect` -> `DotEffect`, `StatDebuffEffect`, `SelfBuffEffect`, `HealSelfEffect` (4 classes) | Same idea for move effects: empty hooks in the base, one override per effect |
| `BattleAction` (abstract) -> `Attack`, `UseItem`, `Rest` | The three things a player can do in a turn |
| `ScreenPane` (abstract, extends JavaFX `StackPane`) -> `MenuScreen`, `EggScreen`, `CollectionScreen`, `TeamSelectScreen`, `FieldSelectScreen`, `BattleScreen`, `HowToScreen` | The base provides the background, the header bar, `onShow()` and `onHide()` |
| JavaFX `Canvas` -> `Arena`, `MessageBox`, `DragonTile`, `DragonDetailPane` | Custom-drawn widgets: each one paints itself |
| JavaFX `Button` -> `RetroButton`, `StackPane` -> `RetroPanel` | Our own look for buttons and panels |

### Interface (3)
| Interface | Implemented by | Why |
|---|---|---|
| `MoveEffect` | `BaseMoveEffect` and its 9 children | One move can combine several effects (`BURN:6:2+ATK_DOWN:15`) and the engine need not know each kind |
| `PassiveSkill` | `AbstractPassive` and its 13 children | Hooks such as `flatStatBonus`, `incomingDamageMultiplier`, `extraEffects` |
| `BotStrategy` | `RandomBotStrategy`, `GreedyBotStrategy`, `SmartBotStrategy` | Strategy pattern: the difficulty changes by swapping the object |
| `TextMeasure` | lambdas in `MessageBox`, `Draw` and `DrawTest` | `Draw.wrap` needs "how wide is this text"; the test passes a fake measure |
| `Comparable<OwnedDragon>` (Java) | `OwnedDragon` | `Collections.sort` lists the collection rarest first, then by name |

### Polymorphism (6)
- `item.use(target, log)`: the call is the same, but the behaviour (heal, reload, buff, cleanse) depends on the real type.
- `strategy.chooseAction(engine, side, random)`: the three bot levels decide differently.
- `effect.modifyAttack(ctx)` / `effect.onUse(ctx)` / `effect.afterHit(ctx)`: called on every effect of a move through `List<MoveEffect>`.
- `passive.outgoingDamageMultiplier(...)`, `passive.onAttacked(...)` and so on: the engine calls one interface for 13 different passives.
- `action instanceof BattleAction.Attack`: `BattleEngine.perform` handles each kind of action after a cast.
- `GameWindow.show(ScreenPane next)`: one method shows every screen and calls its own `onShow()` / `onHide()`.
- `player.isBot()`: `Player` returns false and `BotPlayer` overrides it to return true.

### Access modifiers (2)
- Every field is `private` and has a getter. Setters exist only where some code really changes the field from outside (for example `Profile.setCoins`); a `final` field is set once in the constructor and never has one. Other classes never touch a field directly.
- `protected` constructors in `Item`, `AbstractPassive` and `ScreenPane` can only be called by subclasses. `ScreenPane` keeps its fields `private`; its children use `getWindow()`, `getContext()`, `getContent()` and the `protected header(...)` helper.
- Package-private: `BotSupport` and `TileScroll` are only used inside their own package.
- `final` classes that cannot change after creation: `DragonSpecies`, `Move`, `OwnedDragon`.
- `private` constructors in `Tier`, `Stat`, `DragonClass` ... so only the `public static final` objects exist.
- Utility classes (`GameRules`, `TypeChart`, `Draw`, `Theme` ...) have a `private` constructor so nobody can create one.

## 4. Design patterns (good for the presentation)

Strategy (`BotStrategy`, `MoveEffect`, `PassiveSkill`), Factory (`EffectFactory`, `PassiveFactory`, `BotFactory`, `ItemType.create`),
a simple state machine (the `BattleEngine.PHASE_...` constants), and an event list that the GUI plays back (`BattleEvent`).

## 5. Decisions to tell the instructor

- **Features cut**: IV / Nature / Alpha, fusion stars, the coin shop, the Dex and the turn timer were removed so the
  team can explain every line. Every dragon of a species now has the same stats.
- **Smaller roster**: 3 classes instead of 7 and 14 dragons instead of 28. Strike stays (Toothless); Stoker and Tidal
  were chosen because fire and water make an easy triangle with lightning. Dragons from removed classes were moved to the
  closest class (Stormfly and Meatlug to Stoker, Speed Stinger and Snifflehunch to Strike).
- **Simpler attacks**: no armour pierce, no forced or bonus crits, no multi-hit moves, no dodge buffs and no damage
  reflection. An attack is one hit; crits come only from the dragon's own crit rate.
- **Type chart**: the HTTYD wiki has no official type chart, so we designed a type triangle (Strike > Tidal > Stoker > Strike, x1.5 / x0.67) in `TypeChart.beats`.
- **Source data**: Speed Stinger has Shot_Limit = 0 in the sheet but also has a Signature move, so it was changed to 4 in `dragons.csv`.
- **HP x3**: in-game HP is the base value x 3 (`GameRules.HP_SCALE`) so matches last long enough.
- **JavaFX**: menu-style screens use JavaFX controls; the battle arena, tiles and backdrops are drawn on a `Canvas`. The jar bundles JavaFX for Windows, Linux and Apple Silicon macOS, so `java -jar` works without installing JavaFX.
- **Java 21 bytecode** (`options.release = 21`) even though the build uses JDK 25, so the jar runs on JDK 21.
- **Art and sound**: every dragon is a PNG in `resources/sprites/`; backdrops and the egg are drawn with shapes; sounds are WAV files in `resources/sounds/` played with `AudioClip`.
- **Bot instead of PvP**: `BattleEngine` treats both sides the same, so PvP could be added later.

## 6. Testing

JUnit 5, 124 tests in 19 test classes: the damage formula, the type chart, statuses and buffs, the engine (KO,
forfeit, the 140-action limit, draw), items, effects and passives, egg hatching, the profile and coins, save and load
(including old save files), every bot level, sorting the collection (`compareTo`), GUI helpers (text wrapping,
pictures, message box), and `FullMatchSimulationTest`, which plays full matches (3 difficulties x 40 seeds) with random
legal actions and checks that the game never hangs and always ends with a result.
