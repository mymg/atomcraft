"""
Gera os recursos do AtomCraft (dados, traduções e os modelos/texturas iniciais).

Uso (na raiz do repositório):  python3 tools/gen_resources.py .
Requer Pillow (pip install pillow).

- data/ e os arquivos de tradução são sempre recriados.
- Modelos, blockstates, definições de itens e texturas só são criados quando
  ainda não existem: arquivos editados à mão (por exemplo no Blockbench) são
  preservados. Use --force para recriar tudo do zero.
"""
import json, os, re, shutil, sys
from PIL import Image, ImageDraw

ROOT = sys.argv[1] if len(sys.argv) > 1 and not sys.argv[1].startswith("--") else "."
FORCE = "--force" in sys.argv
R = os.path.join(ROOT, "src/main/resources")
# data/ é todo gerado, menos as estruturas (.nbt salvas pelo usuário com o Structure Block), que são guardadas e devolvidas
_structures = os.path.join(R, "data/atomcraft/structure")
_saved = {}
if os.path.isdir(_structures):
    for _dir, _, _files in os.walk(_structures):
        for _f in _files:
            _p = os.path.join(_dir, _f)
            _saved[os.path.relpath(_p, _structures)] = open(_p, "rb").read()
shutil.rmtree(os.path.join(R, "data"), ignore_errors=True)
for _rel, _data in _saved.items():
    os.makedirs(os.path.dirname(os.path.join(_structures, _rel)), exist_ok=True)
    open(os.path.join(_structures, _rel), "wb").write(_data)
if FORCE:
    shutil.rmtree(os.path.join(R, "assets"), ignore_errors=True)

# Arquivos de aparência: nunca sobrescritos (a não ser com --force).
ART = ("assets/atomcraft/models/", "assets/atomcraft/blockstates/", "assets/atomcraft/items/", "assets/atomcraft/textures/",
       "assets/atomcraft/geckolib/")
kept = []

def preserved(path):
    if path.startswith(ART) and os.path.exists(os.path.join(R, path)):
        kept.append(path)
        return True
    return False

def wf(path, data):
    """Escreve sempre (arquivos derivados da arte do usuário, ex.: drive_frame.json)."""
    p = os.path.join(R, path)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, "w", encoding="utf-8") as f:
        json.dump(data, f, ensure_ascii=False, indent=2)
        f.write("\n")

def w(path, data):
    if preserved(path):
        return
    p = os.path.join(R, path)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, "w", encoding="utf-8") as f:
        f.write(json.dumps(data, indent=2, ensure_ascii=False) + "\n")

def parse(formula):
    """'Si1 O2' -> {'Si':1,'O':2}"""
    out = {}
    for tok in formula.split():
        m = re.fullmatch(r"([A-Z][a-z]?)(\d+)", tok)
        assert m, tok
        out[m.group(1)] = out.get(m.group(1), 0) + int(m.group(2))
    return out

def add(*fs):
    out = {}
    for f in fs:
        for k, v in parse(f).items():
            out[k] = out.get(k, 0) + v
    return " ".join(f"{k}{v}" for k, v in out.items())

SIO2 = "Si1 O2"
BUCKET = "Fe27"
MEAT = "C10 H16 N3 O4"
LAPIS = "Na3 Ca1 Al3 Si3 O12 S1"
EMERALD = "Be24 Al16 Si48 O144"

# (id, formula, rarity or None). Itens sem entrada recebem valor pelas receitas.
BASE = [
    # Rochas e terra
    ("stone", SIO2, None), ("cobblestone", SIO2, None),
    ("deepslate", "Si1 O2 Mg1", None), ("cobbled_deepslate", "Si1 O2 Mg1", None),
    ("granite", "Si1 O2 Al1 K1", None), ("diorite", "Si1 O2 Ca1 Na1", None),
    ("andesite", "Si1 O2 Na1 Al1", None), ("tuff", "Si1 O2 Al1", None),
    ("calcite", "Ca1 C1 O3", None), ("dripstone_block", "Ca1 C1 O3", None),
    ("pointed_dripstone", "Ca1 C1 O3", None),
    ("dirt", "Si1 O2 C1 H2", None), ("grass_block", "Si1 O2 C2 H4 N1", None),
    ("podzol", "Si1 O2 C2 H4 N1", None), ("mycelium", "Si1 O2 C2 H4 N1", None),
    ("mud", "Si1 O3 C1 H4", None),
    ("sand", SIO2, None), ("red_sand", "Si1 O2 Fe1", None), ("gravel", SIO2, None),
    ("clay_ball", "Al2 Si2 O9 H4", None), ("flint", "Si2 O4", None),
    ("netherrack", "Si1 O2 S1", None), ("soul_sand", "Si1 O2 C2", None), ("soul_soil", "Si1 O2 C2", None),
    ("basalt", "Si1 O2 Mg1 Fe1", None), ("blackstone", "Si1 O2 Fe1 Mg1", None),
    ("end_stone", "Si1 O2 En1", None),
    ("obsidian", "Si2 O4 Mg1 Fe1", "uncommon"), ("crying_obsidian", "Si2 O4 Mg1 Fe1 Lm1", "rare"),
    ("snowball", "H2 O1", None), ("ice", "H8 O4", None),
    ("water_bucket", add(BUCKET, "H16 O8"), None),
    ("lava_bucket", add(BUCKET, "Si8 O16 Mg4 Fe4"), "uncommon"),
    ("milk_bucket", add(BUCKET, "C6 H12 O6 Ca1 N1 P1"), None),
    ("powder_snow_bucket", add(BUCKET, "H16 O8"), None),
    # Plantas
    ("bamboo", "C6 H10 O5", None), ("wheat", "C6 H10 O5", None), ("wheat_seeds", "C2 H3 O1 N1", None),
    ("beetroot_seeds", "C2 H3 O1 N1", None), ("melon_seeds", "C2 H3 O1 N1", None),
    ("pumpkin_seeds", "C2 H3 O1 N1", None), ("torchflower_seeds", "C2 H3 O1 N1", None),
    ("apple", "C6 H12 O6", None), ("carrot", "C6 H12 O6", None), ("potato", "C6 H10 O5", None),
    ("beetroot", "C6 H12 O6", None), ("melon_slice", "C3 H6 O3", None), ("pumpkin", "C12 H20 O10", None),
    ("sugar_cane", "C12 H22 O11", None), ("cactus", "C6 H12 O6", None), ("kelp", "C6 H10 O5 Na1", None),
    ("sweet_berries", "C3 H6 O3", None), ("glow_berries", "C3 H6 O3 Lm1", None),
    ("cocoa_beans", "C6 H6 O2 N1", None), ("vine", "C2 H4 O2", None), ("lily_pad", "C3 H6 O3", None),
    ("brown_mushroom", "C3 H6 O2 N1", None), ("red_mushroom", "C3 H6 O2 N1", None),
    ("nether_wart", "C4 H6 O2 N1 S1", None), ("chorus_fruit", "C6 H12 O6 En1", None),
    ("seagrass", "C2 H4 O2", None), ("short_grass", "C2 H4 O2", None), ("fern", "C2 H4 O2", None),
    # Animais
    ("egg", "Ca1 C2 O3 H2", None), ("feather", "C5 H8 N2 O2 S1", None), ("leather", MEAT, None),
    ("rabbit_hide", "C5 H8 N2 O2", None), ("string", "C6 H10 N2 O3", None),
    ("bone", "Ca5 P3 O13 H1", None), ("gunpowder", "K1 N1 O3 C1 S1", None),
    ("slime_ball", "C6 H12 O6 N1", None), ("ink_sac", "C4 H6 O2 N1", None),
    ("glow_ink_sac", "C4 H6 O2 N1 Lm1", None), ("honeycomb", "C15 H30 O2", None),
    ("honey_bottle", add(SIO2, "C12 H22 O11"), None),
    ("spider_eye", "C6 H12 O6 N1", None), ("rotten_flesh", MEAT, None),
    ("beef", MEAT, None), ("porkchop", MEAT, None), ("mutton", MEAT, None), ("chicken", MEAT, None),
    ("rabbit", MEAT, None), ("cod", add(MEAT, "P1"), None), ("salmon", add(MEAT, "P1"), None),
    ("tropical_fish", add(MEAT, "P1"), None), ("pufferfish", add(MEAT, "P1"), None),
    ("ender_pearl", "En4", "uncommon"), ("blaze_rod", "Lm2 S2 C2", "uncommon"),
    ("breeze_rod", "Lm2 O4 N2", "uncommon"),
    ("ghast_tear", "Lm2 H4 O2 Na1 Cl1", "rare"), ("phantom_membrane", add(MEAT, "En1"), "uncommon"),
    ("shulker_shell", "En4 Ca2 C2 O6", "rare"), ("nautilus_shell", "Ca8 C8 O24", "rare"),
    ("heart_of_the_sea", "Lm8 Ca4 C4 O12", "epic"),
    ("prismarine_shard", "Si2 O4 Mg1", "uncommon"), ("prismarine_crystals", "Si1 O2 Lm1", "uncommon"),
    ("rabbit_foot", add(MEAT, "Lm1"), "uncommon"), ("turtle_scute", add(MEAT, "Ca2"), "uncommon"),
    ("armadillo_scute", add(MEAT, "Ca2"), "uncommon"),
    ("echo_shard", "Sk4", "epic"), ("nether_star", "Sx64", "legendary"),
    ("dragon_breath", "En8", "rare"), ("dragon_egg", "Sx32 En32", "legendary"),
    ("elytra", add("En16", MEAT, MEAT), "legendary"),
    ("totem_of_undying", add("Au36", "Be3 Al2 Si6 O18", "Lm4"), "epic"),
    ("trident", add("Ca8 C8 O24", "Fe9 Lm4"), "epic"),
    ("enchanted_golden_apple", add("Au648", "C6 H12 O6", "Lm8"), "legendary"),
    # Minerais
    ("coal", "C24", None), ("charcoal", "C24", None), ("diamond", "C512", "rare"),
    ("emerald", EMERALD, "rare"), ("lapis_lazuli", LAPIS, "uncommon"), ("redstone", "Rs4", None),
    ("quartz", "Si4 O8", None), ("amethyst_shard", "Si4 O8 Fe1", "uncommon"),
    ("glowstone_dust", "Lm2 P1", "uncommon"),
    ("raw_iron", "Fe9", None), ("iron_ingot", "Fe9", None),
    ("raw_copper", "Cu9", None), ("copper_ingot", "Cu9", None),
    ("raw_gold", "Au9", "uncommon"), ("gold_ingot", "Au9", "uncommon"),
    ("netherite_scrap", "Nt8", "epic"), ("ancient_debris", add("Nt8", SIO2), "epic"),
]
ORES = [
    ("coal_ore", "C24"), ("iron_ore", "Fe9"), ("copper_ore", "Cu27"), ("gold_ore", "Au9"),
    ("diamond_ore", "C512"), ("emerald_ore", EMERALD), ("lapis_ore", add(LAPIS, LAPIS, LAPIS, LAPIS)),
    ("redstone_ore", "Rs16"),
]
for ore, content in ORES:
    rarity = {"diamond_ore": "rare", "emerald_ore": "rare", "gold_ore": "uncommon", "lapis_ore": "uncommon"}.get(ore)
    BASE.append((ore, add(content, SIO2), rarity))
    BASE.append(("deepslate_" + ore, add(content, "Si1 O2 Mg1"), rarity))
BASE += [("nether_quartz_ore", "Si5 O10 S1", None), ("nether_gold_ore", "Au9 Si1 O2 S1", "uncommon")]

TAGS = [
    ("logs", "C24 H40 O20", None), ("leaves", "C2 H4 O2 N1", None),
    ("saplings", "C4 H6 O3", None), ("wool", "C24 H40 N8 O12", None),
    ("small_flowers", "C2 H4 O2", None),
]

for item, formula, rarity in BASE:
    entry = {"item": f"minecraft:{item}", "elements": parse(formula)}
    if rarity: entry["rarity"] = rarity
    w(f"data/atomcraft/atomcraft/compositions/{item}.json", entry)
for tag, formula, rarity in TAGS:
    entry = {"tag": f"minecraft:{tag}", "elements": parse(formula)}
    if rarity: entry["rarity"] = rarity
    w(f"data/atomcraft/atomcraft/compositions/tag_{tag}.json", entry)

# ---------- Compatibilidade com outros mods (tags comuns "c:" do NeoForge) ----------
# Cada material tem a composição de UMA barra (9 átomos, como Fe9 na barra de ferro).
# As formas derivam dela: pepita 1/9, pó/chapa/minério bruto = barra, engrenagem 4×,
# bastão 1/2, bloco 9×. Itens com entrada própria (ex.: minecraft:iron_ingot) têm prioridade,
# e itens que outros mods fabricam por receita recebem valor pela derivação normal.
METALS = [
    # (material, fórmula da barra, raridade, tem minério)
    ("iron", "Fe9", None, False), ("copper", "Cu9", None, False), ("gold", "Au9", "uncommon", False),
    ("tin", "Sn9", None, True), ("lead", "Pb9", None, True), ("nickel", "Ni9", None, True),
    ("zinc", "Zn9", None, True), ("aluminum", "Al9", None, True), ("silver", "Ag9", "uncommon", True),
    ("osmium", "Os9", "rare", True), ("platinum", "Pt9", "rare", True), ("iridium", "Ir9", "rare", True),
    ("uranium", "U9", "rare", True),
    ("titanium", "Ti9", "uncommon", True), ("tungsten", "W9", "rare", True), ("cobalt", "Co9", "uncommon", True),
    ("chromium", "Cr9", None, True), ("lithium", "Li9", None, True),
    # Ligas
    ("bronze", "Cu7 Sn2", None, False), ("brass", "Cu6 Zn3", None, False), ("steel", "Fe8 C1", None, False),
    ("invar", "Fe6 Ni3", None, False), ("constantan", "Cu5 Ni4", None, False),
    ("electrum", "Au5 Ag4", "uncommon", False), ("stainless_steel", "Fe6 Cr2 Ni1", "uncommon", False),
    ("duralumin", "Al7 Cu1 Mg1", "uncommon", False), ("titanium_alloy", "Ti7 Al1 V1", "rare", False),
    ("tungsten_carbide", "W5 C4", "rare", False), ("superalloy", "Ni5 Cr2 Co1 Ti1", "epic", False),
    # All the Mods (Allthemodium): metais fictícios → elementos exóticos
    ("allthemodium", "Ad9", "epic", True), ("vibranium", "Vb9", "legendary", True),
    ("unobtainium", "Ub9", "legendary", True),
]

def scaled(formula, factor):
    out = []
    for k, v in parse(formula).items():
        n = v * factor
        out.append(f"{k}{max(1, int(round(n)))}")
    return " ".join(out)

COMPAT = []
for metal, ingot, rarity, has_ore in METALS:
    forms = [("ingots", 1), ("nuggets", 1 / 9), ("raw_materials", 1), ("dusts", 1), ("plates", 1),
             ("gears", 4), ("rods", 0.5), ("wires", 0.5), ("storage_blocks", 9)]
    for form, factor in forms:
        COMPAT.append((f"c:{form}/{metal}", scaled(ingot, factor), rarity))
    if has_ore:
        COMPAT.append((f"c:storage_blocks/raw_{metal}", scaled(ingot, 9), rarity))
        COMPAT.append((f"c:ores/{metal}", add(ingot, SIO2), rarity))

GEMS = [
    # (gema, fórmula de uma gema, raridade)
    ("ruby", "Al4 O6", "uncommon"), ("sapphire", "Al4 O6", "uncommon"), ("peridot", "Mg4 Si2 O8", "uncommon"),
    ("certus_quartz", "Si4 O8", None), ("fluix", "Si4 O8 Rs2", "uncommon"),
]
for gem, formula, rarity in GEMS:
    COMPAT.append((f"c:gems/{gem}", formula, rarity))
    COMPAT.append((f"c:dusts/{gem}", formula, rarity))
    COMPAT.append((f"c:storage_blocks/{gem}", scaled(formula, 9), rarity))
    COMPAT.append((f"c:ores/{gem}", add(formula, SIO2), rarity))
COMPAT += [
    ("c:dusts/sulfur", "S4", None), ("c:gems/sulfur", "S4", None), ("c:dusts/saltpeter", "K2 N2 O6", None),
    ("c:dusts/coal", "C24", None), ("c:dusts/charcoal", "C24", None), ("c:dusts/diamond", "C512", "rare"),
    ("c:dusts/obsidian", "Si2 O4 Mg1 Fe1", None), ("c:dusts/quartz", "Si4 O8", None),
    ("c:dusts/lapis", LAPIS, "uncommon"), ("c:dusts/emerald", EMERALD, "rare"),
    ("c:silicon", "Si4", None),
]
for tag, formula, rarity in COMPAT:
    entry = {"tag": tag, "elements": parse(formula)}
    if rarity: entry["rarity"] = rarity
    w(f"data/atomcraft/atomcraft/compositions/compat/{tag.replace(':', '_').replace('/', '_')}.json", entry)

