# Nutrient Fluid

**Nutrient Solution** (Nutrient fluid) is what powered grow beds drink. Every powered bed, greenhouse with
crops inside, crop tower and terraforming project spends it alongside Nero Flux (NF). It does not occur in
the world: you make it in a **Bioreactor**.

> **Older versions:** before 0.11.0 the Bioreactor was shown as **Oxygen Plant**. It is the same block with
> the same recipe (`neroagriculture:oxygen_plant`), so existing machines keep working.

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

You can carry it or pipe it.

- **By bucket.** Use an **empty bucket** on the Bioreactor to draw a **Nutrient Bucket** (1,000 mB). Then
  use the Nutrient Bucket on a grow bed, greenhouse controller, crop tower controller or terraforming
  controller to tip it in. Only whole buckets move. If the Bioreactor holds less than 1,000 mB, or the
  target has less than 1,000 mB of room, you get a message on the action bar and nothing moves.
- **By pipe.** The Bioreactor does not push fluid out by itself, and beds do not pull it in. Use a fluid
  pipe or transfer block from another mod, and set the faces in each machine's
  [side configuration](Side-Configuration.md): fluid **output** on the Bioreactor and fluid **input** on
  the bed. Powered beds accept fluid on every side.

A bucket is fine for a few beds. For a row of beds, or a crop tower, pipe it.

## Troubleshooting

- **The bed screen says "No nutrient (from a Bioreactor)".** The bed's tank is empty. Refill it by bucket
  or check the pipe and both machines' side configuration.
- **The Bioreactor is not running.** Check that it has power, at least 2 Biomass, room in its tank, and an
  empty or part-filled waste slot.
- **The empty bucket did nothing.** The Bioreactor holds less than one bucket. Wait for a few more cycles.
- **Placing a Nutrient Bucket on the ground** makes a Nutrient pool, as with water. You can pick it up again
  with an empty bucket.

## Configuration

Server owners can change every number on this page. See [Configuration](Configuration.md):
`bioreactor.biomass_per_cycle`, `bioreactor.nutrient_mb_per_cycle`, `bioreactor.process_ticks`,
`bioreactor.waste_byproduct_percent`, `grow_beds.nutrient_per_growth_mb`, `greenhouse.nutrient_mb_per_crop`,
`terraforming.nutrient_mb_per_tick` and `machines.fluid_capacity_mb`.

See also: [Grow Beds](Grow-Beds.md), [Oxygen and Life Support](Oxygen-and-Life-Support.md),
[Side Configuration](Side-Configuration.md), [Crafting Recipes](Crafting-Recipes.md).
