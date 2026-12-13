# 10-minute presentation script

| Time | Topic | What to show / say |
|---|---|---|
| 0:00-0:45 | Introduce the game | HTTYD theme, 14 dragons in 3 classes, bot opponent, eggs, 4 battlefields. Open the main menu |
| 0:45-1:45 | Demo 1: eggs and collection | Open an egg (tier chances), then the collection sorted rarest first (`OwnedDragon.compareTo`) |
| 1:45-4:00 | Demo 2: a full match | Team / items / difficulty / fields, then fight: type advantage, signature shots, ultimate changes the field, items, win / loss and coins |
| 4:00-5:00 | Architecture | The 3 layers: model and engine have no GUI code; the screen only plays back `BattleEvent`s (`src/main/resources/UMLs/08-battle-engine.png`) |
| 5:00-8:00 | The four OOP topics in real code | Inheritance: `Item` and its 4 children, `ScreenPane` and the screens. Interface: `MoveEffect`, `BotStrategy`. Polymorphism: `item.use(...)`, `strategy.chooseAction(...)`, `GameWindow.show(ScreenPane)`. Access: `private` HP with `takeDamage` / `heal`, `protected` constructors, package-private `BotSupport` |
| 8:00-9:00 | Tests and build | `gradlew test` passes (133 tests), `gradlew jar`, run the jar from a new empty folder |
| 9:00-10:00 | Wrap-up | Limits (self-designed type triangle, bot only), future work (PvP, more dragons) |

Likely questions
- Why is `MoveEffect` an interface and `BaseMoveEffect` an abstract class? The interface says what every effect can do;
  the abstract class gives empty bodies so each effect overrides only the hooks it needs.
- How does the bot choose its move? `BotPlayer` holds a `BotStrategy`; Easy, Normal and Hard are three classes that implement it.
- How do you test random things? The engine takes a `Random`; tests pass a seeded one or `StubRandom` so the result is always the same.
- How do `Tier.S`, `Stat.ATK` etc. work? Each is a `public static final` object made once inside its class. The constructor
  is `private`, so no other objects exist, and we can compare with `==`.
- Why arrays indexed by `getIndex()`? Each of those objects has a number 0, 1, 2 ..., so it can be the index of an array.
- How does the battle animation work? `BattleScreen` uses an `AnimationTimer` that plays one `BattleEvent` at a time.
