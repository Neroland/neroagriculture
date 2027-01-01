#!/usr/bin/env python3
"""Generate NeroAgriculture's colony buildings for NeroColonies: the Seed Nursery and the Mess Hall (mod buildings).

Run from the repository root:

    python3 tools/gen_colony_blueprints.py           # write the JSON, then check it
    python3 tools/gen_colony_blueprints.py --check   # check the shipped JSON only (fails on drift)

NeroColonies (1.0.0+) builds blueprints another mod ships under ``data/<modid>/nerocolonies/blueprints/``.
NeroAgriculture ships two chains there, the Seed Nursery and the Mess Hall, levels I to III each. They are data
only: NeroAgriculture never depends on NeroColonies, and nothing here gates a NeroAgriculture block, recipe or item.

The Seed Nursery: a small greenhouse of Greenhouse Frame and Greenhouse Glass where a colony's Farmers work. It
opens the Farmer trade, and its work-site field (9, 11 and 13 square as it grows) is farmed like any colony farm's. The
crops file beside the blueprints (``data/neroagriculture/nerocolonies/crops/seed_nursery.json``, NeroColonies
1.0.0+) teaches the colony's Farmers to sow Prospora in the outer ring of a level-3 field from the Prospora Seeds in
colony storage. Inside stand a Farm Station from level I and a Hydroponics Station from level III (the stations a
Farmer staffs), seed planters of fragment blocks and, from level II, seed racks of Crop Tower Frame. Every block
is a plain block with no block entity except the two NeroColonies stations. Nothing in it needs feeding.

The Mess Hall: the colony's dining room, where Nerans eat and meet, with a kitchen along its north wall. It opens
the Cook trade, and its morale file (``nerocolonies/morale/mess_hall.json``, bonus 2, 3 and 4) lifts the colony's
morale. From level II it holds one Galley Stove with a Field Generator beside it, which passes its energy straight
to the stove; the tending file (``nerocolonies/tending/mess_hall.json``) has an Engineer bring the stove potatoes,
carrots and beetroots, bring the generator coal and carry the Field Stew to storage. The generator is no colony
power source, so the hall also takes shared colony power, which lets the stove cook without pausing. Those two
machines are the only NeroAgriculture blocks with a block entity here. Never a Serving Counter (it has an owner),
a Pantry (nothing would fill it) or a Crew Feast (it gets eaten). Two making files (``nerocolonies/making/``,
NeroColonies 1.13.0+) say what players can order from its Cooks: ``mess_hall.json`` by hand on every level, and
``mess_hall_stove.json`` the dishes of the Galley Stove from level II. All its files are written by this script too.

The rules checked (``check``): the mod-building purity rule NeroColonies applies (only ``neroagriculture:``,
``nerolandcore:`` and ``nerocolonies:`` blocks plus air, only those namespaces as materials, at least one
material, never ``"stage": "founding"``, ``upgrade_to`` only inside ``neroagriculture``); every NeroAgriculture
block a registered block with an item and none with a block entity but the Mess Hall's two machines;
NeroColonies' default size limits; a full floor; a south entrance; a walkable way to every station and machine;
block light of at least 1 on every roofed cell a mob could stand on (reachable or not); no floating block;
upgrades never shrink; the fitted cells of a level (stations, planters, racks, counters, machines) standing on
the same plot cell, in the same state, in every higher level (an upgrade never replaces a block entity); a bill
that rises per level; each chain's own stages, category, roles and unlocks; display names in ``en_us``; for the
Seed Nursery a Farm Station on every level and more planters per level; for the Mess Hall a generator touching
the stove, more Prep Counters per level, a tending file that fits and orders whose recipes are the real ones.
``--check`` also fails on drift.

Coordinates: x runs west -> east, z runs north -> south, y up. The FRONT is the +Z (south) side, where the
entrance is. Layer 0 is the floor. The plot of a chain is its top level's footprint; a lower level stands
centred on X and flush with the plot's south edge, as NeroColonies places an upgrade. Standard library only.
"""
import json
import math
import os
import sys
from collections import deque

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "common", "src", "main", "resources")
OUT_DIR = os.path.join(RES, "data", "neroagriculture", "nerocolonies", "blueprints")
CROPS_FILE = os.path.join(RES, "data", "neroagriculture", "nerocolonies", "crops", "seed_nursery.json")
TENDING_FILE = os.path.join(RES, "data", "neroagriculture", "nerocolonies", "tending", "mess_hall.json")
MORALE_FILE = os.path.join(RES, "data", "neroagriculture", "nerocolonies", "morale", "mess_hall.json")
MAKING_DIR = os.path.join(RES, "data", "neroagriculture", "nerocolonies", "making")
HAND_FILE = os.path.join(MAKING_DIR, "mess_hall.json")
STOVE_FILE = os.path.join(MAKING_DIR, "mess_hall_stove.json")
MEALS = os.path.join(RES, "data", "neroagriculture", "neroagriculture", "meals")
RECIPES = os.path.join(RES, "data", "neroagriculture", "recipe")
LANG = os.path.join(RES, "assets", "neroagriculture", "lang", "en_us.json")
BLOCKSTATES = os.path.join(RES, "assets", "neroagriculture", "blockstates")
ITEMS = os.path.join(RES, "assets", "neroagriculture", "items")

