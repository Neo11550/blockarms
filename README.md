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
| H | Take off all the military gear you strapped on |

All keys can be changed in Options > Controls.

## Guns
- Held in two hands, in first and third person, with recoil, muzzle flash and ejected casings.
- Each kind of gun has its own reload animation and sounds.
- The bar under a gun shows the ammo left. Creative needs no ammo.

## Robbing villagers
Hold a gun and point it at a villager (within 10 blocks). They drop emeralds and diamonds, then turn into a broke villager
for 5 minutes, after which they can be robbed again. Babies are left alone.

## Things to do
- **Practice Target**: right-click to set it up, then shoot it. The middle scores 10. Sneak + right-click with an empty hand to pick it up.
- **Mission Flare**: right-click to fight 5 waves of enemies for emeralds, diamonds, ammo and first aid kits.
- **Goals**: press L to see the ArmedBlocks advancement tab.

## The Eclipse
A black and white rifle: fires as fast as the M249, hits like the Barrett M82 (damage 60, 95% armour piercing) and never needs ammo or reloading.
See the crafting table below for its recipe.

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
**All of the mod's military gear can be worn on top of other armour**, netherite included: wear your armour first, then hold the gear and right-click. This goes for the Ballistic Helmet, Night Vision Goggles, Gas Mask, SCRAMBLE helmet, Plate Carrier Vest, Combat Pants and Combat Boots. If you are already wearing the gear and want armour under it, put the armour on, then right-click with the gear again.

- **Plate Carrier Vest**: right-click while wearing a chestplate. It straps on over it (+5 armour, +2 toughness).
- **Night Vision Goggles** and **Gas Mask**: strap onto whatever helmet you wear.
- **Ballistic Helmet, Combat Pants, Combat Boots**: worn as normal armour.
- **Bandage** stops bleeding. **First Aid Kit** also fixes wounded limbs and heals. Hold right-click to use.
- If a chestplate or helmet breaks, whatever is strapped to it is lost with it.

## Grenades and landmines

- **Frag Grenade**: right-click to throw. It bounces, and explodes after 3 seconds. It can hurt you too.
- **Flashbang**: explodes after 1.5 seconds. Mobs nearby freeze for 6 seconds and players see white. Looking away shortens it, and walls block it. The Warlord is immune.
- **Landmine**: right-click the ground. It arms after 2 seconds and goes off under anyone but you and bodyguards (that includes friends and animals). Shooting it also sets it off. Sneak + right-click to take it back.

None of them break blocks. Their recipes are in the table below.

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

The hardest fight in the mod. Call him with the **Warlord's Black Flare** (recipe in the recipe book and the table below), or use his spawn egg in Creative.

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
Every recipe is unlocked in the recipe book (the green book in the crafting screen) as soon as you join a world.
Start with **Gun Parts: 4 iron ingots in a ring** (top, left, right and bottom; middle empty). Every gun needs them.

Each row of the crafting grid is shown left to right, one line per row; · is an empty slot.

