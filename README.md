# ArmedBlocks - Fabric mod for Minecraft 26.3

30 blocky guns, a SCRAMBLE helmet, military gear, a deployable barrier, walkie-talkies and five armed mobs.

The jar is built and tested automatically by GitHub Actions. Download it from this repository's Releases page.

## Play
1. Install Fabric Loader for 26.3 from https://fabricmc.net/use
2. Put **Fabric API** (26.3 version) and `ArmedBlocks-1.0.0.jar` in your `mods` folder. Delete any older ArmedBlocks jar.
3. Everything is in the **ArmedBlocks** tab in Creative.

## Controls
| Key | What it does |
|---|---|
| Left-click | Shoot (hold for automatic guns) |
| Right-click (hold) | Aim and zoom |
| R | Reload (an empty gun also reloads when you shoot) |
| Y | Open the radio |
| N | Flip night vision goggles up or down |
| H | Take off the vest, goggles and gas mask you strapped on |

All keys can be changed in Options > Controls.

## Guns
- Held in two hands, in first and third person, with recoil, muzzle flash and ejected casings.
- Each kind of gun has its own reload animation and sounds.
- The bar under a gun shows the ammo left. Creative needs no ammo.

## Robbing villagers
Hold a gun and point it at a villager (within 10 blocks). They drop emeralds and diamonds, then turn into a broke villager
for 5 minutes, after which they can be robbed again. Babies are left alone.

## Things to do
- **Practice Target**: right-click to set it up, then shoot it. The middle scores 10. Sneak + right-click with an empty hand to pick it up. Recipe: plank, redstone, plank on top, then two sticks down the middle.
- **Mission Flare**: right-click to fight 5 waves of enemies for emeralds, diamonds, ammo and first aid kits. Recipe: redstone, gunpowder, paper in a column.
- **Goals**: press L to see the ArmedBlocks advancement tab.

## The Eclipse
A black and white rifle: fires as fast as the M249, hits like the Barrett M82 (damage 60, 95% armour piercing) and never needs ammo or reloading.
Recipe: netherite ingot, nether star, netherite ingot on top of iron block, gun parts, iron block.

## Turrets and cannon
Right-click to set one up. Normally a turret is yours: it guards you and shoots monsters. **Sneak while placing it** to make an
enemy turret that shoots players, to fight as a challenge. Sneak + right-click with an empty hand to pick yours up
(enemy turrets can only be picked up in Creative).

| Turret | Difficulty | Health | Damage | Fire | Range |
|---|---|---|---|---|---|
| Sentry | Easy | 40 | 3 | slow | 16 |
| Gatling | Medium | 90 | 3 | very fast | 24 |
| Siege | Hard | 200 | 16 | every 1.5 s | 48 |

**Cannon**: right-click it to fire where you look (uses a cannonball in Survival). 40 damage to what it hits, no splash,
and it breaks at most 5 blocks. Obsidian and bedrock survive.

## Bullet Holder
Holds up to 8 stacks of any mix of ammo. Right-click to open it. Guns reload straight from it.

## Gear
- **Plate Carrier Vest**: right-click while wearing a chestplate. It straps on over it (+5 armour, +2 toughness).
- **Night Vision Goggles** and **Gas Mask**: strap onto whatever helmet you wear.
- **Ballistic Helmet, Combat Pants, Combat Boots**: worn as normal armour.
- **Bandage** stops bleeding. **First Aid Kit** also fixes wounded limbs and heals. Hold right-click to use.
- If a chestplate or helmet breaks, whatever is strapped to it is lost with it.

## Ballistic Barrier
Right-click to stand a 3 wide, 2.5 tall steel wall in front of you. The item is used up.
It stops bullets and arrows, and breaks after enough hits or explosions.
Sneak + right-click it with an empty hand to pack it back into an item.

## Walkie-Talkie
Press Y (or right-click with it). Type a message and press Enter.
The small box under the message box is the channel code: type one, press Enter, and you only hear people on the same code.