# ---------- Blocos ----------
MACHINES = ["atomizer", "analyzer", "replicator", "advanced_replicator", "drive", "terminal", "combustion_generator", "carbon_generator", "fusion_reactor", "synthesizer", "alloy_forge", "quantum_replicator", "wireless_transmitter", "chunk_loader", "pump", "fishing_machine", "brewing_machine", "organic_reconstructor", "teleporter", "electric_anvil"]
GENERATORS = ["combustion_generator", "carbon_generator"]
for b in MACHINES:
    if b == "quantum_replicator":
        # Controlador do multibloco: a frente acende quando a estrutura forma
        w(f"assets/atomcraft/blockstates/{b}.json", {"variants": {
            f"facing={d},formed={str(f).lower()}": ({"model": f"atomcraft:block/{b}" + ("_on" if f else "")} | ({"y": y} if y else {}))
            for d, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)) for f in (False, True)}})
        for suffix in ("", "_on"):
            w(f"assets/atomcraft/models/block/{b}{suffix}.json", {"parent": "minecraft:block/orientable", "textures": {
                "top": "atomcraft:block/quantum_casing", "front": f"atomcraft:block/{b}_front{suffix}",
                "side": "atomcraft:block/quantum_casing", "particle": "atomcraft:block/quantum_casing"}})
        w(f"assets/atomcraft/items/{b}.json", {"model": {"type": "minecraft:model", "model": f"atomcraft:block/{b}"}})
        continue
    if b in GENERATORS:
        # Como a fornalha: "lit" troca a frente para <gerador>_front_on. Lados e topo comuns aos dois.
        w(f"assets/atomcraft/blockstates/{b}.json", {"variants": {
            f"facing={d},lit={str(lit).lower()}": ({"model": f"atomcraft:block/{b}" + ("_on" if lit else "")} | ({"y": y} if y else {}))
            for d, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)) for lit in (False, True)}})
        for suffix in ("", "_on"):
            w(f"assets/atomcraft/models/block/{b}{suffix}.json", {"parent": "minecraft:block/orientable", "textures": {
                "top": "atomcraft:block/generator_top", "front": f"atomcraft:block/{b}_front{suffix}",
                "side": "atomcraft:block/generator_side", "particle": "atomcraft:block/generator_side"}})
        w(f"assets/atomcraft/items/{b}.json", {"model": {"type": "minecraft:model", "model": f"atomcraft:block/{b}"}})
        continue
    w(f"assets/atomcraft/blockstates/{b}.json", {"variants": {
        f"facing={d}": ({"model": f"atomcraft:block/{b}"} | ({"y": y} if y else {}))
        for d, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
    w(f"assets/atomcraft/models/block/{b}.json", {"parent": "minecraft:block/orientable", "textures": {
        "top": f"atomcraft:block/{b}_top", "front": f"atomcraft:block/{b}_front",
        "side": f"atomcraft:block/machine_side", "particle": "atomcraft:block/machine_side"}})
    w(f"assets/atomcraft/items/{b}.json", {"model": {"type": "minecraft:model", "model": f"atomcraft:block/{b}"}})

# Peças do Reator de Fusão (cubos simples; somem quando o reator forma)
REACTOR_PARTS = ["reactor_casing", "reactor_glass", "magnetic_coil", "central_solenoid", "reactor_port",
                 "quantum_casing", "quantum_glass", "quantum_core"]
for b in REACTOR_PARTS:
    w(f"assets/atomcraft/blockstates/{b}.json", {"variants": {"": {"model": f"atomcraft:block/{b}"}}})
    model = {"parent": "minecraft:block/cube_all", "textures": {"all": f"atomcraft:block/{b}"}}
    if b == "reactor_port":
        # Um pouco maior que um bloco: fica por cima do casco do modelo grande (sem z-fighting).
        model = {"parent": "minecraft:block/block", "textures": {"all": f"atomcraft:block/{b}", "particle": f"atomcraft:block/{b}"},
                 "elements": [{"from": [-0.1, -0.1, -0.1], "to": [16.1, 16.1, 16.1],
                               "faces": {f: {"uv": [0, 0, 16, 16], "texture": "#all"} for f in ("north", "east", "south", "west", "up", "down")}}]}
    if b == "reactor_glass":
        model["render_type"] = "minecraft:cutout"
    if b == "quantum_glass":
        model["render_type"] = "minecraft:translucent"
    w(f"assets/atomcraft/models/block/{b}.json", model)
    w(f"assets/atomcraft/items/{b}.json", {"model": {"type": "minecraft:model", "model": f"atomcraft:block/{b}"}})

# Módulos do reator e suas schematics
MODULE_TYPES = {"containment": (255, 90, 190), "injector": (255, 160, 60), "recycler": (90, 220, 120), "ignition": (255, 80, 60)}
MODULE_ITEMS = []
for mtype in MODULE_TYPES:
    for tier in (1, 2, 3):
        MODULE_ITEMS += [f"{mtype}_module_{tier}", f"{mtype}_module_{tier}_schematic"]
for d in MODULE_ITEMS:
    w(f"assets/atomcraft/models/item/{d}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"atomcraft:item/{d}"}})
    w(f"assets/atomcraft/items/{d}.json", {"model": {"type": "minecraft:model", "model": f"atomcraft:item/{d}"}})

# Modelo grande do reator formado (GeckoLib). Origem = centro da base; frente (controlador) em -Z.
CAP = ["-CCCCC-", "CCCCCCC", "CCCCCCC", "CCCSCCC", "CCCCCCC", "CCCCCCC", "-CCCCC-"]
RING = ["-CCCCC-", "C.....C", "C.BBB.C", "C.BSB.C", "C.BBB.C", "C.....C", "-CCCCC-"]
MID = ["-CVKVC-", "C.....C", "V.BBB.V", "C.BSB.C", "V.BBB.V", "C.....C", "-CVCVC-"]
TILES = {"C": (0, 0), "B": (16, 0), "S": (32, 0), "K": (48, 0), "V": (16, 16)}
def tile_uv(t, faces=("north", "east", "south", "west", "up", "down"), front=None):
    uv = {}
    for f in faces:
        u, v = TILES[front if (front and f == "north") else t]
        uv[f] = {"uv": [u, v], "uv_size": [16, 16]}
    return uv
shell = []
for y, layer in enumerate([CAP, RING, MID, RING, CAP]):
    for z, row in enumerate(layer):
        for x, c in enumerate(row):
            if c not in TILES:
                continue
            origin = [(x - 3) * 16 - 8, y * 16, (z - 3) * 16 - 8]
            if c == "K":
                cube = {"origin": origin, "size": [16, 16, 16], "inflate": -0.05, "uv": tile_uv("C", front="K")}
            else:
                cube = {"origin": origin, "size": [16, 16, 16], "inflate": -0.05, "uv": tile_uv(c)}
            shell.append(cube)
def plasma_cube(origin, size):
    return {"origin": origin, "size": size, "uv": {f: {"uv": [32, 16], "uv_size": [16, 16]} for f in ("north", "east", "south", "west", "up", "down")}}
plasma = [plasma_cube([-38, 35, -38], [76, 10, 10]), plasma_cube([-38, 35, 28], [76, 10, 10]),
          plasma_cube([-38, 35, -28], [10, 10, 56]), plasma_cube([28, 35, -28], [10, 10, 56])]
w("assets/atomcraft/geckolib/models/block/fusion_reactor_formed.geo.json", {"format_version": "1.12.0", "minecraft:geometry": [{
    "description": {"identifier": "geometry.fusion_reactor_formed", "texture_width": 64, "texture_height": 64,
                    "visible_bounds_width": 8, "visible_bounds_height": 6, "visible_bounds_offset": [0, 2.5, 0]},
    "bones": [{"name": "reactor", "pivot": [0, 0, 0]},
              {"name": "shell", "parent": "reactor", "pivot": [0, 0, 0], "cubes": shell},
              {"name": "plasma", "parent": "reactor", "pivot": [0, 40, 0], "cubes": plasma}]}]})
w("assets/atomcraft/geckolib/animations/block/fusion_reactor_formed.animation.json", {"format_version": "1.8.0", "animations": {
    "plasma": {"loop": True, "animation_length": 2.0, "bones": {"plasma": {"scale": {
        "0.0": [1, 1, 1], "1.0": [1.03, 1.3, 1.03], "2.0": [1, 1, 1]}}}}}})

# Cabo
def face(uv):
    return {"uv": uv, "texture": "#cable"}
w("assets/atomcraft/models/block/cable_core.json", {"textures": {"cable": "atomcraft:block/atomic_cable", "particle": "atomcraft:block/atomic_cable"},
    "elements": [{"from": [5, 5, 5], "to": [11, 11, 11], "faces": {f: face([5, 5, 11, 11]) for f in ("north", "south", "east", "west", "up", "down")}}]})
w("assets/atomcraft/models/block/cable_side.json", {"textures": {"cable": "atomcraft:block/atomic_cable", "particle": "atomcraft:block/atomic_cable"},
    "elements": [{"from": [6, 6, 0], "to": [10, 10, 5], "faces": {
        "north": face([6, 6, 10, 10]), "east": face([0, 6, 5, 10]), "west": face([0, 6, 5, 10]),
        "up": face([6, 0, 10, 5]), "down": face([6, 0, 10, 5])}}]})
w("assets/atomcraft/models/block/cable_item.json", {"parent": "minecraft:block/block", "textures": {"cable": "atomcraft:block/atomic_cable", "particle": "atomcraft:block/atomic_cable"},
    "elements": [
        {"from": [5, 5, 5], "to": [11, 11, 11], "faces": {f: face([5, 5, 11, 11]) for f in ("north", "south", "east", "west", "up", "down")}},
        {"from": [6, 6, 0], "to": [10, 10, 16], "faces": {"north": face([6, 6, 10, 10]), "south": face([6, 6, 10, 10]),
            "east": face([0, 6, 16, 10]), "west": face([0, 6, 16, 10]), "up": face([6, 0, 10, 16]), "down": face([6, 0, 10, 16])}}]})
multipart = [{"apply": {"model": "atomcraft:block/cable_core"}}]
for d, rot in (("north", {}), ("east", {"y": 90}), ("south", {"y": 180}), ("west", {"y": 270}), ("up", {"x": 270}), ("down", {"x": 90})):
    multipart.append({"when": {d: "true"}, "apply": {"model": "atomcraft:block/cable_side", "uvlock": True} | rot})
w("assets/atomcraft/blockstates/atomic_cable.json", {"multipart": multipart})
w("assets/atomcraft/items/atomic_cable.json", {"model": {"type": "minecraft:model", "model": "atomcraft:block/cable_item"}})

# Discos
DISKS = {"element_disk_16k": (90, 200, 120), "element_disk_64k": (230, 190, 60), "element_disk_256k": (90, 220, 230), "element_disk_1m": (190, 110, 230)}
# Com um modelo 3D próprio em models/item/disk.json, todos os discos usam esse modelo e só trocam a
# textura (disk_16k.png, disk_64k.png...). Sem ele, cada disco é um ícone plano.
DISK_MODEL = os.path.exists(os.path.join(R, "assets/atomcraft/models/item/disk.json"))
for d in DISKS:
    tier = d.replace("element_", "")
    if DISK_MODEL:
        wf(f"assets/atomcraft/models/item/{d}.json", {"parent": "atomcraft:item/disk", "textures": {
            "0": f"atomcraft:item/{tier}", "particle": f"atomcraft:item/{tier}"}})
    else:
        w(f"assets/atomcraft/models/item/{d}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"atomcraft:item/{d}"}})
    w(f"assets/atomcraft/items/{d}.json", {"model": {"type": "minecraft:model", "model": f"atomcraft:item/{d}"}})

# Drive com modelo próprio: os elementos chamados "drive" marcam os slots dos discos. Eles saem do
# modelo do bloco (drive_frame.json, gerado) porque os discos de verdade são desenhados por código,
# cada um com a textura do seu nível.
DRIVE_MODEL = os.path.join(R, "assets/atomcraft/models/block/drive.json")
if os.path.exists(DRIVE_MODEL):
    with open(DRIVE_MODEL, encoding="utf-8") as f:
        drive = json.load(f)
    if any(e.get("name") == "drive" for e in drive.get("elements", [])):
        frame = {k: v for k, v in drive.items() if k not in ("groups", "elements")}
        frame["elements"] = [e for e in drive["elements"] if e.get("name") != "drive"]
        wf("assets/atomcraft/models/block/drive_frame.json", frame)
        wf("assets/atomcraft/blockstates/drive.json", {"variants": {
            f"facing={d}": ({"model": "atomcraft:block/drive_frame"} | ({"y": y} if y else {}))
            for d, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})

# Máquinas de 2 blocos animadas (GeckoLib): o item também usa o modelo animado.
# models/item/<máquina>.json só define os tamanhos ("display") em cada lugar (inventário,
# mão, chão, moldura), calculados pela altura do modelo. Ajuste à vontade no Blockbench (aba Display).
TALL_MACHINES = ["analyzer", "atomizer", "replicator", "advanced_replicator"]
# Replicador Avançado sem modelo próprio: usa uma cópia do modelo/animações do Replicador com a textura
# em outro tom. Substitua os arquivos advanced_replicator.* pelos seus quando quiser.
GECKO = os.path.join(R, "assets/atomcraft/geckolib")
for kind, ext in (("models", "geo.json"), ("animations", "animation.json")):
    src, dst = os.path.join(GECKO, kind, "block", f"replicator.{ext}"), os.path.join(GECKO, kind, "block", f"advanced_replicator.{ext}")
    if os.path.exists(src) and (not os.path.exists(dst) or FORCE):
        open(dst, "w").write(open(src).read())
ADV_TEX = os.path.join(R, "assets/atomcraft/textures/block/advanced_replicator.png")
REP_TEX = os.path.join(R, "assets/atomcraft/textures/block/replicator.png")
if os.path.exists(REP_TEX) and (not os.path.exists(ADV_TEX) or FORCE):
    import colorsys
    img = Image.open(REP_TEX).convert("RGBA"); px = img.load()
    for yy in range(img.height):
        for xx in range(img.width):
            r, g, b2, a = px[xx, yy]
            h, l, s2 = colorsys.rgb_to_hls(r / 255, g / 255, b2 / 255)
            if s2 > 0.25:  # só as partes coloridas mudam de tom (laranja → violeta)
                r, g, b2 = (int(v * 255) for v in colorsys.hls_to_rgb((h + 0.72) % 1.0, l, s2))
            px[xx, yy] = (r, g, b2, a)
    img.save(ADV_TEX)
for b in TALL_MACHINES:
    geo = os.path.join(R, f"assets/atomcraft/geckolib/models/block/{b}.geo.json")
    if not os.path.exists(geo):
        continue
    bones = json.load(open(geo))["minecraft:geometry"][0]["bones"]
    half = max(c["origin"][1] + c["size"][1] for bone in bones for c in bone.get("cubes", [])) / 16 / 2  # meia altura, em blocos
    t = lambda scale, cos=1.0: round(-half * scale * 16 * cos, 2)
    w(f"assets/atomcraft/models/item/{b}.json", {"parent": f"atomcraft:block/{b}", "display": {
        "gui": {"rotation": [30, 225, 0], "translation": [0, t(0.36, 0.87), 0], "scale": [0.36, 0.36, 0.36]},
        "ground": {"rotation": [0, 0, 0], "translation": [0, 1, 0], "scale": [0.16, 0.16, 0.16]},
        "fixed": {"rotation": [0, 0, 0], "translation": [0, t(0.3), 0], "scale": [0.3, 0.3, 0.3]},
        "head": {"rotation": [0, 0, 0], "translation": [0, 4, 0], "scale": [0.4, 0.4, 0.4]},
        "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 1.5, 0], "scale": [0.22, 0.22, 0.22]},
        "thirdperson_lefthand": {"rotation": [75, 45, 0], "translation": [0, 1.5, 0], "scale": [0.22, 0.22, 0.22]},
        "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, -2, 0], "scale": [0.24, 0.24, 0.24]},
        "firstperson_lefthand": {"rotation": [0, 225, 0], "translation": [0, -2, 0], "scale": [0.24, 0.24, 0.24]}}})
    wf(f"assets/atomcraft/items/{b}.json", {"model": {"type": "minecraft:special", "base": f"atomcraft:item/{b}",
                                                     "model": {"type": "geckolib:geckolib"}}})

# Chips e schematics
CHIPS = ["speed_upgrade", "efficiency_upgrade", "speed_upgrade_schematic", "efficiency_upgrade_schematic",
         "simulation_upgrade", "simulation_upgrade_schematic", "bio_scanner", "cryo_upgrade"]
for d in CHIPS:
    w(f"assets/atomcraft/models/item/{d}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"atomcraft:item/{d}"}})
    w(f"assets/atomcraft/items/{d}.json", {"model": {"type": "minecraft:model", "model": f"atomcraft:item/{d}"}})

# Schematics nos baús do mundo (NeoForge global loot modifiers)
def modules(tier, weight):
    return [(f"{t}_module_{tier}_schematic", weight) for t in MODULE_TYPES]
SPEED, EFF = "speed_upgrade_schematic", "efficiency_upgrade_schematic"
# (tabelas do vanilla, [(schematic, peso)], peso de "nada")
LOOT = {
    "village": (["village/village_toolsmith", "village/village_weaponsmith", "village/village_armorer",
                 "village/village_cartographer", "village/village_temple", "village/village_mason"], [(SPEED, 3), (EFF, 1)], 16),
    "fortress": (["nether_bridge"], [(SPEED, 2), (EFF, 2)] + modules(1, 1), 8),
    "bastion": (["bastion_treasure"], [(SPEED, 1), (EFF, 1)] + modules(1, 1) + modules(2, 1), 8),
    "end": (["end_city_treasure"], [(SPEED, 1), (EFF, 3)] + modules(2, 2) + modules(3, 1), 8),
    "ancient_city": (["ancient_city"], modules(2, 1) + modules(3, 1), 12),
}
for name, (tables, entries, empty) in LOOT.items():
    w(f"data/atomcraft/loot_table/chests/schematics_{name}.json", {"type": "minecraft:chest", "pools": [{"rolls": 1, "entries":
        [{"type": "minecraft:item", "name": f"atomcraft:{item}", "weight": weight} for item, weight in entries]
        + [{"type": "minecraft:empty", "weight": empty}]}]})
    w(f"data/atomcraft/loot_modifiers/schematics_{name}.json", {"type": "neoforge:add_table",
        "conditions": [{"condition": "minecraft:any_of", "terms": [
            {"condition": "neoforge:loot_table_id", "loot_table_id": f"minecraft:chests/{t}"} for t in tables]}],
        "table": f"atomcraft:chests/schematics_{name}"})
# Nesta versão do NeoForge cada arquivo em loot_modifiers/ é carregado sozinho (sem lista global).

# Loot tables e tags
for b in MACHINES + ["atomic_cable"] + REACTOR_PARTS:
    conditions = [{"condition": "minecraft:survives_explosion"}]
    if b in TALL_MACHINES:
        # 2 blocos de altura: só a metade de baixo solta o item.
        conditions.append({"condition": "minecraft:block_state_property", "block": f"atomcraft:{b}", "properties": {"half": "lower"}})
    w(f"data/atomcraft/loot_table/blocks/{b}.json", {"type": "minecraft:block", "pools": [{"rolls": 1,
        "entries": [{"type": "minecraft:item", "name": f"atomcraft:{b}"}], "conditions": conditions}]})

# Receitas
def shaped(name, pattern, key, result, count=1):
    w(f"data/atomcraft/recipe/{name}.json", {"type": "minecraft:crafting_shaped", "category": "misc",
        "pattern": pattern, "key": key, "result": {"id": result, "count": count}})
IRON, RED = "minecraft:iron_ingot", "minecraft:redstone"
# Lente Atômica: entra no lugar da ametista em todas as receitas do mod (1 ametista → 1 lente)
AME = "atomcraft:atomic_lens"
shaped("atomizer", ["IAI", "ARA", "IRI"], {"I": IRON, "A": AME, "R": RED}, "atomcraft:atomizer")
# Progressão: atomizador, drive, terminal, gerador a combustão, disco 16k, cabo e Forja de Ligas usam só
# itens do vanilla; o resto pede ligas (aço → inox/invar → titânio/carbeto → superliga) e circuitos.
def plate(m): return f"atomcraft:{m}_plate"
CIRCUIT, WIRE = "atomcraft:circuit_board", "atomcraft:copper_wire"
shaped("alloy_forge", ["IAI", "CFC", "IRI"], {"I": IRON, "A": AME, "C": "minecraft:copper_ingot", "F": "minecraft:blast_furnace", "R": RED}, "atomcraft:alloy_forge")
shaped("analyzer", ["PCP", "AAA", "PRP"], {"P": plate("steel"), "C": CIRCUIT, "A": AME, "R": RED}, "atomcraft:analyzer")
shaped("advanced_replicator", ["PCP", "DRD", "PCP"], {"P": plate("stainless_steel"), "C": CIRCUIT, "D": "minecraft:diamond", "R": "atomcraft:replicator"}, "atomcraft:advanced_replicator")
shaped("quantum_replicator", ["SCS", "EAE", "SCS"], {"S": plate("superalloy"), "C": CIRCUIT, "E": "minecraft:echo_shard", "A": "atomcraft:advanced_replicator"}, "atomcraft:quantum_replicator")
shaped("quantum_casing", ["TDT", "DRD", "TDT"], {"T": plate("titanium_alloy"), "D": plate("duralumin"), "R": RED}, "atomcraft:quantum_casing", 8)
shaped("quantum_glass", ["CGC", "GAG", "CGC"], {"C": "atomcraft:quantum_casing", "G": "minecraft:glass", "A": AME}, "atomcraft:quantum_glass", 4)
shaped("quantum_core", ["TCT", "ENE", "TCT"], {"T": plate("tungsten_carbide"), "C": CIRCUIT, "E": "minecraft:echo_shard", "N": "minecraft:nether_star"}, "atomcraft:quantum_core")
shaped("replicator", ["PCP", "ERE", "PDP"], {"P": plate("steel"), "C": CIRCUIT, "E": "minecraft:ender_pearl", "R": "minecraft:redstone_block", "D": "minecraft:diamond"}, "atomcraft:replicator")
shaped("drive", ["IRI", "ICI", "IAI"], {"I": IRON, "R": RED, "C": "minecraft:chest", "A": AME}, "atomcraft:drive")
shaped("terminal", ["IGI", "ARA", "III"], {"I": IRON, "G": "minecraft:glass", "A": AME, "R": RED}, "atomcraft:terminal")
shaped("combustion_generator", ["III", "IFI", "CRC"], {"I": IRON, "F": "minecraft:furnace", "C": "minecraft:copper_ingot", "R": RED}, "atomcraft:combustion_generator")
shaped("carbon_generator", ["PAP", "AGA", "PBP"], {"P": plate("steel"), "A": AME, "G": "atomcraft:combustion_generator", "B": "minecraft:blast_furnace"}, "atomcraft:carbon_generator")
shaped("fusion_reactor", ["SCS", "ENE", "SCS"], {"S": plate("superalloy"), "C": CIRCUIT, "E": "minecraft:end_crystal", "N": "minecraft:nether_star"}, "atomcraft:fusion_reactor")
shaped("synthesizer", ["GCG", "RTR", "PPP"], {"G": "minecraft:gold_ingot", "C": CIRCUIT, "R": RED, "T": "minecraft:crafting_table", "P": plate("brass")}, "atomcraft:synthesizer")
shaped("reactor_casing", ["SLS", "LRL", "SLS"], {"S": plate("stainless_steel"), "L": plate("lead"), "R": RED}, "atomcraft:reactor_casing", 8)
shaped("reactor_glass", ["XGX", "G G", "XGX"], {"X": "atomcraft:reactor_casing", "G": "minecraft:glass"}, "atomcraft:reactor_glass", 4)
shaped("magnetic_coil", ["WSW", "SIS", "WSW"], {"W": WIRE, "S": plate("invar"), "I": "minecraft:iron_block"}, "atomcraft:magnetic_coil", 2)
shaped("central_solenoid", ["TMT", "MEM", "TMT"], {"T": plate("tungsten_carbide"), "M": "atomcraft:magnetic_coil", "E": "minecraft:ender_eye"}, "atomcraft:central_solenoid")
shaped("reactor_port", ["XAX", "AHA", "XAX"], {"X": "atomcraft:reactor_casing", "A": "atomcraft:atomic_cable", "H": "minecraft:hopper"}, "atomcraft:reactor_port", 2)
shaped("atomic_cable", ["NNN", "RAR", "NNN"], {"N": "minecraft:iron_nugget", "R": RED, "A": AME}, "atomcraft:atomic_cable", 8)
shaped("element_disk_16k", ["ARA", "RIR", "III"], {"A": AME, "R": RED, "I": IRON}, "atomcraft:element_disk_16k")
shaped("element_disk_64k", ["PRP", "RCR", "PPP"], {"P": plate("steel"), "R": RED, "C": CIRCUIT}, "atomcraft:element_disk_64k")
shaped("element_disk_256k", ["PRP", "DCD", "PPP"], {"P": plate("stainless_steel"), "R": RED, "D": "minecraft:diamond", "C": CIRCUIT}, "atomcraft:element_disk_256k")
shaped("element_disk_1m", ["PRP", "ECE", "PPP"], {"P": plate("titanium_alloy"), "R": RED, "E": "minecraft:ender_eye", "C": CIRCUIT}, "atomcraft:element_disk_1m")

# ---------- Materiais: metais, ligas, minérios e componentes ----------
# (id, nome en, nome pt, cor RGB, fórmula do lingote (9 átomos), raridade, tier)
MATERIALS = [
    ("tin", "Tin", "Estanho", (206, 210, 216), "Sn9", None, 1),
    ("zinc", "Zinc", "Zinco", (168, 178, 204), "Zn9", None, 1),
    ("lead", "Lead", "Chumbo", (98, 104, 130), "Pb9", None, 1),
    ("nickel", "Nickel", "Níquel", (204, 204, 162), "Ni9", None, 2),
    ("cobalt", "Cobalt", "Cobalto", (74, 112, 222), "Co9", "uncommon", 2),
    ("titanium", "Titanium", "Titânio", (192, 198, 210), "Ti9", "uncommon", 3),
    ("tungsten", "Tungsten", "Tungstênio", (86, 92, 104), "W9", "rare", 3),
    ("steel", "Steel", "Aço", (132, 140, 152), "Fe8 C1", None, 1),
    ("bronze", "Bronze", "Bronze", (205, 128, 52), "Cu7 Sn2", None, 1),
    ("brass", "Brass", "Latão", (226, 190, 92), "Cu6 Zn3", None, 1),
    ("stainless_steel", "Stainless Steel", "Aço Inoxidável", (202, 212, 222), "Fe6 Cr2 Ni1", "uncommon", 2),
    ("duralumin", "Duralumin", "Duralumínio", (218, 222, 230), "Al7 Cu1 Mg1", "uncommon", 2),
    ("invar", "Invar", "Invar", (166, 172, 150), "Fe6 Ni3", "uncommon", 2),
    ("titanium_alloy", "Titanium Alloy", "Liga de Titânio", (150, 166, 194), "Ti7 Al1 V1", "rare", 3),
    ("tungsten_carbide", "Tungsten Carbide", "Carbeto de Tungstênio", (62, 64, 76), "W5 C4", "rare", 3),
    ("superalloy", "Superalloy", "Superliga", (118, 152, 140), "Ni5 Cr2 Co1 Ti1", "epic", 4),
]
ALLOY_IDS = ["steel", "bronze", "brass", "stainless_steel", "duralumin", "invar", "titanium_alloy", "tungsten_carbide", "superalloy"]
# (id, en, pt, cor das pintas, fórmula do minério bruto, raridade, ferramenta, lingote ao fundir, (tamanho, veios/chunk, y mín, y máx))
ORE_TYPES = [
    ("tin", "Tin", "Estanho", (228, 228, 232), "Sn9", None, "stone", "tin", (9, 10, -16, 112)),
    ("zinc", "Zinc", "Zinco", (176, 188, 222), "Zn9", None, "stone", "zinc", (8, 8, -16, 80)),
    ("lead", "Lead", "Chumbo", (110, 116, 150), "Pb9", None, "stone", "lead", (8, 6, -32, 64)),
    ("lithium", "Lithium", "Lítio", (232, 168, 232), "Li6 Al1 Si2", None, "stone", None, (6, 4, -16, 64)),
    ("nickel", "Nickel", "Níquel", (220, 220, 172), "Ni9", None, "iron", "nickel", (7, 6, -48, 48)),
    ("chromium", "Chromium", "Cromo", (140, 162, 222), "Cr6 Fe3", None, "iron", None, (6, 5, -48, 32)),
    ("cobalt", "Cobalt", "Cobalto", (80, 124, 236), "Co9", "uncommon", "iron", "cobalt", (5, 4, -64, 24)),
    ("titanium", "Titanium", "Titânio", (214, 218, 228), "Ti8 V1", "uncommon", "iron", "titanium", (5, 4, -64, 16)),
    ("tungsten", "Tungsten", "Tungstênio", (250, 214, 120), "W9", "rare", "diamond", "tungsten", (4, 3, -64, -8)),
]
COMPONENTS = [("copper_wire", "Copper Wire", "Fio de Cobre"), ("silicon_wafer", "Silicon Wafer", "Wafer de Silício"),
              ("circuit_board", "Circuit Board", "Placa de Circuito"), ("atomic_lens", "Atomic Lens", "Lente Atômica"),
              ("superconducting_wire", "Superconducting Wire", "Fio Supercondutor")]
MAT_LANG = {}

def item_model(name, texture=None):
    w(f"assets/atomcraft/models/item/{name}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"atomcraft:item/{texture or name}"}})
    w(f"assets/atomcraft/items/{name}.json", {"model": {"type": "minecraft:model", "model": f"atomcraft:item/{name}"}})

def block_item(name, model=None):
    w(f"assets/atomcraft/items/{name}.json", {"model": {"type": "minecraft:model", "model": f"atomcraft:block/{model or name}"}})

def simple_block(name, texture):
    w(f"assets/atomcraft/blockstates/{name}.json", {"variants": {"": {"model": f"atomcraft:block/{name}"}}})
    w(f"assets/atomcraft/models/block/{name}.json", {"parent": "minecraft:block/cube_all", "textures": {"all": f"atomcraft:block/{texture}"}})
    block_item(name)

def self_drop(name):
    w(f"data/atomcraft/loot_table/blocks/{name}.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0,
        "entries": [{"type": "minecraft:item", "name": f"atomcraft:{name}"}], "conditions": [{"condition": "minecraft:survives_explosion"}]}]})

def recipe(name, data):
    w(f"data/atomcraft/recipe/{name}.json", data)

def shapeless(name, ingredients, result, count=1):
    recipe(name, {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": ingredients, "result": {"id": result, "count": count}})

def stonecut(name, ingredient, result, count=1):
    recipe(name, {"type": "minecraft:stonecutting", "ingredient": ingredient, "result": {"id": result, "count": count}})

def cook(name, kind, ingredient, result, xp, time):
    recipe(name, {"type": f"minecraft:{kind}", "category": "misc", "ingredient": ingredient, "result": {"id": result}, "experience": xp, "cookingtime": time})

def stairs_states(name, tex):
    base = f"atomcraft:block/{name}"
    for suffix, parent in (("", "stairs"), ("_inner", "inner_stairs"), ("_outer", "outer_stairs")):
        w(f"assets/atomcraft/models/block/{name}{suffix}.json", {"parent": f"minecraft:block/{parent}",
            "textures": {"bottom": tex, "top": tex, "side": tex}})
    variants = {}
    facing_y = {"east": 0, "south": 90, "west": 180, "north": 270}
    for facing, fy in facing_y.items():
        for half in ("bottom", "top"):
            for shape in ("straight", "inner_left", "inner_right", "outer_left", "outer_right"):
                model = base + ("_inner" if shape.startswith("inner") else "_outer" if shape.startswith("outer") else "")
                y = fy
                if half == "bottom" and shape in ("inner_left", "outer_left"): y = fy - 90
                if half == "top" and shape in ("inner_right", "outer_right"): y = fy + 90
                y %= 360
                v = {"model": model}
                if half == "top": v["x"] = 180
                if y: v["y"] = y
                if half == "top" or y: v["uvlock"] = True
                variants[f"facing={facing},half={half},shape={shape}"] = v
    w(f"assets/atomcraft/blockstates/{name}.json", {"variants": variants})

def slab_states(name, tex, full):
    w(f"assets/atomcraft/models/block/{name}.json", {"parent": "minecraft:block/slab", "textures": {"bottom": tex, "top": tex, "side": tex}})
    w(f"assets/atomcraft/models/block/{name}_top.json", {"parent": "minecraft:block/slab_top", "textures": {"bottom": tex, "top": tex, "side": tex}})
    w(f"assets/atomcraft/blockstates/{name}.json", {"variants": {
        "type=bottom": {"model": f"atomcraft:block/{name}"}, "type=top": {"model": f"atomcraft:block/{name}_top"},
        "type=double": {"model": full}}})

def wall_states(name, tex):
    for suffix, parent in (("_post", "template_wall_post"), ("_side", "template_wall_side"), ("_side_tall", "template_wall_side_tall"),
                           ("_inventory", "wall_inventory")):
        w(f"assets/atomcraft/models/block/{name}{suffix}.json", {"parent": f"minecraft:block/{parent}", "textures": {"wall": tex}})
    base = f"atomcraft:block/{name}"
    parts = [{"when": {"up": "true"}, "apply": {"model": base + "_post"}}]
    for d, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        for height, suffix in (("low", "_side"), ("tall", "_side_tall")):
            apply = {"model": base + suffix, "uvlock": True}
            if y: apply["y"] = y
            parts.append({"when": {d: height}, "apply": apply})
    w(f"assets/atomcraft/blockstates/{name}.json", {"multipart": parts})

MATERIAL_BLOCKS = []
for mid, en_name, pt_name, color, formula, rarity, tier in MATERIALS:
    ingot, plate, blk = f"{mid}_ingot", f"{mid}_plate", f"{mid}_block"
    slab, stairs, wall = f"{mid}_slab", f"{mid}_stairs", f"{mid}_wall"
    tex = f"atomcraft:block/{blk}"
    entry = {"item": f"atomcraft:{ingot}", "elements": parse(formula)}
    if rarity: entry["rarity"] = rarity
    w(f"data/atomcraft/atomcraft/compositions/{ingot}.json", entry)
    item_model(ingot); item_model(plate)
    simple_block(blk, blk)
    slab_states(slab, tex, f"atomcraft:block/{blk}"); block_item(slab)
    stairs_states(stairs, tex); block_item(stairs)
    wall_states(wall, tex); block_item(wall, wall + "_inventory")
    for b in (blk, stairs, wall):
        self_drop(b)
    w(f"data/atomcraft/loot_table/blocks/{slab}.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0,
        "entries": [{"type": "minecraft:item", "name": f"atomcraft:{slab}", "functions": [
            {"function": "minecraft:set_count", "add": False, "count": 2,
             "conditions": [{"condition": "minecraft:block_state_property", "block": f"atomcraft:{slab}", "properties": {"type": "double"}}]},
            {"function": "minecraft:explosion_decay"}]}]}]})
    MATERIAL_BLOCKS += [blk, slab, stairs, wall]
    shaped(blk, ["###", "###", "###"], {"#": f"atomcraft:{ingot}"}, f"atomcraft:{blk}")
    shapeless(f"{ingot}_from_{blk}", [f"atomcraft:{blk}"], f"atomcraft:{ingot}", 9)
    shaped(plate, ["#", "#"], {"#": f"atomcraft:{ingot}"}, f"atomcraft:{plate}", 2)
    shaped(slab, ["###"], {"#": f"atomcraft:{blk}"}, f"atomcraft:{slab}", 6)
    shaped(stairs, ["#  ", "## ", "###"], {"#": f"atomcraft:{blk}"}, f"atomcraft:{stairs}", 4)
    shaped(wall, ["###", "###"], {"#": f"atomcraft:{blk}"}, f"atomcraft:{wall}", 6)
    stonecut(f"{slab}_from_stonecutting", f"atomcraft:{blk}", f"atomcraft:{slab}", 2)
    stonecut(f"{stairs}_from_stonecutting", f"atomcraft:{blk}", f"atomcraft:{stairs}")
    stonecut(f"{wall}_from_stonecutting", f"atomcraft:{blk}", f"atomcraft:{wall}")
    for key, e, p in ((ingot, f"{en_name} Ingot", f"Lingote de {pt_name}"), (plate, f"{en_name} Plate", f"Chapa de {pt_name}")):
        MAT_LANG[f"item.atomcraft.{key}"] = (e, p)
    for key, e, p in ((blk, f"Block of {en_name}", f"Bloco de {pt_name}"), (slab, f"{en_name} Slab", f"Laje de {pt_name}"),
                      (stairs, f"{en_name} Stairs", f"Escada de {pt_name}"), (wall, f"{en_name} Wall", f"Muro de {pt_name}")):
        MAT_LANG[f"block.atomcraft.{key}"] = (e, p)

ORE_BLOCKS = []
TOOL_TAGS = {"stone": [], "iron": [], "diamond": []}
for oid, en_name, pt_name, color, formula, rarity, tool, smelts, (size, count, ymin, ymax) in ORE_TYPES:
    raw, ore, deep = f"raw_{oid}", f"{oid}_ore", f"deepslate_{oid}_ore"
    for key, content in ((raw, formula), (ore, add(formula, SIO2)), (deep, add(formula, "Si1 O2 Mg1"))):
        entry = {"item": f"atomcraft:{key}", "elements": parse(content)}
        if rarity: entry["rarity"] = rarity
        w(f"data/atomcraft/atomcraft/compositions/{key}.json", entry)
    item_model(raw)
    simple_block(ore, ore); simple_block(deep, deep)
    ORE_BLOCKS += [ore, deep]
    TOOL_TAGS[tool] += [ore, deep]
    for b in (ore, deep):
        w(f"data/atomcraft/loot_table/blocks/{b}.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0, "entries": [{
            "type": "minecraft:alternatives", "children": [
                {"type": "minecraft:item", "name": f"atomcraft:{b}", "conditions": [{"condition": "minecraft:match_tool", "predicate": {
                    "predicates": {"minecraft:enchantments": [{"enchantments": "minecraft:silk_touch", "levels": {"min": 1}}]}}}]},
                {"type": "minecraft:item", "name": f"atomcraft:{raw}", "functions": [
                    {"function": "minecraft:apply_bonus", "enchantment": "minecraft:fortune", "formula": "minecraft:ore_drops"},
                    {"function": "minecraft:explosion_decay"}]}]}]}]})
    if smelts:
        ingot = f"atomcraft:{smelts}_ingot"
        for src in (raw, ore, deep):
            cook(f"{smelts}_ingot_from_smelting_{src}", "smelting", f"atomcraft:{src}", ingot, 0.7, 200)
            cook(f"{smelts}_ingot_from_blasting_{src}", "blasting", f"atomcraft:{src}", ingot, 0.7, 100)
    # Geração no mundo (veios de pedra e deepslate em todo o Overworld)
    w(f"data/atomcraft/worldgen/configured_feature/ore_{oid}.json", {"type": "minecraft:ore", "config": {
        "size": size, "discard_chance_on_air_exposure": 0.0, "targets": [
            {"target": {"predicate_type": "minecraft:tag_match", "tag": "minecraft:stone_ore_replaceables"}, "state": {"Name": f"atomcraft:{ore}"}},
            {"target": {"predicate_type": "minecraft:tag_match", "tag": "minecraft:deepslate_ore_replaceables"}, "state": {"Name": f"atomcraft:{deep}"}}]}})
    w(f"data/atomcraft/worldgen/placed_feature/ore_{oid}.json", {"feature": f"atomcraft:ore_{oid}", "placement": [
        {"type": "minecraft:count", "count": count}, {"type": "minecraft:in_square"},
        {"type": "minecraft:height_range", "height": {"type": "minecraft:uniform",
            "min_inclusive": {"absolute": ymin}, "max_inclusive": {"absolute": ymax}}},
        {"type": "minecraft:biome"}]})
    w(f"data/atomcraft/neoforge/biome_modifier/ore_{oid}.json", {"type": "neoforge:add_features", "biomes": "#minecraft:is_overworld",
        "features": f"atomcraft:ore_{oid}", "step": "underground_ores"})
    MAT_LANG[f"item.atomcraft.{raw}"] = (f"Raw {en_name}", f"{pt_name} Bruto" if pt_name not in ("Prata",) else f"{pt_name} Bruta")
    MAT_LANG[f"block.atomcraft.{ore}"] = (f"{en_name} Ore", f"Minério de {pt_name}")
    MAT_LANG[f"block.atomcraft.{deep}"] = (f"Deepslate {en_name} Ore", f"Minério de {pt_name} de Ardósia Profunda")
    # Tags comuns
    w(f"data/c/tags/block/ores/{oid}.json", {"values": [f"atomcraft:{ore}", f"atomcraft:{deep}"]})
    w(f"data/c/tags/item/ores/{oid}.json", {"values": [f"atomcraft:{ore}", f"atomcraft:{deep}"]})
    w(f"data/c/tags/item/raw_materials/{oid}.json", {"values": [f"atomcraft:{raw}"]})
w("data/c/tags/block/ores.json", {"values": [f"#c:ores/{o[0]}" for o in ORE_TYPES]})
w("data/c/tags/item/ores.json", {"values": [f"#c:ores/{o[0]}" for o in ORE_TYPES]})
w("data/c/tags/item/raw_materials.json", {"values": [f"#c:raw_materials/{o[0]}" for o in ORE_TYPES]})
for tag_dir in ("block", "item"):
    w(f"data/c/tags/{tag_dir}/ores_in_ground/stone.json", {"values": [f"atomcraft:{o[0]}_ore" for o in ORE_TYPES]})
    w(f"data/c/tags/{tag_dir}/ores_in_ground/deepslate.json", {"values": [f"atomcraft:deepslate_{o[0]}_ore" for o in ORE_TYPES]})
for mid, *_ in MATERIALS:
    w(f"data/c/tags/item/ingots/{mid}.json", {"values": [f"atomcraft:{mid}_ingot"]})
    w(f"data/c/tags/item/plates/{mid}.json", {"values": [f"atomcraft:{mid}_plate"]})
    w(f"data/c/tags/block/storage_blocks/{mid}.json", {"values": [f"atomcraft:{mid}_block"]})
    w(f"data/c/tags/item/storage_blocks/{mid}.json", {"values": [f"atomcraft:{mid}_block"]})
w("data/c/tags/item/ingots.json", {"values": [f"#c:ingots/{m[0]}" for m in MATERIALS]})
w("data/c/tags/item/plates.json", {"values": [f"#c:plates/{m[0]}" for m in MATERIALS]})
w("data/c/tags/block/storage_blocks.json", {"values": [f"#c:storage_blocks/{m[0]}" for m in MATERIALS]})
w("data/c/tags/item/storage_blocks.json", {"values": [f"#c:storage_blocks/{m[0]}" for m in MATERIALS]})
w("data/c/tags/item/wires/copper.json", {"values": ["atomcraft:copper_wire"]})
for tag_dir in ("block", "item"):
    w(f"data/minecraft/tags/{tag_dir}/slabs.json", {"values": [f"atomcraft:{m[0]}_slab" for m in MATERIALS]})
    w(f"data/minecraft/tags/{tag_dir}/stairs.json", {"values": [f"atomcraft:{m[0]}_stairs" for m in MATERIALS]})
    w(f"data/minecraft/tags/{tag_dir}/walls.json", {"values": [f"atomcraft:{m[0]}_wall" for m in MATERIALS]})

for cid, e, p in COMPONENTS:
    item_model(cid)
    MAT_LANG[f"item.atomcraft.{cid}"] = (e, p)
w("data/atomcraft/atomcraft/compositions/silicon_wafer.json", {"item": "atomcraft:silicon_wafer", "elements": parse("Si9")})
shaped("copper_wire", ["CCC"], {"C": "minecraft:copper_ingot"}, "atomcraft:copper_wire", 6)
shaped("cryo_upgrade", ["IWI", "WEW", "ICI"], {"I": "minecraft:blue_ice", "W": "atomcraft:superconducting_wire",
                                              "E": "atomcraft:efficiency_upgrade", "C": CIRCUIT}, "atomcraft:cryo_upgrade")
recipe("atomic_lens", {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": ["minecraft:amethyst_shard"],
                       "result": {"id": "atomcraft:atomic_lens", "count": 1}})
shaped("circuit_board", ["WRW", "GSG", "WRW"], {"W": "atomcraft:copper_wire", "R": "minecraft:redstone", "G": "minecraft:gold_nugget",
                                                "S": "atomcraft:silicon_wafer"}, "atomcraft:circuit_board", 2)

