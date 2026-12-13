# What changed: the course-scope version (2026-12-12)

The game was cut down so the team can explain every line, and rewritten to use only what 2110215 teaches.

## Features removed
| Removed | Why |
|---|---|
| IV, Nature, Alpha and grades | Every dragon of a species now has the same stats, so `OwnedDragon` is just an id and a species |
| Fusion and stars (Titan Wing) | Too many rules to explain |
| Coin shop (Top Up) | Coins now come only from battles |
| Dragon Dex | The collection screen is enough |
| Turn timer and match clock | Turns have no time limit |

## Java constructs replaced
| Before | Now |
|---|---|
| records (`BattleEvent`, `MatchSetup`, `BattleAction.*`) | normal classes with getters; `BattleAction` is an abstract class |
| sealed interface + pattern `switch` | `instanceof` and a cast |
| `switch` arrows | classic `case X:` with `return` or `break` |
| streams, `removeIf`, `forEach` | `for` loops (backwards when removing) |
| `Optional` | `null` |
| method references (`window::showMenu`) | lambdas (`() -> window.showMenu()`) |
| interface `default` methods | abstract classes `AbstractPassive` and `BaseMoveEffect` |
| `enum` with data (`Tier`, `Stat`, `DragonClass`, `MoveKind`, `Difficulty`, `ItemType`, `Side`, `DotType`, `BattlefieldType`) | a `final` class with a private constructor and one `public static final` object per value, plus `getIndex()` and a static `all()` |
| `enum` used as a simple list of states (`EventType`, battle phase / outcome / end reason, screen states, sounds) | `public static final int` constants |
| `switch` on an enum | `if` / `else if` with `==` (or a `switch` on the `int` constants) |
| `HashMap`, `HashSet`, `EnumMap`, `EnumSet` | `ArrayList` and arrays indexed by `getIndex()` |
| `BufferedReader`, `Files` | `Scanner`, `File`, `FileWriter` |
| `fx/retro.css` | inline `setStyle(...)` |
| `PauseTransition` | a `Thread` + `Platform.runLater` |
| pixel buffers (`Raster`, `Poly`, `WritableImage`) | shapes on a `Canvas`; dragons are PNG files |
| sound made in code with `javax.sound` | WAV files played with `AudioClip` |

## Other changes
- The jar now contains the `.java` sources next to the `.class` files.
- Tests: 124 in 19 classes (tests of removed features were deleted, a few new ones were added).
- Roster cut to 3 classes (Strike, Stoker, Tidal) and 14 dragons; 4 battlefields (Plains + one home field per class).
- Type chart is now a triangle: Strike > Tidal > Stoker > Strike, advantage x1.5, disadvantage x0.67.
- Removed from battle: dodge buffs, damage reflection, pierce, forced/bonus crits, sure-hit and multi-hit moves.
- Every field has a getter; setters only where something calls them.
- Old save files still load; the removed fields are ignored.

## How to regenerate the docs
- JavaDoc: `gradlew javadoc`, then copy `build/docs/javadoc/` over `docs/javadoc/`.
- UML: needs Graphviz and a JDK `bin` folder (for `javap`) on the PATH. Run `gradlew build`, then
  `python docs/tools/make_uml.py build/classes/java/main src/main/resources/UMLs <plantuml.jar>`.
- Dragon list: `python docs/tools/make_dragon_reference.py`.
- Sounds: `python docs/tools/make_sounds.py`.
