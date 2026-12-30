#!/usr/bin/env python3
"""Generates every texture and JSON file of the mod. Run from the project root (needs Pillow)."""
import json, random
from pathlib import Path
from PIL import Image

MOD = "ultimateores"
RES = Path("src/main/resources")
A = RES / "assets" / MOD
D = RES / "data" / MOD

def write(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n", encoding="utf-8")

def rgb(h):
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)

# palette: k outline, d dark, m mid, l light, w highlight
def pal(*c):
    return dict(zip("kdmlw", map(rgb, c)))

WOOD = {"o": rgb("2b1d0e"), "b": rgb("6b4a23"), "c": rgb("9a7140")}
MATS = {
    "ruby":     dict(item="ruby", name="Ruby", metal=False, p=pal("3d0509", "8c0f1c", "d21f33", "ff5a67", "ffc2c6")),
    "sapphire": dict(item="sapphire", name="Sapphire", metal=False, p=pal("061440", "12308c", "2357d6", "5b92ff", "c4daff")),
    "amethyst": dict(item="amethyst_gem", name="Amethyst", metal=False, p=pal("23063d", "571a8c", "8f3fd1", "c083ff", "ecd4ff")),
    "titanium": dict(item="titanium_ingot", name="Titanium", metal=True, p=pal("2e3338", "6f7882", "a7b0ba", "d5dbe2", "ffffff")),
    "mythril":  dict(item="mythril_ingot", name="Mythril", metal=True, p=pal("033c42", "08808c", "16c4cf", "6ff2f4", "d9ffff")),
}

def art(path, rows, colors):
    assert len(rows) == 16 and all(len(r) == 16 for r in rows), (path, [len(r) for r in rows])
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != ".":
                img.putpixel((x, y), colors[ch])
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path)

# ---------- ore blocks ----------
def stone(deepslate, seed):
    rnd = random.Random(seed)
    shades = ["3c3c42", "46464c", "505056", "59595f"] if deepslate else ["6f6f6f", "7a7a7a", "858585", "8e8e8e"]
    img = Image.new("RGBA", (16, 16))
    for y in range(16):
        x = 0
        while x < 16:
            run, c = rnd.randint(1, 4 if deepslate else 2), rgb(rnd.choice(shades))
            for i in range(x, min(16, x + run)):
                img.putpixel((i, y), c)
            x += run
    return img

# each ore has its own crystal/nugget shape and arrangement
SHAPES = {
    "ruby":     (["..w..", ".wlm.", "wlmmd", ".mmd.", "..d.."], [(1, 1), (9, 3), (3, 9), (10, 10)]),
    "sapphire": ([".wll.", "wlmmd", "lmmdd", ".ddd."], [(2, 2), (10, 1), (7, 7), (1, 11), (10, 12)]),
    "amethyst": (["..w..", "..l..", ".wld.", ".lmd.", "llmdd"], [(1, 2), (8, 0), (10, 8), (3, 10)]),
    "titanium": (["wwll.", "lllmd", ".mmdd"], [(2, 1), (9, 5), (1, 7), (6, 12), (11, 11)]),
    "mythril":  (["..w...", ".wl...", "wlmmlw", "...ld.", "...d.."], [(1, 1), (8, 8), (9, 1)]),
}

def ore_texture(path, mat, deepslate):
    img = stone(deepslate, 7 if deepslate else 3)
    shape, spots = SHAPES[mat]
    p = MATS[mat]["p"]
    for ox, oy in spots:
        for y, row in enumerate(shape):
            for x, ch in enumerate(row):
                if ch != "." and ox + x < 16 and oy + y < 16:
                    img.putpixel((ox + x, oy + y), p[ch])
                    # dark rim below each crystal so it reads against the stone
                    if oy + y + 1 < 16 and (y + 1 == len(shape) or shape[y + 1][x] == "."):
                        img.putpixel((ox + x, oy + y + 1), p["k"])
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path)