# Receitas da Forja de Ligas (data/atomcraft/atomcraft/alloys). Os elementos = composição do resultado.
FORGE_TIER = {1: (4000, 100), 2: (12000, 160), 3: (40000, 240), 4: (120000, 400)}
order = 0
for mid, en_name, pt_name, color, formula, rarity, tier in sorted(MATERIALS, key=lambda m: (m[0] not in ALLOY_IDS, m[6])):
    order += 10
    energy, ticks = FORGE_TIER[tier] if mid in ALLOY_IDS else (2000, 60)
    w(f"data/atomcraft/atomcraft/alloys/{mid}.json", {"result": f"atomcraft:{mid}_ingot", "count": 1, "elements": parse(formula),
                                                      "energy": energy, "ticks": ticks, "order": order})
# Fio Supercondutor: filamentos de V₃Si (supercondutor real) numa matriz de cobre, resfriados com hélio líquido
SC_WIRE = "V3 Si1 Cu4 He2"
w("data/atomcraft/atomcraft/compositions/superconducting_wire.json", {"item": "atomcraft:superconducting_wire", "elements": parse(SC_WIRE)})
w("data/atomcraft/atomcraft/alloys/superconducting_wire.json", {"result": "atomcraft:superconducting_wire", "count": 1, "elements": parse(SC_WIRE),
                                                                "energy": 60000, "ticks": 300, "order": order + 20})
w("data/atomcraft/atomcraft/alloys/silicon_wafer.json", {"result": "atomcraft:silicon_wafer", "count": 1, "elements": parse("Si9"),
                                                         "energy": 6000, "ticks": 120, "order": order + 10})

w("data/minecraft/tags/block/mineable/pickaxe.json", {"values": [f"atomcraft:{b}" for b in MACHINES + ["atomic_cable"] + REACTOR_PARTS + MATERIAL_BLOCKS + ORE_BLOCKS]})
w("data/minecraft/tags/block/needs_iron_tool.json", {"values": [f"atomcraft:{b}" for b in MACHINES + REACTOR_PARTS + TOOL_TAGS["iron"]]
                                                     + [f"atomcraft:{m[0]}_{s}" for m in MATERIALS if m[6] >= 2 for s in ("block", "slab", "stairs", "wall")]})
w("data/minecraft/tags/block/needs_stone_tool.json", {"values": [f"atomcraft:{b}" for b in TOOL_TAGS["stone"]]
                                                      + [f"atomcraft:{m[0]}_{s}" for m in MATERIALS if m[6] < 2 for s in ("block", "slab", "stairs", "wall")]})
w("data/minecraft/tags/block/needs_diamond_tool.json", {"values": [f"atomcraft:{b}" for b in TOOL_TAGS["diamond"]]})

# ---------- Armazenamento de energia: células e Matriz de Energia ----------
CELLS = {"basic_energy_cell": (220, 70, 60), "advanced_energy_cell": (240, 170, 50), "elite_energy_cell": (70, 210, 230),
         "creative_energy_cell": (200, 80, 235)}  # criativa: sem receita