OWN = "neroagriculture"
AIR = "minecraft:air"
MAX_W, MAX_H = 32, 40          # NeroColonies' default maxBlueprintFootprint / maxBlueprintHeight
CLEAR_UP_TO = 3                # unset cells up to this layer are air (clears the level below on upgrade)
LEVELS = (1, 2, 3)


def na(s):
    return "neroagriculture:" + s


def core(s):
    return "nerolandcore:" + s


def nc(s):
    return "nerocolonies:" + s


def rng(a, b):
    return range(min(a, b), max(a, b) + 1)


def block_id(state):
    return state.split("[")[0]


# --------------------------------------------------------------------------- blocks

# Building blocks: plain full cubes with no block entity, nothing that moves, spreads or ticks.
FRAME = na("greenhouse_frame")          # floor, kick plate, posts and roof rim
GLASS = na("greenhouse_glass")          # walls and roof panes
LIGHT = core("void_crystal_block")      # a steady block light of 6

# Fittings: the stations a Farmer staffs, seed planters and seed racks. Never moved between levels.
FARM_STATION = nc("farm_station")
HYDRO_STATION = nc("hydroponics_station")
TERRITE = na("territe_fragment_block")
COLONITE = na("colonite_fragment_block")
ORBITE = na("orbite_fragment_block")
RACK = na("crop_tower_frame")

STATIONS = {FARM_STATION, HYDRO_STATION}
PLANTERS = {TERRITE, COLONITE, ORBITE}
COUNTER = na("prep_counter")
STOVE = na("galley_stove")
GENERATOR = na("field_generator")
MACHINES = {STOVE, GENERATOR}              # the only NeroAgriculture block entities a building may place
FIXTURES = STATIONS | PLANTERS | {RACK, COUNTER} | MACHINES    # priced one for one, and never move between levels
REACHABLE = STATIONS | MACHINES            # a walker must be able to stand beside each

# Blocks NeroAgriculture registers with a block entity: never in a colony building, but for MACHINES in the Mess Hall.
OWN_BLOCK_ENTITIES = {"territe_grow_bed", "forgite_grow_bed", "orbite_grow_bed", "colonite_grow_bed",
                      "voidite_grow_bed", "resource_crop", "engineered_food_crop", "alien_crop",
                      "fragment_extractor", "field_generator", "fragment_infuser", "seed_synthesizer", "planter",
                      "harvester", "seed_research_bench", "greenhouse_controller", "fertiliser_processor",
                      "fertiliser_applicator", "genetics_station", "oxygen_plant", "biofuel_converter",
                      "crop_tower_controller", "pollination_beacon", "terraforming_controller",
                      "galley_stove", "pantry", "serving_counter"}

# --------------------------------------------------------------------------- the Seed Nursery

H = 5                          # floor, three layers of room, roof
PLOT = (13, 11)
# Each level's footprint in plot cells: (x0, z0, x1, z1). Centred on X, flush with the south edge (z = 10).
FOOTPRINTS = {1: (2, 4, 10, 10), 2: (1, 2, 11, 10), 3: (0, 0, 12, 10)}
DOOR = (5, 7)                  # plot x range of the south doorway, every level
ROW = 5                        # plot z of level I's fitted row, against its north wall

# (level first placed, plot x, layer, plot z, state).
FITTINGS = [
    # level I: the Farm Station and a row of Territe seed planters against the north wall
    (1, 3, 1, ROW, FARM_STATION),
    (1, 5, 1, ROW, TERRITE), (1, 6, 1, ROW, TERRITE), (1, 7, 1, ROW, TERRITE),
    # level II: a row of Colonite planters against the new north wall, and two seed racks at its ends
    (2, 4, 1, 3, COLONITE), (2, 5, 1, 3, COLONITE), (2, 6, 1, 3, COLONITE), (2, 7, 1, 3, COLONITE),
    (2, 8, 1, 3, COLONITE),
    (2, 2, 1, 3, RACK), (2, 2, 2, 3, RACK), (2, 10, 1, 3, RACK), (2, 10, 2, 3, RACK),
    # level III: the Hydroponics Station, a row of Orbite planters and two more racks
    (3, 11, 1, ROW, HYDRO_STATION),
    (3, 3, 1, 1, ORBITE), (3, 4, 1, 1, ORBITE), (3, 5, 1, 1, ORBITE), (3, 6, 1, 1, ORBITE),
    (3, 7, 1, 1, ORBITE), (3, 8, 1, 1, ORBITE), (3, 9, 1, 1, ORBITE),
    (3, 1, 1, 1, RACK), (3, 1, 2, 1, RACK), (3, 11, 1, 1, RACK), (3, 11, 2, 1, RACK),
]


# --------------------------------------------------------------------------- the Mess Hall

# Same plot, footprints and doorway as the Seed Nursery. The kitchen's back row stands on plot z 5 (level I) and
# z 3 (from level II, with the machines); the tables run north to south on both sides of the way in.
SOUTH = "[facing=south]"
COOK = (5, 1, 3)               # the Galley Stove's plot cell
POWER = (4, 1, 3)              # the Field Generator's: beside the stove, because it feeds what it touches


def table(level, px, z0, z1, facing):
    return [(level, px, 1, pz, "%s[facing=%s]" % (COUNTER, facing)) for pz in rng(z0, z1)]


