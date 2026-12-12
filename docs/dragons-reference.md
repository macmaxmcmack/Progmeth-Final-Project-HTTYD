# Dragon Reference

Generated from `src/main/resources/data/dragons.csv` by `docs/tools/make_dragon_reference.py`. Edit the CSV, not this page.

14 dragons. Tiers: S (rarest), A, B, C (most common). Shots = how many Signature moves a dragon can fire before it must rest. Stats are the base values from the CSV (in battle, HP is multiplied by 3). The code in backticks is the move-effect spec read by the game.

## Overview

| Dragon | Class | Tier | HP | Atk | Def | Spd | Crit | Shots | Passive |
|---|---|---|--:|--:|--:|--:|--:|--:|---|
| Skrill | Strike | S | 86 | 94 | 82 | 92 | 22% | 4 | Conductor |
| Toothless (Night Fury) | Strike | S | 85 | 95 | 75 | 98 | 20% | 6 | Night Fury Precision |
| Light Fury | Strike | A | 80 | 88 | 72 | 96 | 18% | 6 | Light Speed |
| Speed Stinger | Strike | B | 72 | 79 | 70 | 95 | 18% | 4 | Water Runner |
| Snifflehunch | Strike | C | 68 | 66 | 68 | 72 | 10% | 6 | Survival Instinct |
| Fireworm Queen | Stoker | S | 92 | 93 | 88 | 75 | 14% | 10 | Blazing Radiance |
| Hookfang (Monstrous Nightmare) | Stoker | A | 82 | 91 | 76 | 80 | 15% | 10 | Fire Jacket |
| Stormfly (Deadly Nadder) | Stoker | A | 82 | 88 | 80 | 86 | 24% | 6 | Keen Senses |
| Meatlug (Gronckle) | Stoker | B | 90 | 72 | 96 | 62 | 8% | 6 | Mineral Digestion |
| Terrible Terror | Stoker | C | 62 | 68 | 60 | 84 | 25% | 5 | Pack Survivor |
| Bewilderbeast | Tidal | S | 99 | 96 | 95 | 60 | 10% | 8 | Alpha Armor |
| Scauldron | Tidal | A | 88 | 86 | 84 | 76 | 12% | 14 | Oleander Venom |
| Thunderdrum (Thornado) | Tidal | A | 85 | 88 | 82 | 78 | 14% | 6 | Deafening Roar |
| Seashocker | Tidal | B | 80 | 82 | 76 | 82 | 15% | 6 | Echolocation |

## Strike

### Skrill  (tier S)

- **Stats:** HP 86 | Atk 94 | Def 82 | Spd 92 | Crit 22% | 4 shots
- **Basic attack:** Metallic Wing Slash
- **Signature:** Lightning Channel (power 1.2) `SPD_DOWN:25`  
  Fires a high-voltage bolt that shocks the target and lowers its Speed by 25%
- **Ultimate:** Thunderstorm Cataclysm (power 2.3, elemental)  
  Draws in lightning for one enormous electrical blast on a single target
- **Passive:** Conductor `CONDUCTOR:5`  
  Charges up whenever hit: +5 Attack on the next turn
- **Picture file:** `sprites/skrill.png`

### Toothless (Night Fury)  (tier S)

- **Stats:** HP 85 | Atk 95 | Def 75 | Spd 98 | Crit 20% | 6 shots
- **Basic attack:** Dive Bomb & Tail Swipe
- **Signature:** Plasma Blast (power 1.4)  
  A highly accurate plasma bolt that hits hard
- **Ultimate:** Alpha Lightning Strike (power 2.0, elemental) `SELF_FLAT:SPD:10`  
  A single devastating lightning strike that raises own Speed by 10
- **Passive:** Night Fury Precision `DMG_UP:10`  
  Every attack deals 10% more damage
- **Picture file:** `sprites/toothless.png`

### Light Fury  (tier A)

- **Stats:** HP 80 | Atk 88 | Def 72 | Spd 96 | Crit 18% | 6 shots
- **Basic attack:** Acrobatic Claw Strike
- **Signature:** Superheated Plasma (power 1.2) `BURN:5:2`  
  Superheated plasma that inflicts Burn, draining 5% HP for 2 turns