for b in CELLS:
    w(f"assets/atomcraft/blockstates/{b}.json", {"variants": {
        f"facing={d}": ({"model": f"atomcraft:block/{b}"} | ({"y": y} if y else {}))
        for d, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
    w(f"assets/atomcraft/models/block/{b}.json", {"parent": "minecraft:block/orientable", "textures": {
        "top": f"atomcraft:block/{b}_top", "front": f"atomcraft:block/{b}_front",
        "side": f"atomcraft:block/{b}_side", "particle": f"atomcraft:block/{b}_side"}})
    w(f"assets/atomcraft/items/{b}.json", {"model": {"type": "minecraft:model", "model": f"atomcraft:block/{b}"}})
b = "energy_matrix"
w(f"assets/atomcraft/blockstates/{b}.json", {"variants": {
    f"facing={d},formed={str(f).lower()}": ({"model": f"atomcraft:block/{b}" + ("_on" if f else "")} | ({"y": y} if y else {}))
    for d, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)) for f in (False, True)}})
for suffix in ("", "_on"):
    w(f"assets/atomcraft/models/block/{b}{suffix}.json", {"parent": "minecraft:block/orientable", "textures": {
        "top": "atomcraft:block/matrix_casing", "front": f"atomcraft:block/{b}_front{suffix}",
        "side": "atomcraft:block/matrix_casing", "particle": "atomcraft:block/matrix_casing"}})
w(f"assets/atomcraft/items/{b}.json", {"model": {"type": "minecraft:model", "model": f"atomcraft:block/{b}"}})
for part in ("matrix_casing", "matrix_glass", "matrix_core"):
    w(f"assets/atomcraft/blockstates/{part}.json", {"variants": {"": {"model": f"atomcraft:block/{part}"}}})
    model = {"parent": "minecraft:block/cube_all", "textures": {"all": f"atomcraft:block/{part}"}}
    if part == "matrix_glass":
        model["render_type"] = "minecraft:translucent"
    w(f"assets/atomcraft/models/block/{part}.json", model)
    w(f"assets/atomcraft/items/{part}.json", {"model": {"type": "minecraft:model", "model": f"atomcraft:block/{part}"}})
# Interface da Matriz (bloco matrix_port): modelo do Blockbench energy_matrix_interface, uma textura por modo
wf("assets/atomcraft/blockstates/matrix_port.json", {"variants": {
    "mode=both": {"model": "atomcraft:block/energy_matrix_interface"},
    "mode=input": {"model": "atomcraft:block/energy_matrix_interface_input"},
    "mode=output": {"model": "atomcraft:block/energy_matrix_interface_output"}}})
for mode, tex in (("input", "in"), ("output", "out")):
    wf(f"assets/atomcraft/models/block/energy_matrix_interface_{mode}.json", {"parent": "atomcraft:block/energy_matrix_interface",
        "textures": {"0": f"atomcraft:block/energy_matrix_interface_{tex}", "particle": f"atomcraft:block/energy_matrix_interface_{tex}"}})
wf("assets/atomcraft/items/matrix_port.json", {"model": {"type": "minecraft:model", "model": "atomcraft:item/energy_matrix_interface"}})
_em = os.path.join(R, "assets/atomcraft/geckolib/animations/block/energy_matrix.animation.json")
if not os.path.exists(_em) or not json.load(open(_em)).get("animations"):
    # Arquivo de animação vazio dá erro no GeckoLib ("No animation definitions found"): uma animação parada basta
    wf("assets/atomcraft/geckolib/animations/block/energy_matrix.animation.json",
       {"format_version": "1.8.0", "animations": {"idle": {"loop": True, "animation_length": 1.0, "bones": {}}}})
ENERGY_BLOCKS = list(CELLS) + ["energy_matrix", "matrix_casing", "matrix_glass", "matrix_core", "matrix_port"]
for b in ENERGY_BLOCKS:
    entry = {"type": "minecraft:item", "name": f"atomcraft:{b}"}
    if b in CELLS or b == "energy_matrix":
        # A energia fica guardada no item
        entry["functions"] = [{"function": "minecraft:copy_components", "source": "block_entity", "include": ["atomcraft:stored_energy"]}]
    w(f"data/atomcraft/loot_table/blocks/{b}.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0,
        "entries": [entry], "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
def pl(m): return f"atomcraft:{m}_plate"
shaped("basic_energy_cell", ["LWL", "RBR", "LWL"], {"L": pl("lead"), "W": WIRE, "R": RED, "B": "minecraft:redstone_block"}, "atomcraft:basic_energy_cell")
shaped("advanced_energy_cell", ["CLC", "EBE", "CLC"], {"C": pl("cobalt"), "L": "atomcraft:raw_lithium", "E": CIRCUIT, "B": "atomcraft:basic_energy_cell"}, "atomcraft:advanced_energy_cell")
shaped("elite_energy_cell", ["SGS", "EBE", "SGS"], {"S": pl("stainless_steel"), "G": "minecraft:coal_block", "E": CIRCUIT, "B": "atomcraft:advanced_energy_cell"}, "atomcraft:elite_energy_cell")
shaped("energy_matrix", ["SCS", "EXE", "SCS"], {"S": pl("superalloy"), "C": CIRCUIT, "E": "atomcraft:elite_energy_cell", "X": "minecraft:end_crystal"}, "atomcraft:energy_matrix")
shaped("matrix_casing", ["SIS", "IRI", "SIS"], {"S": pl("stainless_steel"), "I": pl("invar"), "R": RED}, "atomcraft:matrix_casing", 8)
shaped("matrix_glass", ["CGC", "G G", "CGC"], {"C": "atomcraft:matrix_casing", "G": "minecraft:glass"}, "atomcraft:matrix_glass", 4)
shaped("matrix_core", ["SLS", "CEC", "SLS"], {"S": pl("superalloy"), "L": "atomcraft:raw_lithium", "C": CIRCUIT, "E": "atomcraft:elite_energy_cell"}, "atomcraft:matrix_core")
shaped("matrix_port", ["CWC", "WBW", "CWC"], {"C": "atomcraft:matrix_casing", "W": WIRE, "B": "minecraft:redstone_block"}, "atomcraft:matrix_port", 2)
w("data/minecraft/tags/block/mineable/pickaxe.json", {"values": [f"atomcraft:{b}" for b in MACHINES + ["atomic_cable"] + REACTOR_PARTS + MATERIAL_BLOCKS + ORE_BLOCKS + ENERGY_BLOCKS]})
w("data/minecraft/tags/block/needs_iron_tool.json", {"values": [f"atomcraft:{b}" for b in MACHINES + REACTOR_PARTS + TOOL_TAGS["iron"] + ENERGY_BLOCKS]
                                                     + [f"atomcraft:{m[0]}_{s_}" for m in MATERIALS if m[6] >= 2 for s_ in ("block", "slab", "stairs", "wall")]})

# ---------- Ferramentas, armaduras e equipamentos ----------
TOOL_TIERS = [("steel", "Steel", "de Aço", (150, 158, 170)), ("titanium_alloy", "Titanium Alloy", "de Liga de Titânio", (150, 168, 200)),
              ("tungsten_carbide", "Tungsten Carbide", "de Carbeto de Tungstênio", (82, 86, 100))]
TOOL_KINDS = [("sword", "Sword", "Espada", "swords"), ("pickaxe", "Pickaxe", "Picareta", "pickaxes"), ("axe", "Axe", "Machado", "axes"),
              ("shovel", "Shovel", "Pá", "shovels"), ("hoe", "Hoe", "Enxada", "hoes")]
ARMOR_TIERS = [("steel", "Steel", "de Aço", (150, 158, 170)), ("titanium_alloy", "Titanium Alloy", "de Liga de Titânio", (150, 168, 200))]
ARMOR_KINDS = [("helmet", "Helmet", "Capacete", "head_armor"), ("chestplate", "Chestplate", "Peitoral", "chest_armor"),
               ("leggings", "Leggings", "Calças", "leg_armor"), ("boots", "Boots", "Botas", "foot_armor")]
TOOL_TAGS_ITEMS = {}
for tid, en_t, pt_t, color in TOOL_TIERS:
    ing = f"atomcraft:{tid}_ingot"
    for kind, en_k, pt_k, tag in TOOL_KINDS:
        name = f"{tid}_{kind}"
        w(f"assets/atomcraft/models/item/{name}.json", {"parent": "minecraft:item/handheld", "textures": {"layer0": f"atomcraft:item/{name}"}})
        w(f"assets/atomcraft/items/{name}.json", {"model": {"type": "minecraft:model", "model": f"atomcraft:item/{name}"}})
        MAT_LANG[f"item.atomcraft.{name}"] = (f"{en_t} {en_k}", f"{pt_k} {pt_t}")
        TOOL_TAGS_ITEMS.setdefault(tag, []).append(f"atomcraft:{name}")
    shaped(f"{tid}_sword", ["#", "#", "S"], {"#": ing, "S": "minecraft:stick"}, f"atomcraft:{tid}_sword")
    shaped(f"{tid}_pickaxe", ["###", " S ", " S "], {"#": ing, "S": "minecraft:stick"}, f"atomcraft:{tid}_pickaxe")
    shaped(f"{tid}_axe", ["##", "#S", " S"], {"#": ing, "S": "minecraft:stick"}, f"atomcraft:{tid}_axe")
    shaped(f"{tid}_shovel", ["#", "S", "S"], {"#": ing, "S": "minecraft:stick"}, f"atomcraft:{tid}_shovel")
    shaped(f"{tid}_hoe", ["##", " S", " S"], {"#": ing, "S": "minecraft:stick"}, f"atomcraft:{tid}_hoe")
for aid, en_t, pt_t, color in ARMOR_TIERS:
    ing = f"atomcraft:{aid}_ingot"
    w(f"assets/atomcraft/equipment/{aid}.json", {"layers": {"humanoid": [{"texture": f"atomcraft:{aid}"}],
                                                            "humanoid_leggings": [{"texture": f"atomcraft:{aid}"}]}})
    for kind, en_k, pt_k, tag in ARMOR_KINDS:
        name = f"{aid}_{kind}"
        item_model(name)
        MAT_LANG[f"item.atomcraft.{name}"] = (f"{en_t} {en_k}", f"{pt_k} {pt_t}")
        TOOL_TAGS_ITEMS.setdefault(tag, []).append(f"atomcraft:{name}")
    shaped(f"{aid}_helmet", ["###", "# #"], {"#": ing}, f"atomcraft:{aid}_helmet")
    shaped(f"{aid}_chestplate", ["# #", "###", "###"], {"#": ing}, f"atomcraft:{aid}_chestplate")
    shaped(f"{aid}_leggings", ["###", "# #", "# #"], {"#": ing}, f"atomcraft:{aid}_leggings")
    shaped(f"{aid}_boots", ["# #", "# #"], {"#": ing}, f"atomcraft:{aid}_boots")
for tag, values in TOOL_TAGS_ITEMS.items():
    w(f"data/minecraft/tags/item/{tag}.json", {"values": values})
for tag in ("trimmable_armor",):
    w(f"data/minecraft/tags/item/{tag}.json", {"values": [v for k in ("head_armor", "chest_armor", "leg_armor", "foot_armor") for v in TOOL_TAGS_ITEMS[k]]})
for name in ("network_card", "advanced_network_card", "infinite_network_card", "dimensional_network_card", "atomic_disintegrator"):
    item_model(name)
w("assets/atomcraft/models/item/atomic_disintegrator.json", {"parent": "minecraft:item/handheld", "textures": {"layer0": "atomcraft:item/atomic_disintegrator"}})
shaped("network_card", ["GCG", "WRW"], {"G": "minecraft:gold_ingot", "C": CIRCUIT, "W": WIRE, "R": RED}, "atomcraft:network_card")
shaped("advanced_network_card", ["GEG", "ECE", "GEG"], {"G": "minecraft:gold_ingot", "E": "minecraft:ender_pearl", "C": "atomcraft:network_card"}, "atomcraft:advanced_network_card")
shaped("infinite_network_card", ["DED", "ECE", "DED"], {"D": "minecraft:diamond", "E": "minecraft:ender_eye", "C": "atomcraft:advanced_network_card"}, "atomcraft:infinite_network_card")
shaped("dimensional_network_card", ["OEO", "SCS", "OEO"], {"O": "minecraft:crying_obsidian", "E": "minecraft:ender_eye", "S": "minecraft:nether_star", "C": "atomcraft:infinite_network_card"}, "atomcraft:dimensional_network_card")
shaped("atomic_disintegrator", [" TD", " CT", "S  "], {"T": "atomcraft:tungsten_carbide_plate", "D": "minecraft:diamond", "C": CIRCUIT,
                                                        "S": "atomcraft:titanium_alloy_ingot"}, "atomcraft:atomic_disintegrator")
# Bigorna Elétrica e módulos
shaped("electric_anvil", ["PLP", "CAC", "PRP"], {"P": pl("steel"), "L": AME, "C": CIRCUIT, "A": "minecraft:anvil", "R": "minecraft:redstone_block"},
       "atomcraft:electric_anvil")
ANVIL_MODULES = {"xp_saver": (120, 230, 80), "no_limit": (255, 90, 90), "no_penalty": (90, 170, 255), "element_repair": (80, 220, 255)}
for m in ("xp_saver_anvil_module_1", "xp_saver_anvil_module_2", "xp_saver_anvil_module_3", "no_limit_anvil_module", "no_penalty_anvil_module", "element_repair_anvil_module"):
    item_model(m)
shaped("xp_saver_anvil_module_1", ["PXP", "XCX", "PXP"], {"P": pl("steel"), "X": "minecraft:experience_bottle", "C": CIRCUIT}, "atomcraft:xp_saver_anvil_module_1")
shaped("xp_saver_anvil_module_2", ["PLP", "LML", "PLP"], {"P": pl("stainless_steel"), "L": "minecraft:lapis_block", "M": "atomcraft:xp_saver_anvil_module_1"},
       "atomcraft:xp_saver_anvil_module_2")
shaped("xp_saver_anvil_module_3", ["PEP", "EME", "PEP"], {"P": pl("titanium_alloy"), "E": "minecraft:emerald_block", "M": "atomcraft:xp_saver_anvil_module_2"},
       "atomcraft:xp_saver_anvil_module_3")
shaped("no_limit_anvil_module", ["PDP", "ECE", "PDP"], {"P": pl("superalloy"), "D": "minecraft:diamond_block", "E": "minecraft:ender_eye", "C": CIRCUIT},
       "atomcraft:no_limit_anvil_module")
shaped("no_penalty_anvil_module", ["PBP", "ACA", "PBP"], {"P": pl("invar"), "B": "minecraft:book", "A": "minecraft:anvil", "C": CIRCUIT},
       "atomcraft:no_penalty_anvil_module")
shaped("element_repair_anvil_module", ["PLP", "LCL", "PFP"], {"P": pl("stainless_steel"), "L": AME, "C": CIRCUIT, "F": "atomcraft:alloy_forge"},
       "atomcraft:element_repair_anvil_module")
# Etapa 2: Sobrecarga, Extração e Encantamentos Únicos (Núcleos)
SC = "atomcraft:superconducting_wire"
for m in ("overload_anvil_module", "extraction_anvil_module", "unique_anvil_module"):
    item_model(m)
shaped("overload_anvil_module", ["PNP", "ECE", "PNP"], {"P": pl("superalloy"), "N": "minecraft:netherite_ingot", "E": "minecraft:enchanting_table", "C": CIRCUIT},
       "atomcraft:overload_anvil_module")
shaped("extraction_anvil_module", ["PBP", "GCG", "PBP"], {"P": pl("stainless_steel"), "B": "minecraft:book", "G": "minecraft:grindstone", "C": CIRCUIT},
       "atomcraft:extraction_anvil_module")
shaped("unique_anvil_module", ["PLP", "LSL", "PCP"], {"P": pl("titanium_alloy"), "L": AME, "S": "minecraft:nether_star", "C": CIRCUIT},
       "atomcraft:unique_anvil_module")
# Encantamentos únicos: não estão em nenhuma tag (mesa, baús, trocas) — só pelos Núcleos na Bigorna Elétrica
UNIQUE_ENCHANTS = {
    # id: (itens aceitos, slots, exclusivo com, receita do núcleo (A, B), EN, PT, descrição EN, descrição PT)
    "disintegration": ("#minecraft:enchantable/mining", ["mainhand"], None, ("minecraft:ender_pearl", SC),
        "Disintegration", "Desintegração", "Broken blocks become elements in your network (Wireless Transmitter)",
        "Os blocos quebrados viram elementos na sua rede (Transmissor Sem Fio)"),
    "atomic_magnet": ("#minecraft:enchantable/mining", ["mainhand"], None, ("atomcraft:magnet_ring", "minecraft:iron_block"),
        "Atomic Magnet", "Ímã Atômico", "Drops go straight to your inventory", "Os drops vão direto para o inventário"),
    "transmutation": ("#minecraft:enchantable/mining", ["mainhand"], "minecraft:silk_touch", ("minecraft:blast_furnace", "minecraft:blaze_rod"),
        "Transmutation", "Transmutação", "Ores and raw ores drop already smelted", "Minérios e minérios brutos já saem fundidos"),
    "energy_siphon": ("#minecraft:enchantable/weapon", ["mainhand"], None, ("minecraft:redstone_block", SC),
        "Energy Siphon", "Sifão de Energia", "Damage dealt recharges the batteries of your worn armor",
        "O dano causado recarrega as baterias da armadura vestida"),
    "quantum_stability": ("#minecraft:enchantable/armor", ["armor"], None, ("minecraft:obsidian", "minecraft:shulker_shell"),
        "Quantum Stability", "Estabilidade Quântica", "−25% explosion damage and knockback per piece",
        "−25% de dano e empurrão de explosões por peça"),
    "electric_self_repair": ("#minecraft:enchantable/durability", ["any"], "minecraft:mending", ("minecraft:experience_bottle", SC),
        "Electric Self-Repair", "Autorreparo Elétrico", "Repairs itself using energy from batteries or the Wireless Transmitter",
        "Conserta sozinho com energia das baterias ou do Transmissor Sem Fio"),
}
for _id, (_items, _slots, _excl, (_a, _b), _en, _pt, _den, _dpt) in UNIQUE_ENCHANTS.items():
    _e = {"description": {"translate": f"enchantment.atomcraft.{_id}"}, "supported_items": _items, "weight": 1, "max_level": 1,
          "min_cost": {"base": 30, "per_level_above_first": 0}, "max_cost": {"base": 80, "per_level_above_first": 0},
          "anvil_cost": 8, "slots": _slots}
    if _excl:
        _e["exclusive_set"] = _excl
    w(f"data/atomcraft/enchantment/{_id}.json", _e)
    item_model(f"{_id}_core")
    shaped(f"{_id}_core", ["LAL", "BKB", "LAL"], {"L": AME, "A": _a, "B": _b, "K": "minecraft:book"}, f"atomcraft:{_id}_core")
    MAT_LANG.update({
        f"enchantment.atomcraft.{_id}": (_en, _pt),
        f"enchantment.atomcraft.{_id}.desc": (_den, _dpt),
        f"item.atomcraft.{_id}_core": (f"Unique Core: {_en}", f"Núcleo Único: {_pt}"),
    })
MAT_LANG.update({
    "item.atomcraft.overload_anvil_module": ("Anvil Module: Overload", "Módulo de Bigorna: Sobrecarga"),
    "item.atomcraft.extraction_anvil_module": ("Anvil Module: Extraction", "Módulo de Bigorna: Extração"),
    "item.atomcraft.unique_anvil_module": ("Anvil Module: Unique Enchantments", "Módulo de Bigorna: Encantamentos Únicos"),
    "anvil_module.atomcraft.overload.desc": ("Combining two max-level enchantments goes 1 level past the max (double cost)",
        "Juntar dois encantamentos no máximo passa 1 nível do máximo (custo dobrado)"),
    "anvil_module.atomcraft.extraction.desc": ("Enchanted item + book: moves the item's first enchantment to the book, keeping the item",
        "Item encantado + livro: passa o primeiro encantamento do item para o livro, sem destruir o item"),
    "anvil_module.atomcraft.unique.desc": ("Applies Unique Cores (enchantments that only exist in this anvil)",
        "Aplica os Núcleos Únicos (encantamentos que só existem nesta bigorna)"),
    "tooltip.atomcraft.unique_core_hint": ("Electric Anvil with the Unique Enchantments module: item on the left, core on the right (10 levels)",
        "Bigorna Elétrica com o módulo de Encantamentos Únicos: item à esquerda, núcleo à direita (10 níveis)"),
})
MAT_LANG.update({
    "block.atomcraft.electric_anvil": ("Electric Anvil", "Bigorna Elétrica"),
    "item.atomcraft.xp_saver_anvil_module_1": ("Anvil Module: XP Saver I", "Módulo de Bigorna: Economia de XP I"),
    "item.atomcraft.xp_saver_anvil_module_2": ("Anvil Module: XP Saver II", "Módulo de Bigorna: Economia de XP II"),
    "item.atomcraft.xp_saver_anvil_module_3": ("Anvil Module: XP Saver III", "Módulo de Bigorna: Economia de XP III"),
    "item.atomcraft.no_limit_anvil_module": ("Anvil Module: No Limit", "Módulo de Bigorna: Sem Limite"),
    "item.atomcraft.no_penalty_anvil_module": ("Anvil Module: No Penalty", "Módulo de Bigorna: Sem Penalidade"),
    "item.atomcraft.element_repair_anvil_module": ("Anvil Module: Element Repair", "Módulo de Bigorna: Reparo com Elementos"),
    "anvil_module.atomcraft.xp_saver.desc": ("Level cost −%s%%", "Custo em níveis −%s%%"),
    "anvil_module.atomcraft.no_limit.desc": ("No \"Too Expensive!\" limit (40 levels)", "Sem o limite de \"Caro demais!\" (40 níveis)"),
    "anvil_module.atomcraft.no_penalty.desc": ("Items don't get more expensive with each use", "O item não fica mais caro a cada uso"),
    "anvil_module.atomcraft.element_repair.desc": ("With the right slot empty, repairs using the repair material's elements from the network",
        "Com o slot da direita vazio, conserta com os elementos do material de reparo tirados da rede"),
    "tooltip.atomcraft.anvil_module_hint": ("Goes in the Electric Anvil's module panel (only the highest tier counts)",
        "Vai no painel de módulos da Bigorna Elétrica (só o maior nível vale)"),
    "gui.atomcraft.anvil_modules": ("Modules", "Módulos"),
    "gui.atomcraft.anvil_energy_hint": ("Each operation uses 2,000 FE + 1,000 FE per level; it never breaks",
        "Cada operação gasta 2.000 FE + 1.000 FE por nível; nunca quebra"),
})

shaped("teleporter", ["WEW", "LCL", "PSP"], {"W": "atomcraft:superconducting_wire", "E": "minecraft:ender_eye", "L": AME,
                                              "C": CIRCUIT, "P": pl("titanium_alloy"), "S": "atomcraft:wireless_transmitter"}, "atomcraft:teleporter")
shaped("chunk_loader", ["PEP", "ECE", "PDP"], {"P": "atomcraft:steel_plate", "E": "minecraft:ender_pearl", "C": CIRCUIT,
                                               "D": "minecraft:diamond"}, "atomcraft:chunk_loader")
shaped("wireless_transmitter", ["EAE", "CWC", "PRP"], {"E": "minecraft:ender_pearl", "A": AME, "C": CIRCUIT, "W": "atomcraft:atomic_cable",
                                                        "P": "atomcraft:steel_plate", "R": "minecraft:redstone_block"}, "atomcraft:wireless_transmitter")
MAT_LANG.update({
    "item.atomcraft.network_card": ("Network Card", "Cartão de Rede"),
    "item.atomcraft.atomic_disintegrator": ("Atomic Disintegrator", "Desintegrador Atômico"),
    "block.atomcraft.wireless_transmitter": ("Wireless Transmitter", "Transmissor Sem Fio"),
    "block.atomcraft.chunk_loader": ("Quantum Anchor", "Âncora Quântica"),
    "block.atomcraft.teleporter": ("Teleporter", "Teleporter"),
    "gui.atomcraft.teleporter_name": ("Name", "Nome"),
    "gui.atomcraft.save": ("Save", "Salvar"),
    "gui.atomcraft.teleporter_public": ("Public", "Público"),
    "gui.atomcraft.teleporter_private": ("Private", "Privado"),
    "gui.atomcraft.teleporter_public_hint": ("Public teleporters show up for every player; private ones only for you",
        "Teleporters públicos aparecem para todos os jogadores; os privados, só para você"),
    "gui.atomcraft.teleporter_none": ("No other teleporters you can use", "Nenhum outro Teleporter que você possa usar"),
    "gui.atomcraft.teleporter_pick": ("Pick a destination", "Escolha um destino"),
    "gui.atomcraft.teleporter_to": ("To: %s", "Para: %s"),
    "gui.atomcraft.teleport": ("Teleport", "Teleportar"),
    "gui.atomcraft.teleporter_owner": ("Owner: %s", "Dono: %s"),
    "gui.atomcraft.teleporter_cost": ("Cost: %s FE + %s helium", "Custo: %s FE + %s de hélio"),
    "gui.atomcraft.teleporter_double_click": ("Double-click: teleport", "Clique duplo: teleportar"),
    "gui.atomcraft.dim_overworld": ("Overworld", "Superfície"),
    "gui.atomcraft.dim_nether": ("Nether", "Nether"),
    "gui.atomcraft.dim_end": ("The End", "Fim"),
    "message.atomcraft.teleport_failed": ("Teleport failed", "O teleporte falhou"),
    "message.atomcraft.teleport_missing": ("That teleporter no longer exists", "Esse Teleporter não existe mais"),
    "message.atomcraft.teleport_cooldown": ("Wait a moment before teleporting again", "Espere um pouco antes de teleportar de novo"),
    "message.atomcraft.teleport_blocked": ("The destination is blocked (it needs 2 free blocks on top)", "O destino está bloqueado (precisa de 2 blocos livres em cima)"),
    "message.atomcraft.teleport_no_energy": ("Not enough energy: needs %s FE", "Energia insuficiente: precisa de %s FE"),
    "message.atomcraft.teleport_no_helium": ("The network lacks %s helium", "Faltam %s de hélio na rede"),
    "gui.atomcraft.spawn_block": ("Block spawns: %s", "Bloquear spawn: %s"),
    "gui.atomcraft.spawn_off": ("off", "desligado"),
    "gui.atomcraft.spawn_hostile": ("hostile", "hostis"),
    "gui.atomcraft.spawn_passive": ("passive", "passivos"),
    "gui.atomcraft.spawn_all": ("all mobs", "todos os mobs"),
    "gui.atomcraft.spawn_block_hint": ("Stops natural mob spawns in the loaded chunks (click to change)",
        "Impede o spawn natural de mobs nas chunks carregadas (clique para trocar)"),
    "gui.atomcraft.spawn_block_cost": ("+%s FE/t per chunk while on", "+%s FE/t por chunk enquanto ligado"),
    "block.atomcraft.restoration_pod": ("Restoration Pod", "Cápsula de Restauração"),
    "status.atomcraft.backup_ready": ("Backup active", "Backup ativo"),
    "status.atomcraft.no_transmitter": ("No Wireless Transmitter on the network", "Sem Transmissor Sem Fio na rede"),
    "gui.atomcraft.pod_linked": ("Linked to", "Vinculada a"),
    "gui.atomcraft.pod_nobody": ("Nobody", "Ninguém"),
    "gui.atomcraft.pod_link": ("Link me", "Vincular"),
    "gui.atomcraft.pod_link_hint": ("Link this pod to you: you respawn here and it keeps your backup", "Vincula a cápsula a você: você renasce aqui e ela guarda seu backup"),
    "gui.atomcraft.pod_req_energy": ("Energy: %s FE", "Energia: %s FE"),
    "gui.atomcraft.pod_req_elements": ("Body elements stored", "Elementos do corpo guardados"),
    "gui.atomcraft.pod_req_transmitter": ("Transmitter on network", "Transmissor na rede"),
    "gui.atomcraft.pod_req_hint": ("Taken from the network only when all of them are there, then kept reserved for the next restore", "Tirados da rede só quando todos estão lá, e ficam reservados para a próxima restauração"),
    "gui.atomcraft.pod_req_transmitter_hint": ("The transmitter needs your Network Card and must reach you when you die", "O transmissor precisa do seu Cartão de Rede e alcançar você na hora da morte"),
    "gui.atomcraft.pod_holding": ("Holding a backup (waiting for respawn)", "Guardando um backup (aguardando renascer)"),
    "message.atomcraft.pod_backup_saved": ("Restoration Pod: body backup saved. You will be restored at the pod.", "Cápsula de Restauração: backup do corpo salvo. Você será restaurado na cápsula."),
    "message.atomcraft.pod_backup_failed": ("Restoration Pod: backup failed (%s). Your items were dropped.", "Cápsula de Restauração: o backup falhou (%s). Seus itens caíram."),
    "message.atomcraft.pod_restored": ("Restoration Pod: inventory and experience restored.", "Cápsula de Restauração: inventário e experiência restaurados."),
    "message.atomcraft.pod_fail.disabled": ("pod turned off", "cápsula desligada"),
    "message.atomcraft.pod_fail.no_energy": ("not enough energy", "energia insuficiente"),
    "message.atomcraft.pod_fail.no_elements": ("the body elements weren't stored yet", "os elementos do corpo ainda não estavam guardados"),
    "message.atomcraft.pod_fail.no_signal": ("no Wireless Transmitter of the pod's network reached you", "nenhum Transmissor Sem Fio da rede da cápsula alcançou você"),
    "message.atomcraft.pod_fail.busy": ("the pod is holding another backup", "a cápsula está guardando outro backup"),
    "gui.atomcraft.chunks": ("Chunks", "Chunks"),
    "gui.atomcraft.cost": ("Cost", "Custo"),
    "gui.atomcraft.loaded": ("Loaded now", "Carregadas"),
    "gui.atomcraft.chunk_pos": ("Chunk %s, %s", "Chunk %s, %s"),
    "gui.atomcraft.chunk_center": ("The anchor's chunk (always loaded)", "Chunk da âncora (sempre carregada)"),
    "gui.atomcraft.chunk_out_of_range": ("Outside the configured radius", "Fora do raio da configuração"),
    "gui.atomcraft.chunk_load": ("Click to keep it loaded", "Clique para manter carregada"),
    "gui.atomcraft.chunk_unload": ("Click to release it", "Clique para soltar"),
    "itemGroup.atomcraft.equipment": ("AtomCraft: Equipment", "AtomCraft: Equipamentos"),
    "item.atomcraft.advanced_network_card": ("Advanced Network Card", "Cartão de Rede Avançado"),
    "item.atomcraft.infinite_network_card": ("Infinite Network Card", "Cartão de Rede Infinito"),
    "item.atomcraft.dimensional_network_card": ("Dimensional Network Card", "Cartão de Rede Dimensional"),
    "message.atomcraft.card_bound": ("Network card bound to you", "Cartão de Rede vinculado a você"),
    "tooltip.atomcraft.card_unbound": ("Not bound: sneak + right-click to bind it to you", "Sem dono: agachado + clique direito para vincular a você"),
    "tooltip.atomcraft.card_owner": ("Owner: %s", "Dono: %s"),
    "tooltip.atomcraft.card_range": ("Range: %s blocks", "Alcance: %s blocos"),
    "tooltip.atomcraft.card_range_infinite": ("Range: unlimited (same dimension)", "Alcance: sem limite (mesma dimensão)"),
    "tooltip.atomcraft.card_range_dimensional": ("Range: unlimited, any dimension", "Alcance: sem limite, qualquer dimensão"),
    "tooltip.atomcraft.card_hint": ("Put it in a Wireless Transmitter slot", "Coloque num slot do Transmissor Sem Fio"),
    "gui.atomcraft.cards": ("Network Cards", "Cartões de Rede"),
    "gui.atomcraft.card_slot": ("Network Card slot", "Slot de Cartão de Rede"),
    "gui.atomcraft.card_slot_hint": ("Players whose cards are here get energy and elements wirelessly", "Quem tem o cartão aqui recebe energia e elementos sem fio"),
    "gui.atomcraft.redstone": ("Redstone: %s", "Redstone: %s"),
    "gui.atomcraft.redstone_hint": ("Click to change", "Clique para mudar"),
    "redstone.atomcraft.ignored": ("Always on", "Sempre ligada"),
    "redstone.atomcraft.ignored.desc": ("Ignores redstone", "Ignora a redstone"),
    "redstone.atomcraft.high": ("With signal", "Com sinal"),
    "redstone.atomcraft.high.desc": ("Works only while powered", "Só trabalha com sinal de redstone"),
    "redstone.atomcraft.low": ("Without signal", "Sem sinal"),
    "redstone.atomcraft.low.desc": ("A redstone signal stops it", "Um sinal de redstone desliga"),
    "redstone.atomcraft.pulse": ("Pulse", "Pulso"),
    "redstone.atomcraft.pulse.desc": ("Each pulse turns it on or off", "Cada pulso liga ou desliga"),
    "status.atomcraft.waiting_redstone": ("Waiting for redstone", "Aguardando redstone"),
    "jei.atomcraft.alloy_forge": ("Alloy Forge", "Forja de Ligas"),
    "jei.atomcraft.synthesizer": ("Synthesizer", "Sintetizador"),
    "jei.atomcraft.combustion_fuel": ("Combustion Fuel", "Combustível (Gerador de Combustão)"),
    "jei.atomcraft.atomizer": ("Atomizer", "Atomizador"),
    "jei.atomcraft.energy_time": ("%s FE · %s s", "%s FE · %s s"),
    "jei.atomcraft.needs_schematic": ("Needs its schematic", "Precisa da schematic"),
    "jei.atomcraft.undiscovered": ("Undiscovered element", "Elemento não descoberto"),
    "gui.atomcraft.bench_energy": ("Bench energy", "Energia da bancada"),
    "gui.atomcraft.bench_energy_hint": ("Charges the equipment and your worn armor", "Recarrega o equipamento e a armadura vestida"),
    "message.atomcraft.disintegrate_on": ("Disintegrator: blocks become elements", "Desintegrador: blocos viram elementos"),
    "message.atomcraft.disintegrate_off": ("Disintegrator: normal drops", "Desintegrador: itens normais"),
    "tooltip.atomcraft.disintegrate_on": ("Mode: disintegrate (elements to the network)", "Modo: desintegrar (elementos para a rede)"),
    "tooltip.atomcraft.disintegrate_off": ("Mode: normal drops", "Modo: itens normais"),
    "tooltip.atomcraft.disintegrator_hint": ("Needs a linked Network Card · Sneak + use: mode", "Precisa de um Cartão de Rede vinculado · Agachado + clique: modo"),
    "gui.atomcraft.range": ("Range: %s blocks", "Alcance: %s blocos"),
    "gui.atomcraft.range_unlimited": ("Range: unlimited", "Alcance: sem limite"),
    "gui.atomcraft.card_hint_1": ("Sneak + use a Network", "Agachado + clique com um"),
    "gui.atomcraft.card_hint_2": ("Card here to link it", "Cartão de Rede para vincular"),
    "atomcraft.configuration.wireless": ("Wireless", "Sem fio"),
})

# ---------- Equipamentos: Bancada de Módulos, Exoesqueleto, Jetpack, acessórios e módulos ----------
w("assets/atomcraft/blockstates/module_bench.json", {"variants": {"": {"model": "atomcraft:block/module_bench"}}})
w("assets/atomcraft/models/block/module_bench.json", {"parent": "minecraft:block/cube_bottom_top", "textures": {
    "top": "atomcraft:block/module_bench_top", "side": "atomcraft:block/module_bench_side", "bottom": "atomcraft:block/machine_side"}})
block_item("module_bench")
self_drop("module_bench")
w("data/minecraft/tags/block/mineable/pickaxe.json", {"values": [f"atomcraft:{b}" for b in MACHINES + ["atomic_cable", "module_bench"] + REACTOR_PARTS + MATERIAL_BLOCKS + ORE_BLOCKS + ENERGY_BLOCKS]})
EXO_KINDS = [("helmet", "Helmet", "Capacete", "head_armor"), ("chestplate", "Chestplate", "Peitoral", "chest_armor"),
             ("leggings", "Leggings", "Calças", "leg_armor"), ("boots", "Boots", "Botas", "foot_armor")]
w("assets/atomcraft/equipment/exoskeleton.json", {"layers": {"humanoid": [{"texture": "atomcraft:exoskeleton"}],
                                                          "humanoid_leggings": [{"texture": "atomcraft:exoskeleton"}]}})
# Jetpack e Armadura Nano usam modelos do GeckoLib (geckolib/models/item/*.geo.json): sem camadas do vanilla
wf("assets/atomcraft/equipment/hydrogen_jetpack.json", {"layers": {}})
wf("assets/atomcraft/equipment/weathered_nano.json", {"layers": {}})
wf("assets/atomcraft/equipment/analyzer_glasses.json", {"layers": {}})
IDLE_ANIM = {"format_version": "1.8.0", "animations": {"idle": {"loop": True, "animation_length": 1.0, "bones": {}}}}
for geo in ("hydrogen_jetpack", "weathered_nano_armor", "analyzer_glasses"):
    w(f"assets/atomcraft/geckolib/animations/item/{geo}.animation.json", IDLE_ANIM)
for kind, en_k, pt_k, tag in EXO_KINDS:
    item_model(f"exo_{kind}")
    MAT_LANG[f"item.atomcraft.exo_{kind}"] = (f"Exoskeleton {en_k}", f"{pt_k} do Exoesqueleto")
    TOOL_TAGS_ITEMS.setdefault(tag, []).append(f"atomcraft:exo_{kind}")
for tag in ("head_armor", "chest_armor", "leg_armor", "foot_armor"):
    w(f"data/minecraft/tags/item/{tag}.json", {"values": TOOL_TAGS_ITEMS[tag]})
for name in ("hydrogen_jetpack", "magnet_ring", "analyzer_glasses", "blank_augment", "nutrient_feeder"):
    item_model(name)
# Óculos na cabeça (slot de capacete): na altura dos olhos, do tamanho do rosto
wf("assets/atomcraft/models/item/analyzer_glasses.json", {"parent": "minecraft:item/generated",
    "textures": {"layer0": "atomcraft:item/analyzer_glasses"},
    "display": {"head": {"rotation": [0, 180, 0], "translation": [0, 3, 7.6], "scale": [0.6, 0.6, 0.6]}}})
EQUIP_MODULES = [  # (id, en, pt, descrição en, descrição pt, cor, receita sem o módulo vazio)
    ("night_vision", "Night Vision", "Visão Noturna", "See in the dark", "Enxergar no escuro", (120, 230, 120), ["minecraft:golden_carrot", "minecraft:glowstone_dust"]),
    ("respirator", "Respirator", "Respirador", "Breathe underwater", "Respirar debaixo d'água", (90, 160, 255), ["minecraft:kelp", "minecraft:glass_bottle", "atomcraft:stainless_steel_plate"]),
    ("analyzer", "Analyzer", "Analisador", "Shows the composition of what you look at", "Mostra a composição do que você mira", (190, 110, 240), ["minecraft:spyglass", AME]),
    ("plating", "Plating", "Blindagem", "+2 armor and +1 toughness per level", "+2 de armadura e +1 de resistência por nível", (150, 168, 200), ["atomcraft:titanium_alloy_plate", "atomcraft:titanium_alloy_plate", "atomcraft:tungsten_carbide_plate"]),
    ("shield", "Energy Shield", "Escudo de Energia", "Absorbs damage using the battery", "Absorve dano gastando a bateria", (80, 220, 255), ["minecraft:shield", "minecraft:redstone_block", AME]),
    ("speed", "Speed", "Velocidade", "+15% speed per level", "+15% de velocidade por nível", (255, 210, 80), ["minecraft:sugar", "minecraft:piston", "minecraft:redstone"]),
    ("step_assist", "Step Assist", "Subida de Degraus", "Walk up full blocks", "Sobe blocos inteiros andando", (230, 150, 70), ["minecraft:piston", "minecraft:stone_stairs"]),
    ("jump", "Jump Boost", "Salto", "Jump higher (per level)", "Pula mais alto (por nível)", (110, 230, 160), ["minecraft:slime_ball", "minecraft:slime_ball", "minecraft:piston"]),
    ("shock_absorber", "Shock Absorber", "Amortecedor", "+4 blocks of safe fall per level", "+4 blocos de queda sem dano por nível", (240, 240, 240), ["minecraft:slime_ball", "#minecraft:wool"]),
    ("thruster", "Thruster", "Propulsor", "Stronger, faster climb (uses more H)", "Sobe mais rápido (gasta mais H)", (255, 120, 40), ["minecraft:fire_charge", "atomcraft:invar_plate"]),
    ("hover", "Flight", "Voo", "Creative-style flight using hydrogen (H toggles)", "Voo como no criativo, gastando hidrogênio (H liga/desliga)", (200, 200, 255), ["minecraft:phantom_membrane", "minecraft:feather"]),
    ("efficiency", "Efficiency", "Eficiência", "Breaks blocks faster", "Quebra blocos mais rápido", (255, 90, 90), ["minecraft:diamond", "minecraft:redstone", "minecraft:redstone"]),
    ("area", "Area", "Área", "Breaks 3×3 (sneak: single block)", "Quebra 3×3 (agachado: um bloco)", (255, 170, 230), ["atomcraft:tungsten_carbide_plate", "atomcraft:tungsten_carbide_plate", "minecraft:diamond"]),
    ("silk_touch", "Silk Touch", "Toque Suave", "Blocks drop themselves (not with Fortune)", "Blocos caem inteiros (não junto com Fortuna)", (120, 255, 220), ["minecraft:emerald", "minecraft:string", "minecraft:slime_ball"]),
    ("fortune", "Fortune", "Fortuna", "More ore drops per level (not with Silk Touch)", "Mais minério por nível (não junto com Toque Suave)", (255, 220, 60), ["minecraft:lapis_block", "minecraft:gold_ingot", "minecraft:diamond"]),
    ("sharpness", "Sharpness", "Afiação", "+2 attack damage per level", "+2 de dano de ataque por nível", (230, 70, 70), ["minecraft:diamond", "minecraft:flint", "minecraft:quartz"]),
    ("enchantment", "Enchantment", "Encantamento", "Adds its enchantments to the equipment", "Soma os encantamentos dele aos do equipamento", (170, 90, 255), ["minecraft:book", "minecraft:lapis_block", AME]),
]
for mid, en, pt, den, dpt, color, ingredients in EQUIP_MODULES:
    item_model(f"{mid}_augment")
    MAT_LANG[f"item.atomcraft.{mid}_augment"] = (f"{en} Augment", f"Aprimoramento de {pt}")
    MAT_LANG[f"augment.atomcraft.{mid}"] = (en, pt)
    MAT_LANG[f"augment.atomcraft.{mid}.desc"] = (den, dpt)
    shapeless(f"{mid}_augment", ["atomcraft:blank_augment"] + ingredients, f"atomcraft:{mid}_augment")
shaped("blank_augment", ["PWP", "WCW", "PWP"], {"P": pl("steel"), "W": WIRE, "C": CIRCUIT}, "atomcraft:blank_augment", 2)
shaped("module_bench", ["CTC", "P P", "PPP"], {"C": CIRCUIT, "T": "minecraft:smithing_table", "P": pl("steel")}, "atomcraft:module_bench")
TI = pl("titanium_alloy")
shaped("exo_helmet", ["TCT", "TGT"], {"T": TI, "C": CIRCUIT, "G": "minecraft:tinted_glass"}, "atomcraft:exo_helmet")
shaped("exo_chestplate", ["T T", "CBC", "TTT"], {"T": TI, "C": CIRCUIT, "B": "atomcraft:basic_energy_cell"}, "atomcraft:exo_chestplate")
shaped("exo_leggings", ["TCT", "P P", "T T"], {"T": TI, "C": CIRCUIT, "P": "minecraft:piston"}, "atomcraft:exo_leggings")
shaped("exo_boots", ["T T", "TCT"], {"T": TI, "C": CIRCUIT}, "atomcraft:exo_boots")
shaped("hydrogen_jetpack", ["SCS", "BWB", "H H"], {"S": pl("stainless_steel"), "C": CIRCUIT, "B": "minecraft:bucket", "W": WIRE,
                                                    "H": "minecraft:hopper"}, "atomcraft:hydrogen_jetpack")
shaped("magnet_ring", [" R ", "P P", " P "], {"R": RED, "P": pl("invar")}, "atomcraft:magnet_ring")
shaped("nutrient_feeder", ["SAS", "GCG", "SBS"], {"S": pl("stainless_steel"), "A": "atomcraft:network_card", "G": "minecraft:glass_bottle",
                                                  "C": CIRCUIT, "B": "minecraft:bowl"}, "atomcraft:nutrient_feeder")
shaped("analyzer_glasses", ["G G", "ACA"], {"C": CIRCUIT, "G": "minecraft:gold_ingot", "A": AME}, "atomcraft:analyzer_glasses")
# Curios (opcional): slots de anel, costas e amuleto para jogadores; os itens que vão em cada um
w("data/atomcraft/curios/entities/atomcraft.json", {"entities": ["player"], "slots": ["ring", "back", "head", "belt"]})
w("data/curios/tags/item/belt.json", {"values": ["atomcraft:nutrient_feeder"]})
w("data/curios/tags/item/ring.json", {"values": ["atomcraft:magnet_ring"]})
w("data/curios/tags/item/head.json", {"values": ["atomcraft:analyzer_glasses"]})
w("data/curios/tags/item/back.json", {"values": ["atomcraft:hydrogen_jetpack"]})
MAT_LANG.update({
    "block.atomcraft.module_bench": ("Augment Bench", "Bancada de Aprimoramentos"),
    "item.atomcraft.hydrogen_jetpack": ("Hydrogen Jetpack", "Jetpack a Hidrogênio"),
    "item.atomcraft.magnet_ring": ("Magnet Ring", "Anel Magnético"),
    "item.atomcraft.nutrient_feeder": ("Nutrient Feeder", "Alimentador Nutritivo"),
    "gui.atomcraft.terminal_elements": ("Elements", "Elementos"),
    "gui.atomcraft.terminal_machines": ("Machines", "Máquinas"),
    "gui.atomcraft.terminal_connected": ("Connected machines: %s", "Máquinas conectadas: %s"),
    "gui.atomcraft.terminal_col_pos": ("Position", "Posição"),
    "gui.atomcraft.highlight_on": ("Click: highlight in the world (20 s, seen through walls)", "Clique: destacar no mundo (20 s, visível através das paredes)"),
    "gui.atomcraft.highlight_off": ("Click: remove the highlight", "Clique: tirar o destaque"),
    "message.atomcraft.highlight": ("Highlighting %s at %s (%s blocks away)", "Destacando %s em %s (a %s blocos)"),
    "gui.atomcraft.terminal_col_status": ("Status", "Status"),
    "gui.atomcraft.terminal_col_priority": ("Priority", "Prioridade"),
    "gui.atomcraft.terminal_no_machines": ("No machines connected to this network", "Nenhuma máquina conectada a esta rede"),
    "gui.atomcraft.priority_hint": ("Higher priority gets missing elements first", "Prioridade maior pega primeiro os elementos em falta"),
    "gui.atomcraft.priority_hint2": ("Shift: ±5 · machines with lower priority wait while a higher one is short of an element",
        "Shift: ±5 · máquinas de prioridade menor esperam enquanto uma maior estiver sem o elemento"),
    "gui.atomcraft.reserve_hint": ("Click an element to set its minimum reserve (machines won't use below it)",
        "Clique num elemento para definir a reserva mínima (as máquinas não usam abaixo dela)"),
    "gui.atomcraft.reserve_value": ("Reserve: %s · stock %s", "Reserva: %s · estoque %s"),
    "gui.atomcraft.element_amount_short": ("Stored: %s", "Estoque: %s"),
    "gui.atomcraft.reserve_clear": ("0", "0"),
    "gui.atomcraft.reserve_tooltip": ("Minimum reserve: %s", "Reserva mínima: %s"),
    "gui.atomcraft.reserve_click": ("Click: set the minimum reserve", "Clique: definir a reserva mínima"),
    "gui.atomcraft.reserve_step_hint": ("Shift: ×10 · machines and AE2 can't use the reserve",
        "Shift: ×10 · máquinas e o AE2 não usam a reserva"),
    "tooltip.atomcraft.feeder_no_food": ("No food chosen", "Nenhuma comida escolhida"),
    "tooltip.atomcraft.feeder_food": ("Food: %s", "Comida: %s"),
    "tooltip.atomcraft.feeder_off": ("Off", "Desligado"),
    "tooltip.atomcraft.feeder_cost": ("Builds each meal from network elements + %s FE", "Monta cada refeição com elementos da rede + %s FE"),
    "tooltip.atomcraft.feeder_hint": ("Needs a Wireless Transmitter with your Network Card", "Precisa de um Transmissor Sem Fio com o seu Cartão de Rede"),
    "tooltip.atomcraft.feeder_hint2": ("Sneak + use with a researched food in the other hand: choose it · without: on/off",
        "Agachado + clique com uma comida pesquisada na outra mão: escolhe · sem comida: liga/desliga"),
    "message.atomcraft.feeder_food": ("Feeder set to %s", "Alimentador com %s"),
    "message.atomcraft.feeder_on": ("Feeder on", "Alimentador ligado"),
    "message.atomcraft.feeder_off": ("Feeder off", "Alimentador desligado"),
    "message.atomcraft.feeder_no_value": ("%s has no atomic composition", "%s não tem composição atômica"),
    "message.atomcraft.feeder_not_researched": ("Research %s in the Analyzer first", "Pesquise %s no Analisador primeiro"),
    "message.atomcraft.feeder_no_food": ("Feeder: the chosen food is no longer valid", "Alimentador: a comida escolhida não vale mais"),
    "message.atomcraft.feeder_no_signal": ("Feeder: no Wireless Transmitter in range", "Alimentador: nenhum Transmissor Sem Fio ao alcance"),
    "message.atomcraft.feeder_no_energy": ("Feeder: the transmitter is out of energy", "Alimentador: o transmissor está sem energia"),
    "message.atomcraft.feeder_no_elements": ("Feeder: the network lacks the food's elements", "Alimentador: faltam na rede os elementos da comida"),
    "item.atomcraft.analyzer_glasses": ("Analyzer Glasses", "Óculos Analisadores"),
    "item.atomcraft.blank_augment": ("Blank Augment", "Aprimoramento Vazio"),
    "equipment_kind.atomcraft.exo_helmet": ("Exo Helmet", "Capacete Exo"),
    "equipment_kind.atomcraft.exo_chestplate": ("Exo Chestplate", "Peitoral Exo"),
    "equipment_kind.atomcraft.exo_leggings": ("Exo Leggings", "Calças Exo"),
    "equipment_kind.atomcraft.exo_boots": ("Exo Boots", "Botas Exo"),
    "equipment_kind.atomcraft.jetpack": ("Jetpack", "Jetpack"),
    "equipment_kind.atomcraft.disintegrator": ("Disintegrator", "Desintegrador"),
    "equipment_kind.atomcraft.nano_helmet": ("Weathered Nano Helmet", "Elmo Nano"),
    "equipment_kind.atomcraft.nano_chestplate": ("Weathered Nano Chestplate", "Peitoral Nano"),
    "equipment_kind.atomcraft.nano_leggings": ("Weathered Nano Leggings", "Calças Nano"),
    "equipment_kind.atomcraft.nano_boots": ("Weathered Nano Boots", "Botas Nano"),
    "equipment_kind.atomcraft.katana": ("Weathered Nano Katana", "Katana Nano"),
    "tooltip.atomcraft.module_for_all": ("any equipment or tool", "qualquer equipamento ou ferramenta"),
    "tooltip.atomcraft.enchant_augment_hint": ("Enchant it (table or anvil). Adds up to II (Exo, Jetpack, Disintegrator) or III (Nano)",
                                               "Encante-o (mesa ou bigorna). Soma até II (Exo, Jetpack, Desintegrador) ou III (Nano)"),
    "tooltip.atomcraft.enchant_bonus": (" (+%s)", " (+%s)"),
    "tooltip.atomcraft.module_level": ("%s %s", "%s %s"),
    "tooltip.atomcraft.module_slots": ("Augments: %s/%s (Augment Bench)", "Aprimoramentos: %s/%s (Bancada de Aprimoramentos)"),
    "tooltip.atomcraft.module_for": ("Fits: %s", "Serve em: %s"),
    "tooltip.atomcraft.module_max": ("Stack up to %s in the slot for more levels", "Até %s no slot para mais níveis"),
    "tooltip.atomcraft.module_energy": ("Uses %s FE/t per level", "Gasta %s FE/t por nível"),
    "tooltip.atomcraft.hydrogen": ("Hydrogen: %s / %s", "Hidrogênio: %s / %s"),
    "tooltip.atomcraft.hover_on": ("Flight: on (H)", "Voo: ligado (H)"),
    "tooltip.atomcraft.hover_off": ("Flight: off (H)", "Voo: desligado (H)"),
    "tooltip.atomcraft.jetpack_hint": ("Hold jump to fly · refuels from the network (Network Card)", "Segure pular para voar · reabastece pela rede (Cartão de Rede)"),
    "tooltip.atomcraft.magnet_on": ("Pulling items within %s blocks", "Puxando itens a até %s blocos"),
    "tooltip.atomcraft.magnet_off": ("Off", "Desligado"),
    "tooltip.atomcraft.magnet_hint": ("Sneak + use: on/off · sneaking pauses it", "Agachado + clique: liga/desliga · agachar pausa"),
    "tooltip.atomcraft.analyzer_glasses": ("Shows the composition of the block or item you look at", "Mostra a composição do bloco ou item que você mira"),
    "message.atomcraft.magnet_on": ("Magnet on", "Ímã ligado"),
    "message.atomcraft.magnet_off": ("Magnet off", "Ímã desligado"),
    "message.atomcraft.hover_on": ("Jetpack: flight on", "Jetpack: voo ligado"),
    "message.atomcraft.hover_off": ("Jetpack: flight off", "Jetpack: voo desligado"),
    "message.atomcraft.hover_missing": ("The jetpack needs a Flight Augment", "O jetpack precisa de um Aprimoramento de Voo"),
    "hud.atomcraft.no_composition": ("No known composition", "Sem composição conhecida"),
    "gui.atomcraft.equipment": ("Equipment", "Equipamento"),
    "gui.atomcraft.augments": ("Augments", "Aprimoramentos"),
    "gui.atomcraft.no_modules": ("No augments installed", "Nenhum aprimoramento instalado"),
    "gui.atomcraft.bench_hint_1": ("Place an exoskeleton", "Coloque uma peça do"),
    "gui.atomcraft.bench_hint_2": ("piece, jetpack or", "exoesqueleto, o jetpack"),
    "gui.atomcraft.bench_hint_3": ("disintegrator on the left", "ou o desintegrador"),
    "gui.atomcraft.module_slot": ("Augment slot. Fits:", "Slot de aprimoramento. Aceita:"),
    "key.atomcraft.jetpack_hover": ("Jetpack: toggle flight", "Jetpack: voo"),
    "atomcraft.configuration.equipment": ("Equipment", "Equipamentos"),
})


# ---------- Fluidos: tanques, canos e bomba ----------
FLUID_TIERS = [("basic", "Basic", "Básico", (154, 164, 174), "steel"), ("advanced", "Advanced", "Avançado", (224, 162, 58), "stainless_steel"),
               ("elite", "Elite", "Elite", (70, 200, 220), "titanium_alloy"), ("ultimate", "Ultimate", "Supremo", (180, 90, 230), "superalloy")]
def tex_face(uv, t):
    return {"uv": uv, "texture": t}
prev_tank = prev_pipe = None
for tid, en, pt, color, metal in FLUID_TIERS:
    tank = f"{tid}_fluid_tank"
    # Blockstate gerado sempre: o modelo do tanque (arte do usuário, tank.bbmodel) + um conector em cada lado com cano
    tank_parts = [{"apply": {"model": f"atomcraft:block/{tank}"}}]
    for d, rot in (("north", {}), ("east", {"y": 90}), ("south", {"y": 180}), ("west", {"y": 270}), ("up", {"x": 270}), ("down", {"x": 90})):
        tank_parts.append({"when": {d: "true"}, "apply": {"model": "atomcraft:block/tank_connector"} | rot})
    wf(f"assets/atomcraft/blockstates/{tank}.json", {"multipart": tank_parts})
    w(f"assets/atomcraft/models/block/{tank}.json", {"parent": "minecraft:block/block", "render_type": "minecraft:translucent",
        "textures": {"0": f"atomcraft:block/{tank}", "particle": f"atomcraft:block/{tank}"},
        "elements": [{"from": [0, 0, 0], "to": [16, 16, 16], "faces": {f: tex_face([0, 0, 16, 16], "#0") for f in ("north", "south", "east", "west", "up", "down")}}]})
    w(f"assets/atomcraft/items/{tank}.json", {"model": {"type": "minecraft:model", "model": f"atomcraft:block/{tank}"}})
    w(f"data/atomcraft/loot_table/blocks/{tank}.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0,
        "entries": [{"type": "minecraft:item", "name": f"atomcraft:{tank}", "functions": [{"function": "minecraft:copy_components",
            "source": "block_entity", "include": ["atomcraft:fluid_content"]}]}], "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
    MAT_LANG[f"block.atomcraft.{tank}"] = (f"{en} Fluid Tank", f"Tanque de Fluidos {pt}")
    if prev_tank is None:
        shaped(tank, ["PGP", "G G", "PGP"], {"P": pl(metal), "G": "minecraft:glass"}, f"atomcraft:{tank}")
    else:
        shaped(tank, ["PGP", "GTG", "PGP"], {"P": pl(metal), "G": "minecraft:glass", "T": f"atomcraft:{prev_tank}"}, f"atomcraft:{tank}")
    prev_tank = tank

    pipe = f"{tid}_fluid_pipe"
    textures = {"pipe": f"atomcraft:block/{pipe}", "particle": f"atomcraft:block/{pipe}"}
    w(f"assets/atomcraft/models/block/{pipe}_core.json", {"textures": textures, "elements": [{"from": [5, 5, 5], "to": [11, 11, 11],
        "faces": {f: tex_face([5, 5, 11, 11], "#pipe") for f in ("north", "south", "east", "west", "up", "down")}}]})
    w(f"assets/atomcraft/models/block/{pipe}_side.json", {"textures": textures, "elements": [{"from": [5.5, 5.5, 0], "to": [10.5, 10.5, 5],
        "faces": {"north": tex_face([5.5, 5.5, 10.5, 10.5], "#pipe"), "east": tex_face([0, 5.5, 5, 10.5], "#pipe"),
                  "west": tex_face([0, 5.5, 5, 10.5], "#pipe"), "up": tex_face([5.5, 0, 10.5, 5], "#pipe"), "down": tex_face([5.5, 0, 10.5, 5], "#pipe")}}]})
    w(f"assets/atomcraft/models/block/{pipe}_item.json", {"parent": "minecraft:block/block", "textures": textures, "elements": [
        {"from": [5, 5, 5], "to": [11, 11, 11], "faces": {f: tex_face([5, 5, 11, 11], "#pipe") for f in ("north", "south", "east", "west", "up", "down")}},
        {"from": [5.5, 5.5, 0], "to": [10.5, 10.5, 16], "faces": {"north": tex_face([5.5, 5.5, 10.5, 10.5], "#pipe"), "south": tex_face([5.5, 5.5, 10.5, 10.5], "#pipe"),
            "east": tex_face([0, 5.5, 16, 10.5], "#pipe"), "west": tex_face([0, 5.5, 16, 10.5], "#pipe"),
            "up": tex_face([5.5, 0, 10.5, 16], "#pipe"), "down": tex_face([5.5, 0, 10.5, 16], "#pipe")}}]})
    parts = [{"apply": {"model": f"atomcraft:block/{pipe}_core"}}]
    for d, rot in (("north", {}), ("east", {"y": 90}), ("south", {"y": 180}), ("west", {"y": 270}), ("up", {"x": 270}), ("down", {"x": 90})):
        parts.append({"when": {d: "normal|pull"}, "apply": {"model": f"atomcraft:block/{pipe}_side"} | rot})
        parts.append({"when": {d: "pull"}, "apply": {"model": "atomcraft:block/fluid_pipe_pull"} | rot})
    w(f"assets/atomcraft/blockstates/{pipe}.json", {"multipart": parts})
    w(f"assets/atomcraft/items/{pipe}.json", {"model": {"type": "minecraft:model", "model": f"atomcraft:block/{pipe}_item"}})
    self_drop(pipe)
    MAT_LANG[f"block.atomcraft.{pipe}"] = (f"{en} Fluid Pipe", f"Cano de Fluido {pt}")
    if prev_pipe is None:
        shaped(pipe, ["PGP"], {"P": pl(metal), "G": "minecraft:glass"}, f"atomcraft:{pipe}", 8)
    else:
        shaped(pipe, ["CCC", "CPC", "CCC"], {"C": f"atomcraft:{prev_pipe}", "P": pl(metal)}, f"atomcraft:{pipe}", 8)
    prev_pipe = pipe
# Flange do modo "puxar" (aro laranja na ponta do cano)
w("assets/atomcraft/models/block/fluid_pipe_pull.json", {"textures": {"flange": "atomcraft:block/fluid_pipe_pull", "particle": "atomcraft:block/fluid_pipe_pull"},
    "elements": [{"from": [4, 4, 0], "to": [12, 12, 2], "faces": {f: tex_face([4, 4, 12, 12] if f in ("north", "south") else [0, 4, 2, 12], "#flange")
        for f in ("north", "south", "east", "west", "up", "down")}}]})
shaped("pump", ["PBP", "CXC", "PHP"], {"P": pl("steel"), "B": "minecraft:bucket", "C": CIRCUIT, "X": "minecraft:piston", "H": "minecraft:hopper"}, "atomcraft:pump")
w("data/minecraft/tags/block/mineable/pickaxe.json", {"values": [f"atomcraft:{b}" for b in MACHINES + ["atomic_cable", "module_bench"] + REACTOR_PARTS + MATERIAL_BLOCKS + ORE_BLOCKS + ENERGY_BLOCKS]
    + [f"atomcraft:{t}_fluid_{k}" for t, *_ in FLUID_TIERS for k in ("tank", "pipe")]})
MAT_LANG.update({
    "block.atomcraft.pump": ("Pump", "Bomba"),
    "message.atomcraft.tank_empty": ("Empty tank (%s mB)", "Tanque vazio (%s mB)"),
    "message.atomcraft.tank_contents": ("%s: %s / %s mB", "%s: %s / %s mB"),
    "message.atomcraft.tank_mode_bucket": ("Fluid tank: bucket mode", "Tanque: modo balde"),
    "message.atomcraft.tank_mode_block": ("Fluid tank: block mode", "Tanque: modo bloco"),
    "tooltip.atomcraft.tank_empty": ("Empty · %s mB", "Vazio · %s mB"),
    "tooltip.atomcraft.tank_contents": ("%s: %s / %s mB", "%s: %s / %s mB"),
    "tooltip.atomcraft.tank_mode_bucket": ("Mode: bucket (picks up and places fluids)", "Modo: balde (pega e coloca fluidos)"),
    "tooltip.atomcraft.tank_mode_block": ("Mode: block (places the tank)", "Modo: bloco (coloca o tanque)"),
    "tooltip.atomcraft.tank_hint": ("Sneak + use in the air: switch mode", "Agachado + clique no ar: troca o modo"),
    "message.atomcraft.pipe_mode": ("%s side: %s", "Lado %s: %s"),
    "pipe_mode.atomcraft.none": ("not connected", "sem conexão"),
    "pipe_mode.atomcraft.normal": ("connected (delivers)", "ligado (entrega)"),
    "pipe_mode.atomcraft.pull": ("pulling", "puxando"),
    "pipe_mode.atomcraft.disabled": ("disabled", "desligado"),
    "direction.atomcraft.north": ("North", "norte"), "direction.atomcraft.south": ("South", "sul"),
    "direction.atomcraft.east": ("East", "leste"), "direction.atomcraft.west": ("West", "oeste"),
    "direction.atomcraft.up": ("Up", "cima"), "direction.atomcraft.down": ("Down", "baixo"),
    "gui.atomcraft.fluid_label": ("Fluid", "Fluido"),
    "gui.atomcraft.pump_clear": ("Clear area", "Limpar área"),
    "gui.atomcraft.pump_clear_on": ("Remove sources: ON (also water and big lakes)", "Remover fontes: LIGADO (inclusive água e lagos grandes)"),
    "gui.atomcraft.pump_clear_off": ("Remove sources: OFF (water and big lakes are infinite)", "Remover fontes: DESLIGADO (água e lagos grandes são infinitos)"),
    "gui.atomcraft.pump_clear_hint": ("Use it to drain an area for building", "Use para secar uma área para construir"),
    "gui.atomcraft.pump_infinite": ("Infinite source", "Fonte infinita"),
    "gui.atomcraft.fluid_empty": ("Empty", "Vazio"),
    "jei.atomcraft.element_number": ("Atomic number %s", "Número atômico %s"),
    "jei.atomcraft.element_hint": ("R: what gives it · U: what uses it", "R: o que dá · U: onde é usado"),
    "atomcraft.configuration.pump": ("Pump", "Bomba"),
})


# ---------- Armadura Nano Desgastada (fim de jogo, loot da Cidade Ancestral) ----------
NANO_PIECES = [("helmet", "Helmet", "Elmo Nano Desgastado"), ("chestplate", "Chestplate", "Peitoral Nano Desgastado"),
               ("leggings", "Leggings", "Calças Nano Desgastadas"), ("boots", "Boots", "Botas Nano Desgastadas")]
for piece, en, pt in NANO_PIECES:
    item_model(f"weathered_nano_{piece}")
    MAT_LANG[f"item.atomcraft.weathered_nano_{piece}"] = (f"Weathered Nano {en}", pt)
    tag = {"helmet": "head_armor", "chestplate": "chest_armor", "leggings": "leg_armor", "boots": "foot_armor"}[piece]
    TOOL_TAGS_ITEMS.setdefault(tag, []).append(f"atomcraft:weathered_nano_{piece}")
for tag in ("head_armor", "chest_armor", "leg_armor", "foot_armor"):
    w(f"data/minecraft/tags/item/{tag}.json", {"values": TOOL_TAGS_ITEMS[tag]})
# Bem rara: ~4% de chance de uma peça (já gasta) em cada baú da Cidade Ancestral
w("data/atomcraft/loot_table/chests/weathered_nano_ancient_city.json", {"type": "minecraft:chest", "pools": [{"rolls": 1, "entries":
    [{"type": "minecraft:item", "name": f"atomcraft:weathered_nano_{piece}", "weight": 1, "functions": [
        {"function": "minecraft:set_damage", "damage": {"type": "minecraft:uniform", "min": 0.35, "max": 0.8}}]} for piece, *_ in NANO_PIECES]
    + [{"type": "minecraft:item", "name": "atomcraft:weathered_nano_katana", "weight": 1}]
    + [{"type": "minecraft:empty", "weight": 115}]}]})
w("data/atomcraft/loot_modifiers/weathered_nano_ancient_city.json", {"type": "neoforge:add_table",
    "conditions": [{"condition": "neoforge:loot_table_id", "loot_table_id": "minecraft:chests/ancient_city"}],
    "table": "atomcraft:chests/weathered_nano_ancient_city"})
_katana = os.path.join(R, "assets/atomcraft/models/item/weathered_nano_katana.json")
if os.path.exists(_katana):
    _km = json.load(open(_katana))
    _km["textures"] = {k: (v if ":" in v else f"atomcraft:item/{v}") for k, v in _km.get("textures", {}).items()}
    wf("assets/atomcraft/models/item/weathered_nano_katana.json", _km)
w("assets/atomcraft/items/weathered_nano_katana.json", {"model": {"type": "minecraft:model", "model": "atomcraft:item/weathered_nano_katana"}})
w("data/minecraft/tags/item/swords.json", {"values": TOOL_TAGS_ITEMS.get("swords", []) + ["atomcraft:weathered_nano_katana"]})
# Aprimoramento de Encantamento: aceita qualquer encantamento (está em todas as listas "enchantable")
for tag in ("armor", "head_armor", "chest_armor", "leg_armor", "foot_armor", "equippable", "durability", "vanishing", "weapon",
            "sharp_weapon", "sword", "fire_aspect", "melee_weapon", "mining", "mining_loot", "bow", "crossbow", "trident", "mace",
            "fishing", "lunge"):
    w(f"data/minecraft/tags/item/enchantable/{tag}.json", {"values": ["atomcraft:enchantment_augment"]})
MAT_LANG.update({
    "item.atomcraft.weathered_nano_katana": ("Weathered Nano Katana", "Katana Nano Desgastada"),
    "tooltip.atomcraft.katana_empty": ("No energy: 1 attack damage", "Sem energia: 1 de dano"),
    "tooltip.atomcraft.nano_bonus.nano_helmet": ("Night vision (uses energy)", "Visão noturna (usa energia)"),
    "tooltip.atomcraft.nano_bonus.nano_chestplate": ("+5 hearts (uses energy)", "+5 corações (usa energia)"),
    "tooltip.atomcraft.nano_bonus.nano_leggings": ("Faster walking, swimming and flying (uses energy)", "Mais rápido andando, nadando e voando (usa energia)"),
    "tooltip.atomcraft.nano_bonus.nano_boots": ("No fall or environment damage (uses energy)", "Sem dano de queda e de ambiente (usa energia)"),
    "atomcraft.configuration.weatheredNano": ("Weathered Nano", "Nano Desgastada"),
    "tooltip.atomcraft.weathered_nano": ("Ancient tech, found in Ancient Cities", "Tecnologia antiga, achada nas Cidades Ancestrais"),
})

# ---------- Blocos de estruturas (texturas conectadas) ----------
# Textura conectada = folha 4x4 de quadros 16x16 (ex.: 64x64): o quadro usado em cada face depende dos vizinhos iguais
# à esquerda/direita (coluna) e acima/abaixo (linha) daquela face:
#   coluna: 0 = nenhum, 1 = só à direita, 2 = dos dois lados, 3 = só à esquerda
#   linha:  0 = nenhum, 1 = só abaixo,    2 = acima e abaixo,  3 = só acima
# Os modelos (64, um por combinação de vizinhos) são gerados sempre; as texturas são do usuário.
CTM_SIDES = {  # face: (esquerda, direita, cima, baixo) como a face é vista de fora
    "north": ("east", "west", "up", "down"), "south": ("west", "east", "up", "down"),
    "east": ("south", "north", "up", "down"), "west": ("north", "south", "up", "down"),
    "up": ("west", "east", "north", "south"), "down": ("west", "east", "south", "north")}
CTM_DIRS = ("north", "south", "east", "west", "up", "down")

def ctm_index(a, b):
    return {(False, False): 0, (False, True): 1, (True, True): 2, (True, False): 3}[(a, b)]

def connected_block(name, texture, glow=None):
    variants = {}
    for mask in range(64):
        con = {d: bool(mask >> i & 1) for i, d in enumerate(CTM_DIRS)}
        faces, glow_faces = {}, {}
        for face, (left, right, top, bottom) in CTM_SIDES.items():
            col, row = ctm_index(con[left], con[right]), ctm_index(con[top], con[bottom])
            uv = [col * 4, row * 4, col * 4 + 4, row * 4 + 4]
            faces[face] = {"uv": uv, "texture": "#all", "cullface": face}
            glow_faces[face] = {"uv": uv, "texture": "#glow", "cullface": face}
        elements = [{"from": [0, 0, 0], "to": [16, 16, 16], "faces": faces}]
        textures = {"all": f"atomcraft:block/{texture}", "particle": f"atomcraft:block/{texture}"}
        model = {"parent": "minecraft:block/block", "textures": textures, "elements": elements}
        if glow:
            # Camada brilhante: mesma geometria, luz máxima e sem sombra (como a grama usa uma camada por cima)
            textures["glow"] = f"atomcraft:block/{glow}"
            elements.append({"from": [0, 0, 0], "to": [16, 16, 16], "shade": False, "light_emission": 15, "faces": glow_faces})
            model["render_type"] = "minecraft:cutout"
        key = "".join("1" if con[d] else "0" for d in CTM_DIRS)
        wf(f"assets/atomcraft/models/block/ctm/{name}_{key}.json", model)
        variants[",".join(f"{d}={'true' if con[d] else 'false'}" for d in CTM_DIRS)] = {"model": f"atomcraft:block/ctm/{name}_{key}"}
    wf(f"assets/atomcraft/blockstates/{name}.json", {"variants": variants})
    wf(f"assets/atomcraft/items/{name}.json", {"model": {"type": "minecraft:model", "model": f"atomcraft:block/ctm/{name}_000000"}})

DECOR_BLOCKS = ["laboratory_tile", "laboratory_tile_slab", "laboratory_tile_stairs", "laboratory_illuminated_tile",
                "laboratory_strut_block", "laboratory_cache"]
simple_block("laboratory_tile", "laboratory_tile_block")
slab_states("laboratory_tile_slab", "atomcraft:block/laboratory_tile_block", "atomcraft:block/laboratory_tile"); block_item("laboratory_tile_slab")
stairs_states("laboratory_tile_stairs", "atomcraft:block/laboratory_tile_block"); block_item("laboratory_tile_stairs")
connected_block("laboratory_illuminated_tile", "laboratory_illuminated_tile_connected", "laboratory_illuminated_tile_connected_glowmask")
simple_block("laboratory_strut_block", "laboratory_strut_block")
# Cache do laboratório (baú das estruturas): modelo do usuário (laboratory_cache.bbmodel)
w("assets/atomcraft/blockstates/laboratory_cache.json", {"variants": {"": {"model": "atomcraft:block/laboratory_cache"}}})
block_item("laboratory_cache")
for b in DECOR_BLOCKS:
    if b != "laboratory_tile_slab":
        self_drop(b)
w("data/atomcraft/loot_table/blocks/laboratory_tile_slab.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0,
    "entries": [{"type": "minecraft:item", "name": "atomcraft:laboratory_tile_slab", "functions": [
        {"function": "minecraft:set_count", "add": False, "count": 2,
         "conditions": [{"condition": "minecraft:block_state_property", "block": "atomcraft:laboratory_tile_slab", "properties": {"type": "double"}}]},
        {"function": "minecraft:explosion_decay"}]}]}]})
