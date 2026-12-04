# Create compatibility

NeroAgriculture ships a small amount of optional data for the
[Create](https://github.com/Creators-of-Create/Create) mod. It is plain data, not code: NeroAgriculture does not
depend on Create, and nothing changes when Create is not installed.

## What is added

A Create contraption picks blocks up and puts them down somewhere else, block entity data and all. Two
NeroAgriculture controllers are known to the world by where they stand, so they are in Create's
`create:non_movable` block tag and contraptions leave them in place:

| Block | Why it stays put |
|-------|------------------|
| Greenhouse Controller | It files the greenhouse's interior under its own position, and the greenhouse is validated around it. |
| Terraforming Controller | A finished project's habitable region is centred on the controller. Breaking the controller rolls the region back; a contraption would carry the finished project to a new place instead. |

Greenhouse Frame, Glass and Door blocks move normally: the controller checks its greenhouse again on its own
schedule, so a moved wall piece counts as a broken one. Grow beds, crop towers and the machines keep their state in
their own block entity and move normally.

To move one of the two controllers, break it and place it again, like without Create. Breaking a Terraforming
Controller still rolls back its region (see [Terraforming](Terraforming.md)).

NeroAgriculture adds no Create recipes: none of its crops or seeds has a one-step grinding product of its own.

## Versions

Create is available for Minecraft 1.20.1 (Forge, and Fabric through Create Fabric) and 1.21.1 (NeoForge). The tag
file ships in every NeroAgriculture build; on a game without Create it is simply never read.