- **Ultimate:** Vapor Cloak Strike (power 2.0, elemental)  
  Breathes fire through a vapor cloak and strikes a single target hard
- **Passive:** Light Speed `FASTER_ATK:8`  
  +8 Attack while faster than the opponent
- **Picture file:** `sprites/light_fury.png`

### Speed Stinger  (tier B)

- **Stats:** HP 72 | Atk 79 | Def 70 | Spd 95 | Crit 18% | 4 shots
- **Basic attack:** Rapid Raptor Claw
- **Signature:** Paralyzing Stinger Strike (power 1.2) `SPD_DOWN:35`  
  Stabs with its venomous tail stinger, instantly lowering enemy Speed by 35%
- **Ultimate:** Overdrive Hyper Sprint (power 2.0, elemental)  
  Dashes at high speed and slams into a single target
- **Passive:** Water Runner `IMMUNE:SPD`  
  Water Runner: immune to every kind of Speed reduction
- **Picture file:** `sprites/speed_stinger.png`

### Snifflehunch  (tier C)

- **Stats:** HP 68 | Atk 66 | Def 68 | Spd 72 | Crit 10% | 6 shots
- **Basic attack:** Chin Horn Jab
- **Signature:** Fire Blossom (power 1.2) `ATK_DOWN:10`  
  Spits a fire blossom that bursts apart and lowers enemy Attack by 10%
- **Ultimate:** Scavenger Recovery (power 0, type-less) `HEAL:25`  
  Retreats to scavenge food and restores 25% of own HP
- **Passive:** Survival Instinct `LOWHP_DEF:15:40`  
  Survival Instinct: gains +15 Defense when HP drops below 40%
- **Picture file:** `sprites/snifflehunch.png`

## Stoker

### Fireworm Queen  (tier S)

- **Stats:** HP 92 | Atk 93 | Def 88 | Spd 75 | Crit 14% | 10 shots
- **Basic attack:** Royal Stomp & Leg Swipe
- **Signature:** Solar Flare Beam (power 1.2) `DEF_DOWN:20`  
  A beam as hot as the sun that melts armor and lowers Defense by 20%
- **Ultimate:** Solar Rejuvenation (power 0, type-less) `HEAL:25+SELF_FLAT:ATK:10`  
  Awakens the solar nest, restoring 25% of own HP and raising own Attack by 10
- **Passive:** Blazing Radiance `AURA:DEF:10`  
  Intense heat around it permanently lowers enemy dragons' Defense by 10%
- **Picture file:** `sprites/fireworm_queen.png`

### Hookfang (Monstrous Nightmare)  (tier A)

- **Stats:** HP 82 | Atk 91 | Def 76 | Spd 80 | Crit 15% | 10 shots
- **Basic attack:** Flaming Horn Bash
- **Signature:** Kerosene Gel Fire (power 1.2) `BURN:6:2`  
  Sprays kerosene gel fire that inflicts Burn, draining 6% HP per turn for 2 turns
- **Ultimate:** Fire Coat Explosion (power 2.1, elemental)  
  Engulfs its whole body in flames and rams a single target
- **Passive:** Fire Jacket `FLAT:ATK:8`  
  Coats itself in flames: +8 Attack
- **Picture file:** `sprites/hookfang.png`

### Stormfly (Deadly Nadder)  (tier A)

- **Stats:** HP 82 | Atk 88 | Def 80 | Spd 86 | Crit 24% | 6 shots
- **Basic attack:** Spiked Tail Whip
- **Signature:** Magnesium Fire (power 1.2) `BURN:6:2`  
  Intensely hot magnesium fire that inflicts Burn, 6% HP for 2 turns
- **Ultimate:** Tail Spine Barrage (power 2.0, elemental) `DEF_DOWN:20`  
  Fires a barrage of tail spines at a single target and lowers its Defense by 20%
- **Passive:** Keen Senses `NEVER_DODGED`  
  Keen Senses: Stormfly's attacks cannot be dodged
- **Picture file:** `sprites/stormfly.png`

### Meatlug (Gronckle)  (tier B)

