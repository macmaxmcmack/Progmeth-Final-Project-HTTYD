# User Manual: HTTYD Dragon Battle

## 1. Starting the game

Run `java -jar httyd-battle.jar` (JDK 21 or newer). The main menu appears. The game creates its save file at
`~/.httyd-battle/save.txt`. On the first launch you get **1000 coins and 3 starter dragons**.

![Main menu](screenshots/01_menu.png)

| Button | What it does |
|---|---|
| Battle a Bot | Choose a team, choose battlefields, then fight |
| Hatch a Dragon Egg | Spend 50 coins on a random new dragon |
| Dragon Collection | View your dragons, their stats, moves and passive skill |
| How to Play | In-game summary of the rules |
| Sound: On / Off | Toggle sound |
| Quit | Close the game |

## 2. Hatching eggs

Press **Open Egg (50)** for one egg, or **Open 5 Eggs (250)** for five. The egg shakes, cracks and reveals a dragon.
The species is random by tier:

| Tier | Chance |
|---|---|
| C (most common) | 45% |
| B | 30% |
| A | 18% |
| S (rarest) | 7% |

Every dragon of a species has the same stats. Coins come from battles: a win pays 100, a draw 50 and a loss 25.

![Egg screen](screenshots/02_egg.png)

## 3. Dragon collection

Your dragons are listed rarest first (S, A, B, C), then by name. Click one to see its class, tier,
HP / Attack / Defense / Speed, its three moves and its passive skill.

![Collection](screenshots/03_collection.png)

## 4. Preparing a battle

1. **Pick 3 dragons** (click the cards). Dragon 1 fights first; use Up / Down to reorder.
2. **Trainer items**, up to 2: Fresh Arctic Char (heals), Monstrous Fire Gel (reloads shots), Dragon Root Extract (+Atk),
   Gronckle Iron Dust (+Def), Dragon Nip (cleanses status effects).
3. **Bot difficulty**: Easy / Normal / Hard. Harder bots field rarer dragons and play smarter.
4. **Choose 2 battlefields** out of 4. The bot picks 1, and the game draws 1 of the 3 as the real battlefield.
   A battlefield makes some dragon classes stronger and others weaker.

![Team selection](screenshots/04_team.png)

With a full team, Up and Down change the order and Remove takes a dragon out:

![Full team](screenshots/04b_team_full.png)

![Field selection](screenshots/05_fields.png)

## 5. The battle screen

![Battle](screenshots/06_battle.png)

- The top-left box is the bot and the bottom-right box is you. Each shows HP, shots, ultimate charge and status
  effects (burn, poison, buffs, debuffs).
- You and the bot take turns. There is no time limit.

| Button | Effect |
|---|---|
| Basic Attack | Typeless, unlimited use |
| Signature | Stronger, can inflict status effects, costs 1 shot |
| Ultimate | Needs 4 charge points (you gain 1 when you hit and 1 when you are hit). The battlefield changes to your dragon's home terrain for 2 turns |
| Items | Use one item; it costs your turn |
| Rest & Reload | Skip the attack and regain 2 shots |
| Forfeit | Lose immediately |

When a dragon faints, pick the next one. "Skip >>" skips animations, and clicking the message box advances the text.
At the end you can press **Play Again** or **Main Menu**. Progress is saved automatically.

## 6. Rules and formulas

- Damage = Atk x 100 / (100 + Def) x move power x type multiplier (x1.5 / x0.67) x critical (x1.5)
- In battle a dragon's HP is its base HP x 3
- Dodge chance = Speed difference / 4 percent (max 25%)
- The faster dragon acts first
- Burn and poison take 5-8% of max HP per turn for 2 turns
- If the match is still going after 140 actions, the side with more HP remaining wins
- If both last dragons faint at the same time, the match is a draw

### Type chart

There are three classes, and they form a triangle like rock-paper-scissors:

Strike (lightning) > Tidal (water) > Stoker (fire) > Strike

Each class's home battlefield: Strike = Thunderstorm Peak, Stoker = Volcano Crater, Tidal = Open Ocean.
Open Plains is neutral.

The list of all 14 dragons is in [dragons-reference.md](dragons-reference.md).

## 7. Troubleshooting

| Problem | Fix |
|---|---|
| `UnsupportedClassVersionError` | Your JDK is older than 21. Install JDK 21 or newer |
| No sound | The machine has no audio device, or sound is switched off in the menu. The game still works |
| Want to start over | Close the game and delete `~/.httyd-battle/save.txt` |
