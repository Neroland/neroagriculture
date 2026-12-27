# Automation — Auto Planter and Harvester

The **Auto Planter** and **Harvester** are NF-powered machines that work a square area of grow beds around
themselves, so a flat farm can run hands-free. Both use the same bounded, interval-batched engine and never
scan the whole area every tick or force-load chunks.

## How they work

Build a flat field of grow beds around the machine at the machine's own Y level. Each work interval the
machine processes a bounded number of columns from a rolling cursor:

- The **Auto Planter** looks for an empty bed with a spare space above it and plants a matching seed from its
  inventory, validating the same catalog, tier, gate and dimension rules as manual planting.
- The **Harvester** takes any mature crop in the area in place — the plant and its harvest history are
  preserved (no block replacement), and produce goes to its inventory or drops at the machine if full.

Work is phase-offset per position so neighbouring machines do not all fire on the same tick, a fixed number
of columns are handled per pass, unloaded columns are skipped, and each operation costs NF.

## Loading items and upgrades

Hoppers and pipes load seeds into an Auto Planter and pull produce from a Harvester through the machine's item
faces and Core [side configuration](Side-Configuration.md). You can also right-click the machine with a
seed, a fertiliser, or an upgrade module in hand to drop it straight into a free slot; right-click with an
empty hand to read the machine's status (mode, area size, NF, owner, speed).

## Upgrades and area size

Neroland Core's upgrade modules (`nerolandcore:speed_module`, `efficiency_module`, `range_module`,
`capacity_module`, crafted from Core's recipes) slot into every machine, as does any item a mod or data pack
adds to Core's `neroland:upgrades/*` item tags. **Range** modules step the work area 3×3 → 5×5 → 7×7 → 9×9
(clamped at 9×9). Range is the only module that changes these machines' work. Hover over an empty upgrade slot
to see which modules the machine accepts.

NeroAgriculture used to register its own Agriculture Speed and Efficiency Modules. Worlds that still hold
them load them as Core's Speed and Efficiency Modules automatically, wherever they sit: in a machine's
upgrade slots, a chest or a player's inventory.

## Ownership and claims

If owner tracking is enabled (config `automation.track_owner`, on by default), a machine records only the
placing player's UUID — never a name — so a claims/protection mod can authorise its edits. Fabrication
machines, grow beds and crop towers record their placer the same way. Progression checks use only
the recorded owner, never a nearby player. If the owner is offline or absent, player-gated work pauses;
operations with no player-specific gate can continue. Opening an older ownerless machine or tower records
the interacting player when tracking is enabled. With tracking disabled, player-gated automation cannot
resolve an owner; use manual play for those operations. A player-data erasure request clears the stored owner
from any loaded machine (and from unloaded ones when their chunks load — see
[Privacy](Privacy-and-Erasure.md)).

See also: [Kitchens and cooking](Kitchens-and-Cooking.md#automate-it), [Fertiliser](Fertiliser.md), [Side Configuration](Side-Configuration.md).