HALL_FITTINGS = (
    # level I: a serving line against the north wall and two tables
    [(1, px, 1, ROW, COUNTER + SOUTH) for px in rng(5, 7)]
    + table(1, 4, 7, 8, "east") + table(1, 8, 7, 8, "west")
    # level II: the galley, one kitchen of a stove and four Prep Counters
    + [(2,) + POWER + (GENERATOR,), (2,) + COOK + (STOVE + "[facing=south,lit=false]",)]
    + [(2, px, 1, 3, COUNTER + SOUTH) for px in rng(6, 9)]
    + table(2, 2, 6, 8, "east") + table(2, 10, 6, 8, "west")
    # level III: a long table under the north wall
    + [(3, px, 1, 1, COUNTER + SOUTH) for px in rng(3, 9)])


class Chain:
    """One building's upgrade chain: what its levels are called, what they do and how each is laid out."""

    def __init__(self, prefix, title, category, stages, priority, unlocks, roles, jobs, room):
        self.prefix = prefix
        self.title = title
        self.category = category
        self.stages = stages
        self.priority = priority
        self.unlocks = unlocks
        self.roles = roles
        self.jobs = jobs
        self.room = room

    def bid(self, level):
        return "%s_%d" % (self.prefix, level)

    def name(self, level):
        return "%s %s" % (self.title, "I" * level)

    def bids(self):
        return [self.bid(level) for level in LEVELS]


class B:
    """A voxel grid of a fixed footprint. Unset cells at or below CLEAR_UP_TO are air, above are holes."""

    def __init__(self, w, d):
        self.w = w
        self.d = d
        self.c = {}

    def inside(self, x, z):
        return 0 <= x < self.w and 0 <= z < self.d

    def set(self, x, y, z, s):
        if not self.inside(x, z) or y < 0 or y >= H:
            raise SystemExit("cell (%d,%d,%d) outside %dx%dx%d" % (x, y, z, self.w, H, self.d))
        self.c[(x, y, z)] = s

    def get(self, x, y, z):
        return self.c.get((x, y, z))

    def fill(self, x0, y0, z0, x1, y1, z1, s):
        for x in rng(x0, x1):
            for y in rng(y0, y1):
                for z in rng(z0, z1):
                    self.set(x, y, z, s)


def add_fittings(b, level, fittings):
    x0, z0, x1, z1 = FOOTPRINTS[level]
    for tier, px, y, pz, state in fittings:
        if tier <= level:
            if not (x0 < px < x1 and z0 < pz < z1):
                raise SystemExit("level %d: fitting %s at plot %d,%d is not inside the room" % (level, state, px, pz))
            b.set(px - x0, y, pz - z0, state)


def nursery(level):
    """One level of the Seed Nursery, in its own coordinates: a frame floor, a frame kick plate with glass above,
    frame posts at the corners and beside the doorway, a glass roof inside a frame rim."""
    x0, z0, x1, z1 = FOOTPRINTS[level]
    w, d = x1 - x0 + 1, z1 - z0 + 1
    b = B(w, d)
    b.fill(0, 0, 0, w - 1, 0, d - 1, FRAME)
    b.fill(0, 1, 0, w - 1, 3, d - 1, AIR)
    door = [px - x0 for px in rng(*DOOR)]
    for x in range(w):
        for z in range(d):
            if x in (0, w - 1) or z in (0, d - 1):
                corner = x in (0, w - 1) and z in (0, d - 1)
                post = corner or (z == d - 1 and (x == door[0] - 1 or x == door[-1] + 1))
                b.set(x, 1, z, FRAME)
                for y in (2, 3):
                    b.set(x, y, z, FRAME if post else GLASS)
                b.set(x, 4, z, FRAME)
            else:
                b.set(x, 4, z, GLASS)
    for x in door:
        for y in (1, 2):
            b.set(x, y, d - 1, AIR)
    add_fittings(b, level, FITTINGS)
    return b


def mess_hall(level):
    """One level of the Mess Hall, in its own coordinates: frame walls with a band of windows, a roof of frame with
    a skylight down the middle."""
    x0, z0, x1, z1 = FOOTPRINTS[level]
    w, d = x1 - x0 + 1, z1 - z0 + 1
    b = B(w, d)
    b.fill(0, 0, 0, w - 1, 0, d - 1, FRAME)
    b.fill(0, 1, 0, w - 1, 3, d - 1, AIR)
    door = [px - x0 for px in rng(*DOOR)]
    middle = w // 2
    for x in range(w):
        for z in range(d):
            if x in (0, w - 1) or z in (0, d - 1):
                corner = x in (0, w - 1) and z in (0, d - 1)
                jamb = z == d - 1 and (x == door[0] - 1 or x == door[-1] + 1)
                pillar = (abs(x - middle) if z in (0, d - 1) else d - 1 - z) % 3 == 0
                b.set(x, 1, z, FRAME)
                b.set(x, 2, z, FRAME if corner or jamb or pillar else GLASS)
                b.set(x, 3, z, FRAME)
                b.set(x, 4, z, FRAME)
            else:
                b.set(x, 4, z, GLASS if abs(x - middle) <= 1 else FRAME)
    for x in door:
        for y in (1, 2):
            b.set(x, y, d - 1, AIR)
    add_fittings(b, level, HALL_FITTINGS)
    return b


SEED_NURSERY = Chain("seed_nursery", "Seed Nursery", "farm", {1: "settled", 2: "growing", 3: "growing"}, 30,
                     [nc("farmer")], None, {1: 2, 2: 2, 3: 3}, nursery)