shaped("laboratory_tile", ["CC", "CC"], {"C": "minecraft:white_concrete"}, "atomcraft:laboratory_tile", 4)
shaped("laboratory_tile_slab", ["###"], {"#": "atomcraft:laboratory_tile"}, "atomcraft:laboratory_tile_slab", 6)
shaped("laboratory_tile_stairs", ["#  ", "## ", "###"], {"#": "atomcraft:laboratory_tile"}, "atomcraft:laboratory_tile_stairs", 4)
stonecut("laboratory_tile_slab_from_stonecutting", "atomcraft:laboratory_tile", "atomcraft:laboratory_tile_slab", 2)
stonecut("laboratory_tile_stairs_from_stonecutting", "atomcraft:laboratory_tile", "atomcraft:laboratory_tile_stairs")
shaped("laboratory_illuminated_tile", ["TTT", "TGT", "TTT"], {"T": "atomcraft:laboratory_tile", "G": "minecraft:glowstone"},
       "atomcraft:laboratory_illuminated_tile", 8)
shaped("laboratory_strut_block", ["TTT", "TST", "TTT"], {"T": "atomcraft:laboratory_tile", "S": "atomcraft:steel_ingot"},
       "atomcraft:laboratory_strut_block", 8)
# Loot de exemplo dos laboratórios (use no Cache: /data merge block X Y Z {LootTable:"atomcraft:chests/laboratory"})
w("data/atomcraft/loot_table/chests/laboratory.json", {"type": "minecraft:chest", "pools": [
    {"rolls": {"type": "minecraft:uniform", "min": 3, "max": 6}, "entries": [
        {"type": "minecraft:item", "name": "atomcraft:steel_ingot", "weight": 10,
         "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": 4}}]},
        {"type": "minecraft:item", "name": "atomcraft:copper_wire", "weight": 10,
         "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 2, "max": 8}}]},
        {"type": "minecraft:item", "name": "atomcraft:silicon_wafer", "weight": 8,
         "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": 3}}]},
        {"type": "minecraft:item", "name": "atomcraft:circuit_board", "weight": 6,
         "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": 2}}]},
        {"type": "minecraft:item", "name": "minecraft:glass_bottle", "weight": 8,
         "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": 4}}]},
        {"type": "minecraft:item", "name": "minecraft:redstone", "weight": 8,
         "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 2, "max": 6}}]}]},
    {"rolls": 1, "entries": [
        {"type": "minecraft:empty", "weight": 6},
        {"type": "minecraft:item", "name": "atomcraft:speed_upgrade", "weight": 2},
        {"type": "minecraft:item", "name": "atomcraft:efficiency_upgrade", "weight": 2},
        {"type": "minecraft:loot_table", "value": "atomcraft:chests/schematics_village", "weight": 1}]}]})
w("data/minecraft/tags/block/mineable/pickaxe.json", {"values": [f"atomcraft:{b}" for b in MACHINES + ["atomic_cable", "module_bench"] + REACTOR_PARTS + MATERIAL_BLOCKS + ORE_BLOCKS + ENERGY_BLOCKS + DECOR_BLOCKS + ["restoration_pod"]]
    + [f"atomcraft:{t}_fluid_{k}" for t, *_ in FLUID_TIERS for k in ("tank", "pipe")]})
MAT_LANG.update({
    "block.atomcraft.laboratory_tile": ("Laboratory Tile", "Ladrilho de Laboratório"),
    "block.atomcraft.laboratory_illuminated_tile": ("Laboratory Illuminated Tile", "Ladrilho de Laboratório Iluminado"),
    "block.atomcraft.laboratory_tile_slab": ("Laboratory Tile Slab", "Laje de Ladrilho de Laboratório"),
    "block.atomcraft.laboratory_tile_stairs": ("Laboratory Tile Stairs", "Escada de Ladrilho de Laboratório"),
    "block.atomcraft.laboratory_strut_block": ("Laboratory Strut Block", "Bloco de Estrutura de Laboratório"),
    "block.atomcraft.laboratory_cache": ("Laboratory Cache", "Cache de Laboratório"),
    "container.atomcraft.laboratory_cache": ("Laboratory Cache", "Cache de Laboratório"),
})

# ---------- Laboratório de Pesquisa do Nether (estrutura subterrânea, NBT do usuário) ----------
# Loot comum (igual ao exemplo, sem frascos) + chips de melhoria
LAB_COMMON_POOLS = [
    {"rolls": {"type": "minecraft:uniform", "min": 3, "max": 6}, "entries": [
        {"type": "minecraft:item", "name": "atomcraft:steel_ingot", "weight": 10,
         "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": 4}}]},
        {"type": "minecraft:item", "name": "atomcraft:copper_wire", "weight": 10,
         "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 2, "max": 8}}]},
        {"type": "minecraft:item", "name": "atomcraft:silicon_wafer", "weight": 8,
         "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": 3}}]},
        {"type": "minecraft:item", "name": "atomcraft:circuit_board", "weight": 6,
         "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": 2}}]},
        {"type": "minecraft:item", "name": "minecraft:redstone", "weight": 8,
         "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 2, "max": 6}}]}]},
    {"rolls": 1, "entries": [
        {"type": "minecraft:empty", "weight": 6},
        {"type": "minecraft:item", "name": "atomcraft:speed_upgrade", "weight": 2},
        {"type": "minecraft:item", "name": "atomcraft:efficiency_upgrade", "weight": 2}]}]
# Esquemas do Nether (Fortaleza + Bastião): cada esquema sai sozinho com a mesma chance (a melhor) que tem num baú do Nether.
def _schematic_chances(names):
    best = {}
    for n in names:
        _, entries, empty = LOOT[n]
        total = sum(wt for _, wt in entries) + empty
        for item, wt in entries:
            best[item] = max(best.get(item, 0), wt / total)
    return best
LAB_SCHEMATICS = _schematic_chances(["fortress", "bastion"])
LAB_SCHEMATIC_POOLS = [{"rolls": 1, "conditions": [{"condition": "minecraft:random_chance", "chance": round(c, 4)}],
                        "entries": [{"type": "minecraft:item", "name": f"atomcraft:{item}"}]} for item, c in LAB_SCHEMATICS.items()]
# Peça Nano Desgastada: só no Cache "raro" (um por laboratório, sorteado pelo processador atomcraft:rare_cache)
NANO_LAB_CHANCE = 0.25
_nano = [f"weathered_nano_{piece}" for piece, *_ in NANO_PIECES] + ["weathered_nano_katana"]
LAB_NANO_POOL = {"rolls": 1, "entries":
    [{"type": "minecraft:item", "name": f"atomcraft:{item}", "weight": 1, "functions": [] if item.endswith("katana") else [
        {"function": "minecraft:set_damage", "damage": {"type": "minecraft:uniform", "min": 0.35, "max": 0.8}}]} for item in _nano]
    + [{"type": "minecraft:empty", "weight": round(len(_nano) * (1 - NANO_LAB_CHANCE) / NANO_LAB_CHANCE)}]}
def _chance_pool(item, chance):
    return {"rolls": 1, "conditions": [{"condition": "minecraft:random_chance", "chance": chance}],
            "entries": [{"type": "minecraft:item", "name": f"atomcraft:{item}"}]}
def research_lab(name, schematic_sources, salt, extra=(), extra_rare=(), y_min=-40, y_max=0):
    """Laboratório subterrâneo (NBT do usuário): loot comum + esquemas das estruturas indicadas (mesma chance) e um
    Cache "raro" por laboratório com chance de peça Nano Desgastada; worldgen no Overworld, y -40 a 0."""
    schematics = [{"rolls": 1, "conditions": [{"condition": "minecraft:random_chance", "chance": round(c, 4)}],
                   "entries": [{"type": "minecraft:item", "name": f"atomcraft:{item}"}]}
                  for item, c in _schematic_chances(schematic_sources).items()]
    extra_pools = [_chance_pool(item, c) for item, c in extra]
    wf(f"data/atomcraft/loot_table/chests/{name}.json", {"type": "minecraft:chest", "pools": LAB_COMMON_POOLS + schematics + extra_pools})
    wf(f"data/atomcraft/loot_table/chests/{name}_rare.json", {"type": "minecraft:chest",
        "pools": LAB_COMMON_POOLS + schematics + [LAB_NANO_POOL] + [_chance_pool(item, c) for item, c in extra_rare]})
    wf(f"data/atomcraft/worldgen/processor_list/{name}.json", {"processors": [
        {"processor_type": "atomcraft:rare_cache", "loot_table": f"atomcraft:chests/{name}_rare"}]})
    wf(f"data/atomcraft/worldgen/template_pool/{name}.json", {"fallback": "minecraft:empty", "elements": [
        {"weight": 1, "element": {"element_type": "minecraft:single_pool_element", "location": f"atomcraft:{name}",
                                  "processors": f"atomcraft:{name}", "projection": "rigid"}}]})
    wf(f"data/atomcraft/worldgen/structure/{name}.json", {
        "type": "minecraft:jigsaw", "biomes": f"#atomcraft:has_structure/{name}", "step": "underground_structures",
        "spawn_overrides": {}, "terrain_adaptation": "beard_box", "start_pool": f"atomcraft:{name}", "size": 1,
        "start_height": {"type": "minecraft:uniform", "min_inclusive": {"absolute": y_min}, "max_inclusive": {"absolute": y_max}},
        "max_distance_from_center": 80, "use_expansion_hack": False})
    wf(f"data/atomcraft/worldgen/structure_set/{name}.json", {
        "structures": [{"structure": f"atomcraft:{name}", "weight": 1}],
        "placement": {"type": "minecraft:random_spread", "spacing": 32, "separation": 12, "salt": salt}})
    wf(f"data/atomcraft/tags/worldgen/biome/has_structure/{name}.json", {"values": ["#minecraft:is_overworld"]})

# Laboratório de Pesquisa do Nether (Fortaleza + Bastião) e do Fim (Cidade do Fim)
research_lab("research_lab_nether", ["fortress", "bastion"], 1874203561)
# Esquema do chip de simulação (Reconstrutor Orgânico): só nos laboratórios do Fim
research_lab("research_lab_end", ["end"], 562918407,
             extra=[("simulation_upgrade_schematic", 0.04)], extra_rare=[("simulation_upgrade_schematic", 0.3)])
# Laboratório de Pesquisa da Deep Dark (Cidade Ancestral): mais fundo, perto da altura das cidades
research_lab("research_lab_deepdark", ["ancient_city"], 731845027, y_min=-56, y_max=-24)

# ---------- Cápsula de Restauração (3x3x3, GeckoLib) ----------
# O bloco não tem modelo próprio (o controlador desenha o modelo GeckoLib); o "" vale para todos os estados.
wf("assets/atomcraft/blockstates/restoration_pod.json", {"variants": {"": {"model": "atomcraft:block/restoration_pod"}}})
w("assets/atomcraft/models/block/restoration_pod.json", {"textures": {"particle": "atomcraft:block/machine_side"}})
# Item: o próprio modelo GeckoLib, reduzido (3x3x3) em cada lugar
def _disp(rot, tr, sc):
    return {"rotation": rot, "translation": tr, "scale": [sc, sc, sc]}
wf("assets/atomcraft/models/item/restoration_pod.json", {"parent": "atomcraft:block/restoration_pod", "display": {
    "gui": _disp([30, 225, 0], [0, -5, 0], 0.22), "ground": _disp([0, 0, 0], [0, 1, 0], 0.1),
    "fixed": _disp([0, 0, 0], [0, -5, 0], 0.2), "head": _disp([0, 0, 0], [0, 4, 0], 0.27),
    "thirdperson_righthand": _disp([75, 45, 0], [0, 1.5, 0], 0.14), "thirdperson_lefthand": _disp([75, 45, 0], [0, 1.5, 0], 0.14),
    "firstperson_righthand": _disp([0, 45, 0], [0, -2, 0], 0.16), "firstperson_lefthand": _disp([0, 225, 0], [0, -2, 0], 0.16)}})
wf("assets/atomcraft/items/restoration_pod.json", {"model": {"type": "minecraft:special", "base": "atomcraft:item/restoration_pod",
                                                            "model": {"type": "geckolib:geckolib"}}})
def _face(u, v):
    return {f: {"uv": [u, v], "uv_size": [16, 16]} for f in ("north", "south", "east", "west", "up", "down")}
_pod_cubes = [{"origin": [-24, 0, -24], "size": [48, 4, 48], "uv": _face(0, 0)},
              {"origin": [-24, 44, -24], "size": [48, 4, 48], "uv": _face(0, 0)},
              {"origin": [-16, 4, -16], "size": [32, 2, 32], "uv": _face(16, 16)},
              {"origin": [-16, 42, -16], "size": [32, 2, 32], "uv": _face(16, 16)},
              {"origin": [-14, 6, -14], "size": [28, 36, 28], "uv": _face(16, 0)}]
_pod_cubes += [{"origin": [x, 4, z], "size": [4, 40, 4], "uv": _face(0, 16)} for x in (-24, 20) for z in (-24, 20)]
w("assets/atomcraft/geckolib/models/block/restoration_pod.geo.json", {"format_version": "1.12.0", "minecraft:geometry": [{
    "description": {"identifier": "geometry.restoration_pod", "texture_width": 32, "texture_height": 32,
                    "visible_bounds_width": 4, "visible_bounds_height": 4, "visible_bounds_offset": [0, 1.5, 0]},
    "bones": [{"name": "root", "pivot": [0, 0, 0], "cubes": _pod_cubes}]}]})
w("assets/atomcraft/geckolib/animations/block/restoration_pod.animation.json",
  {"format_version": "1.8.0", "animations": {"idle": {"loop": True, "animation_length": 1.0, "bones": {}}}})
# Só o controlador (parte 4) solta o item: as outras 26 partes somem junto sem soltar nada
w("data/atomcraft/loot_table/blocks/restoration_pod.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0,
    "entries": [{"type": "minecraft:item", "name": "atomcraft:restoration_pod"}],
    "conditions": [{"condition": "minecraft:survives_explosion"},
                   {"condition": "minecraft:block_state_property", "block": "atomcraft:restoration_pod", "properties": {"part": "4"}}]}]})
shaped("restoration_pod", ["SGS", "CTC", "SBS"], {"S": "atomcraft:stainless_steel_plate", "G": "minecraft:glass", "C": CIRCUIT,
       "T": "atomcraft:wireless_transmitter", "B": "minecraft:white_bed"}, "atomcraft:restoration_pod")

# ---------- Conduítes (energy_pipe) e tubos de itens + Façade ----------
PIPE_KINDS = [("energy_pipe", "Conduit", "Conduíte", "minecraft:redstone"),
              ("item_pipe", "Item Pipe", "Tubo de Itens", "minecraft:hopper")]