# ---------- items ----------
GEMS = {
 "ruby": ["................","................","....kkkkkkkk....","...kwwllllmmk...","..kwwlllmmmmdk..",".kkkkkkkkkkkkkk.",
          ".kllwlmmmmmdddk.","..kllwmmmmdddk..","...kllwmmdddk...","....klmmmddk....",".....klmddk.....","......kmdk......",
          ".......kk.......","................","................","................"],
 "sapphire": ["................",".....kkkkkk.....","....kwwllmmk....","...kwllllmmmk...","..kwllwwllmmmk..",
          "..klllwllmmmdk..","..kllllmmmmddk..","..klllmmmmdddk..","..kllmmmmddddk..","..kmlmmmddddkk..",
          "...kmmmmdddkk...","....kmmdddkk....",".....kkkkkk.....","................","................","................"],
 "amethyst": [".......kk.......","......kwlk......","......kwmk......",".....kwlmdk.....",".....kwlmdk.kk..",
          "..kk.kwlmdkkwlk.",".kwlkkwlmdkwlmk.",".kwmdkwlmdklmdk.","..kmdkwlmdkmddk.","..kmddklmdmddk..",
          "...kmdkmmdmdk...","...kkddddddkk...","....kkkkkkkk....","................","................","................"],
}
INGOT = ["................","................","................","................","..........kkk...","........kkwwlk..",
         "......kkwwlllmk.","....kkwwllllmmk.","..kkwwllllmmmdk.",".kwwllllmmmmdkk.",".kmmllmmmmddk...",".kdmmmmmddkk....",
         "..kddmddkk......","...kkkkk........","................","................"]
RAW = ["................","................",".......kkk......",".....kkwllk.....","....kwwlmmmk....","...kwllkmmdkkk..",
       "..kwlmmmkddlmdk.","..klmmwlkkllmdk.",".klmmwllmkmmddk.",".kmdkllmmdkdddk.",".kddkmmmdddkkk..","..kkkdmdddk.....",
       ".....kkkkk......","................","................","................"]
ARMOR = {
 "helmet": ["................","................","................","....kkkkkkkk....","...kwwllllmmk...","..kwllllllmmdk..",
            "..klllmmmmmmdk..","..klmkkkkkkmdk..","..klmk....kmdk..","..klmk....kmdk..","..kkkk....kkkk..","................",
            "................","................","................","................"],
 "chestplate": ["................",".kkkk......kkkk.","kwwllk....kllmmk","kwlllmkkkkmllmdk","klllmllmmllmmmdk",
            "kkkklllllmmmkkkk","...klwllmmmmk...","...kllllmmmdk...","...klllmmmmdk...","...kllmmmmddk...","...klmmmmdddk...",
            "...kmmmmddddk...","....kkkkkkkk....","................","................","................"],
 "leggings": ["................","...kkkkkkkkkk...","...kwwllllmmk...","...kmmmmmmmdk...","...kwllkklmmk...","...kllmkklmdk...",
            "...kllmkklmdk...","...klmmk.kmdk...","...klmmk.kmdk...","...klmdk.kmdk...","...klmdk.kmdk...","...kmddk.kddk...",
            "...kkkkk.kkkk...","................","................","................"],
 "boots": ["................","................","................","................","..kkkk....kkkk..","..kwlk....klmk..",
           "..klmk....klmk..","..klmk....kmdk..",".kwlmk....kmmdk.","kwllmk....kmmmdk","klmmdk....kmdddk","kkkkkk....kkkkkk",
           "................","................","................","................"],
}
SWORD = ["..............kk",".............kwk","............kwlk","...........kwlk.","..........kwlk..",".........kwlk...",
         "........kwlk....","..kk...kwlk.....","..kmk.kwlk......","...kmkwlk.......","....kmlk........","....obmk........",
         "...obokmk.......","..obo..kk.......","kkbo............","kmk............."]
WEAPONS = {
 "ruby_greatsword": ["............kkkk","...........kwwlk","..........kwllmk",".........kwllmdk","........kwllmdk.",".......kwllmdk..",
         "..kk..kwllmdk...",".kmk.kwllmdk....",".kmmkwllmdk.....","..kmmllmdk......","...kmmmdk.......","...obkmmmk......",
         "..obo.kkmmk.....",".obo....kk......","kwk.............",".kk............."],
 "sapphire_spear": [".........kkkkkkk",".........kwwwllk","..........kwllmk","..........kllmmk",".........kkklmdk","........kmkkkmdk",
         ".......obmk..kk.","......obo.......",".....obo........","....obo.........","...obo..........","..kmo...........",
         ".obkm...........","obo.............","bo..............","o..............."],
 "amethyst_staff": [".........kkkk...","........kwk..k..","........kk.kk.k.",".......kk.kwlk.k",".......k..klmk.k",".......k...kk..k",
         ".......kk.....kk","........kmkkkkk.",".......obmkk....","......obo.......",".....obo........","....kmo.........",
         "...obkm.........","..obo...........",".obo............","kmk............."],
 "titanium_hammer": [".......kkk......","......kwwlk.....",".....kwllllk....","....kwllllmlk...","...kwllllmmmlk..","...kkllllmmmmlk.",
         ".....kllmmmmmdk.","......kmmmmmddk.",".....obkmmmddk..","....obo.kmddk...","...obo...kkk....","..obo...........",
         ".kmo............","obkm............","kmk.............","kk.............."],
 "mythril_blade": ["............kkkk","..........kkwwlk",".........kwwlmk.","........kwlmkk..",".......kwlmk....","......kwlmk.....",
         "......kwmk......",".....kwlmk......",".....kwmk.......","..kkkwlk........","..kdmmmk........","...kobmdk.......",
         "...obokk........","..obo...........","kwbo............","kk.............."],
}