MESS_HALL = Chain("mess_hall", "Mess Hall", "civic", {1: "settled", 2: "growing", 3: "thriving"}, 40,
                  [nc("cook")], ["eat", "social"], {1: 2, 2: 2, 3: 3}, mess_hall)
CHAINS = (SEED_NURSERY, MESS_HALL)

MORALE = {1: 2, 2: 3, 3: 4}    # whole morale points per level; only the best finished building counts


def chain_of(bid):
    return next(chain for chain in CHAINS if bid in chain.bids())


# --------------------------------------------------------------------------- materials

def materials_for(states, lower_states):
    """The bill. Fittings (everything in FIXTURES) are priced for what this level adds over the level below,
    one for one: the standing ones are kept, never re-laid. Lights one for one; bulk building blocks (frame and
    glass) at 45 % (rounded up), as NeroColonies prices its own. Largest first."""
    counts = {}
    for s in states:
        bid = block_id(s)
        if bid != AIR:
            counts[bid] = counts.get(bid, 0) + 1
    before = {}
    for s in lower_states:
        bid = block_id(s)
        if bid in FIXTURES:
            before[bid] = before.get(bid, 0) + 1
    out = []
    for bid, n in counts.items():
        if bid in FIXTURES:
            cnt = n - before.get(bid, 0)
        elif bid == LIGHT:
            cnt = n
        else:
            cnt = max(1, int(math.ceil(n * 0.45)))
        if cnt > 0:
            out.append((bid, cnt))
    out.sort(key=lambda t: (-t[1], t[0]))
    return [{"item": bid, "count": cnt} for (bid, cnt) in out]


# --------------------------------------------------------------------------- emit

POOL = "#ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789$%&+=-~<>/|!?:;@,'`()[]{}"


def cells(b):
    grid = dict(b.c)
    for x in range(b.w):
        for z in range(b.d):
            for y in range(1, CLEAR_UP_TO + 1):
                grid.setdefault((x, y, z), AIR)
    return grid


def to_doc(chain, level, b, lower_states):
    W, D = b.w, b.d
    grid = cells(b)
    states = sorted(set(grid.values()), key=lambda s: (s != AIR, s))
    palette = {}
    pool = [ch for ch in POOL if ch != "."]
    for s in states:
        palette[s] = "_" if s == AIR else pool.pop(0)
    layers = []
    for y in range(H):
        rows = []
        for z in range(D):
            rows.append("".join(palette[grid[(x, y, z)]] if (x, y, z) in grid else "." for x in range(W)))
        layers.append(rows)
    doc = {"name": "blueprint.neroagriculture.%s" % chain.bid(level), "category": chain.category,
           "stage": chain.stages[level], "priority": chain.priority + level, "max": 1, "level": level}
    if level < 3:
        doc["upgrade_to"] = "neroagriculture:%s" % chain.bid(level + 1)
    doc["unlocks"] = list(chain.unlocks)
    if chain.roles:
        doc["roles"] = list(chain.roles)
    doc["capacity"] = {"housing": 0, "storage": 0, "jobs": chain.jobs[level]}
    doc["palette"] = {ch: s for s, ch in sorted(palette.items(), key=lambda kv: kv[1])}
    doc["layers"] = layers
    doc["materials"] = materials_for(grid.values(), lower_states)
    doc["rotate"] = True
    return doc


def dumps(doc):
    lines = ["{"]
    keys = list(doc.keys())
    for i, k in enumerate(keys):
        v = doc[k]
        comma = "," if i < len(keys) - 1 else ""
        if k == "palette":
            lines.append('  "palette": {')
            items = list(v.items())
            for j, (ch, s) in enumerate(items):
                lines.append("    %s: %s%s" % (json.dumps(ch), json.dumps(s), "," if j < len(items) - 1 else ""))
            lines.append("  }" + comma)
        elif k == "layers":
            lines.append('  "layers": [')
            for j, layer in enumerate(v):
                lines.append("    [")
                for r, row in enumerate(layer):
                    lines.append("      %s%s" % (json.dumps(row), "," if r < len(layer) - 1 else ""))
                lines.append("    ]" + ("," if j < len(v) - 1 else ""))
            lines.append("  ]" + comma)
        elif k == "materials":
            lines.append('  %s: [' % json.dumps(k))
            for j, m in enumerate(v):
                lines.append("    %s%s" % (json.dumps(m), "," if j < len(v) - 1 else ""))
            lines.append("  ]" + comma)
        else:
            lines.append("  %s: %s%s" % (json.dumps(k), json.dumps(v), comma))
    lines.append("}")
    return "\n".join(lines) + "\n"


# --------------------------------------------------------------------------- checks

ALLOWED_NS = (OWN, "nerolandcore", "nerocolonies")
MOD_AIR = {"minecraft:air", "minecraft:cave_air", "minecraft:void_air"}
CORE_BLOCKS = {"void_crystal_block"}
COLONY_BLOCKS = {"farm_station", "hydroponics_station"}
LIGHTS = {core("void_crystal_block"): 6}


def grid_of(doc):
    pal = doc["palette"]
    g = {}
    for y, layer in enumerate(doc["layers"]):
        for z, row in enumerate(layer):
            for x, ch in enumerate(row):
                if ch in pal:
                    g[(x, y, z)] = pal[ch]
    return g


