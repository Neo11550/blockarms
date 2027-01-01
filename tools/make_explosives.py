"""Draws the icons for the grenade, flashbang and landmine. Run from the repository root."""
import json, os
from PIL import Image, ImageDraw

os.chdir(os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
A = "src/main/resources/assets/blockarms"
BLACK, METAL, LIGHT = (24, 24, 26, 255), (120, 124, 130, 255), (196, 200, 206, 255)

def finish(name, im):
    im.save(f"{A}/textures/item/{name}.png")
    json.dump({"parent": "minecraft:item/generated", "textures": {"layer0": f"blockarms:item/{name}"}}, open(f"{A}/models/item/{name}.json", "w"), indent=1)
    json.dump({"model": {"type": "minecraft:model", "model": f"blockarms:item/{name}"}}, open(f"{A}/items/{name}.json", "w"), indent=1)

def new():
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    return im, ImageDraw.Draw(im)

def lever(d):
    d.rectangle([6, 2, 9, 4], fill=METAL, outline=BLACK)
    d.line([9, 2, 12, 4], fill=LIGHT); d.line([12, 4, 12, 9], fill=LIGHT)
    d.ellipse([2, 0, 6, 4], outline=LIGHT)

# Frag grenade: a ribbed green egg.
im, d = new()
d.ellipse([3, 4, 12, 15], fill=(74, 92, 48, 255), outline=BLACK)
for y in (8, 11):
    d.line([4, y, 11, y], fill=(44, 56, 30, 255))
for x in (6, 9):
    d.line([x, 6, x, 13], fill=(44, 56, 30, 255))
d.point([(5, 7), (5, 6)], fill=(138, 160, 96, 255))
lever(d)
finish("frag_grenade", im)

# Flashbang: a grey canister with a blue band.
im, d = new()
d.rectangle([4, 4, 11, 15], fill=(92, 96, 104, 255), outline=BLACK)
d.rectangle([5, 7, 10, 8], fill=(60, 140, 220, 255))
for y in (11, 13):
    for x in (6, 9):
        d.point((x, y), fill=BLACK)
d.line([5, 5, 5, 14], fill=(150, 156, 164, 255))
lever(d)
finish("flashbang", im)

# Landmine, seen slightly from above.
im, d = new()
d.ellipse([1, 6, 14, 14], fill=(44, 56, 30, 255), outline=BLACK)
d.ellipse([1, 4, 14, 11], fill=(82, 100, 52, 255), outline=BLACK)
d.ellipse([4, 5, 11, 9], fill=(40, 40, 42, 255), outline=BLACK)
d.rectangle([7, 5, 8, 6], fill=(220, 30, 30, 255))
finish("landmine", im)