## Mobs
| Mob | Side | Health | Carries |
|---|---|---|---|
| Bodyguard | Protects you | 50 | M4, military gear |
| Thug | Attacks | 20 | Glock 17 |
| Raider | Attacks | 28 | Remington 870 |
| Mercenary | Attacks | 36 | AK-47, full gear (helmet stops one headshot) |
| Juggernaut | Attacks, boss | 200 | M249 (helmet stops two headshots) |

They only appear from their spawn eggs (they do not spawn naturally). Attacker eggs are in Creative only; the Bodyguard can be crafted.
Right-click your bodyguard to switch between follow and stay. Use a bandage or first aid kit on it to heal it.

## Boss: the Warlord

The hardest fight in the mod. Call him with the **Warlord's Black Flare** (craft it: a Mission Flare in the middle, a block of gold left and right, a diamond above and below), or use his spawn egg in Creative.

He has **1000 health**, and can lose at most 25 a second, so no gun ends the fight early.

| Phase | What he does |
| --- | --- |
| 1 (full health) | Machine gun, mortar strikes, ground slam, calls in Thugs and Raiders |
| 2 (two thirds) | Shields himself until his guards are dead, then uses a battle rifle and calls in Mercenaries |
| 3 (one third) | Another shield with a Juggernaut guard, then he is **enraged**: faster, more bullets, six mortars at a time |

Tips:
- A ring of fire on the ground is a mortar strike. Run out of it.
- When he roars up close, **jump** to clear the ground slam.
- Hiding does not work for long: he comes to find you.
- If you die or run away, and nobody keeps fighting him for 15 seconds, he heals back to full.
- Turrets and bodyguards only do half damage to him.

He drops **the Eclipse**, 16 diamonds, 2 netherite ingots, 32 emeralds and 3 medkits.

## SCRAMBLE helmet
- All-black design. Nothing is drawn over your view unless it is needed.
- Endermen do not get angry when you look at them. A solid black, constantly shifting computer screen floats over each face.
- Mobs that are after you appear in a bar at the top of the screen, in their own colour, with distance.
  A mob you can see is marked straight above it; one out of view is pinned to the far left or far right.

## Damage
- Hits draw blood. Wounds bleed for 8 seconds, leaving splats on the ground and draining health. Skeletons, golems and slimes do not bleed.
- Bullets get through armour. Each gun has its own damage and armour piercing (see its tooltip).
- Head: 90% kill, 10% knock out for 20 seconds (you can look around but not move or fight). Bosses take double damage instead.
  When a mob shoots you in the head it does extra damage but never kills outright.
- Arm: less damage, and your aim and gun shake for 15 seconds (mobs hit weaker).
- Leg: less damage, and slowness for 10 seconds.

## Survival crafting
In the shape column, rows are separated by `/` and `_` is an empty slot.

