# Nutrient Fluid

**Nutrient Solution** (Nutrient fluid) is what powered grow beds drink. Every powered bed, greenhouse with
crops inside, crop tower and terraforming project spends it alongside Nero Flux (NF). It does not occur in
the world: you make it in a **Bioreactor**.

> **Older versions:** before 0.11.0 the Bioreactor was shown as **Oxygen Plant**. It is the same block with
> the same recipe (`neroagriculture:oxygen_plant`), so existing machines keep working. Before 0.11.1 it
> only let Nutrient out through its **bottom** face, and grow beds only took it in through their sides.
> Machines placed before 0.11.1 are moved to the new layout when the world loads.

## Who needs it

| Consumer | Nutrient use (default) |
| --- | --- |
| [Territe grow bed](Grow-Beds.md) | None. It is passive |
| Forgite, Orbite, Colonite and Voidite [grow beds](Grow-Beds.md) | 25 mB per growth step, plus 40 NF |
| [Crop tower](Crop-Towers.md) | The same as a powered bed, for each slot that grows |
| [Greenhouse controller](Greenhouse-Construction.md) | Scaled to the number of crops inside. Oxygen flora offset it |
| [Terraforming controller](Terraforming.md) | 2 mB per tick while a project runs |

The Prospora bootstrap crop on plain farmland, and every Territe crop, grow without any. You only need a
Bioreactor once you move up to a Forgite bed.

## Making it

1. **Craft Biomass**: shapeless, 3 Wheat and 1 Kelp.
2. **Craft a Bioreactor** (Forgite tier):

   | | | |
   | --- | --- | --- |
   | Forgite Fragment | Kelp | Forgite Fragment |
   | Iron Ingot | Glass | Iron Ingot |
   | Iron Ingot | Redstone | Iron Ingot |

3. **Power it** with Nero Flux. A [Field Generator](Fabrication-Chain.md) next to it works.
4. **Load Biomass** into its input slot by hand, or with a hopper or pipe.

By default each cycle takes 100 ticks (5 seconds) and 8 NF per tick. It turns 2 Biomass into 400 mB of
Nutrient, which is enough for 16 growth steps on a powered bed. Every fourth cycle it also puts out one
**Crop Waste**, which the Fertiliser Processor can use. The tank holds 8,000 mB (8 buckets).

The Bioreactor stops when its tank is full or its waste slot is full. It loses some value on purpose:
Biomass in is always worth more than Nutrient out, so the loop never makes something from nothing.

## Getting it into your beds

There are three ways. The first needs no pipes at all.

- **Put them side by side.** The Bioreactor pushes Nutrient into any grow bed, greenhouse controller,
  crop tower controller or terraforming controller touching it, on any face: the four sides, above and
  below. You can turn this off per face in its side configuration.
- **By bucket.** Use an **empty bucket** on the Bioreactor to draw a **Nutrient Bucket** (1,000 mB), then
  use it on a bed or controller to tip it in. Only whole buckets move. If the Bioreactor holds less than
  1,000 mB, or the target has less than 1,000 mB of room, the action bar says so and nothing moves.
- **By pipe.** Run a fluid-carrying pipe from any face of the Bioreactor to any face of each bed, the
  bottom included, so a pipe under a row of beds works.

### Which pipe for what

| You want to move | Use (NeroLogistics) | Not |
| --- | --- | --- |
| Nutrient fluid, Biofuel | **Universal Duct** or **Fluid Duct** | Item Duct, Energy Cable |
| Biomass, seeds, harvests, Crop Waste | **Universal Duct** or **Item Duct** | Fluid Duct, Energy Cable |
| Nero Flux (power) | **Energy Cable** | any duct: no duct carries power |

A Universal Duct carries items and fluid on the same line. Nothing carries power except an Energy Cable,
so a powered bed needs a cable (or a battery or generator touching it) as well as its Nutrient line.
Other mods' fluid pipes work too if they connect to standard fluid storage on your loader. They follow the
machine's own side settings, and a bed or controller accepts only Nutrient from them.

Each duct face has a mode you set with a **Configurator**: right-click a face to cycle it through
Disabled, Input (pull from the block), Output (push to the block) and IO (both, the default). The
defaults are right for Nutrient: leave the faces touching the Bioreactor and the beds on **IO**, or set
Bioreactor faces to **Input** and bed faces to **Output** if you want it explicit. A face set to
**Disabled** hides its arm, which is the quickest thing to look for.

A duct face's **fluid filter** passes every fluid while its sample slot is empty. If you put a sample in
it, make it a Nutrient Bucket, or that face will refuse Nutrient.

## Troubleshooting

Open the **Bioreactor**. The bar at the bottom shows its Nutrient tank, and the text beside "Inventory"
says what it is waiting for:

| It says | What to do |
| --- | --- |
| Running | Nothing. If the bar stays near empty, Nutrient is leaving as fast as it is made |
| Needs Biomass | Add at least 2 Biomass |
| Needs power | Connect Nero Flux with an Energy Cable, a battery or a generator |
| Tank full | Nutrient is not leaving. See the pipe checks below |
| Waste slot full | Take out the Crop Waste |
| Wrong fluid in tank | A pipe filled it with another fluid (before 0.11.1). Pipe it out to an empty tank |

Hover over the tank bar to see whether it is filling or draining.

If the Bioreactor is full but your beds are empty:

1. **Is the duct really touching both?** A duct arm only appears where it connects.
2. **Is it a fluid pipe?** An Item Duct or Energy Cable will connect visually to some machines but never
   moves fluid.
3. **Check the duct faces** with a Configurator: none of the faces against the Bioreactor or the beds
   should be Disabled.
4. **Check the duct's fluid filters**: an empty sample slot passes everything; any other sample blocks
   Nutrient.
5. **Check the bed's side configuration**: the bed's fluid faces should be Input. Beds placed before
   0.11.1 are moved to Input on every face when the world loads.

If the bed screen says **"No nutrient (from a Bioreactor)"** the bed's own tank is empty: the fluid is
not arriving. If the Bioreactor's tank is also empty and it says Running, you are using Nutrient as fast
as one Bioreactor makes it. Add a second one, or give it more Biomass.

**Placing a Nutrient Bucket on the ground** makes a Nutrient pool, as with water. You can pick it up
again with an empty bucket.

## Configuration

Server owners can change every number on this page. See [Configuration](Configuration.md):
`bioreactor.biomass_per_cycle`, `bioreactor.nutrient_mb_per_cycle`, `bioreactor.process_ticks`,
`bioreactor.waste_byproduct_percent`, `grow_beds.nutrient_per_growth_mb`, `greenhouse.nutrient_mb_per_crop`,
`terraforming.nutrient_mb_per_tick` and `machines.fluid_capacity_mb`.

See also: [Grow Beds](Grow-Beds.md), [Oxygen and Life Support](Oxygen-and-Life-Support.md),
[Side Configuration](Side-Configuration.md), [Crafting Recipes](Crafting-Recipes.md).
