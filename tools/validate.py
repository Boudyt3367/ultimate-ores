#!/usr/bin/env python3
"""Checks JSON syntax and that models, textures, names, recipes and loot tables all line up."""
import json, re, sys, tomllib
from pathlib import Path
from PIL import Image

RES, MOD = Path("src/main/resources"), "ultimateores"
A, D, J = RES / "assets" / MOD, RES / "data" / MOD, Path("src/main/java/com/ultimateores")
errors, data = [], {}
for f in list(RES.rglob("*.json")) + [RES / "pack.mcmeta"]:
    try: data[f] = json.loads(f.read_text())
    except Exception as e: errors.append(f"bad json {f}: {e}")
tomllib.loads((RES / "META-INF/mods.toml").read_text())

mats = dict(re.findall(r'^\s+[A-Z]+\("(\w+)", "(\w+)",', (J / "material/OreMaterial.java").read_text(), re.M))
items, blocks = [], []
for m, item in mats.items():
    blocks += [f"{m}_ore", f"deepslate_{m}_ore"]
    items += [item, f"{m}_sword"] + [f"{m}_{p}" for p in ("helmet", "chestplate", "leggings", "boots")]
    if m in ("titanium", "mythril"): items.append(f"raw_{m}")
items += re.findall(r'add\("(\w+_(?:greatsword|spear|staff|hammer|blade))"', (J / "registry/ModItems.java").read_text())
every = set(items + blocks)
lang = data[A / "lang/en_us.json"]

def need(path, why):
    if not path.exists(): errors.append(f"missing {path} ({why})")

for i in every:
    need(A / f"models/item/{i}.json", "item model")
    key = f"{'block' if i in blocks else 'item'}.{MOD}.{i}"
    if key not in lang: errors.append("no name " + key)
for b in blocks:
    for p in (A / f"blockstates/{b}.json", A / f"models/block/{b}.json", D / f"loot_tables/blocks/{b}.json"): need(p, b)

results = set()
def walk(o, f):
    if isinstance(o, dict):
        for k, v in o.items():
            if isinstance(v, str) and v.startswith(MOD + ":"):
                n = v.split(":", 1)[1]
                if k in ("item", "name", "Name", "result") or k == "items":
                    if n not in every: errors.append(f"unknown id {v} in {f}")
                if k in ("parent", "model") and "/" in n: need(A / f"models/{n}.json", f)
                if k in ("layer0", "all", "p", "particle"): need(A / f"textures/{n}.png", f)
            if k == "features": need(D / f"worldgen/placed_feature/{v.split(':')[1]}.json", f)
            if k == "feature": need(D / f"worldgen/configured_feature/{v.split(':')[1]}.json", f)
            walk(v, f)
    elif isinstance(o, list):
        for v in o:
            if isinstance(v, str) and v.startswith(MOD + ":") and "tags" in f.parts and v.split(":")[1] not in every:
                errors.append(f"unknown tag entry {v} in {f}")
            walk(v, f)
for f, o in data.items():
    walk(o, f)
    if f.parent == D / "recipes":
        r = o["result"]
        results.add((r["item"] if isinstance(r, dict) else r).split(":")[1])
        if "pattern" in o:
            used = set("".join(o["pattern"])) - {" "}
            if used != set(o["key"]) or len({len(x) for x in o["pattern"]}) != 1: errors.append(f"bad pattern {f}")

# ores and raw materials come from world generation / mining; everything else needs a recipe
for i in items:
    if not i.endswith("_ore") and not i.startswith("raw_") and i not in results: errors.append("no recipe: " + i)
shapes = [json.dumps([[o["key"].get(c, {}).get("item") for c in row] for row in o["pattern"]])
          for o in data.values() if isinstance(o, dict) and "pattern" in o]
if len(shapes) != len(set(shapes)): errors.append("two crafting recipes are identical")
for m in mats:
    for n in (1, 2): need(A / f"textures/models/armor/{m}_layer_{n}.png", "armor")
for f in A.rglob("*.png"):
    size = Image.open(f).size
    if size != ((64, 32) if "armor" in f.parts else (16, 16)): errors.append(f"size {size}: {f}")

java = "".join(p.read_text() for p in J.rglob("*.java"))
for s in re.findall(r'sound\("(\w+)"\)', java):
    if s not in data[A / "sounds.json"]: errors.append("sound not in sounds.json: " + s)
for k in re.findall(r'translatable\("([\w.]+)"\)', java):
    if k not in lang: errors.append("missing lang " + k)
for p in J.rglob("*.java"):
    src = p.read_text()
    for imp in re.findall(r"^import com\.ultimateores\.([\w.]+);", src, re.M):
        need(J / (imp.replace(".", "/") + ".java"), p)
    body = re.sub(r"^import .*$", "", src, flags=re.M)
    for name in re.findall(r"^import [\w.]+\.(\w+);", src, re.M):
        if not re.search(rf"\b{name}\b", body): errors.append(f"unused import {name} in {p}")

print(f"{len(data)} JSON files, {len(items)} items, {len(blocks)} blocks, {len(results)} distinct recipe results")
print("\n".join(errors) if errors else "ALL RESOURCE CHECKS PASSED")
sys.exit(bool(errors))