| Item | Crafting grid |
|---|---|
| Gun Parts | · \| iron ingot \| ·<br>iron ingot \| · \| iron ingot<br>· \| iron ingot \| · |
| Glock 17 | iron ingot \| iron ingot \| Gun Parts<br>· \| · \| black dye |
| Beretta 92FS | iron nugget \| iron ingot \| Gun Parts<br>· \| · \| black dye |
| SIG Sauer P226 | iron ingot \| iron ingot \| Gun Parts<br>· \| · \| leather |
| Colt M1911 | iron ingot \| iron ingot \| Gun Parts<br>· \| · \| any planks |
| Desert Eagle | gold ingot \| gold ingot \| Gun Parts<br>· \| · \| iron ingot |
| Colt Python | iron ingot \| iron ingot \| Gun Parts<br>· \| copper ingot \| any planks |
| Uzi | iron ingot \| iron ingot \| Gun Parts<br>· \| iron ingot \| ·<br>· \| iron ingot \| · |
| MP5 | iron ingot \| iron ingot \| Gun Parts<br>· \| iron ingot \| black dye |
| FN P90 | black dye \| iron ingot \| iron ingot<br>Gun Parts \| slime ball \| Gun Parts |
| Thompson | iron ingot \| iron ingot \| Gun Parts<br>any planks \| copper ingot \| any planks |
| Kriss Vector | iron ingot \| iron ingot \| Gun Parts<br>· \| Gun Parts \| black dye |
| AK-47 | iron ingot \| iron ingot \| Gun Parts<br>any planks \| iron ingot \| any planks |
| AR-15 | iron ingot \| iron ingot \| Gun Parts<br>stick \| iron ingot \| black dye |
| M16 | iron ingot \| iron ingot \| Gun Parts<br>black dye \| iron ingot \| black dye |
| M4 Carbine | iron ingot \| iron ingot \| Gun Parts<br>black dye \| stick \| black dye |
| Steyr AUG | iron ingot \| iron ingot \| Gun Parts<br>green dye \| Gun Parts \| iron ingot |
| Heckler & Koch G36 | iron ingot \| iron ingot \| Gun Parts<br>black dye \| amethyst shard \| black dye |
| FN FAL | iron ingot \| iron ingot \| Gun Parts<br>any planks \| Gun Parts \| iron ingot |
| FN SCAR-H | iron ingot \| iron ingot \| Gun Parts<br>sand \| Gun Parts \| iron ingot |
| Winchester 1894 | iron ingot \| iron ingot \| Gun Parts<br>any planks \| gold ingot \| any planks |
| Ruger 10/22 | iron nugget \| iron ingot \| Gun Parts<br>· \| any planks \| any planks |
| Lee-Enfield | iron ingot \| iron ingot \| Gun Parts<br>stick \| any planks \| any planks |
| Mosin-Nagant | iron ingot \| iron ingot \| Gun Parts<br>stick \| stick \| any planks |
| Barrett M82 | · \| amethyst shard \| ·<br>iron ingot \| iron ingot \| Gun Parts<br>· \| iron block \| diamond |
| AWM Sniper Rifle | · \| amethyst shard \| ·<br>iron ingot \| iron ingot \| Gun Parts<br>black dye \| any planks \| diamond |
| M249 SAW | iron ingot \| iron ingot \| Gun Parts<br>iron ingot \| iron block \| Gun Parts |
| Eclipse | netherite ingot \| nether star \| netherite ingot<br>Gun Parts \| Gun Parts \| Gun Parts<br>iron block \| · \| iron block |
| Remington 870 | iron ingot \| iron ingot \| Gun Parts<br>any planks \| · \| any planks |
| Mossberg 500 | iron ingot \| iron ingot \| Gun Parts<br>black dye \| · \| black dye |
| SPAS-12 | iron ingot \| iron ingot \| Gun Parts<br>black dye \| Gun Parts \| black dye |
| Small Rounds x16 | copper ingot<br>gunpowder<br>iron nugget |
| Rifle Rounds x16 | copper ingot<br>gunpowder<br>iron ingot |
| Heavy Rounds x8 | · \| iron ingot \| ·<br>copper ingot \| gunpowder \| copper ingot<br>copper ingot \| gunpowder \| copper ingot |
| Shotgun Shells x8 | paper<br>gunpowder<br>copper ingot |
| Cannonball x4 | iron ingot \| iron ingot<br>iron ingot \| gunpowder |
| Frag Grenade x2 | · \| iron nugget \| ·<br>iron ingot \| gunpowder \| iron ingot<br>· \| iron ingot \| · |
| Flashbang x2 | · \| iron nugget \| ·<br>iron ingot \| glowstone dust \| iron ingot<br>· \| iron ingot \| · |
| Landmine x2 | · \| redstone \| ·<br>iron ingot \| gunpowder \| iron ingot<br>iron ingot \| iron ingot \| iron ingot |
| Sentry Turret | · \| Gun Parts \| ·<br>iron ingot \| redstone \| iron ingot<br>iron ingot \| · \| iron ingot |
| Gatling Turret | Gun Parts \| Gun Parts \| Gun Parts<br>iron ingot \| redstone \| iron ingot<br>iron ingot \| · \| iron ingot |
| Siege Turret | diamond \| Gun Parts \| diamond<br>iron block \| redstone \| iron block<br>iron ingot \| · \| iron ingot |
| Cannon | iron block \| iron block \| iron block<br>· \| Gun Parts \| ·<br>any planks \| · \| any planks |
| Bullet Holder | leather \| string \| leather<br>leather \| Gun Parts \| leather<br>leather \| leather \| leather |
| Ballistic Barrier x2 | iron ingot \| iron ingot \| iron ingot<br>iron block \| Gun Parts \| iron block |
| Walkie-Talkie | · \| copper ingot \| ·<br>iron ingot \| redstone \| iron ingot<br>· \| iron ingot \| · |
| Practice Target | · \| any planks \| ·<br>any planks \| redstone \| any planks<br>· \| stick \| · |
| Mission Flare | paper<br>gunpowder<br>stick |
| Warlord's Black Flare | diamond \| · \| diamond<br>· \| Mission Flare \| ·<br>gold block \| · \| gold block |
| Bandage x4 | string \| any wool \| string |
| First Aid Kit | · \| Bandage \| ·<br>Bandage \| golden apple \| Bandage<br>· \| Bandage \| · |
| Ballistic Helmet | iron ingot \| leather \| iron ingot<br>iron ingot \| · \| iron ingot |
| Plate Carrier Vest | iron ingot \| · \| iron ingot<br>leather \| iron ingot \| leather<br>leather \| iron ingot \| leather |
| Combat Pants | leather \| iron ingot \| leather<br>any wool \| · \| any wool<br>any wool \| · \| any wool |
| Combat Boots | iron ingot \| · \| iron ingot<br>leather \| · \| leather |
| Night Vision Goggles | leather \| redstone \| leather<br>glass pane \| green dye \| glass pane |
| Gas Mask | leather \| iron ingot \| leather<br>glass pane \| charcoal \| glass pane |
| SCRAMBLE Helmet | yellow dye \| redstone \| yellow dye<br>ender pearl \| iron helmet \| ender pearl<br>tinted glass \| · \| tinted glass |
| Bodyguard Spawn Egg | emerald \| Gun Parts \| emerald<br>emerald \| golden apple \| emerald<br>emerald \| iron block \| emerald |

Gun stats are in `src/main/java/com/blockarms/ModItems.java`.

## Build it yourself
Install Java JDK 25, then run `.\gradlew.bat build` (Windows) or `./gradlew build` (Mac / Linux).
The jar appears in `build/libs/`.