def armor_layers(mat):
    p, rnd = MATS[mat]["p"], random.Random(mat)
    def paint(img, x0, y0, w, h, trim=True):
        for y in range(y0, y0 + h):
            for x in range(x0, x0 + w):
                c = "l" if rnd.random() < .15 else "m"
                if trim and y == y0: c = "l"
                if trim and (y == y0 + h - 1 or x == x0): c = "d"
                img.putpixel((x, y), p[c])
    def clear(img, x0, y0, w, h):
        for y in range(y0, y0 + h):
            for x in range(x0, x0 + w):
                img.putpixel((x, y), (0, 0, 0, 0))
    one = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    paint(one, 8, 0, 8, 8)                              # helmet top
    for x in (0, 8, 16, 24): paint(one, x, 8, 8, 7)     # helmet sides
    clear(one, 10, 11, 4, 5)                            # face opening
    paint(one, 32, 0, 32, 16, trim=False)               # color of the 3D extras
    paint(one, 20, 16, 8, 4)
    for x, w in ((16, 4), (20, 8), (28, 4), (32, 8)): paint(one, x, 20, w, 11)
    clear(one, 22, 20, 4, 2)                            # neck
    for x in (23, 24):
        for y in range(23, 27): one.putpixel((x, y), p["w"])
    paint(one, 44, 16, 4, 4)
    for x in (40, 44, 48, 52): paint(one, x, 20, 4, 7)  # shoulders
    paint(one, 8, 16, 4, 4)                             # boot soles
    for x in (0, 4, 8, 12): paint(one, x, 27, 4, 5)
    two = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    for x, w in ((16, 4), (20, 8), (28, 4), (32, 8)): paint(two, x, 27, w, 5)
    paint(two, 4, 16, 4, 4)
    for x in (0, 4, 8, 12): paint(two, x, 20, 4, 10)
    out = A / "textures/models/armor"
    out.mkdir(parents=True, exist_ok=True)
    one.save(out / f"{mat}_layer_1.png")
    two.save(out / f"{mat}_layer_2.png")

