# Block Arms - Fabric mod for Minecraft 26.3

23 blocky guns, 4 ammo types and the SCRAMBLE helmet.

The jar is built automatically by GitHub Actions.

## Build the mod (.jar)
1. Install **Java JDK 25** (for example from https://adoptium.net).
2. Unzip this folder and open a terminal inside `blockarms`.
3. Windows (PowerShell): `.\gradlew.bat build`
   Mac / Linux: `chmod +x gradlew && ./gradlew build`
4. The first build downloads Minecraft and takes a while.
5. Your mod is `build/libs/blockarms-1.0.0.jar`.

The ready-built jar is on this repository's Releases page.

## Play
1. Install Fabric Loader for 26.3 from https://fabricmc.net/use
2. Put **Fabric API** (26.3 version) and `blockarms-1.0.0.jar` in your `mods` folder.
3. Everything is in the **Block Arms** tab in Creative.

## Controls
- Left-click: shoot (hold for automatic guns)
- Right-click (hold): aim and zoom
- R: reload (an empty gun also reloads when you shoot)
- The yellow bar under a gun shows the ammo left. Creative needs no ammo.

## SCRAMBLE helmet
- All-black design. Nothing is drawn over your view unless it is needed.
- Endermen do not get angry when you look at them. A solid black, constantly shifting computer screen floats over each face.
- Mobs that are after you appear in a bar at the top of the screen, in their own colour, with direction and distance.

## Damage
- Hits draw blood. Wounds bleed for 8 seconds, leaving splats on the ground and draining health. Skeletons, golems and slimes do not bleed.
- Bullets get through armour. Each gun has its own damage and armour piercing (see its tooltip).
- Head: 90% kill, 10% knock out for 20 seconds (you can look around but not move or fight). Bosses take double damage instead.
- Arm: less damage, and your aim and gun shake for 15 seconds (mobs hit weaker).
- Leg: less damage, and slowness for 10 seconds.

## Survival crafting  (rows are separated by /, _ is an empty slot)
I iron ingot, N iron nugget, B iron block, C copper ingot, G gold ingot, g gold nugget,
P gun parts, W any planks, S stick, K black dye, M green dye, X sand, L leather,
A amethyst shard, D diamond, F flint, R redstone, O slimeball, T tinted glass,
H iron helmet, E ender pearl, Y yellow dye

| Item | Recipe |
|---|---|
| AK-47 | `IIP / WSW` |
| AR-15 | `IIP / XIX` |
| Barrett M82 | `ADA / BIP` |
| Beretta 92FS | `IP / _N` |
| Colt M1911 | `IP / _W` |
| Desert Eagle | `BP / _K` |
| FN FAL | `IBP / W_I` |
| Glock 17 | `IP / _K` |
| Gun Parts x2 | `ICI / IRI` |
| Heavy Rounds x4 | `any order: iron ingot, flint, flint, gold ingot` |
| Heckler & Koch G36 | `KAK / IIP` |
| Lee-Enfield | `ANS / WIP` |
| M16 | `IIP / KIK` |
| M4 Carbine | `IIP / KSK` |
| Mosin–Nagant | `SSF / WIP` |
| Mossberg 500 | `IIP / K_K` |
| MP5 | `IIP / _IK` |
| FN P90 | `KIP / IOK` |
| Remington 870 | `IIP / W_W` |
| Rifle Rounds x12 | `any order: iron nugget, iron nugget, flint, copper ingot` |
| Ruger 10/22 | `NNP / _WW` |
| SCRAMBLE Helmet | `TgT / EHE / RYR` |
| Shotgun Shells x8 | `any order: iron nugget, flint, redstone` |
| SIG Sauer P226 | `IP / _L` |
| Small Rounds x16 | `any order: iron nugget, flint, copper ingot` |
| Steyr AUG | `MAM / IIP` |
| Thompson Submachine Gun | `IIP / WBW` |
| Uzi | `IP / _I` |
| Winchester Model 1894 | `IIP / WGW` |

Gun stats are in `src/main/java/com/blockarms/ModItems.java`.