def dims(doc):
    L = doc["layers"]
    return len(L[0][0]), len(L[0]), len(L)


def passable(s):
    return s is None or block_id(s) in MOD_AIR


def stand_fn(g, W, D):
    def stand(x, y, z):
        if not (0 <= x < W and 0 <= z < D) or y < 1:
            return False
        if not passable(g.get((x, y, z))) or not passable(g.get((x, y + 1, z))):
            return False
        below = g.get((x, y - 1, z))
        return below is not None and block_id(below) not in MOD_AIR
    return stand


def walk(doc):
    """Cells a walker reaches from the south edge: standing cells with ground below and two clear cells, stepping
    up or down one block."""
    g = grid_of(doc)
    W, D, Hh = dims(doc)
    stand = stand_fn(g, W, D)
    seen = set()
    q = deque()
    for x in range(W):
        if stand(x, 1, D - 1):
            seen.add((x, 1, D - 1))
            q.append((x, 1, D - 1))
    while q:
        x, y, z = q.popleft()
        for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            for dy in (0, 1, -1):
                n = (x + dx, y + dy, z + dz)
                if n in seen:
                    continue
                if dy == 1 and not passable(g.get((x, y + 2, z))):
                    continue
                if stand(*n):
                    seen.add(n)
                    q.append(n)
    return seen, g


def light_at(lights, x, y, z):
    """Block light at a cell: the brightest light less its Manhattan distance (occlusion ignored; the rooms
    here are open)."""
    best = 0
    for (lx, ly, lz), lv in lights:
        best = max(best, lv - abs(lx - x) - abs(ly - y) - abs(lz - z))
    return best


def dark_cells(doc, g):
    """Every roofed cell a mob could stand on, reachable or not, whose feet get no block light (hostile mobs
    spawn only at block light 0). The glass roof counts as a roof."""
    W, D, Hh = dims(doc)
    stand = stand_fn(g, W, D)
    lights = [(p, LIGHTS[block_id(s)]) for p, s in g.items() if block_id(s) in LIGHTS]
    out = []
    for x in range(W):
        for z in range(D):
            for y in range(1, Hh - 1):
                if not stand(x, y, z):
                    continue
                roofed = any(g.get((x, yy, z)) is not None and block_id(g[(x, yy, z)]) not in MOD_AIR
                             for yy in range(y + 2, Hh))
                if roofed and light_at(lights, x, y, z) < 1:
                    out.append((x, y, z))
    return out


def light_up(chain, level, b, lower_states):
    """Sets lights into the floor until no roofed standing cell is dark, each time under the open cell nearest the
    darkest one."""
    for _ in range(200):
        doc = to_doc(chain, level, b, lower_states)
        g = grid_of(doc)
        dark = dark_cells(doc, g)
        if not dark:
            return doc
        lights = [(p, LIGHTS[block_id(s)]) for p, s in g.items() if block_id(s) in LIGHTS]
        x, y, z = min(dark, key=lambda c: (light_at(lights, *c), c))
        # Into the floor under the nearest open cell (never under a fitting).
        spots = [(abs(fx - x) + abs(fz - z), fx, fz) for fx in range(1, b.w - 1) for fz in range(1, b.d - 1)
                 if b.get(fx, 1, fz) == AIR and b.get(fx, 0, fz) == FRAME]
        if not spots:
            break
        _, fx, fz = min(spots)
        b.set(fx, 0, fz, LIGHT)
    raise SystemExit("%s: could not light every roofed cell" % chain.bid(level))