# ---------- 3D weapon models ----------
# palette texture cells: 0 light, 1 mid, 2 dark, 3 wood, 4 highlight, 5 outline
def box(a, b, cell, angle=None):
    u, v = (cell % 4) * 4, (cell // 4) * 4
    face = {"uv": [u + .5, v + .5, u + 3.5, v + 3.5], "texture": "#p"}
    el = {"from": a, "to": b, "faces": {f: face for f in ("north", "south", "east", "west", "up", "down")}}
    if angle:
        el["rotation"] = {"angle": angle, "axis": "y", "origin": [8, 8, 8]}
    return el

LIGHT, MID, DARK, GRIP, SHINE, EDGE = range(6)
MODELS = {
 "ruby_greatsword": ("ruby", [box([7,-2,7],[9,0,9],DARK), box([7.25,0,7.25],[8.75,6,8.75],GRIP), box([3,6,7],[13,8,9],DARK),
        box([5.5,8,7.5],[10.5,25,8.5],LIGHT), box([7.5,8,7.25],[8.5,23,8.75],MID), box([6.5,25,7.5],[9.5,28,8.5],SHINE)]),
 "sapphire_spear": ("sapphire", [box([7.5,-8,7.5],[8.5,22,8.5],GRIP), box([6.5,21,7],[9.5,23,9],DARK),
        box([6,23,7.5],[10,27,8.5],MID), box([7,27,7.5],[9,31,8.5],LIGHT)]),
 "amethyst_staff": ("amethyst", [box([7.25,-6,7.25],[8.75,19,8.75],GRIP), box([5,19,7],[11,20.5,9],DARK),
        box([5,20.5,7],[6.5,25,9],MID), box([9.5,20.5,7],[11,25,9],MID), box([6.75,22,6.75],[9.25,28,9.25],LIGHT,45)]),
 "titanium_hammer": ("titanium", [box([7,-4,7],[9,18,9],GRIP), box([2,18,5],[14,26,11],MID), box([1,19,5.5],[2,25,10.5],DARK),
        box([14,19,5.5],[15,25,10.5],DARK), box([6,17.5,4.75],[10,26.5,11.25],LIGHT), box([6.5,-5,6.5],[9.5,-4,9.5],DARK)]),
 "mythril_blade": ("mythril", [box([7.25,0,7.25],[8.75,5,8.75],GRIP), box([5.5,5,7],[10.5,6,9],DARK),
        box([7,6,7.6],[10,14,8.4],LIGHT), box([7.5,14,7.6],[10.5,20,8.4],LIGHT), box([8,20,7.6],[11,24,8.4],MID),
        box([9.5,24,7.6],[11,27,8.4],SHINE)]),
}
DISPLAY = {
    "thirdperson_righthand": {"rotation": [-10, 90, 0], "translation": [0, 2.25, 0.5], "scale": [0.85, 0.85, 0.85]},
    "firstperson_righthand": {"rotation": [20, 90, 0], "translation": [1.13, 1.8, 1.13], "scale": [0.68, 0.68, 0.68]},
}

def weapon(name):
    mat, elements = MODELS[name]
    p = MATS[mat]["p"]
    tex = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for i, c in enumerate([p["l"], p["m"], p["d"], WOOD["b"], p["w"], p["k"]]):
        x, y = (i % 4) * 4, (i // 4) * 4
        for dy in range(4):
            for dx in range(4):
                shade = .85 if (dx + dy) % 3 == 0 else 1
                tex.putpixel((x + dx, y + dy), tuple(int(v * shade) for v in c[:3]) + (255,))
    tex.save(A / f"textures/item/{name}_3d.png")
    art(A / f"textures/item/{name}.png", WEAPONS[name], {**p, **WOOD})
    write(A / f"models/item/{name}_3d.json", {"textures": {"p": f"{MOD}:item/{name}_3d", "particle": f"{MOD}:item/{name}_3d"},
                                               "elements": elements, "display": DISPLAY})
    icon = {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD}:item/{name}"}}
    write(A / f"models/item/{name}.json", {"parent": "forge:item/default", "loader": "forge:separate_transforms",
          "gui_light": "front", "base": {"parent": f"{MOD}:item/{name}_3d"},
          "perspectives": {k: icon for k in ("gui", "ground", "fixed")}})

# ---------- data ----------
def item_model(name, parent="minecraft:item/generated"):
    write(A / f"models/item/{name}.json", {"parent": parent, "textures": {"layer0": f"{MOD}:item/{name}"}})

def unlock(recipe, needed):
    write(D / f"advancements/recipes/{recipe}.json", {
        "parent": "minecraft:recipes/root",
        "criteria": {"has_item": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": [needed]}]}},
                     "has_recipe": {"trigger": "minecraft:recipe_unlocked", "conditions": {"recipe": f"{MOD}:{recipe}"}}},
        "requirements": [["has_item", "has_recipe"]], "rewards": {"recipes": [f"{MOD}:{recipe}"]}})

def shaped(name, pattern, key, needed, category="equipment"):
    write(D / f"recipes/{name}.json", {"type": "minecraft:crafting_shaped", "category": category, "pattern": pattern,
          "key": {k: {"item": v} for k, v in key.items()}, "result": {"item": f"{MOD}:{name}"}})
    unlock(name, needed)

def cooking(source, result, xp):
    for kind, time, suffix in (("smelting", 200, "smelting"), ("blasting", 100, "blasting")):
        name = f"{result}_from_{suffix}_{source}"
        write(D / f"recipes/{name}.json", {"type": f"minecraft:{kind}", "category": "misc",
              "ingredient": {"item": f"{MOD}:{source}"}, "result": f"{MOD}:{result}", "experience": xp, "cookingtime": time})
        unlock(name, f"{MOD}:{source}")

def loot(block, drop):
    silk = {"condition": "minecraft:match_tool", "predicate": {"enchantments": [
        {"enchantment": "minecraft:silk_touch", "levels": {"min": 1}}]}}
    write(D / f"loot_tables/blocks/{block}.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{
        "type": "minecraft:alternatives", "children": [
            {"type": "minecraft:item", "name": f"{MOD}:{block}", "conditions": [silk]},
            {"type": "minecraft:item", "name": f"{MOD}:{drop}", "functions": [
                {"function": "minecraft:apply_bonus", "enchantment": "minecraft:fortune", "formula": "minecraft:ore_drops"},
                {"function": "minecraft:explosion_decay"}]}]}]}]})

