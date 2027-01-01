# Colony Buildings: Seed Nursery and Mess Hall

NeroAgriculture brings two buildings to **NeroColonies** 1.0.0 or later: the Seed Nursery, where a colony grows Prospora,
and the [Mess Hall](#mess-hall), where it eats together.

## Seed Nursery

With **NeroColonies** installed, a colony can build a **Seed Nursery**: a small greenhouse where the colony's
Farmers work. Once a colony has one, its Farmers also grow
[Prospora](Resource-Seed-Economy.md) in the outer ring of their biggest fields, from the Prospora Seeds you put in
colony storage. Each ripe Prospora gives its seed back and one or two Territe Fragments, which go to colony
storage.

The building is data only. NeroAgriculture does not need NeroColonies, and without it nothing changes: no block,
recipe or item of NeroAgriculture is locked behind the building, and Prospora grows on your own farmland exactly
as before.

### How the colony builds it

The Seed Nursery is a mod building, so the colony builds it only from supplied materials and only once its whole
bill is in colony storage at the same time. It never holds up the colony's own buildings. Like any other building
it is upgraded in place, and an upgrade keeps every station, planter and rack where it stands.

| Level | Stage | Footprint | What it holds |
| --- | --- | --- | --- |
| Seed Nursery I | Settled | 9 x 7 | A Farm Station and three Territe Fragment Block planters |
| Seed Nursery II | Growing | 11 x 9 | Adds five Colonite Fragment Block planters and two seed racks of Crop Tower Frame |
| Seed Nursery III | Growing | 13 x 11 | Adds a Hydroponics Station, seven Orbite Fragment Block planters and two more seed racks |

Every level opens the **Farmer** trade (two places at levels I and II, three at level III). The walls and roof are
Greenhouse Frame and Greenhouse Glass on a Greenhouse Frame floor, with Void Crystal lights set into the floor, so
no mob spawns inside. The Farm Station and the Hydroponics Station are NeroColonies blocks; everything else is a
plain block with no block entity.

#### What each level costs

| Level | Bill |
| --- | --- |
| I | 56 Greenhouse Frames, 35 Greenhouse Glass, 4 Void Crystal Blocks, 3 Territe Fragment Blocks and a Farm Station |
| II | 79 Greenhouse Frames, 54 Greenhouse Glass, 6 Void Crystal Blocks, 5 Colonite Fragment Blocks and 4 Crop Tower Frames |
| III | 104 Greenhouse Frames, 78 Greenhouse Glass, 9 Void Crystal Blocks, 7 Orbite Fragment Blocks, 4 Crop Tower Frames and a Hydroponics Station |

An upgrade pays only for the stations, planters and racks it adds; the ones already standing are kept.

### Prospora in the colony's fields

The Seed Nursery ships a NeroColonies crops file that teaches a colony's Farmers one crop:

| Seed | Crop | Smallest field | Planting reserve |
| --- | --- | --- | --- |
| Prospora Seed | Prospora | Level 3 (13 x 13) | 16 |

- While the colony has a finished Seed Nursery of any level, its Farmers sow Prospora Seeds from colony storage in
  the outer ring of every level-3 field: 48 of a full field's 168 cells. The inner cells always grow food, and a
  ring cell grows food while no Prospora Seed is in storage.
- A Seed Nursery III has a level-3 field of its own. Other level-3 farm fields in the colony take Prospora too.
- Ripe Prospora (its last growth stage) is harvested and replanted with its own seed. The harvest goes to colony
  storage, so the crop keeps itself going and adds Territe Fragments to storage.
- When storage holds no Prospora Seed and none is growing in a ring cell, the colony's needs list asks for 16.
  Craft Prospora Seeds as usual (wheat seeds and two Territe Fragments) and put them in a Storage Crate or Colony
  Depot.

Only Prospora is taught. The resource crops grown on grow beds, and the food and alien crops, keep their material
or species in a block entity, so a colony never plants or harvests them.

### Things to know

- **Seeds are the colony's.** The Farmers plant Prospora only from colony storage; they never take seeds from you.
- **No tending file.** Nothing in the Seed Nursery needs feeding, and nothing in it is a power source.
- **Nothing about players is stored.** The building is ordinary blocks, and which crops a colony grows is worked
  out from its buildings each time.

## Mess Hall

The **Mess Hall** is the colony's dining room: long tables, a kitchen along the north wall and a skylight down the
middle. Nerans eat and meet there, it opens the **Cook** trade, and a finished hall lifts the morale of the whole
colony. It is built like the Seed Nursery: only from supplied materials, once the whole bill is in colony storage, and
upgraded in place.

| Level | Stage | Footprint | What it holds | Cooks | Morale |
| --- | --- | --- | --- | --- | --- |
| Mess Hall I | Settled | 9 x 7 | A serving line and two tables of Prep Counters | 2 | +2 |
| Mess Hall II | Growing | 11 x 9 | Adds a Galley Stove with a Field Generator beside it, and two more tables | 2 | +3 |
| Mess Hall III | Thriving | 13 x 11 | Adds a long table under the north wall | 3 | +4 |

Morale does not add up: only the best finished morale building of the colony counts.

### What each Mess Hall costs

| Level | Bill |
| --- | --- |
| I | 78 Greenhouse Frames, 13 Greenhouse Glass, 4 Void Crystal Blocks and 7 Prep Counters |
| II | 114 Greenhouse Frames, 18 Greenhouse Glass, 8 Void Crystal Blocks, 10 Prep Counters, a Field Generator and a Galley Stove |
| III | 159 Greenhouse Frames, 23 Greenhouse Glass, 9 Void Crystal Blocks and 7 Prep Counters |

An upgrade pays only for the counters and machines it adds; the ones already standing are kept.

### Field Stew for the colony

From level II an **Engineer** runs the galley. They bring the stove potatoes, carrots and beetroots and the generator
coal, all from colony storage, and carry the finished [Field Stew](Kitchens-and-Cooking.md#all-meals) back to it.

- The Engineer leaves some stock alone: 32 potatoes, 32 carrots, 16 beetroots and 16 coal stay in storage for others.
- The Field Generator feeds the stove beside it and nothing else. The stove also takes shared colony power, which lets
  it cook without a break.

### Ordering from the Mess Hall

With NeroColonies 1.13.0 or later you can order food at a colony's **Order Board** once it has a Mess Hall. Ask for a
number once, or have the colony keep some in stock. The Cooks make it from what is in colony storage, and you collect it
at the **Pickup Counter**.

| Level | You can order | What one batch takes | Makes | Energy |
| --- | --- | --- | --- | --- |
| I | Ration Wrap, Cookbook, Bread | The crafting recipe | As crafted | None |
| I | Steak, Baked Potato | The raw food | 1 | None |
| II | Field Stew | 2 Potatoes, 1 Carrot, 1 Beetroot | 4 | 2,880 |
| II | Harvest Pie | 3 Wheat, 1 Pumpkin, 1 Egg | 4 | 3,600 |
| II | Mushroom Risotto | 2 Wheat, 1 Brown Mushroom, 1 Red Mushroom | 3 | 2,880 |
| II | Crew Feast | 2 Steaks, 4 Baked Potatoes, 3 Bread, 3 Apples, 1 Pumpkin, 4 Sweet Berries | 1 | 7,200 |

- For a Crew Feast the colony makes the steaks, baked potatoes and bread first, if they are missing.
- The energy comes from the colony's shared power, for example from a NeroPower Power House. Without it these four dishes
  wait. The stove in the hall runs on its own generator and keeps cooking Field Stew into storage either way.
- Dishes with engineered or alien crops can't be ordered. Cook those yourself on a
  [Galley Stove](Kitchens-and-Cooking.md).

For pack makers: the files are `data/neroagriculture/nerocolonies/making/mess_hall.json` (made by hand, every level) and
`mess_hall_stove.json` (the stove's dishes, from level II). A datapack can replace either.

## In the gallery

The two buildings add no block or item, so they are not in NeroAgriculture's own `/neroagriculture gallery`.
NeroColonies' gallery shows them in its mod-building district.
