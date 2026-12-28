# Crafting recipes

Every NeroAgriculture block and base item is craftable in survival on a vanilla crafting table. Recipes
carry **no progression gate**; the fragment ladder paces them, because each tier's recipes want
fragments of that tier. Letters below are grid positions, read left to right, top to bottom.
`I` = Iron Ingot, `R` = Redstone Dust, `T` = Territe Fragment, `F` = Forgite Fragment,
`O` = Orbite Fragment.

The upgrade modules the machines take (Speed, Efficiency, Range, Capacity) are Neroland Core's and use Core's
recipes; see [Automation](Automation.md#upgrades-and-area-size).

## Start of the ladder (vanilla parts only)

| Result | Pattern | Key |
| --- | --- | --- |
| Field Generator | `ICI` / `IFI` / `IRI` | `C` Copper Ingot, `F` Furnace |
| Fragment Extractor | `IPI` / `CFC` / `IRI` | `P` Piston, `C` Copper Ingot, `F` Furnace |
| Territe Grow Bed | `ICI` / `DDD` / `III` | `C` Composter, `D` any dirt block |

Feed the extractor coal to obtain Territe Fragments, the first rung. Coal obtained by ordinary mining
works; a coal ore block also works when the common ore tag is available. The extractor needs an external
NeroFlux source. Place a Field Generator next to it and fuel it with coal or charcoal.

## Territe tier

| Result | Pattern | Key |
| --- | --- | --- |
| Fragment Infuser | `TRT` / `IBI` / `TRT` | `B` Blast Furnace |
| Seed Synthesizer | `TST` / `ICI` / `IRI` | `S` Wheat Seeds, `C` Crafting Table |
| Seed Research Bench | `TBT` / `ICI` / `III` | `B` Book, `C` Crafting Table |
| Auto Planter | `ISI` / `IDI` / `TRT` | `S` Wheat Seeds, `D` Dispenser |
| Harvester | `IHI` / `IDI` / `TRT` | `H` Iron Hoe, `D` Dispenser |
| Fertiliser Applicator | `IFI` / `IDI` / `TRT` | `F` Fertiliser, `D` Dispenser |
| Fertiliser Processor | `IBI` / `ICI` / `TRT` | `B` Bone Meal, `C` Composter |
| Greenhouse Frame (x8) | `ITI` / `T T` / `ITI` | |
| Greenhouse Glass (x8) | `GGG` / `GTG` / `GGG` | `G` Glass |
| Greenhouse Door (x3) | `GG` / `GG` / `FF` | `G` Greenhouse Glass, `F` Greenhouse Frame |
| Greenhouse Controller | `TGT` / `ICI` / `IRI` | `G` Greenhouse Glass, `C` Redstone Comparator |
| Crop Tower Frame (x4) | `I I` / `ITI` / `I I` | |
| Crop Tower Controller | `TFT` / `IHI` / `IRI` | `F` Crop Tower Frame, `H` Hopper |
| Prospora Seed | shapeless | Wheat Seeds + 2 Territe Fragment |
| Blank Seed | shapeless | Wheat Seeds + Paper + Territe Fragment |

## Kitchen

The first rung of the ladder is enough for a whole kitchen.

| Result | Pattern | Key |
| --- | --- | --- |
| Galley Stove | `TCT` / `ISI` / `IRI` | `C` Copper Ingot, `S` Smoker |
| Pantry | `ITI` / `IBI` / `III` | `B` Barrel |
| Prep Counter (x2) | `SSS` / `ITI` / `I I` | `S` Smooth Stone |
| Serving Counter | `SSS` / `ITI` / `IBI` | `S` Smooth Stone, `B` Barrel |
| Cookbook | shapeless | Book + Wheat + Territe Fragment |
| Ration Wrap (x6) | shapeless | 2 Paper + Dried Kelp |

Meals and the Crew Feast are cooked in a Galley Stove, not crafted; see
[Kitchens and cooking](Kitchens-and-Cooking.md#all-meals). Recipe Cards come from villager guests at a
[Serving Counter](Restaurant.md#villager-guests).

## Forgite tier

| Result | Pattern | Key |
| --- | --- | --- |
| Genetics Station | `FGF` / `IBI` / `IRI` | `G` Glass, `B` Brewing Stand |
| Pollination Beacon | `FHF` / `IGI` / `IRI` | `H` Honeycomb, `G` Glowstone Dust |
| Bioreactor (makes [Nutrient fluid](Nutrient-Fluid.md)) | `FKF` / `IGI` / `IRI` | `K` Kelp, `G` Glass |
| Biofuel Converter | `FMF` / `ICI` / `IRI` | `M` Biomass, `C` Cauldron |

## Orbite tier

| Result | Pattern | Key |
| --- | --- | --- |
| Terraforming Controller | `OGO` / `ICI` / `IRI` | `G` Glowstone, `C` Greenhouse Controller |
| Terraforming Seed | ` O ` / `BPB` / ` O ` | `B` Bone Meal, `P` Prospora Seed |

## Grow beds

Each bed is the bed below it surrounded by four fragments of the new tier, in a plus shape:
Forgite Grow Bed from a Territe Grow Bed, Orbite from Forgite, Colonite from Orbite, Voidite from
Colonite.

## Consumables

Fertiliser, Speed Fertiliser, Yield Fertiliser, Biomass and Crop Waste have simple vanilla-ingredient
recipes; see [Fertiliser](Fertiliser.md). The five tier fragments compact 9:1 into blocks and back; see
[Biofuel and fragment blocks](Biofuel-and-Fragment-Blocks.md). Resource seeds, charged seeds and
fragment conversions are machine recipes; see [Fabrication chain](Fabrication-Chain.md) and the
[Recipe viewers](Recipe-Viewers.md) page for JEI/EMI.