for kind, kind_en, kind_pt, ingredient in PIPE_KINDS:
    prev = None
    for tid, en, pt, color, metal in FLUID_TIERS:
        pipe = f"{tid}_{kind}"
        textures = {"pipe": f"atomcraft:block/{pipe}", "particle": f"atomcraft:block/{pipe}"}
        for part in ("core", "side", "item"):
            # Modelos do usuário (energy_pipe = Conduíte); sem eles, herda a geometria do cano de fluido do mesmo nível
            w(f"assets/atomcraft/models/block/{pipe}_{part}.json", {"parent": f"atomcraft:block/{tid}_fluid_pipe_{part}", "textures": textures})
        parts = [{"apply": {"model": f"atomcraft:block/{pipe}_core"}}]
        for d, rot in (("north", {}), ("east", {"y": 90}), ("south", {"y": 180}), ("west", {"y": 270}), ("up", {"x": 270}), ("down", {"x": 90})):
            parts.append({"when": {d: "normal|pull"}, "apply": {"model": f"atomcraft:block/{pipe}_side"} | rot})
            parts.append({"when": {d: "pull"}, "apply": {"model": "atomcraft:block/fluid_pipe_pull"} | rot})
        wf(f"assets/atomcraft/blockstates/{pipe}.json", {"multipart": parts})
        w(f"assets/atomcraft/items/{pipe}.json", {"model": {"type": "minecraft:model", "model": f"atomcraft:block/{pipe}_item"}})
        self_drop(pipe)
        MAT_LANG[f"block.atomcraft.{pipe}"] = (f"{en} {kind_en}", f"{kind_pt} {pt}")
        if prev is None:
            shaped(pipe, ["PIP"], {"P": pl(metal), "I": ingredient}, f"atomcraft:{pipe}", 8)
        else:
            shaped(pipe, ["CCC", "CPC", "CCC"], {"C": f"atomcraft:{prev}", "P": pl(metal)}, f"atomcraft:{pipe}", 8)
        prev = pipe
w("data/minecraft/tags/block/mineable/pickaxe.json", {"values": [f"atomcraft:{b}" for b in MACHINES + ["atomic_cable", "module_bench"] + REACTOR_PARTS + MATERIAL_BLOCKS + ORE_BLOCKS + ENERGY_BLOCKS + DECOR_BLOCKS + ["restoration_pod"]]
    + [f"atomcraft:{t}_fluid_{k}" for t, *_ in FLUID_TIERS for k in ("tank", "pipe")]
    + [f"atomcraft:{t}_{kind}" for t, *_ in FLUID_TIERS for kind, *_ in PIPE_KINDS] + ["atomcraft:ancient_ender_frame", "atomcraft:superconducting_energy_pipe"]
    + [{"id": "atomcraft:me_atomic_interface", "required": False}]})
# Conduíte Supercondutor: 5º nível só de energia. Usa a geometria do Conduíte Supremo (modelos do usuário) com textura própria.
SC = "superconducting_energy_pipe"
for part in ("core", "side", "item"):
    w(f"assets/atomcraft/models/block/{SC}_{part}.json", {"parent": f"atomcraft:block/ultimate_energy_pipe_{part}",
        "textures": {"pipe": f"atomcraft:block/{SC}", "particle": f"atomcraft:block/{SC}"}})
sc_parts = [{"apply": {"model": f"atomcraft:block/{SC}_core"}}]
for d, rot in (("north", {}), ("east", {"y": 90}), ("south", {"y": 180}), ("west", {"y": 270}), ("up", {"x": 270}), ("down", {"x": 90})):
    sc_parts.append({"when": {d: "normal|pull"}, "apply": {"model": f"atomcraft:block/{SC}_side"} | rot})
    sc_parts.append({"when": {d: "pull"}, "apply": {"model": "atomcraft:block/fluid_pipe_pull"} | rot})
wf(f"assets/atomcraft/blockstates/{SC}.json", {"multipart": sc_parts})
w(f"assets/atomcraft/items/{SC}.json", {"model": {"type": "minecraft:model", "model": f"atomcraft:block/{SC}_item"}})
self_drop(SC)
shaped(SC, ["CCC", "CWC", "CCC"], {"C": "atomcraft:ultimate_energy_pipe", "W": "atomcraft:superconducting_wire"}, f"atomcraft:{SC}", 8)
MAT_LANG[f"block.atomcraft.{SC}"] = ("Superconducting Conduit", "Conduíte Supercondutor")

item_model("facade")
shaped("facade", ["SG", "GS"], {"S": pl("steel"), "G": "minecraft:glass_pane"}, "atomcraft:facade", 8)
MAT_LANG.update({
    "unit.atomcraft.pipe_fluid": ("mB/t", "mB/t"),
    "unit.atomcraft.pipe_energy": ("FE/t", "FE/t"),
    "unit.atomcraft.pipe_item": ("items/s", "itens/s"),
    "item.atomcraft.facade": ("Facade", "Façade"),
    "item.atomcraft.facade_blank": ("Blank Facade", "Façade (vazia)"),
    "item.atomcraft.facade_of": ("Facade (%s)", "Façade (%s)"),
    "tooltip.atomcraft.facade_blank": ("Sneak + right-click a full block to copy its look", "Agachado + clique num bloco inteiro para copiar a aparência"),
    "tooltip.atomcraft.facade_apply": ("Right-click a pipe or cable to cover it", "Clique num tubo ou cabo para cobri-lo"),
    "tooltip.atomcraft.facade_remove": ("Sneak + empty hand on the pipe/cable: take it back", "Agachado + mão vazia no tubo/cabo: tira de volta"),
    "message.atomcraft.facade_blank": ("Copy a block first (sneak + right-click a full block)", "Copie um bloco antes (agachado + clique num bloco inteiro)"),
    "message.atomcraft.facade_invalid": ("Only full blocks without inventory can be facades", "Só blocos inteiros sem inventário servem de Façade"),
    "message.atomcraft.facade_copied": ("Facade: %s", "Façade: %s"),
})

# ---------- Moldura Ender Antiga e Fenda do Fim ----------
# Modelos herdam os do portal do Fim original (troque as texturas nestes arquivos para usar arte própria)
w("assets/atomcraft/models/block/ancient_ender_frame.json", {"parent": "minecraft:block/end_portal_frame"})
w("assets/atomcraft/models/block/ancient_ender_frame_eye.json", {"parent": "minecraft:block/end_portal_frame_filled"})
_frame_rot = {"up": {}, "down": {"x": 180}, "north": {"x": 90}, "south": {"x": 90, "y": 180}, "east": {"x": 90, "y": 90}, "west": {"x": 90, "y": 270}}
wf("assets/atomcraft/blockstates/ancient_ender_frame.json", {"variants": {
    f"eye={str(eye).lower()},facing={f}": {"model": "atomcraft:block/ancient_ender_frame" + ("_eye" if eye else "")} | rot
    for f, rot in _frame_rot.items() for eye in (False, True)}})
w("assets/atomcraft/items/ancient_ender_frame.json", {"model": {"type": "minecraft:model", "model": "atomcraft:block/ancient_ender_frame"}})
w("data/atomcraft/loot_table/blocks/ancient_ender_frame.json", {"type": "minecraft:block", "pools": [
    {"rolls": 1, "entries": [{"type": "minecraft:item", "name": "atomcraft:ancient_ender_frame"}], "conditions": [{"condition": "minecraft:survives_explosion"}]},
    {"rolls": 1, "entries": [{"type": "minecraft:item", "name": "minecraft:ender_eye"}],
     "conditions": [{"condition": "minecraft:block_state_property", "block": "atomcraft:ancient_ender_frame", "properties": {"eye": "true"}}]}]})
wf("assets/atomcraft/blockstates/ender_rift.json", {"variants": {"": {"model": "atomcraft:block/ender_rift"}}})
w("assets/atomcraft/models/block/ender_rift.json", {"textures": {"particle": "minecraft:block/obsidian"}})
MAT_LANG.update({
    "block.atomcraft.ancient_ender_frame": ("Ancient Ender Frame", "Moldura Ender Antiga"),
    "block.atomcraft.ender_rift": ("Ender Rift", "Fenda do Fim"),
    "itemGroup.atomcraft.facades": ("AtomCraft Facades", "Façades do AtomCraft"),
    "jei.atomcraft.facade_info": ("Facades cover pipes and cables with the look of a full block. Sneak + right-click a full block with a blank facade to copy its look (or take one ready from this list), then right-click a pipe or cable. Sneak + empty hand takes it back.",
                                  "Façades cobrem tubos e cabos com a aparência de um bloco inteiro. Agachado + clique num bloco inteiro com uma Façade vazia copia a aparência (ou pegue uma pronta nesta lista); depois clique num tubo ou cabo. Agachado + mão vazia tira de volta."),
    "jei.atomcraft.ender_frame_info": ("Found in End-themed structures. Build a rectangle of frames (corners optional; inside from 2x3 standing or 2x2 lying down, up to 21x21) and put an Eye of Ender in each: the portal to the End opens. The frame faces whoever places it.",
                                       "Encontrada em estruturas do Fim. Monte um retângulo de molduras (cantos opcionais; por dentro de 2x3 em pé ou 2x2 deitado, até 21x21) e coloque um Olho do Ender em cada: o portal para o Fim abre. A moldura fica virada para quem a coloca."),
})
# ---------- Máquina de Pesca ----------
shaped("fishing_machine", ["PRP", "CXC", "PBP"], {"P": pl("steel"), "R": "minecraft:fishing_rod", "C": CIRCUIT, "X": "minecraft:barrel", "B": "minecraft:water_bucket"},
    "atomcraft:fishing_machine")
# Iscas: +1 de sorte e espera menor; outros mods/datapacks podem acrescentar
w("data/atomcraft/tags/item/fishing_bait.json", {"values": ["minecraft:rotten_flesh", "minecraft:spider_eye", "minecraft:glow_berries",
    {"id": "aquaculture:worm", "required": False}]})
MAT_LANG.update({
    "block.atomcraft.fishing_machine": ("Fishing Machine", "Máquina de Pesca"),
    "status.atomcraft.no_rod": ("Insert a fishing rod", "Coloque uma vara de pescar"),
    "status.atomcraft.no_water": ("No water source below the machine", "Sem água-fonte embaixo da máquina"),
    "gui.atomcraft.fishing_rod": ("Rod", "Vara"),
    "gui.atomcraft.fishing_bait": ("Bait", "Isca"),
    "gui.atomcraft.fishing_wait": ("Waiting for a bite", "Esperando a fisgada"),
    "gui.atomcraft.fishing_open_water": ("Open water: treasure possible", "Águas abertas: dá tesouro"),
    "gui.atomcraft.fishing_water": ("Small water: no treasure", "Água pequena: sem tesouro"),
    "gui.atomcraft.fishing_no_water": ("No water to fish in", "Sem água para pescar"),
    "gui.atomcraft.fishing_water_hint": ("Place it above the water (up to 2 air blocks between). Open water: 5×5 around the spot below the machine, 2 deep, with nothing right above the water (the machine's own column doesn't count). Open water allows treasure.",
        "Coloque em cima da água (até 2 blocos de ar entre elas). Águas abertas: 5×5 em volta do ponto embaixo da máquina, 2 de fundo, sem nada logo acima da água (a coluna da máquina não conta). Águas abertas liberam tesouros."),
})

# ---------- Máquina de Poções ----------
shaped("brewing_machine", ["PGP", "CBC", "PRP"], {"P": pl("steel"), "G": "minecraft:glass", "C": CIRCUIT, "B": "minecraft:brewing_stand", "R": "atomcraft:atomic_cable"},
    "atomcraft:brewing_machine")
MAT_LANG.update({
    "block.atomcraft.brewing_machine": ("Brewing Machine", "Máquina de Poções"),
    "status.atomcraft.no_bottles": ("Needs 3 glass bottles", "Faltam 3 garrafas de vidro"),
    "gui.atomcraft.brewing_none_1": ("Analyze a potion to", "Analise uma poção para"),
    "gui.atomcraft.brewing_none_2": ("unlock its effect", "liberar o efeito dela"),
    "gui.atomcraft.brewing_batch": ("Batch of %s (glass bottles + elements):", "Leva de %s (garrafas + elementos):"),
    "message.atomcraft.potion_unlocked": ("Potion effect unlocked for the Brewing Machine: %s", "Efeito de poção liberado na Máquina de Poções: %s"),
})

# ---------- Reconstrutor Orgânico ----------
shaped("organic_reconstructor", ["PSP", "CEC", "PRP"], {"P": pl("steel"), "S": "atomcraft:bio_scanner", "C": CIRCUIT, "E": "minecraft:egg", "R": "atomcraft:replicator"},
    "atomcraft:organic_reconstructor")
shaped("bio_scanner", [" G ", "PCP", "PRP"], {"G": "minecraft:glass_pane", "P": pl("steel"), "C": CIRCUIT, "R": "minecraft:redstone"}, "atomcraft:bio_scanner")
w("data/atomcraft/tags/entity_type/reconstructor_blacklist.json", {"values": ["minecraft:ender_dragon", "minecraft:wither",
    "minecraft:elder_guardian", "minecraft:warden"]})
MAT_LANG.update({
    "block.atomcraft.organic_reconstructor": ("Organic Reconstructor", "Reconstrutor Orgânico"),
    "item.atomcraft.bio_scanner": ("Bio Scanner", "Scanner Biológico"),
    "item.atomcraft.simulation_upgrade": ("Simulation Upgrade Chip", "Chip de Simulação"),
    "item.atomcraft.simulation_upgrade_schematic": ("Schematic: Simulation Chip", "Schematic: Chip de Simulação"),
    "upgrade.atomcraft.simulation": ("Simulation", "Simulação"),
    "upgrade.atomcraft.simulation.desc": ("Organic Reconstructor: simulates the mob's death and keeps the drops instead of creating it",
        "Reconstrutor Orgânico: simula a morte do mob e guarda os drops em vez de criá-lo"),
    "tooltip.atomcraft.bio_scanner": ("Right-click a mob to learn its composition (Organic Reconstructor)",
        "Clique direito num mob para aprender a composição dele (Reconstrutor Orgânico)"),
    "message.atomcraft.scan_new": ("Scanned: %s. It can now be rebuilt in the Organic Reconstructor.", "Escaneado: %s. Já dá para recriá-lo no Reconstrutor Orgânico."),
    "message.atomcraft.scan_known": ("%s was already scanned.", "%s já foi escaneado."),
    "message.atomcraft.scan_denied": ("%s can't be scanned", "%s não pode ser escaneado"),
    "status.atomcraft.no_space": ("No free spot in the spawn area", "Sem lugar livre na área"),
    "status.atomcraft.area_full": ("Too many of this mob nearby", "Mobs demais desse tipo por perto"),
    "gui.atomcraft.reconstructor_none_1": ("Scan a mob with the", "Escaneie um mob com o"),
    "gui.atomcraft.reconstructor_none_2": ("Bio Scanner", "Scanner Biológico"),
    "gui.atomcraft.reconstructor_spawns_area": ("Creates the living mob in the spawn area", "Cria o mob vivo na área de spawn"),
    "gui.atomcraft.spawn_area": ("Spawn area", "Área de spawn"),
    "gui.atomcraft.area_size_x": ("Width X", "Largura X"),
    "gui.atomcraft.area_size_y": ("Height Y", "Altura Y"),
    "gui.atomcraft.area_size_z": ("Depth Z", "Fundo Z"),
    "gui.atomcraft.area_offset_x": ("Offset X", "Desloc. X"),
    "gui.atomcraft.area_offset_y": ("Offset Y", "Desloc. Y"),
    "gui.atomcraft.area_offset_z": ("Offset Z", "Desloc. Z"),
    "gui.atomcraft.hologram_on": ("Hologram: on", "Holograma: lig."),
    "gui.atomcraft.hologram_off": ("Hologram: off", "Holograma: desl."),
    "gui.atomcraft.reconstructor_simulates": ("Simulation: drops go to the output", "Simulação: os drops vão para a saída"),
})

# ---------- GuideME (opcional): Manual Atômico ----------
# O guia é só de dados: páginas em assets/atomcraft/guides/atomcraft/manual (escritas à mão, não geradas aqui;
# tradução em _pt_br). Sem o GuideME, nada disto é carregado.
GUIDEME_LOADED = [{"type": "neoforge:mod_loaded", "modid": "guideme"}]
wf("assets/atomcraft/guideme_guides/manual.json", {"item_settings": {
    "display_name": {"translate": "item.atomcraft.atomic_manual"},
    "tooltip_lines": [{"translate": "tooltip.atomcraft.atomic_manual", "color": "dark_gray"}],
    "model": "atomcraft:item/atomic_manual"}, "default_language": "en_us"})
w("assets/atomcraft/models/item/atomic_manual.json", {"parent": "minecraft:item/generated", "textures": {"layer0": "atomcraft:item/atomic_manual"}})
# Sem item próprio: esta definição só faz o jogo carregar o modelo, que o GuideME usa no item de guia
wf("assets/atomcraft/items/atomic_manual.json", {"model": {"type": "minecraft:model", "model": "atomcraft:item/atomic_manual"}})
wf("data/atomcraft/recipe/atomic_manual.json", {"neoforge:conditions": GUIDEME_LOADED, "type": "minecraft:crafting_shapeless", "category": "misc",
    "ingredients": ["minecraft:book", AME, "minecraft:redstone"],
    "result": {"id": "guideme:guide", "count": 1, "components": {"guideme:guide_id": "atomcraft:manual"}}})
MAT_LANG.update({
    "item.atomcraft.atomic_manual": ("Atomic Manual", "Manual Atômico"),
    "tooltip.atomcraft.atomic_manual": ("The AtomCraft guide · hold [G] over any item to open its page",
        "O guia do AtomCraft · segure [G] sobre um item para abrir a página dele"),
})

# ---------- Applied Energistics 2 (opcional): Interface ME Atômica ----------
AE2_LOADED = [{"type": "neoforge:mod_loaded", "modid": "ae2"}]
w("assets/atomcraft/blockstates/me_atomic_interface.json", {"variants": {"": {"model": "atomcraft:block/me_atomic_interface"}}})
w("assets/atomcraft/models/block/me_atomic_interface.json", {"parent": "minecraft:block/cube_bottom_top", "textures": {
    "side": "atomcraft:block/me_atomic_interface_side", "top": "atomcraft:block/me_atomic_interface_top", "bottom": "atomcraft:block/me_atomic_interface_top"}})