# vein size, veins per chunk, min y, max y, chance to skip blocks touching air
WORLDGEN = {"ruby": (6, 6, -16, 64, 0.0), "sapphire": (5, 5, -32, 48, 0.0), "amethyst": (5, 4, -48, 32, 0.0),
            "titanium": (4, 3, -64, 16, 0.3), "mythril": (4, 1, -64, -16, 0.5)}

def worldgen(mat):
    size, count, lo, hi, air = WORLDGEN[mat]
    targets = [{"target": {"predicate_type": "minecraft:tag_match", "tag": f"minecraft:{tag}_ore_replaceables"},
                "state": {"Name": f"{MOD}:{block}"}}
               for tag, block in (("stone", f"{mat}_ore"), ("deepslate", f"deepslate_{mat}_ore"))]
    write(D / f"worldgen/configured_feature/{mat}_ore.json", {"type": "minecraft:ore", "config": {
        "size": size, "discard_chance_on_air_exposure": air, "targets": targets}})
    write(D / f"worldgen/placed_feature/{mat}_ore.json", {"feature": f"{MOD}:{mat}_ore", "placement": [
        {"type": "minecraft:count", "count": count}, {"type": "minecraft:in_square"},
        {"type": "minecraft:height_range", "height": {"type": "minecraft:trapezoid",
            "min_inclusive": {"absolute": lo}, "max_inclusive": {"absolute": hi}}},
        {"type": "minecraft:biome"}]})
    write(D / f"forge/biome_modifier/add_{mat}_ore.json", {"type": "forge:add_features",
        "biomes": "#minecraft:is_overworld", "features": f"{MOD}:{mat}_ore", "step": "underground_ores"})

lang = {"itemGroup.ultimateores": "Ultimate Ores", "tooltip.ultimateores.set_bonus": "Full set bonus (all 4 pieces):"}
for key, text in {"ruby": "+3 attack damage", "sapphire": "+20% movement speed", "amethyst": "20% less damage taken",
                  "titanium": "+50% knockback resistance", "mythril": "Regenerates half a heart every 3 seconds"}.items():
    lang[f"tooltip.ultimateores.set.{key}"] = text

ABILITIES = {
    "ruby_greatsword": ("Ruby Greatsword", "Right-click: Fire Burst", "Burns enemies within 5 blocks", "10"),
    "sapphire_spear": ("Sapphire Spear", "Right-click: Ice Shard", "Throws ice that damages and slows", "4"),
    "amethyst_staff": ("Amethyst Staff", "Right-click: Magic Bolt | Sneak: Arcane Orb", "The orb explodes, hitting a whole area", "1.5 (orb: 15)"),
    "titanium_hammer": ("Titanium Hammer", "Right-click: Shockwave", "Knocks back enemies within 6 blocks. Stand on the ground", "8"),
    "mythril_blade": ("Mythril Blade", "Right-click: Dash", "Lunge forward, cutting enemies in the way", "5"),
}
for key, (name, ability, desc, cd) in ABILITIES.items():
    base = f"item.{MOD}.{key}"
    lang.update({base: name, base + ".ability": ability, base + ".desc": desc, base + ".cooldown": f"Cooldown: {cd} s"})

sounds = {}
for key, event, subtitle in (("fire_burst", "item.firecharge.use", "Fire bursts"), ("ice_throw", "entity.snowball.throw", "Ice shard flies"),
        ("ice_hit", "block.glass.break", "Ice shatters"), ("magic_cast", "entity.illusioner.cast_spell", "Magic cast"),
        ("magic_blast", "entity.dragon_fireball.explode", "Arcane blast"), ("shockwave", "entity.generic.explode", "Ground shakes"),
        ("dash", "entity.player.attack.sweep", "Blade dashes")):
    sounds[key] = {"subtitle": f"subtitles.{MOD}.{key}", "sounds": [{"name": f"minecraft:{event}", "type": "event"}]}
    lang[f"subtitles.{MOD}.{key}"] = subtitle