| Item | Shape | Ingredients |
|---|---|---|
| AK-47 | `IIP / WSW` | I = iron ingot, P = Gun Parts, S = stick, W = planks |
| AR-15 | `IIP / XIX` | I = iron ingot, P = Gun Parts, X = sand |
| AWM Sniper Rifle | `DDI / PBK` | B = iron block, D = diamond, I = iron ingot, K = black dye, P = Gun Parts |
| Ballistic Barrier x2 | `III / IBI / P_P` | I = iron ingot, B = iron block, P = Gun Parts |
| Ballistic Helmet | `III / I_I / _L_` | L = leather, I = iron ingot |
| Bandage x3 | `PWP` | P = paper, W = wool |
| Barrett M82 | `ADA / BIP` | A = amethyst shard, B = iron block, D = diamond, I = iron ingot, P = Gun Parts |
| Beretta 92FS | `IP / _N` | I = iron ingot, N = iron nugget, P = Gun Parts |
| Bodyguard Spawn Egg | `EGE / PIP / EEE` | E = emerald, P = Gun Parts, G = golden apple, I = iron block |
| Bullet Holder | `S_S / LPL / LLL` | L = leather, S = string, P = Gun Parts |
| Colt M1911 | `IP / _W` | I = iron ingot, P = Gun Parts, W = planks |
| Colt Python | `IIP / _GW` | G = gold ingot, I = iron ingot, P = Gun Parts, W = planks |
| Combat Boots | `L_L / I_I` | L = leather, I = iron ingot |
| Combat Pants | `WIW / W_W / W_W` | W = wool, I = iron ingot |
| Desert Eagle | `BP / _K` | B = iron block, K = black dye, P = Gun Parts |
| First Aid Kit | `LBL / BAB / LBL` | B = Bandage, A = golden apple, L = leather |
| FN FAL | `IBP / W_I` | B = iron block, I = iron ingot, P = Gun Parts, W = planks |
| FN P90 | `KIP / IOK` | I = iron ingot, K = black dye, O = slime ball, P = Gun Parts |
| FN SCAR-H | `IBP / XKX` | B = iron block, I = iron ingot, K = black dye, P = Gun Parts, X = sand |
| Gas Mask | `LLL / GIG / _C_` | L = leather, G = glass pane, C = charcoal, I = iron ingot |
| Glock 17 | `IP / _K` | I = iron ingot, K = black dye, P = Gun Parts |
| Gun Parts x2 | `ICI / IRI` | C = copper ingot, I = iron ingot, R = redstone |
| Heavy Rounds x4 | any order | iron ingot, flint, flint, gold ingot |
| Heckler & Koch G36 | `KAK / IIP` | A = amethyst shard, I = iron ingot, K = black dye, P = Gun Parts |
| Kriss Vector | `KIP / BIK` | B = iron block, I = iron ingot, K = black dye, P = Gun Parts |
| Lee-Enfield | `ANS / WIP` | A = amethyst shard, I = iron ingot, N = iron nugget, P = Gun Parts, S = stick, W = planks |
| M16 | `IIP / KIK` | I = iron ingot, K = black dye, P = Gun Parts |
| M249 SAW | `BBP / IKI` | B = iron block, I = iron ingot, K = black dye, P = Gun Parts |
| M4 Carbine | `IIP / KSK` | I = iron ingot, K = black dye, P = Gun Parts, S = stick |
| Mosin–Nagant | `SSF / WIP` | F = flint, I = iron ingot, P = Gun Parts, S = stick, W = planks |
| Mossberg 500 | `IIP / K_K` | I = iron ingot, K = black dye, P = Gun Parts |
| MP5 | `IIP / _IK` | I = iron ingot, K = black dye, P = Gun Parts |
| Night Vision Goggles | `IRI / GEG` | I = iron ingot, G = green stained glass pane, R = redstone, E = ender pearl |
| Plate Carrier Vest | `L_L / III / LIL` | L = leather, I = iron ingot |
| Remington 870 | `IIP / W_W` | I = iron ingot, P = Gun Parts, W = planks |
| Rifle Rounds x12 | any order | iron nugget, iron nugget, flint, copper ingot |
| Ruger 10/22 | `NNP / _WW` | N = iron nugget, P = Gun Parts, W = planks |
| SCRAMBLE Helmet | `TgT / EHE / RYR` | E = ender pearl, H = iron helmet, R = redstone, T = tinted glass, Y = yellow dye, g = gold nugget |
| Shotgun Shells x8 | any order | iron nugget, flint, redstone |
| SIG Sauer P226 | `IP / _L` | I = iron ingot, L = leather, P = Gun Parts |
| Small Rounds x16 | any order | iron nugget, flint, copper ingot |
| SPAS-12 | `BIP / IKK` | B = iron block, I = iron ingot, K = black dye, P = Gun Parts |
| Steyr AUG | `MAM / IIP` | A = amethyst shard, I = iron ingot, M = green dye, P = Gun Parts |
| Thompson Submachine Gun | `IIP / WBW` | B = iron block, I = iron ingot, P = Gun Parts, W = planks |
| Uzi | `IP / _I` | I = iron ingot, P = Gun Parts |
| Walkie-Talkie x2 | `_C_ / IRI / III` | I = iron ingot, R = redstone, C = copper ingot |
| Winchester Model 1894 | `IIP / WGW` | G = gold ingot, I = iron ingot, P = Gun Parts, W = planks |

Gun stats are in `src/main/java/com/blockarms/ModItems.java`.

## Build it yourself
Install Java JDK 25, then run `.\gradlew.bat build` (Windows) or `./gradlew build` (Mac / Linux).
The jar appears in `build/libs/`.
