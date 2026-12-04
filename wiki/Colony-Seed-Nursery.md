# Colony Seed Nursery

With **NeroColonies** installed, a colony can build a **Seed Nursery**: a small greenhouse where the colony's
Farmers work. Once a colony has one, and from NeroColonies 0.23 on, its Farmers also grow
[Prospora](Resource-Seed-Economy.md) in the outer ring of their biggest fields, from the Prospora Seeds you put in
colony storage. Each ripe Prospora gives its seed back and one or two Territe Fragments, which go to colony
storage.

The building is data only. NeroAgriculture does not need NeroColonies, and without it nothing changes: no block,
recipe or item of NeroAgriculture is locked behind the building, and Prospora grows on your own farmland exactly
as before.

## How the colony builds it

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

### What each level costs

| Level | Bill |
| --- | --- |
| I | 56 Greenhouse Frames, 35 Greenhouse Glass, 4 Void Crystal Blocks, 3 Territe Fragment Blocks and a Farm Station |
| II | 79 Greenhouse Frames, 54 Greenhouse Glass, 6 Void Crystal Blocks, 5 Colonite Fragment Blocks and 4 Crop Tower Frames |
| III | 104 Greenhouse Frames, 78 Greenhouse Glass, 9 Void Crystal Blocks, 7 Orbite Fragment Blocks, 4 Crop Tower Frames and a Hydroponics Station |

An upgrade pays only for the stations, planters and racks it adds; the ones already standing are kept.

## Prospora in the colony's fields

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

## Things to know

- **Seeds are the colony's.** The Farmers plant Prospora only from colony storage; they never take seeds from you.
- **No tending file.** Nothing in the Seed Nursery needs feeding, and nothing in it is a power source.
- **Nothing about players is stored.** The building is ordinary blocks, and which crops a colony grows is worked
  out from its buildings each time.

## In the gallery

The Seed Nursery adds no block or item, so NeroAgriculture's own `/neroagriculture gallery` is unchanged.
NeroColonies' gallery shows the Seed Nursery in its mod-building district, with a `Colony crops` line on its
label.