- **Stats:** HP 90 | Atk 72 | Def 96 | Spd 62 | Crit 8% | 6 shots
- **Basic attack:** Blunt Headbutt
- **Signature:** Gronckle Iron Lava (power 1.4)  
  Spews molten lava at the target for heavy damage
- **Ultimate:** Boulder Crash Roll (power 2.0, elemental) `DEF_DOWN:15`  
  Curls into a giant stone ball and rolls over the target, lowering its Defense by 15%
- **Passive:** Mineral Digestion `DEF_STACK:2:10`  
  Mineral Digestion: +2 own Defense each time it is hit, up to 10
- **Picture file:** `sprites/meatlug.png`

### Terrible Terror  (tier C)

- **Stats:** HP 62 | Atk 68 | Def 60 | Spd 84 | Crit 25% | 5 shots
- **Basic attack:** Quick Nip Bite
- **Signature:** Sniper Fireball (power 1.4)  
  Fires a precise fireball at the target
- **Ultimate:** Pack Ambush Strike (power 2.0, elemental) `BURN:6:2`  
  Calls the pack to swarm the target, inflicting Burn, 6% HP for 2 turns
- **Passive:** Pack Survivor `SURVIVE`  
  Survives one knockout blow with 1 HP
- **Picture file:** `sprites/terrible_terror.png`

## Boulder

## Tracker

## Sharp

## Tidal

### Bewilderbeast  (tier S)

- **Stats:** HP 99 | Atk 96 | Def 95 | Spd 60 | Crit 10% | 8 shots
- **Basic attack:** Glacial Tusk Smash
- **Signature:** Freezing Ice Breath (power 1.2) `SPD_DOWN:25`  
  Breathes freezing air that deals damage and lowers enemy Speed by 25%
- **Ultimate:** Alpha Intimidation Roar (power 1.8, elemental) `ATK_DOWN:25`  
  Lets out an alpha roar that intimidates the target, lowering its Attack by 25%
- **Passive:** Alpha Armor `REDUCE_ALL:15`  
  Alpha Armor: dense ice scales reduce all damage taken by 15%
- **Picture file:** `sprites/bewilderbeast.png`

### Scauldron  (tier A)

- **Stats:** HP 88 | Atk 86 | Def 84 | Spd 76 | Crit 12% | 14 shots
- **Basic attack:** Tail Fin Slap
- **Signature:** Scalding Boiling Water (power 1.2) `DEF_DOWN:20`  
  Sprays boiling water that melts armor and lowers enemy Defense by 20%
- **Ultimate:** Tsunami Geyser (power 2.1, elemental)  
  A geyser of boiling water blasts a single target for heavy damage
- **Passive:** Oleander Venom `POISON_SIG:5:2`  
  Oleander Venom: Signature moves inflict Poison, 5% HP for 2 turns
- **Picture file:** `sprites/scauldron.png`

### Thunderdrum (Thornado)  (tier A)

- **Stats:** HP 85 | Atk 88 | Def 82 | Spd 78 | Crit 14% | 6 shots
- **Basic attack:** Expanding Jaw Clamp
- **Signature:** Concussive Sonic Blast (power 1.4)  
  Releases a destructive sonic wave that hits hard
- **Ultimate:** Soundwave Cannon (power 2.0, elemental) `ATK_DOWN:20`  
  Fires a sonic cannon at a single target and lowers its Attack by 20%
- **Passive:** Deafening Roar `IMMUNE:ATK`  
  Deafening Roar: immune to every kind of Attack reduction
- **Picture file:** `sprites/thunderdrum.png`

### Seashocker  (tier B)

- **Stats:** HP 80 | Atk 82 | Def 76 | Spd 82 | Crit 15% | 6 shots
- **Basic attack:** Twin-Head Bite
- **Signature:** Bio-Electric Shock (power 1.2) `SPD_DOWN:20`  
  Releases an electric shock that lowers enemy Speed by 20%
- **Ultimate:** Depth Charge Discharge (power 2.1, elemental)  
  Both heads combine into a lightning ball that hits a single target hard
- **Passive:** Echolocation `NEVER_DODGED`  
  Echolocation: uses sound to find targets, so its attacks cannot be dodged
- **Picture file:** `sprites/seashocker.png`

## Mystery