w("assets/atomcraft/items/me_atomic_interface.json", {"model": {"type": "minecraft:model", "model": "atomcraft:block/me_atomic_interface"}})
wf("data/atomcraft/loot_table/blocks/me_atomic_interface.json", {"neoforge:conditions": AE2_LOADED, "type": "minecraft:block", "pools": [
    {"rolls": 1, "entries": [{"type": "minecraft:item", "name": "atomcraft:me_atomic_interface"}], "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
wf("data/atomcraft/recipe/me_atomic_interface.json", {"neoforge:conditions": AE2_LOADED, "type": "minecraft:crafting_shaped", "category": "misc",
    "pattern": ["PFP", "CIC", "PRP"], "key": {"P": pl("steel"), "F": "ae2:fluix_crystal", "C": "atomcraft:atomic_cable", "I": "ae2:interface", "R": CIRCUIT},
    "result": {"id": "atomcraft:me_atomic_interface", "count": 1}})
MAT_LANG.update({
    "block.atomcraft.me_atomic_interface": ("ME Atomic Interface", "Interface ME Atômica"),
    "gui.atomcraft.ae2_elements": ("Elements", "Elementos"),
    "gui.atomcraft.yes": ("yes", "sim"),
    "gui.atomcraft.no": ("no", "não"),
    "message.atomcraft.me_interface_status": ("ME network: %s · Element storage: %s · Recipes: %s · Pending: %s",
        "Rede ME: %s · Armazenamento de elementos: %s · Receitas: %s · Pendentes: %s"),
})

# ---------- Traduções ----------
MODULE_NAMES = {"containment": ("Magnetic Containment", "Confinamento Magnético"), "injector": ("Fuel Injector", "Injetor de Combustível"),
                "recycler": ("Hydrogen Recycler", "Reciclador de Hidrogênio"), "ignition": ("Plasma Ignition", "Ignição a Plasma")}
ELEMENTS = [("hydrogen", "Hydrogen", "Hidrogênio"), ("helium", "Helium", "Hélio"),
    ("lithium", "Lithium", "Lítio"), ("titanium", "Titanium", "Titânio"), ("vanadium", "Vanadium", "Vanádio"),
    ("chromium", "Chromium", "Cromo"), ("cobalt", "Cobalt", "Cobalto"), ("tungsten", "Tungsten", "Tungstênio"),
    ("nickel", "Nickel", "Níquel"), ("zinc", "Zinc", "Zinco"), ("silver", "Silver", "Prata"), ("tin", "Tin", "Estanho"),
    ("osmium", "Osmium", "Ósmio"), ("iridium", "Iridium", "Irídio"), ("platinum", "Platinum", "Platina"),
    ("lead", "Lead", "Chumbo"), ("uranium", "Uranium", "Urânio"),
    ("allthemodium", "Allthemodium", "Allthemódio"), ("vibranium", "Vibranium", "Vibrânio"),
    ("unobtainium", "Unobtainium", "Unobtânio"), ("beryllium", "Beryllium", "Berílio"), ("carbon", "Carbon", "Carbono"),
    ("nitrogen", "Nitrogen", "Nitrogênio"), ("oxygen", "Oxygen", "Oxigênio"), ("sodium", "Sodium", "Sódio"),
    ("magnesium", "Magnesium", "Magnésio"), ("aluminium", "Aluminium", "Alumínio"), ("silicon", "Silicon", "Silício"),
    ("phosphorus", "Phosphorus", "Fósforo"), ("sulfur", "Sulfur", "Enxofre"), ("chlorine", "Chlorine", "Cloro"),
    ("potassium", "Potassium", "Potássio"), ("calcium", "Calcium", "Cálcio"), ("iron", "Iron", "Ferro"),
    ("copper", "Copper", "Cobre"), ("gold", "Gold", "Ouro"), ("redstonium", "Redstonium", "Redstônio"),
    ("luminium", "Luminium", "Lumínio"), ("enderium", "Enderium", "Endério"), ("netherium", "Netherium", "Netherio"),
    ("sculkium", "Sculkium", "Sculkio"), ("stellarium", "Stellarium", "Estelário")]
common = {
    "block.atomcraft.atomizer": ("Atomizer", "Atomizador"),
    "block.atomcraft.alloy_forge": ("Alloy Forge", "Forja de Ligas"),
    "block.atomcraft.advanced_replicator": ("Advanced Replicator", "Replicador Avançado"),
    "block.atomcraft.basic_energy_cell": ("Basic Energy Cell", "Célula de Energia Básica"),
    "block.atomcraft.advanced_energy_cell": ("Advanced Energy Cell", "Célula de Energia Avançada"),
    "block.atomcraft.elite_energy_cell": ("Elite Energy Cell", "Célula de Energia Elite"),
    "block.atomcraft.creative_energy_cell": ("Creative Energy Cell", "Célula de Energia Criativa"),
    "gui.atomcraft.partition_void_on": ("Void: ON", "Voidar: SIM"),
    "gui.atomcraft.partition_void_off": ("Void: OFF", "Voidar: NÃO"),
    "gui.atomcraft.partition_void_hint": ("When the network is full, the excess of the elements this disk accepts is destroyed", "Com a rede cheia, o excesso dos elementos que este disco aceita é destruído"),
    "gui.atomcraft.partition_void_all": ("No element chosen: voids ANY element that doesn't fit", "Nenhum elemento escolhido: destrói QUALQUER elemento que não couber"),
    "gui.atomcraft.partition_void_some": ("Only the chosen elements are voided", "Só os elementos escolhidos são destruídos"),
    "tooltip.atomcraft.partition_void": ("Voids excess", "Destrói o excesso"),
    "tooltip.atomcraft.transfer_rate": ("Transfer rate: %s %s/t", "Taxa de transporte: %s %s/t"),
    "config.jade.plugin_atomcraft.transfer_rate": ("AtomCraft: transfer rate", "AtomCraft: taxa de transporte"),
    "tooltip.atomcraft.creative_energy": ("Infinite energy (creative mode, for testing)", "Energia infinita (modo criativo, para testes)"),
    "block.atomcraft.energy_matrix": ("Energy Matrix", "Matriz de Energia"),
    "block.atomcraft.matrix_casing": ("Matrix Casing", "Carcaça da Matriz"),
    "block.atomcraft.matrix_glass": ("Matrix Glass", "Vidro da Matriz"),
    "block.atomcraft.matrix_core": ("Matrix Core", "Núcleo da Matriz"),
    "block.atomcraft.matrix_port": ("Energy Matrix Interface", "Interface da Matriz de Energia"),
    "port_mode.atomcraft.both": ("Input/Output", "Entrada/Saída"),
    "port_mode.atomcraft.input": ("Input", "Entrada"),
    "port_mode.atomcraft.output": ("Output", "Saída"),
    "message.atomcraft.port_mode": ("Interface: %s", "Interface: %s"),
    "gui.atomcraft.stored": ("Stored", "Armazenado"),
    "gui.atomcraft.sides": ("Sides", "Lados"),
    "gui.atomcraft.sides_hint": ("Click: change", "Clique: muda"),
    "gui.atomcraft.sides_click": ("Left click: next · Right click: back", "Esquerdo: próximo · Direito: volta"),
    "gui.atomcraft.structure_ok": ("Structure OK", "Estrutura completa"),
    "gui.atomcraft.ports": ("Interfaces", "Interfaces"),
    "gui.atomcraft.port_hint_1": ("Sneak+click an", "Agachar+clique na"),
    "gui.atomcraft.port_hint_2": ("interface: mode", "interface: modo"),
    "side_mode.atomcraft.input": ("Input", "Entrada"),
    "side_mode.atomcraft.output": ("Output", "Saída"),
    "side_mode.atomcraft.both": ("Input and output", "Entrada e saída"),
    "side_mode.atomcraft.none": ("Off", "Desligado"),
    "cell_side.atomcraft.front": ("Front", "Frente"),
    "cell_side.atomcraft.back": ("Back", "Trás"),
    "cell_side.atomcraft.left": ("Left", "Esquerda"),
    "cell_side.atomcraft.right": ("Right", "Direita"),
    "cell_side.atomcraft.top": ("Top", "Topo"),
    "cell_side.atomcraft.bottom": ("Bottom", "Base"),
    "cell_side.atomcraft.front.short": ("F", "F"), "cell_side.atomcraft.back.short": ("B", "T"),
    "cell_side.atomcraft.left.short": ("L", "E"), "cell_side.atomcraft.right.short": ("R", "D"),
    "cell_side.atomcraft.top.short": ("U", "C"), "cell_side.atomcraft.bottom.short": ("D", "B"),
    "tooltip.atomcraft.stored_energy": ("Energy: %s / %s FE", "Energia: %s / %s FE"),
    "tooltip.atomcraft.energy_rate": ("Transfer: %s FE/t", "Transferência: %s FE/t"),
    "message.atomcraft.port_input": ("Matrix port: input", "Porta da Matriz: entrada"),
    "message.atomcraft.port_output": ("Matrix port: output", "Porta da Matriz: saída"),
    "atomcraft.configuration.energyCells": ("Energy Cells", "Células de Energia"),
    "block.atomcraft.quantum_replicator": ("Quantum Replicator", "Replicador Quântico"),
    "block.atomcraft.quantum_casing": ("Quantum Casing", "Carcaça Quântica"),
    "block.atomcraft.quantum_glass": ("Quantum Glass", "Vidro Quântico"),
    "block.atomcraft.quantum_core": ("Quantum Core", "Núcleo Quântico"),
    "replicator_tier.atomcraft.basic": ("Atomic", "Atômico"),
    "replicator_tier.atomcraft.advanced": ("Advanced", "Avançado"),
    "replicator_tier.atomcraft.quantum": ("Quantum", "Quântico"),
    "gui.atomcraft.complexity": ("Complexity", "Complexidade"),
    "gui.atomcraft.complexity_max": ("up to %s", "até %s"),
    "gui.atomcraft.complexity_elements": ("Elements:", "Elementos:"),
    "gui.atomcraft.complexity_unlimited": ("no limit", "sem limite"),
    "gui.atomcraft.exotics_yes": ("Exotics: yes", "Exóticos: sim"),
    "gui.atomcraft.exotics_no": ("Exotics: no", "Exóticos: não"),
    "gui.atomcraft.complexity_researched": ("Can make:", "Pode fazer:"),
    "gui.atomcraft.quantum_incomplete": ("Structure incomplete", "Estrutura incompleta"),
    "gui.atomcraft.quantum_hint": ("3×3×3 behind it", "3×3×3 atrás dele"),
    "message.atomcraft.too_complex": ("Too complex: %s elements (max %s here)", "Complexo demais: %s elementos (máx. %s aqui)"),
    "message.atomcraft.needs_exotics": ("Has exotic elements: needs a better replicator", "Tem elementos exóticos: precisa de um replicador melhor"),
    "status.atomcraft.too_complex": ("Too complex", "Complexo demais"),
    "atomcraft.configuration.advancedReplicator": ("Advanced Replicator", "Replicador Avançado"),
    "atomcraft.configuration.quantumReplicator": ("Quantum Replicator", "Replicador Quântico"),
    "atomcraft.configuration.maxElements": ("Max distinct elements", "Máximo de elementos diferentes"),
    "atomcraft.configuration.allowExotics": ("Allow exotic elements", "Permitir elementos exóticos"),
    "itemGroup.atomcraft.materials": ("AtomCraft: Materials", "AtomCraft: Materiais"),
    "gui.atomcraft.no_alloy_recipes": ("No recipes loaded", "Nenhuma receita carregada"),
    "gui.atomcraft.select_alloy": ("Pick what to forge", "Escolha o que forjar"),
    "block.atomcraft.analyzer": ("Analyzer", "Analisador"),
    "block.atomcraft.replicator": ("Atomic Replicator", "Replicador Atômico"),
    "block.atomcraft.drive": ("Element Drive", "Drive de Elementos"),
    "block.atomcraft.atomic_cable": ("Atomic Cable", "Cabo Atômico"),
    "block.atomcraft.terminal": ("Element Terminal", "Terminal de Elementos"),
    "block.atomcraft.combustion_generator": ("Combustion Generator", "Gerador de Combustão"),
    "block.atomcraft.carbon_generator": ("Carbon Generator", "Gerador de Carbono"),
    "block.atomcraft.fusion_reactor": ("Fusion Reactor", "Reator de Fusão"),
    "status.atomcraft.no_fuel": ("No fuel", "Sem combustível"),
    "status.atomcraft.disabled": ("Off", "Desligado"),
    "status.atomcraft.incomplete": ("Incomplete structure", "Estrutura incompleta"),
    "gui.atomcraft.partition": ("Partition", "Partição"),
    "gui.atomcraft.partition_limit": ("Limit", "Limite"),
    "gui.atomcraft.partition_limit_of": ("Limit of %s:", "Limite de %s:"),
    "gui.atomcraft.partition_none": ("No partition: accepts any element", "Sem partição: aceita qualquer elemento"),
    "gui.atomcraft.partition_count": ("%s elements allowed", "%s elementos permitidos"),
    "gui.atomcraft.partition_clear": ("Clear", "Limpar"),
    "gui.atomcraft.partition_click_add": ("Click to allow it in this disk", "Clique para permitir neste disco"),
    "gui.atomcraft.partition_click_edit": ("Click to edit its limit", "Clique para editar o limite"),
    "gui.atomcraft.partition_click_remove": ("Click again to remove it from the partition", "Clique de novo para tirar da partição"),
    "gui.atomcraft.partition_limit_hint": ("Maximum atoms of this element (empty = no limit)", "Máximo de átomos deste elemento (vazio = sem limite)"),
    "tooltip.atomcraft.partition": ("Partition: %s", "Partição: %s"),
    "tooltip.atomcraft.partition_hint": ("Right-click to edit the partition", "Botão direito para editar a partição"),
    "block.atomcraft.reactor_casing": ("Reactor Casing", "Carcaça do Reator"),
    "block.atomcraft.reactor_glass": ("Containment Glass", "Vidro de Contenção"),
    "block.atomcraft.magnetic_coil": ("Magnetic Coil", "Bobina Magnética"),
    "block.atomcraft.central_solenoid": ("Central Solenoid", "Solenoide Central"),
    "block.atomcraft.reactor_port": ("Reactor Port", "Porta do Reator"),
    "gui.atomcraft.part_air": ("Empty space (plasma channel)", "Espaço vazio (canal de plasma)"),
    "gui.atomcraft.structure_missing": ("Missing %s blocks", "Faltam %s blocos"),
    "gui.atomcraft.structure_more": ("+%s other types", "+%s outros tipos"),
    "gui.atomcraft.show_structure": ("Show structure", "Mostrar estrutura"),
    "gui.atomcraft.hide_structure": ("Hide preview", "Ocultar prévia"),
    "gui.atomcraft.modules": ("Modules", "Módulos"),
    "gui.atomcraft.modules_hint": ("Only the highest tier of each type counts", "Só o maior nível de cada tipo vale"),
    "tooltip.atomcraft.module_hint": ("Install in the Fusion Reactor (Modules tab)", "Instale no Reator de Fusão (aba Módulos)"),
    "module.atomcraft.containment.short": ("Containment", "Confinamento"),
    "module.atomcraft.injector.short": ("Injector", "Injetor"),
    "module.atomcraft.recycler.short": ("Recycler", "Reciclador"),
    "module.atomcraft.ignition.short": ("Ignition", "Ignição"),
    "module.atomcraft.containment.desc": ("Energy per fusion: %s", "Energia por fusão: %s"),
    "module.atomcraft.injector.desc": ("Fusion cycle: %s (base 10t)", "Ciclo de fusão: %s (padrão 10t)"),
    "module.atomcraft.recycler.desc": ("Returns 1 H per fusion: %s chance", "Devolve 1 H por fusão: %s de chance"),
    "module.atomcraft.ignition.desc": ("Plasma warm-up: %s (base 5min)", "Aquecimento do plasma: %s (padrão 5min)"),
    "block.atomcraft.synthesizer": ("Synthesizer", "Sintetizador"),
    "item.atomcraft.speed_upgrade": ("Speed Upgrade Chip", "Chip de Velocidade"),
    "item.atomcraft.cryo_upgrade": ("Cryogenic Upgrade Chip", "Chip de Criogenia"),
    "upgrade.atomcraft.cryo": ("Cryogenics", "Criogenia"),
    "upgrade.atomcraft.cryo.desc": ("+50% speed per chip with no extra energy cost; uses helium from the network while working (1 per chip every 10 s)",
        "+50% de velocidade por chip sem custo extra de energia; gasta hélio da rede enquanto trabalha (1 por chip a cada 10 s)"),
    "gui.atomcraft.upgrade_cryo": ("Cryogenics: %s", "Criogenia: %s"),
    "item.atomcraft.efficiency_upgrade": ("Efficiency Upgrade Chip", "Chip de Eficiência"),
    "item.atomcraft.speed_upgrade_schematic": ("Schematic: Speed Chip", "Schematic: Chip de Velocidade"),
    "item.atomcraft.efficiency_upgrade_schematic": ("Schematic: Efficiency Chip", "Schematic: Chip de Eficiência"),
    "upgrade.atomcraft.speed": ("Speed", "Velocidade"),
    "upgrade.atomcraft.efficiency": ("Efficiency", "Eficiência"),
    "upgrade.atomcraft.speed.desc": ("Machines work faster (using more energy); generators burn faster", "Máquinas trabalham mais rápido (gastando mais energia); geradores queimam mais rápido"),
    "upgrade.atomcraft.efficiency.desc": ("Machines use less energy; generators yield more energy per fuel", "Máquinas gastam menos energia; geradores rendem mais energia por combustível"),
    "tooltip.atomcraft.upgrade_max": ("Up to %s of each type per machine", "Até %s de cada tipo por máquina"),
    "tooltip.atomcraft.schematic": ("Lost technology: %s", "Tecnologia perdida: %s"),
    "tooltip.atomcraft.schematic_hint": ("Place it in a Synthesizer's library", "Coloque na biblioteca de um Sintetizador"),
    "message.atomcraft.element_discovered": ("Element discovered: %s (%s)!", "Elemento descoberto: %s (%s)!"),
    "gui.atomcraft.unknown_element": ("Unknown element", "Elemento desconhecido"),
    "gui.atomcraft.unknown_hint": ("Analyze an item that contains it to discover it", "Analise um item que o contenha para descobri-lo"),
    "gui.atomcraft.owner": ("Owner", "Dono"),
    "gui.atomcraft.access_public": ("Access: public", "Acesso: público"),
    "gui.atomcraft.info": ("Information", "Informações"),
    "gui.atomcraft.upgrades": ("Upgrades", "Upgrades"),
    "gui.atomcraft.upgrades_hint": ("Install upgrade chips", "Instale chips de upgrade"),
    "gui.atomcraft.upgrade_speed": ("Speed: %s", "Velocidade: %s"),
    "gui.atomcraft.upgrade_efficiency": ("Efficiency: %s", "Eficiência: %s"),
    "gui.atomcraft.power_on": ("On", "Ligado"),
    "gui.atomcraft.power_off": ("Off", "Desligado"),
    "gui.atomcraft.power_hint": ("Click to turn on/off", "Clique para ligar/desligar"),
    "gui.atomcraft.insert_schematics_1": ("Insert", "Insira"),
    "gui.atomcraft.insert_schematics_2": ("schematics", "schematics"),
    "gui.atomcraft.output": ("Output", "Saída"),
    "gui.atomcraft.click_to_select": ("Click to synthesize", "Clique para sintetizar"),
    "gui.atomcraft.click_to_stop": ("Click to stop", "Clique para parar"),
    "gui.atomcraft.cost_amount": ("%s needed · %s in network", "%s necessários · %s na rede"),
    "gui.atomcraft.fuel": ("Carbon fuel", "Combustível de carbono"),
    "gui.atomcraft.fuel_value": ("Value: %s", "Valor: %s"),
    "gui.atomcraft.generating": ("%s FE/t", "%s FE/t"),
    "gui.atomcraft.burn": ("Burning: %s%%", "Queimando: %s%%"),
    "gui.atomcraft.heat": ("Plasma: %s%%", "Plasma: %s%%"),
    "gui.atomcraft.heat_hint": ("Output grows as the plasma heats up", "A geração cresce conforme o plasma aquece"),
    "gui.atomcraft.helium_produced": ("He produced: %s", "He produzido: %s"),
    "gui.atomcraft.exotic": ("Exotic", "Exóticos"),
    "gui.atomcraft.element_kinds": ("%s elements stored", "%s elementos guardados"),
    "gui.atomcraft.atomic_number": ("Z = %s · %s u", "Z = %s · %s u"),
    "gui.atomcraft.element_amount": ("%s atoms (%s%%)", "%s átomos (%s%%)"),
    "tooltip.atomcraft.fuel_value": ("Fuel: %s FE", "Combustível: %s FE"),
    "atomcraft.configuration.generators": ("Generators", "Geradores"),
    "item.atomcraft.element_disk_16k": ("16K Element Disk", "Disco de Elementos 16K"),
    "item.atomcraft.element_disk_64k": ("64K Element Disk", "Disco de Elementos 64K"),
    "item.atomcraft.element_disk_256k": ("256K Element Disk", "Disco de Elementos 256K"),
    "item.atomcraft.element_disk_1m": ("1M Element Disk", "Disco de Elementos 1M"),
    "itemGroup.atomcraft": ("AtomCraft", "AtomCraft"),
    "rarity.atomcraft.common": ("Common", "Comum"), "rarity.atomcraft.uncommon": ("Uncommon", "Incomum"),
    "rarity.atomcraft.rare": ("Rare", "Raro"), "rarity.atomcraft.epic": ("Epic", "Épico"),
    "rarity.atomcraft.legendary": ("Legendary", "Lendário"),
    "status.atomcraft.idle": ("Idle", "Parado"), "status.atomcraft.working": ("Working", "Trabalhando"),
    "status.atomcraft.no_storage": ("No storage", "Sem armazenamento"),
    "status.atomcraft.storage_full": ("Storage full", "Armazenamento cheio"),
    "status.atomcraft.no_owner": ("No owner", "Sem dono"),
    "status.atomcraft.no_energy": ("Not enough energy", "Energia insuficiente"),
    "status.atomcraft.no_elements": ("Not enough elements", "Elementos insuficientes"),
    "status.atomcraft.output_full": ("Output full", "Saída cheia"),
    "status.atomcraft.not_researched": ("Not researched", "Não pesquisado"),
    "status.atomcraft.nothing_to_research": ("Nothing to research", "Nada para pesquisar"),
    "gui.atomcraft.storage": ("%s / %s atoms", "%s / %s átomos"),
    "gui.atomcraft.no_storage": ("No storage", "Sem armazenamento"),
    "gui.atomcraft.empty": ("Empty", "Vazio"),
    "gui.atomcraft.researched_total": ("%s researched", "%s pesquisados"),
    "gui.atomcraft.search": ("Search...", "Buscar..."),
    "gui.atomcraft.quantity": ("Quantity", "Quantidade"),
    "gui.atomcraft.replicate": ("Replicate", "Replicar"),
    "gui.atomcraft.cancel": ("Cancel", "Cancelar"),
    "gui.atomcraft.energy_cost": ("Energy: %s FE", "Energia: %s FE"),
    "gui.atomcraft.time": ("Time: %s", "Tempo: %s"),
    "gui.atomcraft.available": ("Available: %s", "Disponível: %s"),
    "gui.atomcraft.select_item": ("Pick an item", "Escolha um item"),
    "gui.atomcraft.library_empty": ("Nothing researched", "Nada pesquisado"),
    "gui.atomcraft.storage_label": ("Storage", "Armazenamento"),
    "gui.atomcraft.atoms": ("%s atoms", "%s átomos"),
    "gui.atomcraft.in_network": ("In network: %s", "Na rede: %s"),
    "gui.atomcraft.insert_items": ("Insert items", "Insira itens"),
    "atomcraft.configuration.fePerAtomicMass.tooltip": ("FE per unit of atomic mass", "FE por unidade de massa atômica"),
    "gui.atomcraft.energy": ("%s / %s FE", "%s / %s FE"),
    "tooltip.atomcraft.disk_usage": ("%s / %s atoms", "%s / %s átomos"),
    "tooltip.atomcraft.researched": ("Researched", "Pesquisado"),
    "tooltip.atomcraft.research_progress": ("Research: %s/%s", "Pesquisa: %s/%s"),
    "message.atomcraft.research_complete": ("Research complete: %s", "Pesquisa concluída: %s"),
    "message.atomcraft.not_researched": ("%s has not been researched yet", "%s ainda não foi pesquisado"),
    "message.atomcraft.no_value": ("%s has no atomic value", "%s não tem valor atômico"),
    "message.atomcraft.value": ("%s = %s · %s · %s FE · %ss · research: %s", "%s = %s · %s · %s FE · %ss · pesquisa: %s"),
    "message.atomcraft.research_all": ("%s items researched", "%s itens pesquisados"),
    "atomcraft.configuration.title": ("AtomCraft", "AtomCraft"),
    "atomcraft.configuration.replicator": ("Replicator", "Replicador"),
    "atomcraft.configuration.atomizer": ("Atomizer", "Atomizador"),
    "atomcraft.configuration.analyzer": ("Analyzer", "Analisador"),
    "atomcraft.configuration.fePerAtomicMass": ("FE per atomic mass", "FE por massa atômica"),
    "atomcraft.configuration.timeMultiplier": ("Time multiplier", "Multiplicador de tempo"),
    "atomcraft.configuration.energyCapacity": ("Energy capacity", "Capacidade de energia"),
    "atomcraft.configuration.maxEnergyInput": ("Max energy input", "Entrada máxima de energia"),
    "atomcraft.configuration.ticksPerItem": ("Ticks per item", "Ticks por item"),
}
common.update(MAT_LANG)
en = {k: v[0] for k, v in common.items()}
pt = {k: v[1] for k, v in common.items()}
for key, e, p in ELEMENTS:
    en[f"element.atomcraft.{key}"] = e
    pt[f"element.atomcraft.{key}"] = p
for mtype, (e, p) in MODULE_NAMES.items():
    for tier, roman in ((1, "I"), (2, "II"), (3, "III")):
        en[f"item.atomcraft.{mtype}_module_{tier}"] = f"{e} Module {roman}"
        pt[f"item.atomcraft.{mtype}_module_{tier}"] = f"Módulo de {p} {roman}"
        en[f"item.atomcraft.{mtype}_module_{tier}_schematic"] = f"Schematic: {e} {roman}"
        pt[f"item.atomcraft.{mtype}_module_{tier}_schematic"] = f"Schematic: {p} {roman}"
w("assets/atomcraft/lang/en_us.json", en)
w("assets/atomcraft/lang/pt_br.json", pt)

# ---------- Texturas 16x16 ----------
def save(img, path):
    if preserved("assets/atomcraft/textures/" + path):
        return
    p = os.path.join(R, "assets/atomcraft/textures", path)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    img.save(p)

def frame():
    img = Image.new("RGBA", (16, 16), (78, 82, 92, 255)); d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 15, 15], outline=(42, 44, 50, 255)); d.rectangle([1, 1, 14, 14], outline=(118, 124, 136, 255))
    return img, d

def atom(d, c, cx=7.5, cy=7.5):
    d.ellipse([cx - 4.5, cy - 1.5, cx + 4.5, cy + 1.5], outline=c); d.ellipse([cx - 1.5, cy - 4.5, cx + 1.5, cy + 4.5], outline=c)
    d.point((int(cx), int(cy)), fill=(255, 255, 255, 255)); d.point((int(cx) + 1, int(cy) + 1), fill=(255, 255, 255, 255))

COLORS = {"atomizer": (80, 220, 255, 255), "analyzer": (190, 110, 240, 255), "replicator": (255, 170, 60, 255), "drive": (90, 220, 120, 255),
    "terminal": (39, 201, 181, 255), "synthesizer": (120, 230, 140, 255), "combustion_generator": (255, 120, 30, 255), "carbon_generator": (226, 50, 50, 255), "fusion_reactor": (255, 90, 190, 255), "alloy_forge": (255, 140, 40, 255), "advanced_replicator": (190, 110, 255, 255), "wireless_transmitter": (80, 220, 255, 255), "chunk_loader": (255, 192, 64, 255), "pump": (70, 140, 255, 255), "fishing_machine": (80, 200, 230, 255), "brewing_machine": (200, 90, 230, 255), "organic_reconstructor": (90, 220, 120, 255), "teleporter": (150, 110, 255, 255), "electric_anvil": (255, 200, 60, 255)}
img, d = frame(); d.line([4, 5, 11, 5], fill=(60, 63, 70, 255)); d.line([4, 10, 11, 10], fill=(60, 63, 70, 255)); save(img, "block/machine_side.png")
for name, c in COLORS.items():
    if name not in GENERATORS:  # os geradores usam generator_top.png / generator_side.png
        img, d = frame(); d.rectangle([4, 4, 11, 11], fill=c); d.rectangle([6, 6, 9, 9], fill=(26, 28, 34, 255)); save(img, f"block/{name}_top.png")
    img, d = frame(); d.rectangle([2, 2, 13, 13], fill=(24, 26, 32, 255))
    if name == "drive":
        for row in range(4):
            d.rectangle([3, 3 + row * 3, 12, 4 + row * 3], fill=(60, 64, 72, 255)); d.point((11, 3 + row * 3), fill=c)
    elif name == "terminal":
        d.rectangle([3, 4, 12, 11], fill=(11, 34, 36, 255), outline=c)
        for (px, py) in ((4, 5), (11, 5), (4, 7), (6, 7), (9, 7), (11, 7), (4, 9), (6, 9), (8, 9), (10, 9)):
            d.point((px, py), fill=c)
    elif name == "combustion_generator":
        d.rectangle([4, 9, 11, 12], fill=(40, 30, 26, 255))
        d.polygon([(5, 11), (7, 5), (8, 8), (9, 4), (10, 11)], fill=c); d.polygon([(6, 11), (8, 8), (9, 11)], fill=(255, 220, 90, 255))
    elif name == "carbon_generator":
        d.ellipse([3, 3, 12, 12], fill=(30, 30, 34, 255), outline=c)
        d.text((5, 3), "C", fill=c)
    elif name == "fusion_reactor":
        d.ellipse([2, 2, 13, 13], outline=c); d.ellipse([4, 4, 11, 11], outline=(255, 170, 230, 255))
        d.rectangle([6, 6, 9, 9], fill=(255, 240, 250, 255)); d.point((7, 7), fill=(255, 255, 255, 255))
    elif name == "synthesizer":
        d.rectangle([4, 4, 11, 11], fill=(20, 40, 28, 255), outline=c)
        d.line([4, 7, 2, 7], fill=(201, 166, 70, 255)); d.line([11, 7, 13, 7], fill=(201, 166, 70, 255))
        d.line([7, 4, 7, 2], fill=(201, 166, 70, 255)); d.line([7, 11, 7, 13], fill=(201, 166, 70, 255))
        d.rectangle([6, 6, 9, 9], fill=c)
    elif name == "wireless_transmitter":
        # Antena com ondas
        d.line([8, 5, 8, 12], fill=c); d.rectangle([6, 12, 10, 13], fill=c)
        d.arc([3, 2, 13, 12], 200, 340, fill=c); d.arc([5, 4, 11, 10], 200, 340, fill=c)
    elif name == "chunk_loader":
        # Grade 3×3 de chunks com a do meio acesa
        for gx in range(3):
            for gy in range(3):
                x0, y0 = 3 + gx * 4, 3 + gy * 4
                d.rectangle([x0, y0, x0 + 2, y0 + 2], fill=c if (gx, gy) == (1, 1) else (40, 70, 80, 255))
    elif name == "electric_anvil":
        # Bigorna com um raio (provisório)
        d.rectangle([3, 5, 12, 7], fill=(150, 156, 168, 255)); d.rectangle([6, 8, 9, 10], fill=(120, 126, 138, 255))
        d.rectangle([4, 11, 11, 12], fill=(150, 156, 168, 255)); d.polygon([(9, 1), (6, 4), (8, 4), (7, 6), (10, 3), (8, 3)], fill=c)
    elif name == "teleporter":
        # Portal quântico: anel roxo com núcleo ciano (provisório)
        d.ellipse([3, 3, 12, 12], outline=c); d.ellipse([5, 5, 10, 10], outline=(110, 80, 200, 255))
        d.rectangle([7, 7, 8, 8], fill=(140, 255, 240, 255))
    elif name == "pump":
        # Gota de fluido sobre um cano
        d.polygon([(7, 3), (10, 8), (9, 10), (6, 10), (5, 8)], fill=c); d.point((6, 7), fill=(200, 230, 255, 255))
        d.rectangle([3, 11, 12, 12], fill=(90, 96, 108, 255))
    elif name == "organic_reconstructor":
        # Silhueta de criatura numa cápsula (provisório)
        d.rectangle([3, 2, 12, 14], outline=(200, 210, 220, 255)); d.ellipse([6, 4, 9, 7], fill=c)
        d.rectangle([6, 8, 9, 11], fill=c); d.line([5, 9, 5, 10], fill=c); d.line([10, 9, 10, 10], fill=c); d.line([6, 12, 6, 13], fill=c); d.line([9, 12, 9, 13], fill=c)
    elif name == "brewing_machine":
        # Frasco de poção (provisório)
        d.rectangle([7, 2, 8, 5], fill=(200, 210, 220, 255)); d.ellipse([3, 5, 12, 14], outline=(200, 210, 220, 255))
        d.ellipse([4, 8, 11, 13], fill=c)
    elif name == "fishing_machine":
        # Anzol com linha e ondas embaixo (provisório)
        d.line([7, 2, 7, 9], fill=(200, 210, 220, 255)); d.arc([5, 7, 11, 13], 0, 180, fill=c); d.point((11, 9), fill=c)
        d.line([2, 14, 4, 13], fill=c); d.line([4, 13, 6, 14], fill=c); d.line([9, 14, 11, 13], fill=c); d.line([11, 13, 13, 14], fill=c)
    elif name == "alloy_forge":
        # Cadinho com metal derretido
        d.polygon([(4, 5), (11, 5), (10, 12), (5, 12)], fill=(60, 62, 70, 255), outline=(120, 124, 136, 255))
        d.rectangle([5, 6, 10, 8], fill=c); d.line([6, 7, 9, 7], fill=(255, 220, 120, 255))
    elif name == "analyzer":
        d.ellipse([4, 4, 11, 11], outline=c); d.line([6, 7, 9, 7], fill=c); d.line([7, 6, 7, 9], fill=c)
    else:
        atom(d, c)
    save(img, f"block/{name}_front.png")
img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
d.rectangle([0, 0, 15, 15], fill=(70, 74, 84, 255)); d.rectangle([5, 5, 10, 10], fill=(80, 220, 255, 255))
d.rectangle([6, 6, 9, 9], fill=(40, 140, 180, 255)); save(img, "block/atomic_cable.png")
DISK_TEX = os.path.join(R, "assets/atomcraft/textures/item/disk.png")
for name, c in DISKS.items():
    if DISK_MODEL and os.path.exists(DISK_TEX):
        # Variante por nível: troca a cor da etiqueta verde da textura base do disco.
        base = Image.open(DISK_TEX).convert("RGBA")
        px = base.load()
        for y in range(base.height):
            for x in range(base.width):
                r, g, b, a = px[x, y]
                if a and (r, g, b) == (90, 200, 120):
                    px[x, y] = c + (a,)
        save(base, f"item/{name.replace('element_', '')}.png")
        continue
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
    d.rectangle([3, 2, 12, 13], fill=(60, 64, 72, 255), outline=(30, 32, 38, 255))
    d.rectangle([5, 4, 10, 8], fill=c + (255,)); d.rectangle([5, 10, 10, 11], fill=(150, 156, 168, 255))
    save(img, f"item/{name}.png")
# Chips: placa verde com pinos dourados e um símbolo
def chip(symbol_color, draw_symbol, path):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
    for x in range(4, 12, 2):
        d.line([x, 1, x, 2], fill=(220, 180, 70, 255)); d.line([x, 13, x, 14], fill=(220, 180, 70, 255))
    d.rectangle([2, 3, 13, 12], fill=(32, 96, 58, 255), outline=(14, 46, 28, 255))
    d.line([3, 4, 12, 4], fill=(60, 140, 90, 255))
    draw_symbol(d, symbol_color)
    save(img, path)
chip((255, 200, 60, 255), lambda d, c: (d.polygon([(5, 6), (8, 6), (8, 5), (11, 8), (8, 11), (8, 10), (5, 10)], fill=c)), "item/speed_upgrade.png")
chip((120, 230, 255, 255), lambda d, c: (d.polygon([(9, 5), (5, 9), (8, 9), (6, 12), (11, 7), (8, 7)], fill=c)), "item/efficiency_upgrade.png")
def schematic(c, path):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
    d.rectangle([2, 2, 13, 13], fill=(34, 78, 150, 255), outline=(18, 40, 86, 255))
    for y in (5, 8, 11):
        d.line([4, y, 11, y], fill=(150, 190, 240, 255))
    d.rectangle([9, 4, 12, 7], fill=c); d.point((3, 3), fill=(220, 236, 255, 255))
    save(img, path)
schematic((255, 200, 60, 255), "item/speed_upgrade_schematic.png")
schematic((120, 230, 255, 255), "item/efficiency_upgrade_schematic.png")
# Chip de simulação (provisório): coração "digital"
chip((240, 90, 200, 255), lambda d, c: (d.polygon([(8, 12), (4, 8), (4, 6), (6, 5), (8, 7), (10, 5), (12, 6), (12, 8)], fill=c)), "item/simulation_upgrade.png")
schematic((240, 90, 200, 255), "item/simulation_upgrade_schematic.png")
# Chip de Criogenia (provisório): floco de neve azul-gelo
def snowflake(d, c):
    d.line([(8, 4), (8, 12)], fill=c); d.line([(4, 8), (12, 8)], fill=c); d.line([(5, 5), (11, 11)], fill=c); d.line([(11, 5), (5, 11)], fill=c)
    d.point((8, 8), fill=(255, 255, 255, 255))
chip((170, 240, 255, 255), snowflake, "item/cryo_upgrade.png")
# Fio Supercondutor (provisório): bobina de cobre com brilho azul-gelo
_img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); _d = ImageDraw.Draw(_img)
for k in range(5):
    _d.ellipse([3 + k, 4, 7 + k, 12], outline=(201, 123, 58, 255))
_d.ellipse([5, 6, 10, 10], outline=(150, 235, 255, 255))
_d.line([(1, 8), (3, 8)], fill=(170, 240, 255, 255)); _d.line([(12, 8), (14, 8)], fill=(170, 240, 255, 255))
save(_img, "item/superconducting_wire.png")
# Conduíte Supercondutor: a textura do Conduíte Supremo (arte do usuário) tingida de azul-gelo
_src = os.path.join(R, "assets/atomcraft/textures/block/ultimate_energy_pipe.png")
if os.path.exists(_src):
    _base = Image.open(_src).convert("RGBA")
    _px = _base.load()
    for _x in range(_base.width):
        for _y in range(_base.height):
            r, g, b, a = _px[_x, _y]
            lum = (r * 3 + g * 6 + b) // 10
            _px[_x, _y] = (min(255, lum * 6 // 10 + 40), min(255, lum * 9 // 10 + 50), min(255, lum + 70), a)
    save(_base, "block/superconducting_energy_pipe.png")
# Scanner Biológico (provisório): aparelho com tela verde
_img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); _d = ImageDraw.Draw(_img)
_d.rectangle([4, 2, 11, 14], fill=(70, 78, 92, 255), outline=(30, 34, 42, 255)); _d.rectangle([5, 3, 10, 8], fill=(40, 170, 90, 255))
_d.line([5, 6, 6, 6, 7, 4, 8, 7, 9, 5, 10, 5], fill=(190, 255, 200, 255)); _d.rectangle([6, 10, 9, 12], fill=(220, 90, 90, 255))
_d.line([11, 3, 13, 1], fill=(160, 170, 180, 255))
save(_img, "item/bio_scanner.png")
# Interface ME Atômica (provisória): painel escuro com moldura de fluix e um átomo no meio
for _face in ("side", "top"):
    _img = Image.new("RGBA", (16, 16), (52, 56, 66, 255)); _d = ImageDraw.Draw(_img)
    _d.rectangle([0, 0, 15, 15], outline=(30, 32, 40, 255)); _d.rectangle([2, 2, 13, 13], fill=(26, 22, 44, 255), outline=(150, 100, 230, 255))
    _d.ellipse([5, 5, 10, 10], outline=(90, 220, 255, 255)); _d.point((7, 7), fill=(255, 255, 255, 255)); _d.point((8, 8), fill=(255, 255, 255, 255))
    if _face == "side": _d.line([2, 8, 4, 8], fill=(150, 100, 230, 255)); _d.line([11, 8, 13, 8], fill=(150, 100, 230, 255))
    save(_img, f"block/me_atomic_interface_{_face}.png")
# Peças do Reator de Fusão
def casing_tile():
    img = Image.new("RGBA", (16, 16), (64, 74, 88, 255)); d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 15, 15], outline=(30, 34, 42, 255)); d.rectangle([1, 1, 14, 14], outline=(104, 118, 136, 255))
    d.line([2, 8, 13, 8], fill=(50, 58, 70, 255)); d.line([8, 2, 8, 13], fill=(50, 58, 70, 255))
    for (px, py) in ((3, 3), (12, 3), (3, 12), (12, 12)):
        d.point((px, py), fill=(150, 165, 185, 255))
    return img, d
img, d = casing_tile(); save(img, "block/reactor_casing.png")
casing_img = img.copy()
img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
d.rectangle([0, 0, 15, 15], outline=(30, 34, 42, 255)); d.rectangle([1, 1, 14, 14], outline=(104, 118, 136, 255))
d.line([3, 12, 6, 9], fill=(170, 235, 255, 200)); d.line([10, 5, 12, 3], fill=(170, 235, 255, 200))
save(img, "block/reactor_glass.png"); glass_img = img.copy()
img, d = casing_tile()
for y in range(3, 13, 2):
    d.line([2, y, 13, y], fill=(200, 110, 50, 255)); d.line([2, y + 1, 13, y + 1], fill=(150, 75, 35, 255))
save(img, "block/magnetic_coil.png"); coil_img = img.copy()
img, d = casing_tile(); d.rectangle([4, 1, 11, 14], fill=(60, 30, 90, 255))
for y in (3, 6, 9, 12):
    d.line([4, y, 11, y], fill=(190, 120, 255, 255))
save(img, "block/central_solenoid.png"); solenoid_img = img.copy()
img, d = casing_tile(); d.rectangle([4, 4, 11, 11], fill=(20, 24, 30, 255), outline=(92, 224, 122, 255))
d.rectangle([6, 6, 9, 9], fill=(80, 220, 255, 255)); save(img, "block/reactor_port.png")

# Textura do modelo grande (64×64): ladrilhos de 16×16 + máscara de brilho do plasma
big = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
big.paste(casing_img, (0, 0)); big.paste(coil_img, (16, 0)); big.paste(solenoid_img, (32, 0)); big.paste(glass_img, (16, 16))
ctrl, d = casing_tile(); d.ellipse([2, 2, 13, 13], fill=(24, 20, 34, 255), outline=(255, 90, 190, 255))
d.ellipse([5, 5, 10, 10], fill=(255, 200, 240, 255)); big.paste(ctrl, (48, 0))
pl = Image.new("RGBA", (16, 16), (255, 120, 220, 255)); d = ImageDraw.Draw(pl)
d.rectangle([3, 3, 12, 12], fill=(255, 190, 245, 255)); d.rectangle([6, 6, 9, 9], fill=(255, 255, 255, 255))
big.paste(pl, (32, 16))
if not preserved("assets/atomcraft/textures/block/fusion_reactor_formed.png"):
    p = os.path.join(R, "assets/atomcraft/textures/block/fusion_reactor_formed.png"); os.makedirs(os.path.dirname(p), exist_ok=True); big.save(p)
