# Side Configuration

Every NeroAgriculture machine exposes its inputs and outputs through Neroland Core's shared side-config
system, so automation from hoppers, pipes and other mods works the same way across the whole ecosystem.

## Channels

Machines publish channels for the resources they use:

- **Item** — split into input and output slot groups. The Auto Planter accepts seeds as input; the Harvester
  offers produce as output; the Fertiliser Processor takes Biomass/Crop Waste in and gives Fertiliser out.
  The Galley Stove takes ingredients and Ration Wraps in and gives meals out.
- **Energy (NF)** — machines accept Nero Flux but never push it back out.
- **Fluid** — the Bioreactor and Biofuel Converter output their fluid on every face and accept none; the
  Bioreactor also pushes Nutrient into touching machines. Powered grow beds, the greenhouse controller,
  crop towers and the terraforming controller accept Nutrient (and only Nutrient) on every face and never
  give it back. See [Nutrient Fluid](Nutrient-Fluid.md) for which pipe carries what.

## Faces and direction

Each face of a machine can be set to pull, push, or stay idle for a channel. Because item groups are split
into input and output, a hopper under a Harvester pulls only finished produce, and a hopper feeding a
Auto Planter inserts only into seed slots — the machine will reject items that do not belong in that group. Grow
beds and the greenhouse controller accept energy and fluid but never output them.

The Pantry and the Serving Counter have no side settings. A Pantry can be filled and emptied from every side; a Serving
Counter can be filled from every side, and nothing can be piped out of it.

See also: [Automation](Automation.md), [Grow Beds](Grow-Beds.md).
