# What changed: docs updated for JavaFX (2026-12-11)

Only documentation changed. **No game code or tests were changed.** All 172 tests still pass.

## Why
After the port from Swing to JavaFX, several documents still described the old Swing version.
They are graded (Report: UML + JavaDoc, and the design explanation), so they had to match the code.

## What changed

| File / folder | Change |
|---|---|
| `README.md` | "Java 21+ / Swing" -> "Java 21+ / JavaFX"; `gui/` folder line -> `fx/`; says JavaFX is bundled inside the jar; lists `fx/retro.css`; test count 151 -> 172; sprites are real PNGs now (only sounds and backgrounds are generated); UML script needs Graphviz |
| `docs/javadoc/` | Rebuilt with `gradlew javadoc`. The old `gui` package is gone, the `fx` package is now included |
| `docs/uml/make_uml.py` | The GUI diagram now lists the JavaFX classes instead of the Swing ones. It is split in two diagrams, and JavaFX parent classes (`StackPane`, `Canvas`, `Application` ...) are drawn as grey boxes so inheritance is visible |
| `docs/uml/06-gui.png` | Now "window and screens": `FxApp`, `GameWindow`, `GameContext`, `ScreenPane` and every `...Screen` |
| `docs/uml/07-gui-widgets.png` | **New**: buttons, panels, the `Canvas` widgets (`Arena`, `MessageBox`, `DragonTile`, `DexTile`, `DragonDetailPane`), sprite/image helpers and `SoundPlayer` |
| `docs/uml/01-05` | Regenerated from the current code (small differences in `01-dragons` and `05-data`) |
| `docs/design-notes.md` | Swing names replaced (`ScreenPanel` -> `ScreenPane`, `BattlePanel` -> `BattleScreen`, ...); added the `Canvas` widgets as an inheritance example; "Swing instead of JavaFX" replaced by "JavaFX because the course requires it"; art note and test count updated |

## How to regenerate the docs yourself
- JavaDoc: `gradlew javadoc`, then copy `build/docs/javadoc/` over `docs/javadoc/`.
- UML: install Graphviz, make sure a JDK `bin` folder (for `javap`) is on the PATH, run `gradlew build`, then
  `python docs/uml/make_uml.py build/classes/java/main docs/uml`.

## Still to do before submitting
1. Build the jar (`gradlew jar`) and put it on GitHub (for example as a Release). Test it by copying it into a new empty folder and running `java -jar httyd-battle.jar`.
2. Write the report: user manual, UML pictures (`docs/uml/*.png`) and the JavaDoc link.
3. Record the presentation video (10 minutes or less).
4. Optional: add JUnit tests for `BattleLog`, `StatModifier`, `GameRules` and `Player` / `BotPlayer` (the rubric wants every logic class tested).
5. Optional: `docs/javafx-migration-plan.md` still shows some steps as "todo".
