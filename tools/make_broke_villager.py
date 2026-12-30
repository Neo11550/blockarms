"""Draws the robbed villager's texture. Run from the repository root."""
import os, random
from PIL import Image

os.chdir(os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
rng = random.Random(7)
im = Image.new("RGBA", (64, 64), (0, 0, 0, 0))

SKIN, SHADE, SACK, SACK_DARK = (189, 139, 114), (150, 105, 85), (150, 126, 88), (112, 92, 62)
ROPE, DIRT, WHITE, GREEN, DARK, TEAR = (196, 170, 112), (108, 84, 62), (235, 235, 235), (40, 120, 70), (52, 36, 28), (90, 170, 235)

def px(x, y, c, noise=True):
    n = rng.choice([-7, -3, 0, 0, 3, 7]) if noise else 0
    im.putpixel((x, y), tuple(max(0, min(255, v + n)) for v in c) + (255,))

def box(u, v, w, h, d, c):
    faces = {"top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d), "right": (u, v + d, d, h),
             "front": (u + d, v + d, w, h), "left": (u + d + w, v + d, d, h), "back": (u + 2 * d + w, v + d, w, h)}
    for x0, y0, fw, fh in faces.values():
        for y in range(y0, y0 + fh):
            for x in range(x0, x0 + fw):
                px(x, y, c)
    return faces

def fill(face, x, y, w, h, c, noise=True):
    for j in range(y, y + h):
        for i in range(x, x + w):
            px(face[0] + i, face[1] + j, c, noise)

head = box(0, 0, 8, 10, 8, SKIN)
f = head["front"]
fill(f, 1, 3, 2, 1, DARK); fill(f, 3, 4, 2, 1, DARK); fill(f, 5, 3, 2, 1, DARK)   # worried brow
fill(f, 1, 4, 1, 1, WHITE, False); fill(f, 2, 4, 1, 1, GREEN, False)
fill(f, 5, 4, 1, 1, GREEN, False); fill(f, 6, 4, 1, 1, WHITE, False)
fill(f, 1, 5, 1, 3, TEAR); fill(f, 6, 5, 1, 2, TEAR)                              # tears
fill(f, 3, 8, 2, 1, DARK); fill(f, 2, 9, 1, 1, DARK); fill(f, 5, 9, 1, 1, DARK)   # frown
for x, y in [(1, 8), (1, 9), (6, 8), (6, 9), (3, 9), (4, 9)]:
    fill(f, x, y, 1, 1, SHADE)                                                    # stubble
box(24, 0, 2, 4, 2, SHADE)

body = box(16, 20, 8, 12, 6, SACK)
robe = box(0, 38, 8, 20, 6, SACK)
for name, face in robe.items():
    if name in ("top", "bottom"):
        continue
    w = face[2]
    for x in range(w):                                                            # torn hem
        for y in range(20 - rng.randint(1, 5), 20):
            im.putpixel((face[0] + x, face[1] + y), (0, 0, 0, 0))
    fill(face, 0, 9, w, 1, ROPE)
    for _ in range(3):
        x, y = rng.randint(0, w - 2), rng.randint(1, 13)
        fill(face, x, y, 2, 2, rng.choice([SACK_DARK, (118, 70, 58), (80, 98, 106)]))
front = robe["front"]
fill(front, 5, 10, 1, 4, ROPE); fill(front, 1, 2, 3, 3, (80, 98, 106))            # rope end, patch

for u, v, w, h, d in [(44, 22, 4, 8, 4), (40, 38, 8, 4, 4)]:
    faces = box(u, v, w, h, d, SACK)
    if w == 8:
        fill(faces["front"], 2, 0, 4, 4, SKIN)                                    # bare hands

legs = box(0, 22, 4, 12, 4, SACK_DARK)
for name, face in legs.items():
    if name in ("top", "bottom"):
        fill(face, 0, 0, face[2], face[3], DIRT)
    else:
        fill(face, 0, 8, face[2], 4, SKIN)
        fill(face, 0, 11, face[2], 1, DIRT)

im.save("src/main/resources/assets/blockarms/textures/entity/broke_villager.png")