write(A / "sounds.json", sounds)

(A / "textures/item").mkdir(parents=True, exist_ok=True)
(A / "models/item").mkdir(parents=True, exist_ok=True)
pickaxe, iron, diamond = [], [], []
for mat, m in MATS.items():
    p, item, name, metal = m["p"], m["item"], m["name"], m["metal"]
    for deep in (False, True):
        block = ("deepslate_" if deep else "") + f"{mat}_ore"
        ore_texture(A / f"textures/block/{block}.png", mat, deep)
        write(A / f"blockstates/{block}.json", {"variants": {"": {"model": f"{MOD}:block/{block}"}}})
        write(A / f"models/block/{block}.json", {"parent": "minecraft:block/cube_all", "textures": {"all": f"{MOD}:block/{block}"}})
        write(A / f"models/item/{block}.json", {"parent": f"{MOD}:block/{block}"})
        lang[f"block.{MOD}.{block}"] = ("Deepslate " if deep else "") + name + " Ore"
        loot(block, f"raw_{mat}" if metal else item)
        pickaxe.append(f"{MOD}:{block}")
        (diamond if metal else iron).append(f"{MOD}:{block}")
        cooking(block, item, 1.0)
    worldgen(mat)

    art(A / f"textures/item/{item}.png", INGOT if metal else GEMS[mat], p)
    item_model(item)
    lang[f"item.{MOD}.{item}"] = {"titanium": "Titanium Ingot", "mythril": "Mythril Ingot",
                                  "amethyst": "Amethyst Crystal"}.get(mat, name)
    if metal:
        art(A / f"textures/item/raw_{mat}.png", RAW, p)
        item_model(f"raw_{mat}")
        lang[f"item.{MOD}.raw_{mat}"] = f"Raw {name}"
        cooking(f"raw_{mat}", item, 1.0)

    M = f"{MOD}:{item}"
    for piece, pattern in (("helmet", ["MMM", "M M"]), ("chestplate", ["M M", "MMM", "MMM"]),
                           ("leggings", ["MMM", "M M", "M M"]), ("boots", ["M M", "M M"])):
        key = f"{mat}_{piece}"
        art(A / f"textures/item/{key}.png", ARMOR[piece], p)
        item_model(key)
        shaped(key, pattern, {"M": M}, M)
        lang[f"item.{MOD}.{key}"] = f"{name} {piece.title()}"
    art(A / f"textures/item/{mat}_sword.png", SWORD, {**p, **WOOD})
    item_model(f"{mat}_sword", "minecraft:item/handheld")
    shaped(f"{mat}_sword", ["M", "M", "S"], {"M": M, "S": "minecraft:stick"}, M)
    lang[f"item.{MOD}.{mat}_sword"] = f"{name} Sword"
    armor_layers(mat)

for w, mat, extra in (("ruby_greatsword", "ruby", "minecraft:blaze_powder"), ("sapphire_spear", "sapphire", "minecraft:snowball"),
                      ("amethyst_staff", "amethyst", "minecraft:ender_pearl"), ("mythril_blade", "mythril", "minecraft:feather")):
    weapon(w)
    shaped(w, [" M ", "XMX", " W "], {"M": f"{MOD}:{MATS[mat]['item']}", "X": extra, "W": f"{MOD}:{mat}_sword"}, f"{MOD}:{mat}_sword")
weapon("titanium_hammer")
shaped("titanium_hammer", ["MMM", "MWM", " S "], {"M": f"{MOD}:titanium_ingot", "W": f"{MOD}:titanium_sword",
       "S": "minecraft:stick"}, f"{MOD}:titanium_sword")

tags = RES / "data/minecraft/tags"
for name, values in (("mineable/pickaxe", pickaxe), ("needs_iron_tool", iron), ("needs_diamond_tool", diamond)):
    write(tags / f"blocks/{name}.json", {"replace": False, "values": values})
write(tags / "items/swords.json", {"replace": False, "values": [f"{MOD}:{m}_sword" for m in MATS] + [f"{MOD}:{w}" for w in MODELS]})
write(A / "lang/en_us.json", lang)
write(RES / "pack.mcmeta", {"pack": {"description": "Ultimate Ores resources", "pack_format": 15}})