glow = Image.new("RGBA", (64, 64), (0, 0, 0, 0)); glow.paste(pl, (32, 16))
gd = ImageDraw.Draw(glow); gd.ellipse([53, 5, 58, 10], fill=(255, 200, 240, 255))
if not preserved("assets/atomcraft/textures/block/fusion_reactor_formed_glowmask.png"):
    glow.save(os.path.join(R, "assets/atomcraft/textures/block/fusion_reactor_formed_glowmask.png"))

# Módulos: placa escura com núcleo colorido e pontos do nível; schematics com a mesma cor
TIER_EDGE = {1: (170, 178, 190, 255), 2: (230, 190, 70, 255), 3: (190, 120, 255, 255)}
for mtype, c in MODULE_TYPES.items():
    for tier in (1, 2, 3):
        img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
        d.polygon([(4, 1), (11, 1), (14, 4), (14, 11), (11, 14), (4, 14), (1, 11), (1, 4)], fill=(36, 40, 50, 255), outline=TIER_EDGE[tier])
        d.ellipse([4, 3, 11, 10], fill=c + (255,), outline=(20, 22, 28, 255)); d.point((6, 5), fill=(255, 255, 255, 255))
        for i in range(tier):
            d.rectangle([5 + i * 2, 12, 5 + i * 2, 12], fill=TIER_EDGE[tier])
        save(img, f"item/{mtype}_module_{tier}.png")
        img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
        d.rectangle([2, 2, 13, 13], fill=(34, 78, 150, 255), outline=(18, 40, 86, 255))
        for y in (5, 8):
            d.line([4, y, 9, y], fill=(150, 190, 240, 255))
        d.ellipse([9, 3, 12, 6], fill=c + (255,))
        for i in range(tier):
            d.rectangle([4 + i * 3, 11, 5 + i * 3, 12], fill=TIER_EDGE[tier])
        save(img, f"item/{mtype}_module_{tier}_schematic.png")

# Materiais: lingotes, chapas, minério bruto, blocos e minérios (provisórios; troque à vontade, o gerador não sobrescreve)
import random
def shade(c, f):
    return tuple(max(0, min(255, int(v * f))) for v in c[:3]) + (255,)
def ingot_tex(c):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
    d.polygon([(2, 10), (5, 6), (14, 6), (11, 10)], fill=shade(c, 1.15))
    d.polygon([(2, 10), (11, 10), (11, 13), (2, 13)], fill=shade(c, 0.85))
    d.polygon([(11, 10), (14, 6), (14, 9), (11, 13)], fill=shade(c, 0.65))
    d.line([(5, 7), (12, 7)], fill=shade(c, 1.4))
    return img
def plate_tex(c):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
    d.rectangle([2, 3, 13, 12], fill=shade(c, 1.0), outline=shade(c, 0.6))
    d.line([(3, 4), (12, 4)], fill=shade(c, 1.35)); d.line([(3, 4), (3, 11)], fill=shade(c, 1.2))
    for x, y in ((4, 10), (11, 10)):
        d.point((x, y), fill=shade(c, 0.7))
    return img
def raw_tex(c, seed):
    rnd = random.Random(seed); img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
    d.ellipse([3, 5, 12, 13], fill=shade(c, 0.8)); d.ellipse([5, 3, 13, 10], fill=shade(c, 1.0))
    for _ in range(10):
        x, y = rnd.randint(5, 12), rnd.randint(4, 11)
        d.point((x, y), fill=shade(c, rnd.choice((0.65, 1.25, 1.4))))
    return img
def block_tex(c):
    img = Image.new("RGBA", (16, 16), shade(c, 0.95)); d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 15, 15], outline=shade(c, 0.6)); d.line([(1, 1), (14, 1)], fill=shade(c, 1.3)); d.line([(1, 1), (1, 14)], fill=shade(c, 1.15))
    d.line([(1, 14), (14, 14)], fill=shade(c, 0.75)); d.line([(14, 1), (14, 14)], fill=shade(c, 0.75))
    d.rectangle([4, 4, 11, 11], outline=shade(c, 0.82))
    for x, y in ((3, 3), (12, 3), (3, 12), (12, 12)):
        d.point((x, y), fill=shade(c, 0.6))
    return img
def ore_tex(c, seed, deep):
    rnd = random.Random(seed); base = (70, 70, 78) if deep else (125, 125, 125)
    img = Image.new("RGBA", (16, 16), base + (255,)); d = ImageDraw.Draw(img)
    for _ in range(70):
        f = rnd.choice((0.8, 0.9, 1.1, 1.2)); d.point((rnd.randint(0, 15), rnd.randint(0, 15)), fill=shade(base, f))
    for _ in range(5):
        x, y = rnd.randint(1, 13), rnd.randint(1, 13)
        d.rectangle([x, y, x + 1, y + 1], fill=c + (255,)); d.point((x + 1, y + 1), fill=shade(c, 0.7)); d.point((x, y), fill=shade(c, 1.3))
    return img
for mid, en_name, pt_name, color, formula, rarity, tier in MATERIALS:
    save(ingot_tex(color), f"item/{mid}_ingot.png")
    save(plate_tex(color), f"item/{mid}_plate.png")
    save(block_tex(color), f"block/{mid}_block.png")
for i, (oid, en_name, pt_name, color, *_rest) in enumerate(ORE_TYPES):
    save(raw_tex(color, i), f"item/raw_{oid}.png")
    save(ore_tex(color, i, False), f"block/{oid}_ore.png")
    save(ore_tex(color, i + 50, True), f"block/deepslate_{oid}_ore.png")
img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
for k in range(5):
    d.ellipse([3 + k, 4, 7 + k, 12], outline=(201, 123, 58, 255))
d.line([(1, 8), (3, 8)], fill=(201, 123, 58, 255)); d.line([(12, 8), (14, 8)], fill=(201, 123, 58, 255)); save(img, "item/copper_wire.png")
img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
d.ellipse([2, 2, 13, 13], fill=(70, 78, 110, 255), outline=(40, 44, 64, 255))
for x in range(4, 12, 2):
    for y in range(4, 12, 2):
        d.point((x, y), fill=(150, 170, 230, 255))
save(img, "item/silicon_wafer.png")
img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
d.rectangle([1, 3, 14, 12], fill=(30, 110, 60, 255), outline=(14, 56, 30, 255))
d.rectangle([6, 6, 9, 9], fill=(40, 40, 46, 255)); d.line([(2, 5), (5, 5), (5, 7)], fill=(220, 180, 70, 255))
d.line([(10, 8), (13, 8)], fill=(220, 180, 70, 255)); d.line([(7, 10), (7, 11), (12, 11)], fill=(220, 180, 70, 255))
save(img, "item/circuit_board.png")
# Lente Atômica: lente de ametista lapidada num aro de metal, com o brilho ciano do mod
img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
d.ellipse([2, 2, 13, 13], fill=(150, 160, 176, 255), outline=(70, 76, 90, 255))
d.ellipse([4, 4, 11, 11], fill=(150, 96, 214, 255), outline=(98, 58, 150, 255))
d.polygon([(5, 7), (7, 5), (8, 5), (6, 7)], fill=(214, 180, 255, 255)); d.point((9, 9), fill=(200, 150, 255, 255))
d.ellipse([6, 6, 9, 9], outline=(90, 230, 220, 255))
save(img, "item/atomic_lens.png")
# Módulos da Bigorna Elétrica (provisórios): placa com um ícone colorido
def anvil_module(color, path, pips=0):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
    d.rectangle([2, 3, 13, 12], fill=(70, 74, 84, 255), outline=(38, 40, 48, 255))
    d.rectangle([4, 6, 11, 7], fill=(160, 166, 178, 255)); d.rectangle([6, 8, 9, 9], fill=(130, 136, 148, 255))
    d.rectangle([5, 10, 10, 10], fill=(160, 166, 178, 255)); d.rectangle([3, 4, 5, 5], fill=color + (255,))
    for k in range(pips):
        d.point((12 - k * 2, 4), fill=(255, 255, 255, 255))
    save(img, path)
for _n, _c, _p in (("xp_saver_anvil_module_1", (120, 230, 80), 1), ("xp_saver_anvil_module_2", (120, 230, 80), 2), ("xp_saver_anvil_module_3", (120, 230, 80), 3),
                   ("no_limit_anvil_module", (255, 90, 90), 0), ("no_penalty_anvil_module", (90, 170, 255), 0), ("element_repair_anvil_module", (80, 220, 255), 0)):
    anvil_module(_c, f"item/{_n}.png", _p)
for _n, _c in (("overload_anvil_module", (255, 160, 40)), ("extraction_anvil_module", (200, 120, 255)), ("unique_anvil_module", (255, 80, 220))):
    anvil_module(_c, f"item/{_n}.png")
# Núcleos Únicos (provisórios): cristal roxo com um brilho na cor do encantamento
def unique_core(color, path):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
    d.polygon([(8, 1), (13, 6), (8, 14), (3, 6)], fill=(120, 50, 170, 255), outline=(60, 20, 90, 255))
    d.polygon([(8, 3), (11, 6), (8, 11), (5, 6)], fill=color + (255,))
    d.point((7, 4), fill=(255, 255, 255, 255)); d.point((6, 5), fill=(255, 255, 255, 200))
    save(img, path)
for _n, _c in (("disintegration", (80, 220, 255)), ("atomic_magnet", (255, 90, 90)), ("transmutation", (255, 160, 40)),
               ("energy_siphon", (255, 230, 60)), ("quantum_stability", (150, 110, 255)), ("electric_self_repair", (120, 230, 80))):
    unique_core(_c, f"item/{_n}_core.png")

# Replicador Quântico: carcaça, vidro, núcleo e a frente do controlador (provisórios)
QV = (190, 110, 255, 255)
img, d = frame(); d.rectangle([3, 3, 12, 12], outline=(60, 40, 90, 255)); d.rectangle([6, 6, 9, 9], fill=QV)
for (px_, py_) in ((2, 2), (13, 2), (2, 13), (13, 13)):
    d.point((px_, py_), fill=QV)
save(img, "block/quantum_casing.png")
img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
d.rectangle([0, 0, 15, 15], outline=(78, 82, 92, 255)); d.rectangle([1, 1, 14, 14], outline=(150, 110, 220, 255))
d.line([(3, 12), (7, 8)], fill=(210, 190, 255, 160)); d.line([(8, 6), (10, 4)], fill=(210, 190, 255, 160))
save(img, "block/quantum_glass.png")
img = Image.new("RGBA", (16, 16), (30, 18, 48, 255)); d = ImageDraw.Draw(img)
d.rectangle([0, 0, 15, 15], outline=(80, 60, 120, 255)); d.ellipse([3, 3, 12, 12], fill=(120, 60, 200, 255))
d.ellipse([5, 5, 10, 10], fill=(220, 160, 255, 255)); d.point((7, 7), fill=(255, 255, 255, 255))
save(img, "block/quantum_core.png")
for suffix, glow in (("", (70, 50, 100, 255)), ("_on", (230, 170, 255, 255))):
    img, d = frame(); d.rectangle([2, 2, 13, 13], fill=(24, 18, 34, 255))
    d.ellipse([3, 3, 12, 12], outline=glow); d.ellipse([6, 6, 9, 9], fill=glow)
    save(img, f"block/quantum_replicator_front{suffix}.png")

# Células de energia e Matriz (provisórias)
for name, c in CELLS.items():
    cc = c + (255,)
    img, d = frame(); d.rectangle([3, 2, 12, 13], fill=(24, 26, 32, 255))
    for i in range(4):
        d.rectangle([5, 10 - i * 2, 10, 10 - i * 2], fill=cc)
    d.rectangle([6, 1, 9, 2], fill=(150, 156, 168, 255)); save(img, f"block/{name}_side.png")
    img, d = frame(); d.rectangle([2, 2, 13, 13], fill=(24, 26, 32, 255)); d.rectangle([4, 4, 11, 11], outline=cc)
    d.polygon([(8, 4), (5, 8), (8, 8), (7, 11), (10, 7), (7, 7)], fill=cc); save(img, f"block/{name}_front.png")
    img, d = frame(); d.ellipse([4, 4, 11, 11], fill=(24, 26, 32, 255), outline=cc); d.rectangle([7, 6, 8, 9], fill=cc)
    save(img, f"block/{name}_top.png")
MC = (255, 211, 74, 255)
img, d = frame(); d.rectangle([3, 3, 12, 12], outline=(60, 64, 72, 255))
for (px_, py_) in ((2, 2), (13, 2), (2, 13), (13, 13)):
    d.point((px_, py_), fill=MC)
save(img, "block/matrix_casing.png")
img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
d.rectangle([0, 0, 15, 15], outline=(78, 82, 92, 255)); d.rectangle([1, 1, 14, 14], outline=(200, 170, 80, 255))
d.line([(3, 12), (7, 8)], fill=(255, 240, 190, 150)); d.line([(8, 6), (10, 4)], fill=(255, 240, 190, 150))
save(img, "block/matrix_glass.png")
img = Image.new("RGBA", (16, 16), (40, 32, 12, 255)); d = ImageDraw.Draw(img)
d.rectangle([0, 0, 15, 15], outline=(120, 100, 40, 255))
for i in range(5):
    d.rectangle([3, 3 + i * 2, 12, 3 + i * 2], fill=MC if i % 2 == 0 else (200, 150, 40, 255))
save(img, "block/matrix_core.png")
for mode, c in (("input", (58, 143, 224, 255)), ("output", (224, 138, 46, 255))):
    img, d = frame(); d.rectangle([3, 3, 12, 12], fill=(24, 26, 32, 255), outline=c)
    if mode == "input":
        d.polygon([(8, 11), (4, 6), (12, 6)], fill=c)
    else:
        d.polygon([(8, 4), (4, 9), (12, 9)], fill=c)
    save(img, f"block/matrix_port_{mode}.png")
for suffix, glow in (("", (90, 80, 40, 255)), ("_on", MC)):
    img, d = frame(); d.rectangle([2, 2, 13, 13], fill=(24, 22, 16, 255))
    d.rectangle([4, 4, 11, 11], outline=glow); d.polygon([(8, 4), (5, 8), (8, 8), (7, 11), (10, 7), (7, 7)], fill=glow)
    save(img, f"block/energy_matrix_front{suffix}.png")


# Ferramentas, armaduras e equipamentos (provisórios)
WOOD = (120, 84, 46, 255)
def tool_tex(kind, c):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
    hi, lo, mid = shade(c, 1.3), shade(c, 0.7), shade(c, 1.0)
    if kind == "sword":
        d.line([(3, 12), (12, 3)], fill=mid, width=2); d.line([(4, 12), (12, 4)], fill=hi)
        d.line([(2, 10), (5, 13)], fill=lo, width=2); d.line([(1, 14), (3, 12)], fill=WOOD, width=2)
        return img
    d.line([(2, 13), (10, 5)], fill=WOOD, width=2)
    if kind == "pickaxe":
        d.line([(4, 3), (8, 2), (11, 3), (13, 5), (14, 8), (13, 12)], fill=mid, width=2); d.line([(5, 3), (9, 3)], fill=hi)
    elif kind == "axe":
        d.polygon([(8, 2), (13, 3), (14, 8), (11, 8), (9, 5)], fill=mid); d.line([(13, 3), (14, 7)], fill=hi)
    elif kind == "shovel":
        d.polygon([(10, 3), (13, 2), (14, 5), (12, 7), (9, 6)], fill=mid); d.point((12, 3), fill=hi)
    elif kind == "hoe":
        d.line([(7, 3), (12, 3), (12, 6)], fill=mid, width=2); d.point((8, 2), fill=hi)
    return img
def armor_icon(kind, c):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
    mid, hi, lo = shade(c, 1.0), shade(c, 1.3), shade(c, 0.65)
    if kind == "helmet":
        d.rectangle([3, 4, 12, 7], fill=mid); d.rectangle([3, 8, 4, 11], fill=mid); d.rectangle([11, 8, 12, 11], fill=mid); d.line([(4, 5), (11, 5)], fill=hi)
    elif kind == "chestplate":
        d.rectangle([2, 2, 5, 5], fill=mid); d.rectangle([10, 2, 13, 5], fill=mid); d.rectangle([4, 4, 11, 13], fill=mid); d.line([(7, 5), (7, 12)], fill=lo)
    elif kind == "leggings":
        d.rectangle([3, 2, 12, 5], fill=mid); d.rectangle([3, 6, 6, 14], fill=mid); d.rectangle([9, 6, 12, 14], fill=mid); d.line([(4, 3), (11, 3)], fill=hi)
    else:
        d.rectangle([2, 8, 5, 13], fill=mid); d.rectangle([10, 8, 13, 13], fill=mid); d.line([(2, 13), (6, 13)], fill=lo); d.line([(10, 13), (14, 13)], fill=lo)
    return img
def armor_layer(c):
    img = Image.new("RGBA", (64, 32), shade(c, 0.95)); d = ImageDraw.Draw(img)
    for x in range(0, 64, 4):
        d.line([(x, 0), (x, 31)], fill=shade(c, 0.85))
    d.rectangle([0, 0, 63, 31], outline=shade(c, 0.6))
    return img
for tid, en_t, pt_t, color in TOOL_TIERS:
    for kind, *_ in TOOL_KINDS:
        save(tool_tex(kind, color), f"item/{tid}_{kind}.png")
for aid, en_t, pt_t, color in ARMOR_TIERS:
    for kind, *_ in ARMOR_KINDS:
        save(armor_icon(kind, color), f"item/{aid}_{kind}.png")
    save(armor_layer(color), f"entity/equipment/humanoid/{aid}.png")
    save(armor_layer(shade(color, 0.9)), f"entity/equipment/humanoid_leggings/{aid}.png")
img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
d.rectangle([2, 4, 13, 12], fill=(40, 46, 58, 255), outline=(80, 220, 255, 255)); d.rectangle([4, 6, 7, 9], fill=(220, 180, 70, 255))
d.line([(9, 7), (12, 7)], fill=(80, 220, 255, 255)); d.line([(9, 9), (11, 9)], fill=(80, 220, 255, 255)); save(img, "item/network_card.png")
for cid, edge in (("advanced_network_card", (255, 200, 80, 255)), ("infinite_network_card", (190, 110, 240, 255)),
                  ("dimensional_network_card", (90, 255, 160, 255))):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
    d.rectangle([2, 4, 13, 12], fill=(40, 46, 58, 255), outline=edge); d.rectangle([4, 6, 7, 9], fill=(220, 180, 70, 255))
    d.line([(9, 7), (12, 7)], fill=edge); d.line([(9, 9), (11, 9)], fill=edge)
    save(img, f"item/{cid}.png")
img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
d.line([(2, 13), (7, 8)], fill=(150, 166, 194, 255), width=2); d.polygon([(6, 6), (10, 2), (14, 6), (10, 10)], fill=(62, 64, 76, 255))
d.polygon([(8, 6), (10, 4), (12, 6), (10, 8)], fill=(80, 220, 255, 255)); d.point((13, 2), fill=(255, 255, 255, 255)); d.point((14, 1), fill=(80, 220, 255, 255))
save(img, "item/atomic_disintegrator.png")

# Equipamentos (provisórias: substitua pelos seus arquivos)
CYAN = (80, 220, 255, 255)
img, d = frame(); d.rectangle([2, 2, 13, 13], fill=(34, 38, 46, 255))
for i, x in enumerate((3, 7, 11)):
    d.rectangle([x, 6, x + 2, 9], fill=(20, 22, 28, 255), outline=CYAN if i else (255, 200, 80, 255))
d.line([(3, 3), (12, 3)], fill=(118, 124, 136, 255)); d.line([(3, 12), (12, 12)], fill=(118, 124, 136, 255))
save(img, "block/module_bench_top.png")
img, d = frame(); d.rectangle([2, 3, 13, 6], fill=(34, 38, 46, 255)); d.line([(3, 4), (12, 4)], fill=CYAN)
d.rectangle([4, 9, 11, 12], fill=(60, 64, 72, 255)); d.point((5, 10), fill=(255, 200, 80, 255)); d.point((10, 10), fill=CYAN)
save(img, "block/module_bench_side.png")
EXO = (64, 74, 92)
for kind, *_ in EXO_KINDS:
    img = armor_icon(kind, EXO); d = ImageDraw.Draw(img)
    accent = {"helmet": [(5, 6), (6, 6), (9, 6), (10, 6)], "chestplate": [(7, 7), (8, 7), (7, 8), (8, 8)],
              "leggings": [(4, 8), (11, 8), (4, 11), (11, 11)], "boots": [(3, 10), (11, 10)]}[kind]
    for p in accent:
        d.point(p, fill=CYAN)
    save(img, f"item/exo_{kind}.png")
def exo_layer():
    img = Image.new("RGBA", (64, 32), shade(EXO, 1.0)); d = ImageDraw.Draw(img)
    for x in range(0, 64, 4):
        d.line([(x, 0), (x, 31)], fill=shade(EXO, 0.85))
    for y in (5, 22, 27):
        d.line([(0, y), (63, y)], fill=CYAN[:3] + (255,))
    d.rectangle([0, 0, 63, 31], outline=shade(EXO, 0.6))
    return img
save(exo_layer(), "entity/equipment/humanoid/exoskeleton.png")
save(exo_layer(), "entity/equipment/humanoid_leggings/exoskeleton.png")
# Jetpack no corpo: só as costas (u 32-39, v 20-31) e as alças na frente
img = Image.new("RGBA", (64, 32), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
d.rectangle([32, 20, 39, 31], fill=(150, 156, 168, 255))
d.rectangle([32, 21, 34, 30], fill=(214, 220, 230, 255)); d.rectangle([37, 21, 39, 30], fill=(214, 220, 230, 255))
d.line([(35, 20), (35, 31)], fill=(60, 64, 72, 255)); d.line([(36, 20), (36, 31)], fill=(60, 64, 72, 255))
d.point((33, 22), fill=CYAN); d.point((38, 22), fill=CYAN)
d.line([(21, 20), (21, 31)], fill=(60, 64, 72, 255)); d.line([(26, 20), (26, 31)], fill=(60, 64, 72, 255))
save(img, "entity/equipment/humanoid/hydrogen_jetpack.png")
img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
for x in (3, 9):
    d.rounded_rectangle([x, 2, x + 4, 12], radius=2, fill=(214, 220, 230, 255), outline=(110, 116, 128, 255))
    d.polygon([(x + 1, 13), (x + 3, 13), (x + 4, 15), (x, 15)], fill=(255, 140, 40, 255))
d.rectangle([7, 4, 8, 9], fill=(60, 64, 72, 255)); d.point((5, 4), fill=CYAN); d.point((11, 4), fill=CYAN)
save(img, "item/hydrogen_jetpack.png")
img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
d.ellipse([3, 3, 12, 12], outline=(166, 172, 150, 255), width=2)
d.rectangle([3, 9, 5, 12], fill=(220, 60, 60, 255)); d.rectangle([10, 9, 12, 12], fill=(60, 110, 230, 255))
save(img, "item/magnet_ring.png")
# Alimentador Nutritivo: cápsula com pasta nutritiva verde e antena
img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
d.rounded_rectangle([3, 4, 12, 14], radius=2, fill=(150, 156, 168, 255), outline=(70, 74, 84, 255))
d.rectangle([5, 6, 10, 12], fill=(40, 46, 54, 255))
d.rectangle([5, 9, 10, 12], fill=(120, 210, 90, 255)); d.line([(5, 9), (10, 9)], fill=(180, 245, 140, 255))
d.line([(11, 1), (11, 4)], fill=(110, 116, 128, 255)); d.point((11, 1), fill=CYAN); d.point((12, 2), fill=CYAN)
d.rectangle([6, 3, 9, 4], fill=(214, 220, 230, 255))
save(img, "item/nutrient_feeder.png")
# Manual Atômico (GuideME): livro azul-petróleo com um átomo na capa
img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
d.rectangle([3, 1, 13, 14], fill=(30, 92, 96, 255), outline=(16, 48, 52, 255))
d.rectangle([3, 1, 4, 14], fill=(20, 62, 66, 255))
d.rectangle([5, 13, 13, 14], fill=(226, 222, 206, 255))
d.ellipse([7, 4, 12, 10], outline=CYAN); d.line([(6, 7), (13, 7)], fill=CYAN); d.point((9, 7), fill=(255, 255, 255, 255))
d.line([(8, 4), (11, 10)], fill=(120, 220, 210, 255)); d.line([(11, 4), (8, 10)], fill=(120, 220, 210, 255))
save(img, "item/atomic_manual.png")
img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
d.ellipse([3, 4, 12, 13], outline=(226, 190, 92, 255), width=2)
d.polygon([(7, 1), (10, 3), (8, 6), (5, 3)], fill=(190, 110, 240, 255)); d.point((7, 3), fill=(255, 255, 255, 255))
save(img, "item/analyzer_glasses.png")
def module_tex(c):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
    d.rectangle([2, 3, 13, 12], fill=(30, 46, 40, 255), outline=(70, 96, 84, 255))
    for x in range(3, 13, 2):
        d.point((x, 13), fill=(226, 190, 92, 255)); d.point((x, 2), fill=(226, 190, 92, 255))
    if c:
        d.rectangle([5, 5, 10, 10], fill=(18, 20, 26, 255)); d.rectangle([6, 6, 9, 9], fill=c + (255,))
    else:
        d.rectangle([5, 5, 10, 10], fill=(18, 20, 26, 255), outline=(90, 96, 104, 255))
    return img
save(module_tex(None), "item/blank_augment.png")
for mid, en, pt, den, dpt, color, ingredients in EQUIP_MODULES:
    save(module_tex(color), f"item/{mid}_augment.png")


# Texturas dos fluidos
for tid, en, pt, color, metal in FLUID_TIERS:
    c = color + (255,)
    dark = tuple(int(v * 0.55) for v in color) + (255,)
    img = Image.new("RGBA", (16, 16), (64, 68, 78, 255)); d = ImageDraw.Draw(img)
    d.rectangle([5, 5, 10, 10], fill=(46, 50, 58, 255))
    for k in (0, 5, 10, 15):
        d.line([k, 0, k, 15], fill=dark)
    d.rectangle([6, 0, 9, 15], fill=c); d.rectangle([0, 6, 15, 9], fill=c)
    d.rectangle([6, 6, 9, 9], fill=(210, 235, 255, 255))
    save(img, f"block/{tid}_fluid_pipe.png")
img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
d.rectangle([0, 0, 15, 15], fill=(230, 130, 40, 255)); d.rectangle([4, 4, 11, 11], fill=(120, 60, 20, 255))
d.rectangle([0, 0, 15, 15], outline=(140, 70, 20, 255))
save(img, "block/fluid_pipe_pull.png")


# Ícones da Armadura Nano Desgastada (branco gasto com vermelho, como a textura do modelo)
NANO_W, NANO_D, NANO_R, NANO_B = (226, 228, 236, 255), (120, 124, 140, 255), (200, 30, 30, 255), (40, 44, 56, 255)
img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
d.rectangle([3, 4, 12, 12], fill=NANO_W, outline=NANO_D); d.rectangle([5, 8, 10, 10], fill=NANO_B); d.line([3, 7, 12, 7], fill=NANO_R)
d.polygon([(2, 1), (5, 4), (3, 4)], fill=NANO_W); d.polygon([(13, 1), (10, 4), (12, 4)], fill=NANO_W)
save(img, "item/weathered_nano_helmet.png")
img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
d.polygon([(1, 2), (5, 2), (7, 4), (8, 4), (10, 2), (14, 2), (14, 7), (12, 7), (12, 14), (3, 14), (3, 7), (1, 7)], fill=NANO_W, outline=NANO_D)
d.line([3, 8, 12, 8], fill=NANO_R); d.rectangle([6, 10, 9, 12], fill=NANO_B)
save(img, "item/weathered_nano_chestplate.png")
img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
d.polygon([(3, 2), (12, 2), (13, 14), (9, 14), (8, 6), (7, 6), (6, 14), (2, 14)], fill=NANO_W, outline=NANO_D)
d.line([3, 4, 12, 4], fill=NANO_R); d.rectangle([3, 11, 5, 13], fill=NANO_B); d.rectangle([10, 11, 12, 13], fill=NANO_B)
save(img, "item/weathered_nano_leggings.png")
img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
for x in (2, 9):
    d.polygon([(x, 5), (x + 4, 5), (x + 4, 11), (x + 6, 11), (x + 6, 14), (x, 14)], fill=NANO_D, outline=NANO_B)
    d.line([x, 7, x + 4, 7], fill=NANO_R)
save(img, "item/weathered_nano_boots.png")

# Cápsula de Restauração (provisória, até o modelo do usuário)
img = Image.new("RGBA", (32, 32), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
d.rectangle([0, 0, 15, 15], fill=(92, 98, 110, 255), outline=(52, 56, 64, 255)); d.rectangle([3, 3, 12, 12], outline=(120, 128, 140, 255))
d.rectangle([16, 0, 31, 15], fill=(170, 225, 240, 80)); d.line([18, 2, 18, 13], fill=(230, 250, 255, 140))
d.rectangle([0, 16, 15, 31], fill=(40, 44, 52, 255)); d.line([7, 16, 7, 31], fill=(70, 200, 230, 255))
d.rectangle([16, 16, 31, 31], fill=(60, 220, 240, 255))
save(img, "block/restoration_pod.png")
# Conduítes (faixa amarela) e tubos de itens (faixa verde), provisórios (o usuário já tem os próprios)
for kind, stripe in (("energy_pipe", (240, 200, 60)), ("item_pipe", (90, 200, 110))):
    for tid, en, pt, color, metal in FLUID_TIERS:
        c = color + (255,)
        img = Image.new("RGBA", (16, 16), (64, 68, 78, 255)); d = ImageDraw.Draw(img)
        d.rectangle([5, 5, 10, 10], fill=(46, 50, 58, 255))
        d.rectangle([6, 0, 9, 15], fill=c); d.rectangle([0, 6, 15, 9], fill=c)
        d.rectangle([7, 0, 8, 15], fill=stripe + (255,)); d.rectangle([0, 7, 15, 8], fill=stripe + (255,))
        save(img, f"block/{tid}_{kind}.png")
img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
d.rectangle([2, 2, 13, 13], fill=(120, 126, 138, 255), outline=(60, 64, 72, 255))
d.rectangle([4, 4, 11, 11], outline=(170, 230, 245, 255)); d.line([4, 11, 11, 4], fill=(170, 230, 245, 255))
save(img, "item/facade.png")
print("ok", len(BASE), "itens base,", len(TAGS), "tags vanilla,", len(COMPAT), "tags de compatibilidade,",
      len(kept), "arquivos de aparência preservados")