def check(bid, doc, lang, all_docs):
    problems = []
    pal = doc["palette"]
    W, D, Hh = dims(doc)
    chain = chain_of(bid)
    for key, want in (("stage", chain.stages[doc["level"]]), ("category", chain.category),
                      ("unlocks", chain.unlocks), ("roles", chain.roles)):
        if doc.get(key) != want:
            problems.append("%s %r, not %r" % (key, doc.get(key), want))
    if doc.get("stage") == "founding":
        problems.append("a mod building is never a Starter Works")
    if not doc.get("materials"):
        problems.append("no materials")
    if W > MAX_W or D > MAX_W or Hh > MAX_H:
        problems.append("size %dx%dx%d over %dx%dx%d" % (W, D, Hh, MAX_W, MAX_W, MAX_H))
    for k, s in pal.items():
        if len(k) != 1:
            problems.append("palette key %r" % k)
        b = block_id(s)
        if b in MOD_AIR:
            continue
        nsp, name = b.split(":", 1)
        if nsp not in ALLOWED_NS:
            problems.append("impure block %s" % b)
        elif nsp == OWN and not (os.path.exists(os.path.join(BLOCKSTATES, name + ".json"))
                                 and os.path.exists(os.path.join(ITEMS, name + ".json"))):
            problems.append("unknown NeroAgriculture block or block without an item: %s" % b)
        elif nsp == OWN and name in OWN_BLOCK_ENTITIES and not (chain is MESS_HALL and b in MACHINES):
            problems.append("NeroAgriculture block with a block entity: %s" % b)
        elif nsp == "nerolandcore" and name not in CORE_BLOCKS:
            problems.append("unchecked Neroland Core block %s" % b)
        elif nsp == "nerocolonies" and name not in COLONY_BLOCKS:
            problems.append("unexpected NeroColonies block %s" % b)
    for m in doc.get("materials", []):
        if m["item"].split(":", 1)[0] not in ALLOWED_NS:
            problems.append("impure material %s" % m["item"])
        if m.get("count", 0) <= 0:
            problems.append("material %s with no count" % m["item"])
    up = doc.get("upgrade_to")
    if up:
        if not up.startswith(OWN + ":"):
            problems.append("upgrade_to %s leaves the namespace" % up)
        target = all_docs.get(up.split(":", 1)[1])
        if target is None:
            problems.append("upgrade_to %s missing" % up)
        else:
            tw, td, _ = dims(target)
            if tw < W or td < D:
                problems.append("upgrade_to %s shrinks" % up)
    g = grid_of(doc)
    for x in range(W):
        for z in range(D):
            s = g.get((x, 0, z))
            if s is None or block_id(s) in MOD_AIR:
                problems.append("floor hole at %d,%d" % (x, z))
    for (x, y, z), s in g.items():
        if y == 0 or block_id(s) in MOD_AIR:
            continue
        if not any((g.get(p) is not None and block_id(g[p]) not in MOD_AIR) for p in (
                (x + a, y + b2, z + c2) for a in (-1, 0, 1) for b2 in (-1, 0, 1) for c2 in (-1, 0, 1)
                if (a, b2, c2) != (0, 0, 0))):
            problems.append("%s at %d,%d,%d floats" % (block_id(s), x, y, z))
    if not any(block_id(s) in LIGHTS for s in pal.values()):
        problems.append("no light")
    dark = dark_cells(doc, g)
    if dark:
        problems.append("%d roofed standing cells at block light 0, e.g. %d,%d,%d" % ((len(dark),) + dark[0]))
    seen, g = walk(doc)
    if not seen:
        problems.append("no south (+Z) entrance")
    for (x, y, z), s in g.items():
        if block_id(s) not in REACHABLE:
            continue
        near = any((x + dx, y + dy, z + dz) in seen for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1))
                   for dy in (-1, 0, 1))
        if not near:
            problems.append("%s at %d,%d,%d cannot be reached on foot" % (block_id(s), x, y, z))
    if doc["name"] not in lang:
        problems.append("display name %s missing from en_us" % doc["name"])
    return problems


def fitted_cells(doc, plot_w, plot_d):
    """Every fitted cell as (state, plot x, y, plot z): the level centred on X, flush with the south edge."""
    W, D, _ = dims(doc)
    x0, z0 = (plot_w - W) // 2, plot_d - D
    return {(s, x + x0, y, z + z0) for (x, y, z), s in grid_of(doc).items() if block_id(s) in FIXTURES}


def count(doc, blocks):
    return sum(1 for s in grid_of(doc).values() if block_id(s) in blocks)


def check_chain(chain, docs):
    """A lower level's fitted cells stand, in the same state, in every higher level; the bill rises."""
    problems = []
    pw, pd, _ = dims(docs[chain.bid(3)])
    if (pw, pd) != PLOT:
        problems.append("%s: the plot is %dx%d, not %dx%d" % (chain.prefix, pw, pd, PLOT[0], PLOT[1]))
    for lower in LEVELS:
        for upper in LEVELS:
            if upper <= lower:
                continue
            a = fitted_cells(docs[chain.bid(lower)], pw, pd)
            b = fitted_cells(docs[chain.bid(upper)], pw, pd)
            if not a <= b:
                problems.append("%s: fittings move in %s: %s" % (chain.bid(lower), chain.bid(upper), sorted(a - b)))
    for level in LEVELS[1:]:
        doc, below = docs[chain.bid(level)], docs[chain.bid(level - 1)]
        if sum(m["count"] for m in doc["materials"]) <= sum(m["count"] for m in below["materials"]):
            problems.append("%s: the bill does not rise" % chain.bid(level))
    return problems


def check_nursery(docs):
    """Each level has a Farm Station and more planters than the level below."""
    problems = []
    for level in LEVELS:
        bid = SEED_NURSERY.bid(level)
        if count(docs[bid], {FARM_STATION}) != 1:
            problems.append("%s: not exactly one Farm Station" % bid)
        if level > 1 and count(docs[bid], PLANTERS) <= count(docs[SEED_NURSERY.bid(level - 1)], PLANTERS):
            problems.append("%s: no more planters than the level below" % bid)
    return problems


def check_mess_hall(docs):
    """One Galley Stove from level II with a Field Generator touching it, more Prep Counters per level, and a
    tending file that names exactly the levels with a stove and only machines each of them places."""
    problems = []
    with_stove = []
    for level in LEVELS:
        bid = MESS_HALL.bid(level)
        g = grid_of(docs[bid])
        stoves = [p for p, state in g.items() if block_id(state) == STOVE]
        generators = [p for p, state in g.items() if block_id(state) == GENERATOR]
        wanted = 1 if level >= 2 else 0
        if len(stoves) != wanted or len(generators) != wanted:
            problems.append("%s: %d stoves and %d generators, not %d" % (bid, len(stoves), len(generators), wanted))
        elif wanted:
            with_stove.append("%s:%s" % (OWN, bid))
            if sum(abs(a - b) for a, b in zip(stoves[0], generators[0])) != 1:
                problems.append("%s: the generator does not touch the stove" % bid)
        if level > 1 and count(docs[bid], {COUNTER}) <= count(docs[MESS_HALL.bid(level - 1)], {COUNTER}):
            problems.append("%s: no more Prep Counters than the level below" % bid)
    tending = tending_doc()
    if tending["buildings"] != with_stove:
        problems.append("tending buildings %r, not %r" % (tending["buildings"], with_stove))
    if {machine["block"] for machine in tending["machines"]} != MACHINES:
        problems.append("the tending file does not cover exactly the hall's machines")
    return problems


