"""Draws the five mob skins and their spawn egg icons. Run from the repository root."""
import json, os, random
from PIL import Image, ImageDraw

os.chdir(os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
A = "src/main/resources/assets/blockarms"
os.makedirs(f"{A}/textures/entity", exist_ok=True)

SKIN = (198, 146, 108)

def box_faces(u, v, w, h, d):
    return {"top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d), "right": (u, v + d, d, h),
            "front": (u + d, v + d, w, h), "left": (u + d + w, v + d, d, h), "back": (u + 2 * d + w, v + d, w, h)}

HEAD = box_faces(0, 0, 8, 8, 8)
BODY = box_faces(16, 16, 8, 12, 4)
ARMS = [box_faces(40, 16, 4, 12, 4), box_faces(32, 48, 4, 12, 4)]
LEGS = [box_faces(0, 16, 4, 12, 4), box_faces(16, 48, 4, 12, 4)]

class Skin:
    def __init__(self, seed):
        self.im = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
        self.rng = random.Random(seed)

    def px(self, x, y, c):
        n = self.rng.choice([-6, -3, 0, 0, 0, 3, 6])
        self.im.putpixel((x, y), tuple(max(0, min(255, v + n)) for v in c) + (255,))

    def rect(self, face, x, y, w, h, c):
        fx, fy, fw, fh = face
        for j in range(y, min(fh, y + h)):
            for i in range(x, min(fw, x + w)):
                self.px(fx + i, fy + j, c)

    def part(self, faces, c, rows=None):
        for name, face in faces.items():
            y, h = rows if rows and name not in ("top", "bottom") else (0, face[3])
            self.rect(face, 0, y, face[2], h, c)

    def save(self, name):
        self.im.save(f"{A}/textures/entity/{name}.png")

def face(s, eyes=(40, 40, 60), brow=(70, 45, 30)):
    f = HEAD["front"]
    s.rect(f, 1, 4, 2, 1, (240, 240, 240)); s.rect(f, 5, 4, 2, 1, (240, 240, 240))
    s.rect(f, 2, 4, 1, 1, eyes); s.rect(f, 5, 4, 1, 1, eyes)
    s.rect(f, 1, 3, 2, 1, brow); s.rect(f, 5, 3, 2, 1, brow)
    s.rect(f, 3, 6, 2, 1, (150, 90, 75))

def person(seed, shirt, trousers, shoes, sleeve=None, hands=SKIN):
    s = Skin(seed)
    s.part(HEAD, SKIN)
    s.part(BODY, shirt)
    for a in ARMS:
        s.part(a, hands); s.part(a, sleeve or shirt, (0, 9))
        for name in ("top",): s.rect(a[name], 0, 0, 4, 4, sleeve or shirt)
    for leg in LEGS:
        s.part(leg, trousers); s.part(leg, shoes, (9, 3)); s.rect(leg["bottom"], 0, 0, 4, 4, shoes)
    return s

# Thug: grey hoodie, red bandana over the mouth, jeans and trainers.
s = person(1, (92, 94, 104), (58, 78, 120), (225, 225, 225))
face(s)
for n in ("top", "back", "left", "right"):
    s.rect(HEAD[n], 0, 0, 8, 8 if n in ("top", "back") else 6, (82, 84, 94))
s.rect(HEAD["front"], 0, 0, 8, 2, (82, 84, 94)); s.rect(HEAD["front"], 0, 0, 1, 8, (82, 84, 94)); s.rect(HEAD["front"], 7, 0, 1, 8, (82, 84, 94))
s.rect(HEAD["front"], 1, 5, 6, 3, (170, 40, 36)); s.rect(HEAD["front"], 2, 6, 1, 1, (230, 230, 230)); s.rect(HEAD["front"], 5, 7, 1, 1, (230, 230, 230))
s.rect(BODY["front"], 3, 0, 1, 5, (200, 200, 205)); s.rect(BODY["front"], 4, 0, 1, 4, (200, 200, 205)); s.rect(BODY["front"], 1, 7, 6, 3, (74, 76, 86))
s.save("thug")

# Raider: red mohawk, war paint, studded leather jacket.
s = person(2, (112, 62, 36), (70, 62, 50), (50, 34, 24), hands=(70, 48, 34))
face(s, eyes=(120, 30, 20), brow=(30, 20, 15))
s.rect(HEAD["top"], 3, 0, 2, 8, (190, 40, 30)); s.rect(HEAD["front"], 3, 0, 2, 2, (190, 40, 30)); s.rect(HEAD["back"], 3, 0, 2, 5, (190, 40, 30))
s.rect(HEAD["front"], 0, 5, 3, 1, (40, 40, 40)); s.rect(HEAD["front"], 5, 5, 3, 1, (40, 40, 40)); s.rect(HEAD["front"], 2, 6, 4, 2, (90, 60, 45))
s.rect(BODY["front"], 3, 0, 2, 12, (40, 40, 42))
for y in (1, 3, 5, 7):
    s.rect(BODY["front"], 1, y, 1, 1, (190, 192, 200)); s.rect(BODY["front"], 6, y, 1, 1, (190, 192, 200))
s.rect(BODY["front"], 0, 9, 8, 1, (30, 22, 16)); s.rect(BODY["front"], 3, 9, 2, 1, (200, 170, 60))
s.save("raider")

# Mercenary: black balaclava, camouflage fatigues, gloves.
s = person(3, (104, 108, 74), (96, 100, 68), (60, 48, 34), hands=(36, 36, 38))
for n, f in HEAD.items():
    s.rect(f, 0, 0, 8, 8, (30, 31, 34))
s.rect(HEAD["front"], 1, 3, 6, 2, SKIN)
s.rect(HEAD["front"], 2, 4, 1, 1, (50, 90, 60)); s.rect(HEAD["front"], 5, 4, 1, 1, (50, 90, 60)); s.rect(HEAD["front"], 1, 3, 2, 1, (60, 40, 30)); s.rect(HEAD["front"], 5, 3, 2, 1, (60, 40, 30))
for faces in [BODY] + ARMS + LEGS:
    for f in faces.values():
        for _ in range(4):
            s.rect(f, s.rng.randrange(f[2]), s.rng.randrange(max(1, f[3] - 3)), 2, 2, s.rng.choice([(74, 84, 52), (140, 128, 90), (62, 58, 40)]))
s.save("mercenary")

# Juggernaut: a walking bomb suit.
s = person(4, (58, 64, 48), (52, 58, 44), (28, 28, 30), hands=(28, 28, 30))
for f in HEAD.values():
    s.rect(f, 0, 0, 8, 8, (52, 58, 44))
s.rect(HEAD["front"], 1, 2, 6, 3, (20, 22, 26)); s.rect(HEAD["front"], 2, 3, 1, 1, (255, 60, 40)); s.rect(HEAD["front"], 5, 3, 1, 1, (255, 60, 40))
s.rect(HEAD["front"], 2, 6, 4, 2, (30, 30, 32))
for y in (3, 7):
    s.rect(BODY["front"], 0, y, 8, 1, (34, 36, 30)); s.rect(BODY["back"], 0, y, 8, 1, (34, 36, 30))
s.rect(BODY["front"], 2, 4, 4, 3, (78, 84, 62)); s.rect(BODY["front"], 3, 5, 2, 1, (214, 170, 40))
for a in ARMS:
    for n in ("front", "back", "left", "right"):
        s.rect(a[n], 0, 0, 4, 3, (40, 44, 34)); s.rect(a[n], 0, 6, 4, 1, (34, 36, 30))
for leg in LEGS:
    for n in ("front", "back", "left", "right"):
        s.rect(leg[n], 0, 4, 4, 3, (34, 36, 30))
s.save("juggernaut")

# Bodyguard: friendly face, short hair, sunglasses, navy uniform with a green shield patch.
s = person(5, (34, 44, 66), (30, 36, 50), (18, 18, 20), hands=(30, 30, 34))
face(s)
hair = (60, 40, 26)
s.rect(HEAD["top"], 0, 0, 8, 8, hair); s.rect(HEAD["back"], 0, 0, 8, 6, hair); s.rect(HEAD["front"], 0, 0, 8, 2, hair)
for n in ("left", "right"):
    s.rect(HEAD[n], 0, 0, 8, 3, hair)
s.rect(HEAD["front"], 0, 3, 8, 1, (16, 16, 18)); s.rect(HEAD["front"], 1, 4, 2, 1, (22, 24, 30)); s.rect(HEAD["front"], 5, 4, 2, 1, (22, 24, 30))
s.rect(HEAD["front"], 2, 6, 4, 1, (240, 240, 240))
s.rect(BODY["front"], 1, 1, 2, 3, (70, 170, 80)); s.rect(BODY["front"], 1, 2, 2, 1, (235, 240, 235))
for a in ARMS:
    for n in ("front", "back", "left", "right"):
        s.rect(a[n], 0, 2, 4, 2, (70, 170, 80))
s.save("bodyguard")

# Warlord: black greatcoat with red lining and gold braid, red beret, eyepatch and scar.
s = person(6, (26, 26, 30), (34, 30, 30), (12, 12, 14), hands=(20, 20, 22))
face(s, eyes=(210, 30, 30), brow=(20, 14, 12))
gold, red, grey = (222, 176, 56), (156, 18, 26), (96, 92, 90)
s.rect(HEAD["front"], 4, 3, 4, 1, (14, 14, 16)); s.rect(HEAD["front"], 5, 4, 2, 1, (14, 14, 16))  # eyepatch
s.rect(HEAD["front"], 1, 2, 1, 4, (150, 80, 70))  # scar
s.rect(HEAD["front"], 1, 6, 6, 2, grey); s.rect(HEAD["front"], 3, 6, 2, 1, (60, 30, 28))  # beard
for n in ("left", "right", "back"):
    s.rect(HEAD[n], 0, 0, 8, 4, grey)
# The beret sits on the outer head layer so it stands proud of the skull.
HAT = box_faces(32, 0, 8, 8, 8)
s.rect(HAT["top"], 0, 0, 8, 8, red)
for n in ("front", "back", "left", "right"):
    s.rect(HAT[n], 0, 0, 8, 2, red)
s.rect(HAT["right"], 0, 2, 8, 1, red); s.rect(HAT["front"], 1, 0, 2, 2, gold)
f = BODY["front"]
s.rect(f, 2, 0, 1, 12, red); s.rect(f, 5, 0, 1, 12, red); s.rect(f, 3, 0, 2, 12, (44, 42, 46))
for y in (2, 4, 6):
    s.rect(f, 2, y, 1, 1, gold); s.rect(f, 5, y, 1, 1, gold)
for n in ("front", "back"):
    s.rect(BODY[n], 0, 9, 8, 1, (60, 40, 20))
s.rect(f, 3, 9, 2, 1, gold); s.rect(f, 6, 2, 2, 1, gold); s.rect(f, 6, 3, 1, 1, (60, 120, 200)); s.rect(f, 7, 3, 1, 1, (60, 170, 80))
s.rect(BODY["back"], 2, 2, 4, 5, red); s.rect(BODY["back"], 3, 3, 2, 1, (235, 232, 220)); s.rect(BODY["back"], 3, 5, 2, 1, (235, 232, 220))
for a in ARMS:
    s.rect(a["top"], 0, 0, 4, 4, gold)
    for n in ("front", "back", "left", "right"):
        s.rect(a[n], 0, 0, 4, 1, gold); s.rect(a[n], 0, 1, 1, 1, gold); s.rect(a[n], 2, 1, 1, 1, gold)
        s.rect(a[n], 0, 8, 4, 1, red)
for leg in LEGS:
    for n in ("front", "back", "left", "right"):
        s.rect(leg[n], 0, 0, 4, 4, (26, 26, 30)); s.rect(leg[n], 0, 8, 4, 1, gold)
s.save("warlord")

# The Black Flare that calls him.
im = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
d.line([4, 13, 10, 7], fill=(14, 14, 16, 255), width=4); d.line([4, 13, 10, 7], fill=(44, 40, 46, 255), width=2)
d.line([6, 11, 7, 10], fill=(222, 176, 56, 255), width=2)
d.polygon([(9, 6), (10, 2), (12, 4), (14, 1), (14, 6), (11, 8)], fill=(176, 16, 30, 255))
d.point([(11, 5), (12, 5), (11, 6)], fill=(255, 180, 60, 255))
im.save(f"{A}/textures/item/warlord_flare.png")
json.dump({"parent": "minecraft:item/generated", "textures": {"layer0": "blockarms:item/warlord_flare"}}, open(f"{A}/models/item/warlord_flare.json", "w"), indent=1)
json.dump({"model": {"type": "minecraft:model", "model": "blockarms:item/warlord_flare"}}, open(f"{A}/items/warlord_flare.json", "w"), indent=1)

# Spawn eggs: an egg shell in the mob's colour with its face on it.
for name, shell, band in [("thug", (92, 94, 104), (170, 40, 36)), ("raider", (112, 62, 36), (190, 40, 30)),
                          ("mercenary", (104, 108, 74), (30, 31, 34)), ("juggernaut", (52, 58, 44), (214, 170, 40)),
                          ("bodyguard", (34, 44, 66), (70, 170, 80)), ("warlord", (26, 26, 30), (176, 16, 30))]:
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    d.ellipse([2, 1, 13, 15], fill=shell + (255,), outline=(14, 14, 16, 255))
    d.ellipse([4, 3, 7, 6], fill=tuple(min(255, c + 45) for c in shell) + (255,))
    d.rectangle([3, 11, 12, 12], fill=band + (255,))
    head = Image.open(f"{A}/textures/entity/{name}.png").crop((8, 8, 16, 16))
    d.rectangle([3, 3, 12, 12], outline=(14, 14, 16, 255))
    im.paste(head, (4, 4))
    egg = f"{name}_spawn_egg"
    im.save(f"{A}/textures/item/{egg}.png")
    json.dump({"parent": "minecraft:item/generated", "textures": {"layer0": f"blockarms:item/{egg}"}}, open(f"{A}/models/item/{egg}.json", "w"), indent=1)
    json.dump({"model": {"type": "minecraft:model", "model": f"blockarms:item/{egg}"}}, open(f"{A}/items/{egg}.json", "w"), indent=1)
