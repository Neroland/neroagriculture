# FAQ

**My crop is not growing. Why?**
Right-click it (shift) for a diagnostic readout showing the blocked reason — usually a closed progression
gate, the wrong grow-bed tier, low light, a hostile environment needing a
[greenhouse](Greenhouse-Construction.md), or a powered bed out of NF/nutrient. See
[Growth Conditions](Growth-Conditions.md).

**Where do I get Nutrient fluid for my grow beds?**
Craft a **Bioreactor** (shown as Oxygen Plant before 0.11.0), power it and feed it Biomass (3 Wheat + 1 Kelp).
Place beds against it, pipe the fluid in with a Universal or Fluid Duct, or carry it with a bucket.
Territe beds need none. See [Nutrient Fluid](Nutrient-Fluid.md).

**My ducts are not moving Nutrient. What do I check?**
Open the Bioreactor: its tank bar and status text show whether it is making Nutrient and whether it is
leaving. Then follow the pipe checks in [Nutrient Fluid](Nutrient-Fluid.md#troubleshooting). The most
common causes are an Item Duct or Energy Cable used for fluid, a duct face set to Disabled, or a duct
fluid filter holding the wrong sample.

**Do I need a greenhouse?**
Only when the world is hostile (Nether, End, terraformable regions) or the crop's tier is at/above the
configured controlled-environment threshold. Earth-tier crops grow in the open on a safe world.

**How do I get alien seeds?**
Discover them at the [Seed Research Bench](Seed-Research.md). Natural alien strains are found/discovered, not
synthesized; researched derived strains can be fabricated. See [Alien Crops](Alien-Crops.md).

**How do genetics spread?**
Genetics travel with seeds and crops. Adjacent mature crops with a breeding match can
[pollinate](Pollination.md) and drop a child seed; the [Genetics Station](Genetics.md) splices and upgrades
traits. All traits are capped (0–5 each, total 15).

**Is biofuel better than a real generator?**
No — it is a renewable baseload kept **below** an equivalent primary generator's ceiling by config, so it
supplements power without replacing dedicated generation. See
[Biofuel](Biofuel-and-Fragment-Blocks.md).

**Does terraforming change my world blocks?**
No. It only makes a bounded region habitable in Agriculture's environment model, and rolls back cleanly —
it never edits blocks or a planetary atmosphere. See [Terraforming](Terraforming.md).

**Does this mod need Nerospace or any other mod?**
No. It hard-depends only on Neroland Core. Every other integration is optional and dormant when absent. See
[Compatibility](Compatibility.md).

**My Galley Stove says "No dish uses exactly this". What is wrong?**
With no dish picked, the six slots must hold everything a dish needs and nothing else. Take out what does not belong, or
put a [Cookbook](Kitchens-and-Cooking.md#the-cookbook) in the stove and pick a dish it knows.

**My stove does not use the Pantry. Why?**
It only takes food from Pantries when a dish is picked. Also check that every block between them is a kitchen block and
that they touch face to face. See [Kitchens and cooking](Kitchens-and-Cooking.md#how-they-connect).

**No villagers come to my Serving Counter.**
They want meals, not raw food, and the till needs room for their emeralds. Each villager eats once a day, and a server can
turn guests off. See [Restaurant](Restaurant.md#villager-guests).

**What player data does it store?**
Only opt-out owner UUIDs of machines and Serving Counters, and Core-tracked milestones — no names. Anonymous crash reporting is
separate, carries no player data, and is on by default and opt-out (`telemetryEnabled = false` in
`config/neroagriculture.properties`). See [Privacy and Erasure](Privacy-and-Erasure.md).

See also: [Home](Home.md).
