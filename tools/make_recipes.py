"""Writes every crafting recipe and the README table. Run from the repository root."""
import json, os, re

os.chdir(os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
OUT = "src/main/resources/data/blockarms/recipe"

KEY = {
    "I": ("minecraft:iron_ingot", "iron ingot"), "N": ("minecraft:iron_nugget", "iron nugget"),
    "B": ("minecraft:iron_block", "iron block"), "G": ("minecraft:gold_ingot", "gold ingot"),
    "C": ("minecraft:copper_ingot", "copper ingot"), "D": ("minecraft:diamond", "diamond"),
    "A": ("minecraft:amethyst_shard", "amethyst shard"), "R": ("minecraft:redstone", "redstone"),
    "W": ("#minecraft:planks", "any planks"), "O": ("#minecraft:wool", "any wool"),
    "S": ("minecraft:stick", "stick"), "K": ("minecraft:black_dye", "black dye"),
    "M": ("minecraft:green_dye", "green dye"), "Y": ("minecraft:yellow_dye", "yellow dye"),
    "L": ("minecraft:leather", "leather"), "X": ("minecraft:sand", "sand"),
    "T": ("minecraft:string", "string"), "U": ("minecraft:gunpowder", "gunpowder"),
    "H": ("minecraft:paper", "paper"), "E": ("minecraft:emerald", "emerald"),
    "Z": ("minecraft:ender_pearl", "ender pearl"), "V": ("minecraft:glass_pane", "glass pane"),
    "J": ("minecraft:tinted_glass", "tinted glass"), "Q": ("minecraft:charcoal", "charcoal"),
    "F": ("minecraft:golden_apple", "golden apple"), "1": ("minecraft:netherite_ingot", "netherite ingot"),
    "2": ("minecraft:nether_star", "nether star"), "3": ("minecraft:gold_block", "gold block"),
    "4": ("minecraft:iron_helmet", "iron helmet"), "5": ("minecraft:slime_ball", "slime ball"),
    "g": ("minecraft:glowstone_dust", "glowstone dust"),
    "P": ("blockarms:gun_parts", "Gun Parts"), "6": ("blockarms:bandage", "Bandage"),
    "7": ("blockarms:mission_flare", "Mission Flare"),
}

# item: (name in the README, rows, how many it makes)
RECIPES = {
    "gun_parts": ("Gun Parts", [" I ", "I I", " I "], 1),
    # Pistols: a barrel on top, a grip underneath.
    "glock17": ("Glock 17", ["IIP", "  K"], 1),
    "beretta_92fs": ("Beretta 92FS", ["NIP", "  K"], 1),
    "sig_p226": ("SIG Sauer P226", ["IIP", "  L"], 1),
    "colt_m1911": ("Colt M1911", ["IIP", "  W"], 1),
    "desert_eagle": ("Desert Eagle", ["GGP", "  I"], 1),
    "colt_python": ("Colt Python", ["IIP", " CW"], 1),
    # Submachine guns.
    "uzi": ("Uzi", ["IIP", " I ", " I "], 1),
    "mp5": ("MP5", ["IIP", " IK"], 1),
    "p90": ("FN P90", ["KII", "P5P"], 1),
    "thompson": ("Thompson", ["IIP", "WCW"], 1),
    "kriss_vector": ("Kriss Vector", ["IIP", " PK"], 1),
    # Rifles: stock, middle and magazine along the bottom.
    "ak47": ("AK-47", ["IIP", "WIW"], 1),
    "ar15": ("AR-15", ["IIP", "SIK"], 1),
    "m16": ("M16", ["IIP", "KIK"], 1),
    "m4_carbine": ("M4 Carbine", ["IIP", "KSK"], 1),
    "steyr_aug": ("Steyr AUG", ["IIP", "MPI"], 1),
    "hk_g36": ("Heckler & Koch G36", ["IIP", "KAK"], 1),
    "fn_fal": ("FN FAL", ["IIP", "WPI"], 1),
    "scar_h": ("FN SCAR-H", ["IIP", "XPI"], 1),
    "winchester_1894": ("Winchester 1894", ["IIP", "WGW"], 1),
    "ruger_1022": ("Ruger 10/22", ["NIP", " WW"], 1),
    "lee_enfield": ("Lee-Enfield", ["IIP", "SWW"], 1),
    "mosin_nagant": ("Mosin-Nagant", ["IIP", "SSW"], 1),
    # Big guns: a scope on top.
    "barrett_m82": ("Barrett M82", [" A ", "IIP", " BD"], 1),
    "awm": ("AWM Sniper Rifle", [" A ", "IIP", "KWD"], 1),
    "m249_saw": ("M249 SAW", ["IIP", "IBP"], 1),
    "eclipse": ("Eclipse", ["121", "PPP", "B B"], 1),
    # Shotguns.
    "remington_870": ("Remington 870", ["IIP", "W W"], 1),
    "mossberg_500": ("Mossberg 500", ["IIP", "K K"], 1),
    "spas12": ("SPAS-12", ["IIP", "KPK"], 1),
    # Ammo, shaped like a round.
    "small_rounds": ("Small Rounds", ["C", "U", "N"], 16),
    "rifle_rounds": ("Rifle Rounds", ["C", "U", "I"], 16),
    "heavy_rounds": ("Heavy Rounds", [" I ", "CUC", "CUC"], 8),
    "shotgun_shells": ("Shotgun Shells", ["H", "U", "C"], 8),
    "cannonball": ("Cannonball", ["II", "IU"], 4),
    # Things that go bang.
    "frag_grenade": ("Frag Grenade", [" N ", "IUI", " I "], 2),
    "flashbang": ("Flashbang", [" N ", "IgI", " I "], 2),
    "landmine": ("Landmine", [" R ", "IUI", "III"], 2),
    # Turrets and gadgets.
    "sentry_turret": ("Sentry Turret", [" P ", "IRI", "I I"], 1),
    "gatling_turret": ("Gatling Turret", ["PPP", "IRI", "I I"], 1),
    "siege_turret": ("Siege Turret", ["DPD", "BRB", "I I"], 1),
    "cannon": ("Cannon", ["BBB", " P ", "W W"], 1),
    "bullet_holder": ("Bullet Holder", ["LTL", "LPL", "LLL"], 1),
    "wall_deployer": ("Ballistic Barrier", ["III", "BPB"], 2),
    "walkie_talkie": ("Walkie-Talkie", [" C ", "IRI", " I "], 1),
    "practice_target": ("Practice Target", [" W ", "WRW", " S "], 1),
    "mission_flare": ("Mission Flare", ["H", "U", "S"], 1),
    "warlord_flare": ("Warlord's Black Flare", ["D D", " 7 ", "3 3"], 1),
    # First aid and gear.
    "bandage": ("Bandage", ["TOT"], 4),
    "medkit": ("First Aid Kit", [" 6 ", "6F6", " 6 "], 1),
    "ballistic_helmet": ("Ballistic Helmet", ["ILI", "I I"], 1),
    "plate_carrier": ("Plate Carrier Vest", ["I I", "LIL", "LIL"], 1),
    "combat_pants": ("Combat Pants", ["LIL", "O O", "O O"], 1),
    "combat_boots": ("Combat Boots", ["I I", "L L"], 1),
    "night_vision_goggles": ("Night Vision Goggles", ["LRL", "VMV"], 1),
    "gas_mask": ("Gas Mask", ["LIL", "VQV"], 1),
    "scramble_helmet": ("SCRAMBLE Helmet", ["YRY", "Z4Z", "J J"], 1),
    # The one friendly mob.
    "bodyguard_spawn_egg": ("Bodyguard Spawn Egg", ["EPE", "EFE", "EBE"], 1),
}

for name, (title, rows, count) in RECIPES.items():
    used = sorted({c for row in rows for c in row if c != " "})
    recipe = {"type": "minecraft:crafting_shaped", "category": "equipment",
              "key": {c: KEY[c][0] for c in used}, "pattern": rows,
              "result": {"id": f"blockarms:{name}", "count": count}}
    with open(f"{OUT}/{name}.json", "w") as f:
        json.dump(recipe, f, indent=1)
        f.write("\n")

stale = {f[:-5] for f in os.listdir(OUT)} - set(RECIPES)
assert not stale, stale

# No two recipes may look the same, even mirrored.
seen = {}
for name, (_, rows, _) in RECIPES.items():
    for grid in (rows, [r[::-1] for r in rows]):
        cells = {(x, y): KEY[c][0] for y, r in enumerate(grid) for x, c in enumerate(r) if c != " "}
        mx, my = min(x for x, _ in cells), min(y for _, y in cells)
        shape = frozenset((x - mx, y - my, item) for (x, y), item in cells.items())
        assert seen.setdefault(shape, name) == name, (name, seen[shape])

def cell(c):
    return "·" if c == " " else KEY[c][1]

lines = ["## Survival crafting",
         "Every recipe is unlocked in the recipe book (the green book in the crafting screen) as soon as you join a world.",
         "Start with **Gun Parts: 4 iron ingots in a ring** (top, left, right and bottom; middle empty). Every gun needs them.",
         "", "Each row of the crafting grid is shown left to right, one line per row; · is an empty slot.", "",
         "| Item | Crafting grid |", "|---|---|"]
for name, (title, rows, count) in RECIPES.items():
    shown = "<br>".join(" \\| ".join(cell(c) for c in row) for row in rows)
    lines.append(f"| {title}{f' x{count}' if count > 1 else ''} | {shown} |")
text = open("README.md", encoding="utf-8").read()
start, end = text.index("## Survival crafting"), text.index("Gun stats are in")
text = text[:start] + "\n".join(lines) + "\n\n" + text[end:]
# Older sentences that spelled out a recipe now point at the table.
text = text.replace(" Recipe: plank, redstone, plank on top, then two sticks down the middle.", "")
text = text.replace(" Recipe: redstone, gunpowder, paper in a column.", "")
text = text.replace("Recipe: netherite ingot, nether star, netherite ingot on top of iron block, gun parts, iron block.",
                    "See the crafting table below for its recipe.")
open("README.md", "w", encoding="utf-8").write(text)
print(len(RECIPES), "recipes")
