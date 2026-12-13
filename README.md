# HTTYD Dragon Battle

A turn-based, Pokémon-style battle game themed on *How to Train Your Dragon*, written in **Java 21+ / JavaFX**.
Course project for 2110215 Programming Methodology. Hatch dragon eggs with the coins you win, build a team
of 3 from 14 dragons in 3 classes, and fight a bot on three difficulty levels across 4 battlefields with trainer items.
Progress is saved automatically.

The code uses only what the course teaches: classes, inheritance, abstract classes, interfaces, `static final` constants,
`ArrayList` and arrays, lambdas, threads, and JavaFX built in code (no CSS file).

![menu](docs/screenshots/01_menu.png)

## How to run

You need **JDK 21 or newer** (the Gradle wrapper downloads a JDK 25 toolchain on the first build).

| Task | macOS / Linux | Windows |
|---|---|---|
| Play the game | `./gradlew run` | `gradlew.bat run` |
| Run the tests | `./gradlew test` | `gradlew.bat test` |
| Build the jar | `./gradlew jar` | `gradlew.bat jar` |
| Build the JavaDoc | `./gradlew javadoc` | `gradlew.bat javadoc` |

After `./gradlew jar` you get `build/libs/httyd-battle.jar`. It contains both the `.class` files and the `.java`
source files. Copy it to any folder and run:

```
java -jar httyd-battle.jar
```

JavaFX (Windows, Linux and Apple Silicon macOS) is bundled inside the jar, so no separate JavaFX install is needed. The save file lives at `~/.httyd-battle/save.txt`.

## Documentation

- [What changed in the course-scope version](docs/changes-course-scope.md)
- [Project report (PDF)](docs/report/dragon-battle-report.pdf)
- [User manual](docs/user-manual.md)
- [Design notes: OOP summary for the report](docs/design-notes.md)
- [All 14 dragons with stats and moves](docs/dragons-reference.md)
- [10-minute presentation script](docs/presentation-outline.md)
- UML diagrams: [`src/main/resources/UMLs/`](src/main/resources/UMLs) (PlantUML `.puml` + `.png`, generated from the compiled classes by `docs/tools/make_uml.py`)
- JavaDoc: [`docs/javadoc/index.html`](docs/javadoc/index.html). Enable GitHub Pages on the `/docs` folder and the link becomes
  `https://<user>.github.io/<repo>/javadoc/`

## Code layout

```
src/main/java/httyd/
  model/   dragon, skill (MoveEffect, PassiveSkill), item, field, player   <- data and rules, no GUI
  battle/  BattleEngine, Combatant, DamageCalculator, TypeChart ...      <- battle engine, no GUI
  bot/     BotStrategy + Random / Greedy / Smart
  data/    DragonRepository, GachaService, Profile, SaveManager
  fx/      JavaFX: every screen, Canvas drawing and sound
  app/     Main
src/main/resources/data/dragons.csv     <- 14 dragons
src/main/resources/sprites/<id>.png     <- dragon pictures
src/main/resources/sounds/<name>.wav    <- sound effects and music
src/test/java/httyd/                    <- JUnit 5 (124 tests in 19 test classes)
```

## Coins

Every player starts with 1000 coins and 3 starter dragons. One egg costs 50 coins (or 5 eggs at once).
Battles pay coins: a win gives 100, a draw 50 and a loss 25.

## Pictures and sounds

- Dragons: `src/main/resources/sprites/<id>.png`, where `<id>` is the first column of `dragons.csv`
  (for example `toothless.png`). They are loaded with `ClassLoader.getSystemResource` and face right;
  the game mirrors them for the opponent. Replace a file to change a dragon's look.
- Battlefields and the egg are drawn with simple shapes on a JavaFX `Canvas` (`BackgroundFactory`, `SpriteFactory`).
- Sounds: `src/main/resources/sounds/*.wav`, played with JavaFX `AudioClip`. `python docs/tools/make_sounds.py`
  regenerates them; you can also replace any file with your own `.wav` of the same name.

## Team rules

1. Do not change the Java/Gradle version on your own branch without telling the team.
2. Do not commit `build/`, `.gradle/` or `.idea/` (already covered by `.gitignore`).
3. Set your IDE to use the Gradle wrapper and JDK 25 (IntelliJ: Settings > Build Tools > Gradle).
