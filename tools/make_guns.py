"""Builds everything the guns need from guns.py: textures, item models, first-person shapes and sounds.
Run from the repository root:  python3 tools/make_guns.py   (needs numpy, pillow and ffmpeg)"""
import json, math, os, random, re, subprocess, sys, zlib
import numpy as np
from PIL import Image, ImageDraw

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from guns import G

os.chdir(os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
RES = "src/main/resources"; A = f"{RES}/assets/blockarms"; D = f"{RES}/data"
THICK = 1.45  # how much wider than the first version every gun is

def dump(p, o, **kw):
    os.makedirs(os.path.dirname(p), exist_ok=True)
    json.dump(o, open(p, "w"), ensure_ascii=False, **(kw or {"indent": 1}))

def save(img, p):
    os.makedirs(os.path.dirname(p), exist_ok=True); img.save(p)

# ---------- material textures ----------
MATS = {"metal": (62, 66, 73), "black": (32, 34, 38), "steel": (108, 114, 122), "silver": (182, 188, 196),
        "wood": (150, 92, 45), "darkwood": (100, 60, 32), "tan": (176, 148, 100), "olive": (92, 104, 62),
        "bakelite": (140, 58, 30), "white": (232, 234, 238), "brass": (204, 160, 60), "glass": (70, 170, 200), "void": (5, 6, 7), "red": (235, 40, 30)}
random.seed(7)
for name, c in MATS.items():
    img = Image.new("RGBA", (16, 16))
    for y in range(16):
        row = random.randint(-7, 7) if "wood" in name else 0
        for x in range(16):
            n = random.choice([-9, -4, 0, 0, 0, 4, 9]) if name not in ("void", "red") else random.choice([-2, 0, 2])
            if "wood" in name and (x + y * 5) % 11 == 0: n -= 18
            if name in ("metal", "black", "steel", "silver") and y in (0, 15): n += 7  # worn edges
            img.putpixel((x, y), tuple(max(0, min(255, v + n + row)) for v in c) + (255,))
    save(img, f"{A}/textures/item/mat_{name}.png")

def thick(box):
    m, x1, y1, z1, x2, y2, z2 = box
    return (m, round(x1, 3), round(y1, 3), round(8 + (z1 - 8) * THICK, 3), round(x2, 3), round(y2, 3), round(8 + (z2 - 8) * THICK, 3))

# ---------- timings shared by the animation (Java) and the sounds (below) ----------
RELOADS = {
    "mag": [(.17, "release"), (.24, "slide_out"), (.58, "insert"), (.66, "slap"), (.80, "rack_back"), (.87, "rack_fwd")],
    "pistol": [(.15, "release"), (.22, "slide_out"), (.56, "insert"), (.62, "slap"), (.80, "rack_back"), (.87, "rack_fwd")],
    "top": [(.18, "release"), (.26, "slide_out"), (.60, "insert"), (.66, "slap"), (.80, "rack_back"), (.88, "rack_fwd")],
    "belt": [(.10, "cover"), (.24, "box_out"), (.52, "box_in"), (.66, "belt"), (.76, "cover"), (.88, "rack_back"), (.93, "rack_fwd")],
    "shell": [(.16, "shell"), (.28, "shell"), (.40, "shell"), (.52, "shell"), (.64, "shell"), (.82, "pump_back"), (.90, "pump_fwd")],
    "clip": [(.08, "bolt_up"), (.15, "rack_back"), (.40, "clip"), (.56, "push"), (.80, "rack_fwd"), (.87, "bolt_down")],
    "revolver": [(.12, "release"), (.16, "cylinder"), (.30, "eject"), (.56, "insert"), (.64, "twist"), (.84, "cylinder")]}
# action after each shot: (ticks before it starts, ticks it takes)
CYCLES = {"slide": (0, 3), "bolt": (0, 2), "pump": (5, 9), "boltaction": (6, 14), "lever": (4, 10), "hammer": (0, 4)}

# ---------- item models (inventory, dropped and third person) ----------
def element(m, x1, y1, z1, x2, y2, z2, used):
    used.add(m)
    r = lambda v: round(v, 3)
    uv = lambda w, h: [0, 0, r(min(16, max(.5, w))), r(min(16, max(.5, h)))]
    dx, dy, dz = x2 - x1, y2 - y1, z2 - z1
    sizes = {"north": (dx, dy), "south": (dx, dy), "east": (dz, dy), "west": (dz, dy), "up": (dx, dz), "down": (dx, dz)}
    assert all(-16 <= v <= 32 for v in (x1, y1, z1, x2, y2, z2)), (x1, y1, z1, x2, y2, z2)
    return {"from": [r(x1), r(y1), r(z1)], "to": [r(x2), r(y2), r(z2)],
            "faces": {f: {"uv": uv(*s), "texture": "#" + m} for f, s in sizes.items()}}

def rot(rx, ry, rz):
    a, b, c = map(math.radians, (rx, ry, rz))
    X = np.array([[1, 0, 0], [0, math.cos(a), -math.sin(a)], [0, math.sin(a), math.cos(a)]])
    Y = np.array([[math.cos(b), 0, math.sin(b)], [0, 1, 0], [-math.sin(b), 0, math.cos(b)]])
    Z = np.array([[math.cos(c), -math.sin(c), 0], [math.sin(c), math.cos(c), 0], [0, 0, 1]])
    return X @ Y @ Z

def fit(boxes, rotation, size=15.6, cap=1.2):
    p = np.array([[x, y, z] for _, x1, y1, z1, x2, y2, z2 in boxes for x in (x1, x2) for y in (y1, y2) for z in (z1, z2)], float)
    p = (p - 8) @ rot(*rotation).T
    lo, hi = p.min(0), p.max(0)
    s = min(cap, size / max(hi[0] - lo[0], hi[1] - lo[1]))
    t = -(lo + hi) / 2 * s; t[2] = 0
    return {"rotation": rotation, "translation": [round(float(v), 2) for v in t], "scale": [round(s, 3)] * 3}

shapes = {}
for name, g in G.items():
    parts = {k: [thick(b) for b in g[k]] for k in ("body", "mag", "act")}
    boxes = parts["body"] + parts["mag"] + parts["act"]
    small = g["kind"] in ("pistol", "revolver")
    s = 0.62 if small else 0.66
    gx, gy = g["grip"]
    # Item models may only reach from -16 to 32, so very long guns are nudged back.
    shift = max(0.0, max(box[4] for box in boxes) - 32)
    boxes = [(m, x1 - shift, y1, z1, x2 - shift, y2, z2) for m, x1, y1, z1, x2, y2, z2 in boxes]
    gx -= shift
    used = set(); els = [element(*b, used) for b in boxes]
    tex = {m: f"blockarms:item/mat_{m}" for m in sorted(used)}; tex["particle"] = tex[sorted(used)[0]]
    dump(f"{A}/models/item/{name}.json", {"gui_light": "front", "textures": tex, "elements": els, "display": {
        "gui": fit(boxes, [18, -22, 24] if small else [18, -18, 35], 14.6 if small else 15.8),
        "fixed": fit(boxes, [0, 0, 0], 16),
        "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.45] * 3},
        "firstperson_righthand": {"rotation": [0, 94, 0], "translation": [0.5, 3, 1], "scale": [s] * 3},
        "thirdperson_righthand": {"rotation": [0, 90, 0], "scale": [s] * 3,
                                  "translation": [0, round(-(gy - 8) * s + 0.5, 2), round((gx - 8) * s, 2)]}}}, separators=(",", ":"))
    dump(f"{A}/items/{name}.json", {"model": {"type": "minecraft:model", "model": f"blockarms:item/{name}"}})
    for extra in (f"{A}/models/item/{name}_aim.json",):
        if os.path.exists(extra): os.remove(extra)
    shape = {k: g[k] for k in ("kind", "reload", "action", "grip", "fore", "muzzle", "eject", "sight", "recoil", "eye")}
    shape.update(parts)
    shapes[name] = shape
dump(f"{A}/gunshapes.json", {"guns": shapes, "reloads": RELOADS, "cycles": CYCLES}, separators=(",", ":"))

# ---------- muzzle flash and ejected casings ----------
img = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
for y in range(32):
    for x in range(32):
        dx, dy = x - 15.5, y - 15.5; r = math.hypot(dx, dy); a = math.atan2(dy, dx)
        reach = 6 + 9 * abs(math.cos(a * 3)) ** 6
        if r < reach:
            k = r / reach
            img.putpixel((x, y), (255, int(250 - 130 * k), int(200 - 190 * k), int(255 * min(1, 1.5 * (1 - k)))))
save(img, f"{A}/textures/misc/muzzle_flash.png")
for name, body, rim in (("casing", (214, 170, 66), (150, 110, 36)), ("shell_casing", (176, 42, 36), (204, 160, 60))):
    img = Image.new("RGBA", (8, 8), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
    d.rectangle([1, 3, 6, 4], fill=body); d.rectangle([1, 3, 2, 4], fill=rim)
    save(img, f"{A}/textures/particle/{name}.png")
    dump(f"{A}/particles/{name}.json", {"textures": [f"blockarms:{name}"]})

# ---------- sounds (synthesised, one firing and one reload sound per gun) ----------
SR = 44100
def t_(d): return np.arange(int(SR * d)) / SR
def low(sig, n): return np.convolve(sig, np.ones(n) / n, "same") if n > 1 else sig
def add(dst, src, at):
    i = int(at * SR); n = min(len(src), len(dst) - i)
    if n > 0: dst[i:i + n] += src[:n]

def metal(rng, freqs, decay, noise, d=.09):
    t = t_(d)
    s = rng.uniform(-1, 1, t.size) * noise * np.exp(-t / (decay * .6))
    for i, f in enumerate(freqs):
        s += np.sin(2 * np.pi * f * t + rng.uniform(0, 6)) * np.exp(-t / (decay / (1 + i * .5))) / (1 + i * .6)
    return s

def scrape(rng, d, smooth):
    t = t_(d); n = low(rng.uniform(-1, 1, t.size), smooth)
    n = n - low(n, 30)
    return n * np.sin(np.pi * t / d) ** .7 * (1 + .6 * np.sin(2 * np.pi * 90 * t)) * 1.3

def mech(rng, kind, p):
    """one reload or action noise; p shifts the pitch so every gun sounds its own"""
    if kind == "release": return metal(rng, [2600 * p, 4100 * p], .006, .8)
    if kind == "slide_out": return scrape(rng, .14, 5) * .8
    if kind == "insert":
        s = scrape(rng, .12, 7) * .5; s = np.pad(s, (0, int(SR * .06))); add(s, metal(rng, [520 * p, 1300 * p], .018, 1.0), .085); return s
    if kind == "slap": return metal(rng, [190 * p, 420 * p], .022, .9, .12)
    if kind == "rack_back": s = np.pad(scrape(rng, .09, 3), (0, int(SR * .05))); add(s, metal(rng, [1500 * p, 2900 * p], .012, .7), .075); return s
    if kind == "rack_fwd": return metal(rng, [950 * p, 2100 * p, 3600 * p], .016, 1.1)
    if kind == "bolt_up": return metal(rng, [1800 * p, 3000 * p], .009, .6)
    if kind == "bolt_down": return metal(rng, [1200 * p, 2400 * p], .012, .8)
    if kind == "pump_back": s = np.pad(scrape(rng, .10, 6), (0, int(SR * .06))); add(s, metal(rng, [640 * p, 1500 * p], .02, 1.0), .085); return s
    if kind == "pump_fwd": s = np.pad(scrape(rng, .07, 6), (0, int(SR * .07))); add(s, metal(rng, [800 * p, 1900 * p], .022, 1.2), .055); return s
    if kind == "shell": s = np.pad(metal(rng, [700 * p, 1700 * p], .01, .5), (0, int(SR * .08))); add(s, metal(rng, [1100 * p, 2500 * p], .008, .8), .06); return s
    if kind == "clip": s = scrape(rng, .1, 4) * .5; s = np.pad(s, (0, int(SR * .08))); add(s, metal(rng, [2200 * p, 3300 * p], .02, .6), .07); return s
    if kind == "push": s = np.zeros(int(SR * .2)); [add(s, metal(rng, [1600 * p + 140 * i], .006, .7), i * .022) for i in range(5)]; return s
    if kind == "cylinder": return metal(rng, [1400 * p, 2300 * p, 3900 * p], .025, .6, .14)
    if kind == "eject":
        s = np.zeros(int(SR * .5))
        for i in range(6): add(s, metal(rng, [rng.uniform(3200, 5200) * p, 6400], .035, .2, .12), .04 + i * .045 + rng.uniform(0, .03))
        return s * .8
    if kind == "twist": return metal(rng, [900 * p, 2000 * p], .02, .5)
    if kind == "cover": return metal(rng, [330 * p, 870 * p, 2400 * p], .035, 1.0, .16)
    if kind == "box_out": return scrape(rng, .18, 11)
    if kind == "box_in": return metal(rng, [160 * p, 380 * p], .04, 1.0, .2)
    if kind == "belt":
        s = np.zeros(int(SR * .3))
        for i in range(9): add(s, metal(rng, [2400 * p + rng.uniform(-200, 500)], .006, .5, .04), i * .028)
        return s
    raise ValueError(kind)

# name: (length, crack decay, thump Hz, thump decay, noise smoothing, echo tail, loudness)
SHOT = {
    "glock17": (.40, .028, 170, .040, 3, .09, .80), "beretta_92fs": (.40, .026, 188, .038, 3, .09, .80), "sig_p226": (.42, .031, 158, .044, 3, .10, .82),
    "colt_m1911": (.50, .042, 122, .060, 5, .13, .85), "desert_eagle": (.85, .065, 88, .095, 6, .26, .97), "colt_python": (.75, .058, 112, .085, 4, .23, .95),
    "uzi": (.24, .020, 195, .028, 3, .05, .72), "mp5": (.28, .022, 172, .032, 4, .07, .74), "p90": (.25, .016, 228, .024, 2, .06, .72), "kriss_vector": (.26, .021, 142, .034, 5, .06, .75),
    "thompson": (.32, .030, 118, .045, 6, .08, .80), "ruger_1022": (.22, .013, 265, .018, 2, .05, .60),
    "ak47": (.62, .055, 96, .075, 5, .17, .93), "m16": (.55, .042, 128, .058, 3, .16, .90), "m4_carbine": (.50, .040, 138, .052, 3, .13, .90), "ar15": (.58, .048, 120, .062, 3, .17, .90),
    "steyr_aug": (.52, .043, 132, .056, 4, .14, .89), "hk_g36": (.54, .046, 114, .064, 4, .15, .90), "scar_h": (.70, .064, 86, .090, 6, .22, .95), "fn_fal": (.75, .072, 80, .100, 6, .24, .96),
    "m249_saw": (.42, .045, 106, .060, 5, .11, .92), "winchester_1894": (.85, .066, 100, .088, 5, .30, .92), "lee_enfield": (1.15, .080, 82, .110, 5, .36, .96),
    "mosin_nagant": (1.20, .088, 72, .120, 6, .40, .97), "awm": (1.35, .100, 64, .145, 6, .50, .99), "barrett_m82": (1.50, .130, 48, .190, 9, .62, 1.0),
    "remington_870": (.95, .078, 84, .105, 11, .24, .97), "mossberg_500": (.90, .072, 94, .096, 10, .22, .96), "spas12": (.95, .085, 76, .115, 12, .26, .98),
    "eclipse": (.45, .050, 72, .085, 5, .14, .96)}
assert set(SHOT) == set(G)
ACTION_NOISE = {"pump": [(.28, "pump_back"), (.45, "pump_fwd")], "boltaction": [(.36, "bolt_up"), (.50, "rack_back"), (.72, "rack_fwd"), (.90, "bolt_down")],
                "lever": [(.22, "rack_back"), (.48, "rack_fwd")], "slide": [(.045, "rack_fwd")], "bolt": [(.035, "bolt_down")], "hammer": []}

def shot(rng, name):
    d, crack, hz, thump, smooth, tail, loud = SHOT[name]
    action = G[name]["action"]
    length = max(d, max([a for a, _ in ACTION_NOISE[action]], default=0) + .25)
    t = t_(length); noise = rng.uniform(-1, 1, t.size)
    s = (noise * np.exp(-t / .0035) * 1.5                                    # crack
         + low(noise, smooth) * np.exp(-t / crack) * 1.7                     # powder blast
         + np.sin(2 * np.pi * hz * t * np.exp(-t * 2.5)) * np.exp(-t / thump) * 1.1   # chest thump
         + low(noise, 45) * np.exp(-t / tail) * 1.6)                         # rumble
    for delay, gain in ((.085, .22), (.17, .12), (.29, .07)):                # echoes off the landscape
        add(s, low(noise * np.exp(-t / crack), 14) * gain * (tail / .2), delay)
    s = np.tanh(s * 1.25)
    peak = np.abs(s).max()
    for at, kind in ACTION_NOISE[action]:
        quiet = .10 if action in ("slide", "bolt") else .36
        add(s, mech(rng, kind, rng.uniform(.9, 1.1)) * peak * quiet, at)
    return s, loud

def reload(rng, name):
    g = G[name]; ticks = TICKS[name]; secs = ticks / 20
    s = np.zeros(int(SR * (secs + .35)))
    pitch = .78 + (zlib.crc32(name.encode()) % 1000) / 1000 * .5
    for at, kind in RELOADS[g["reload"]]:
        add(s, mech(rng, kind, pitch), at * secs)
    add(s, scrape(rng, .2, 13) * .18, .02)  # hands and sling as the gun comes up
    return s, .8

TICKS = {m[0]: int(m[1]) for m in re.findall(
    r'gun\("(\w+)", new GunSpec\([\d.]+F, [\d.]+F, \d+, \w+, \d+, (\d+),', open("src/main/java/com/blockarms/ModItems.java").read())}
assert set(TICKS) == set(G), set(G) ^ set(TICKS)

def ogg(name, s, loud):
    s = (s / np.abs(s).max() * loud * .92 * 32767).astype("<i2")
    subprocess.run(["ffmpeg", "-v", "error", "-y", "-f", "s16le", "-ar", str(SR), "-ac", "1", "-i", "-", "-c:a", "libvorbis", "-q:a", "3",
                    f"{A}/sounds/{name}.ogg"], input=s.tobytes(), check=True)

os.makedirs(f"{A}/sounds", exist_ok=True)
for f in os.listdir(f"{A}/sounds"): os.remove(f"{A}/sounds/{f}")
sounds = {}
for name in G:
    rng = np.random.default_rng(zlib.crc32(name.encode()))
    ogg(f"shot_{name}", *shot(rng, name)); ogg(f"reload_{name}", *reload(rng, name))
    sounds[f"shot_{name}"] = {"subtitle": "subtitles.blockarms.shot", "sounds": [f"blockarms:shot_{name}"]}
    sounds[f"reload_{name}"] = {"subtitle": "subtitles.blockarms.reload", "sounds": [f"blockarms:reload_{name}"]}

rng = np.random.default_rng(3)
def simple(name, s, loud, subtitle):
    ogg(name, s, loud); sounds[name] = {"subtitle": f"subtitles.blockarms.{subtitle}", "sounds": [f"blockarms:{name}"]}
simple("empty", mech(rng, "rack_fwd", 1.4), .6, "empty")
def radio(beeps, length):
    s = low(rng.uniform(-1, 1, int(SR * length)), 3) * .12
    for at, hz, d in beeps:
        t = t_(d); add(s, np.sin(2 * np.pi * hz * t) * np.sin(np.pi * t / d) ** .3 * .8, at)
    return s
simple("radio_in", radio([(.04, 1250, .07), (.14, 1650, .09)], .32), .5, "radio")
simple("radio_out", radio([(.02, 900, .08)], .18), .5, "radio")
simple("radio_tune", radio([(.02, 700, .05), (.09, 1100, .05), (.16, 1500, .1)], .34), .5, "radio")
w = np.zeros(int(SR * .7)); add(w, scrape(rng, .3, 9), 0); add(w, metal(rng, [140, 310, 720], .07, 1.2, .35), .28); add(w, metal(rng, [210, 480], .04, .8, .2), .4)
simple("wall_deploy", w, .85, "wall")
t = t_(.05); simple("hit", np.sin(2 * np.pi * 2100 * t) * np.exp(-t / .012), .5, "hit")
c = np.zeros(int(SR * .45)); add(c, scrape(rng, .25, 9) * .6, 0); add(c, metal(rng, [260, 900], .03, .8, .15), .2); add(c, metal(rng, [1900, 3100], .012, .6), .32)
simple("attach", c, .7, "attach")
dump(f"{A}/sounds.json", sounds)

# ---------- names and recipes ----------
lang_path = f"{A}/lang/en_us.json"
lang = json.load(open(lang_path))
lang = {k: v for k, v in lang.items() if not k.startswith("subtitles.blockarms.")}
NAMES = {"scar_h": "FN SCAR-H", "awm": "AWM Sniper Rifle", "m249_saw": "M249 SAW", "colt_python": "Colt Python", "spas12": "SPAS-12", "kriss_vector": "Kriss Vector", "eclipse": "Eclipse"}
lang.update({f"item.blockarms.{k}": v for k, v in NAMES.items()})
lang.update({f"subtitles.blockarms.{k}": v for k, v in {"shot": "Gunfire", "reload": "Gun reloads", "empty": "Gun clicks", "radio": "Radio crackles",
             "wall": "Barrier deploys", "hit": "Bullet hits", "attach": "Gear straps on"}.items()})
dump(lang_path, lang)

K = {"P": "blockarms:gun_parts", "I": "minecraft:iron_ingot", "B": "minecraft:iron_block", "W": "#minecraft:planks", "K": "minecraft:black_dye",
     "X": "minecraft:sand", "D": "minecraft:diamond", "G": "minecraft:gold_ingot", "N": "minecraft:netherite_ingot", "S": "minecraft:nether_star"}
for name, pattern in {"scar_h": ["IBP", "XKX"], "awm": ["DDA", "PBK"], "m249_saw": ["BBP", "IKI"], "colt_python": ["IIP", " GW"],
                      "spas12": ["BIP", "IKK"], "kriss_vector": ["KIP", "BIK"], "eclipse": ["NSN", "BPB"]}.items():
    pattern = [row.replace("A", "I") for row in pattern]
    dump(f"{D}/blockarms/recipe/{name}.json", {"type": "minecraft:crafting_shaped", "category": "equipment",
         "key": {k: K[k] for k in sorted({c for row in pattern for c in row if c != " "})}, "pattern": pattern, "result": {"id": f"blockarms:{name}"}})
print("guns:", len(G), "sounds:", len(sounds))