def check_crops(docs):
    """The crops file names exactly the Seed Nursery chain and only NeroAgriculture's plain Prospora."""
    problems = []
    if not os.path.exists(CROPS_FILE):
        return ["the crops file %s is missing" % os.path.relpath(CROPS_FILE, ROOT)]
    with open(CROPS_FILE, encoding="utf-8") as f:
        crops = json.load(f)
    want = ["%s:%s" % (OWN, bid) for bid in SEED_NURSERY.bids()]
    if crops.get("buildings") != want:
        problems.append("crops file buildings %r, not %r" % (crops.get("buildings"), want))
    for crop in crops.get("crops", []):
        for key in ("seed", "crop"):
            if not str(crop.get(key, "")).startswith(OWN + ":"):
                problems.append("crops file %s %r outside %s" % (key, crop.get(key), OWN))
        name = str(crop.get("crop", "")).split(":", 1)[-1]
        if name in OWN_BLOCK_ENTITIES:
            problems.append("crops file crop %s has a block entity" % crop.get("crop"))
        if not os.path.exists(os.path.join(BLOCKSTATES, name + ".json")):
            problems.append("crops file crop %s has no blockstate" % crop.get("crop"))
        seed = str(crop.get("seed", "")).split(":", 1)[-1]
        if not os.path.exists(os.path.join(ITEMS, seed + ".json")):
            problems.append("crops file seed %s has no item" % crop.get("seed"))
    if not crops.get("crops"):
        problems.append("crops file lists no crop")
    return problems


def load_lang():
    with open(LANG, encoding="utf-8") as f:
        return json.load(f)


def summary(docs):
    print("%-15s %-8s %-8s %-7s %5s %s" % ("id", "category", "stage", "WxDxH", "bill", "fittings"))
    for bid in sorted(docs):
        d = docs[bid]
        W, D, Hh = dims(d)
        parts = []
        for label, blocks in (("stations", STATIONS), ("planters", PLANTERS), ("racks", {RACK}),
                              ("counters", {COUNTER}), ("machines", MACHINES), ("lights", {LIGHT})):
            if count(d, blocks):
                parts.append("%d %s" % (count(d, blocks), label))
        print("%-15s %-8s %-8s %-7s %5d %s" % (bid, d["category"], d["stage"], "%dx%dx%d" % (W, D, Hh),
                                               sum(x["count"] for x in d["materials"]), ", ".join(parts)))


# --------------------------------------------------------------------------- the Mess Hall's other files

def stock(item, keep, reserve, **more):
    return dict({"item": "minecraft:" + item, "keep": keep, "reserve": reserve}, **more)


def tending_doc():
    """What an Engineer brings and takes. Levels without a stove are left out: a tended machine must stand in every
    building the file names. Field Stew takes two potatoes, a carrot and a beetroot."""
    return {
        "buildings": ["%s:%s" % (OWN, MESS_HALL.bid(level)) for level in LEVELS if level >= 2],
        "machines": [
            {"block": STOVE,
             "inputs": [stock("potato", 16, 32), stock("carrot", 8, 32), stock("beetroot", 8, 16)],
             "outputs": [{"item": na("field_stew")}], "budget": 32},
            {"block": GENERATOR, "fuel": [stock("coal", 8, 16)], "budget": 8},
        ],
    }


def tending_text():
    doc = tending_doc()
    lines = ["{", '  "buildings": %s,' % json.dumps(doc["buildings"]), '  "machines": [']
    for i, machine in enumerate(doc["machines"]):
        lines.append("    {")
        keys = list(machine)
        for j, key in enumerate(keys):
            comma = "," if j < len(keys) - 1 else ""
            value = machine[key]
            if isinstance(value, list):
                lines.append("      %s: [" % json.dumps(key))
                lines.extend("        %s%s" % (json.dumps(v), "," if n < len(value) - 1 else "")
                             for n, v in enumerate(value))
                lines.append("      ]" + comma)
            else:
                lines.append("      %s: %s%s" % (json.dumps(key), json.dumps(value), comma))
        lines.append("    }" + ("," if i < len(doc["machines"]) - 1 else ""))
    return "\n".join(lines + ["  ]", "}"]) + "\n"


def morale_text():
    lines = ["{", '  "buildings": [']
    for level in LEVELS:
        entry = {"building": "%s:%s" % (OWN, MESS_HALL.bid(level)), "bonus": MORALE[level]}
        lines.append("    %s%s" % (json.dumps(entry), "," if level < LEVELS[-1] else ""))
    return "\n".join(lines + ["  ]", "}"]) + "\n"


# What the Cooks make by hand. Bread, steaks and baked potatoes are there for the Crew Feast.
CRAFTS = (na("ration_wrap"), na("cookbook"), "minecraft:bread")
SMELTS = ("minecraft:cooked_beef", "minecraft:baked_potato")
# The stove's dishes that need only ordinary goods. The others take engineered or alien crops, which are told apart by
# the species on the item, and a making file can name an item only.
DISHES = ("field_stew", "harvest_pie", "mushroom_risotto", "crew_feast")
STOVE_ENERGY = 12              # kitchen.energy_per_tick, the default


