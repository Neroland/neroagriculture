# Terraforming

Terraforming makes a hostile region habitable for open-air farming. In NeroAgriculture it changes only the
mod's own **environment model** for a bounded area — it never rewrites world blocks or a planetary
atmosphere — so it is safe, reversible, and can never corrupt a save.

## For players

1. Place a **Terraforming Controller** at the centre of the area you want to convert.
2. Supply it with Nero Flux and Nutrient.
3. **Use a Terraforming Seed** on the controller to start the project.

The project advances through staged transitions (Seeded → Growing → Stabilising → Complete) at a
rate-limited pace, spending NF and Nutrient as it goes. Right-click the controller with an empty hand to
read its stage and progress. Once **Complete**, the bounded region around the controller becomes habitable
in Agriculture's environment model: crops below Orbite tier that needed a sealed [greenhouse](Greenhouse-Construction.md)
there can now grow in the open air. By default, crops of Orbite tier and higher need a sealed greenhouse
everywhere, also in the Overworld and on terraformed land. Optional [drone assistance](Automation.md), if a provider is installed, can
speed the work within bounded limits.

## Rolling back

**Sneak-right-click** the controller to roll the project back if you started it — the region override is
removed and the area returns to its natural (hostile) baseline. Breaking the controller also rolls the
project back. Because terraforming only toggles an environment override, rollback is instant and lossless.

## For administrators

- The whole feature is gated by `terraforming.enabled`; region radius and pacing are config values under
  `terraforming.*`.
- Projects respect the claim/ownership policy: with a claims mod present, only authorised players can start
  or advance a project, and the check **fails closed** when authorisation cannot be determined.
- Progress, completion and rollback are published as public terraforming events for Quests/Colonies/Events,
  and every stage change is mirrored on Neroland Core's event bus (below).

## Stage threshold event

Each time a project changes stage the controller fires a crossing on Neroland Core's `ThresholdEvents` bus
on channel **`neroagriculture:terraform_stage`**, so quest and event mods can react without any link to
this mod:

- **scope**: the dimension id, for example `minecraft:overworld`. Never the controller position, the
  project id or a player (POPIA/GDPR).
- **value** and **threshold**: the stage number — Seeded 1, Growing 2, Stabilising 3, Complete 4.
- **rising**: `true` for every forward step; `false` only when a project is rolled back to Dormant (0).

A NeroQuests server-scope quest can therefore wait for `min_value: 4` on this channel to mark the first
completed terraform in a world. The in-process `AgricultureApi` terraforming event, which does carry the
project's position for mods that need it, is unchanged.

## Griefing warning

Terraforming an area changes growth conditions for everyone who farms there. On shared servers, restrict it
with a claims/protection mod (the policy seam is honoured) and keep `terraforming.enabled` off in regions
you do not want altered. Only the project owner can start or sneak-roll-back a project; breaking the
controller (which admins can always do) removes the region entirely.

See also: [Growth Conditions](Growth-Conditions.md), [Greenhouse Construction](Greenhouse-Construction.md).