def dish_run(dish):
    """One batch on the stove, read from the dish's own file: its ingredients, servings and time."""
    with open(os.path.join(MEALS, dish + ".json"), encoding="utf-8") as f:
        meal = json.load(f)
    return {"inputs": [{"item": line["item"], "count": line.get("count", 1)} for line in meal["ingredients"]],
            "output": {"item": meal["result"], "count": meal["serves"]}, "energy": meal["time"] * STOVE_ENERGY}


def making_text(levels, lists):
    lines = ["{", '  "buildings": %s,' % json.dumps(["%s:%s" % (OWN, MESS_HALL.bid(level)) for level in levels]),
             '  "trade": "nerocolonies:cook",']
    for i, (key, values) in enumerate(lists):
        lines.append("  %s: [" % json.dumps(key))
        lines.extend("    %s%s" % (json.dumps(v), "," if n < len(values) - 1 else "") for n, v in enumerate(values))
        lines.append("  ]" + ("," if i < len(lists) - 1 else ""))
    return "\n".join(lines + ["}"]) + "\n"


def check_making(docs):
    """Every level named for the stove has one, and everything of this mod that is crafted has a recipe and an item."""
    problems = []
    for level in LEVELS:
        if bool(count(docs[MESS_HALL.bid(level)], {STOVE})) != (level >= 2):
            problems.append("mess_hall_stove.json does not name exactly the levels with a stove")
    for item in CRAFTS:
        name = item.split(":", 1)[1]
        if not item.startswith(OWN + ":"):
            continue
        path = os.path.join(RECIPES, name + ".json")
        if not os.path.exists(path):
            problems.append("making: %s has no recipe" % item)
            continue
        with open(path, encoding="utf-8") as f:
            recipe = json.load(f)
        if not recipe["type"].startswith("minecraft:crafting_") or recipe["result"]["id"] != item:
            problems.append("making: %s is not crafted" % item)
    for dish in DISHES:
        name = dish_run(dish)["output"]["item"].split(":", 1)[1]
        if not os.path.exists(os.path.join(ITEMS, name + ".json")):
            problems.append("making: dish %s has no item" % dish)
    return problems


def build():
    docs = {}
    for chain in CHAINS:
        lower_states = []
        for level in LEVELS:
            doc = light_up(chain, level, chain.room(level), lower_states)
            docs[chain.bid(level)] = doc
            lower_states = list(grid_of(doc).values())
    return docs


def main(argv):
    check_only = "--check" in argv
    docs = build()
    texts = {os.path.join(OUT_DIR, bid + ".json"): dumps(doc) for bid, doc in docs.items()}
    texts[TENDING_FILE] = tending_text()
    texts[MORALE_FILE] = morale_text()
    texts[HAND_FILE] = making_text(LEVELS, [("crafts", CRAFTS), ("smelts", SMELTS)])
    texts[STOVE_FILE] = making_text([level for level in LEVELS if level >= 2],
                                    [("makes", [dish_run(dish) for dish in DISHES])])
    drift = 0
    if check_only:
        for path, text in sorted(texts.items()):
            if not os.path.exists(path) or open(path, encoding="utf-8").read() != text:
                print("DRIFT %s" % os.path.relpath(path, ROOT))
                drift += 1
        if os.path.isdir(OUT_DIR):
            for f in sorted(os.listdir(OUT_DIR)):
                if f.endswith(".json") and os.path.join(OUT_DIR, f) not in texts:
                    print("DRIFT %s (no longer generated)" % os.path.relpath(os.path.join(OUT_DIR, f), ROOT))
                    drift += 1
    else:
        os.makedirs(OUT_DIR, exist_ok=True)
        for f in os.listdir(OUT_DIR):
            if f.endswith(".json") and os.path.join(OUT_DIR, f) not in texts:
                os.remove(os.path.join(OUT_DIR, f))
        for path, text in texts.items():
            os.makedirs(os.path.dirname(path), exist_ok=True)
            with open(path, "w", encoding="utf-8", newline="\n") as f:
                f.write(text)
        print("wrote %d blueprints, a tending file, a morale file and two making files" % len(docs))
    for path in texts:
        if os.path.exists(path):
            with open(path, encoding="utf-8") as f:
                json.load(f)
    lang = load_lang()
    names = {"blueprint.neroagriculture.%s" % chain.bid(level): chain.name(level) for chain in CHAINS
             for level in LEVELS}
    missing = 0
    for k, v in sorted(names.items()):
        if lang.get(k) != v:
            print("LANG en_us needs %s: %s" % (json.dumps(k), json.dumps(v)))
            missing += 1
    summary(docs)
    failed = drift + missing
    for bid in sorted(docs):
        for p in check(bid, docs[bid], lang, docs):
            print("ERROR %s: %s" % (bid, p))
            failed += 1
    chain_problems = [p for chain in CHAINS for p in check_chain(chain, docs)]
    for p in chain_problems + check_nursery(docs) + check_crops(docs) + check_mess_hall(docs) + check_making(docs):
        print("ERROR %s" % p)
        failed += 1
    print("%d blueprints, %d problems" % (len(docs), failed))
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
