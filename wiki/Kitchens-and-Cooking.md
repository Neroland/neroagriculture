# Kitchens and Cooking

Turn your harvest into real meals. A kitchen is a small set of blocks that work together: a **Galley Stove** cooks,
a **Pantry** holds the food and **Prep Counters** make the work go faster. Meals fill you up better than their
ingredients, and most of them give an effect that lasts for minutes.

![A kitchen with two stoves, their Pantries and an island of Prep Counters](https://raw.githubusercontent.com/Neroland/neroagriculture/main/wiki/images/kitchen.png)

Want to sell what you cook? See [Restaurant](Restaurant.md).

## The kitchen blocks

| Block | What it does | Recipe |
| --- | --- | --- |
| Galley Stove | Cooks every dish. Runs on Nero Flux, 12 a tick while it cooks | `TCT` / `ISI` / `IRI` |
| Pantry | 27 slots for food and ingredients, shared by every stove in the kitchen | `ITI` / `IBI` / `III` |
| Prep Counter | Joins blocks into one kitchen and speeds up its stoves | `SSS` / `ITI` / `I I`, makes 2 |
| Serving Counter | Sells or gives away meals, see [Restaurant](Restaurant.md) | `SSS` / `ITI` / `IBI` |

The letters are explained on the [Crafting recipes](Crafting-Recipes.md#kitchen) page.

### How they connect

Kitchen blocks that touch face to face, beside or on top of each other, are one kitchen. There is nothing to link
and no fixed shape. All four blocks in the table join a kitchen together, and one kitchen can have up to 64 blocks. A
stove looks for changes every two seconds.

- **Pantries** feed every stove in their kitchen, as long as a dish is picked on the stove.
- **Prep Counters** each cut the cooking time by a tenth. The first four count, so the best kitchen cooks 40% faster.
- **Serving Counters** only join the blocks. The stove does not fill them; use a hopper, a pipe or your hands.

## Cook your first meal

1. Craft a **Galley Stove** and put a [Field Generator](Fabrication-Chain.md) next to it, with some coal inside. Any
   other Nero Flux source works too.
2. Put two potatoes, a carrot and a beetroot in the six ingredient slots.
3. Wait 12 seconds and take four bowls of **Field Stew** out of the output slot.
4. Eat one. You get Well Fed for three minutes.

![The Galley Stove screen](https://raw.githubusercontent.com/Neroland/neroagriculture/main/wiki/images/galley_stove_screen.png)

The stove tells you what it is waiting for:

| Message | What to do |
| --- | --- |
| Add ingredients to cook | The six ingredient slots are empty |
| No dish uses exactly this | Something in the slots does not belong to the dish, or something is missing |
| Ingredients are missing | The picked dish needs more than the stove and its Pantries hold |
| Needs power | Give the stove Nero Flux. The meal goes on where it stopped, once there is enough for two seconds |
| Not enough Ration Wraps | Add wraps until there is one for each serving, or take them all out |
| Take the meals out first | The output slot has no room for this dish |

## Find new dishes

There are two ways to use a stove.

**Any dish.** With nothing picked, the stove cooks whatever its six ingredient slots make. It needs everything the
dish asks for and nothing else beside it. Having more of an ingredient than needed is fine. Pantries are not used, so
an experiment never eats your stores, and nothing is used up when no dish fits. This is how you find dishes.

**A picked dish.** Put a [Cookbook](#the-cookbook) in the stove and pick one of the dishes it knows from the list. The
stove now cooks that dish again and again, with ingredients from its own slots and from every Pantry in the kitchen.
Take the book out and the stove goes back to any dish.

![The Pantry screen](https://raw.githubusercontent.com/Neroland/neroagriculture/main/wiki/images/pantry_screen.png)

## The Cookbook

![A Cookbook, a Recipe Card and a Ration Wrap](https://raw.githubusercontent.com/Neroland/neroagriculture/main/wiki/images/kitchen_items.png)

A **Cookbook** (a book, wheat and a Territe Fragment) remembers dishes. The dishes are written in the book itself, so
you can lend it, trade it or keep one in the kitchen for everybody.

- **Read it:** use the book. Dishes you have not found yet show a riddle that hints at their ingredients.
- **Fill it:** leave it in a stove. Every dish the stove finishes is written down.
- **Share it:** hold a Cookbook in each hand, sneak and use. Both books then hold the dishes of both.
- **Head chef:** a book with 12 dishes earns you the Head Chef milestone. It is noted when you use the book, copy it, or
  close the screen of the stove it is in.

A **Recipe Card** holds one dish. Use it with a Cookbook in your inventory and the dish is copied into the book; the
card is used up. One villager guest in ten leaves a card at your [Serving Counter](Restaurant.md#villager-guests).

![The Cookbook screen](https://raw.githubusercontent.com/Neroland/neroagriculture/main/wiki/images/cookbook_screen.png)

## All meals

This table gives every recipe away. If you would rather find them yourself, stop here and follow the hints in your
Cookbook.

![The fifteen meals](https://raw.githubusercontent.com/Neroland/neroagriculture/main/wiki/images/meals.png)

*Hunger* is in points: 20 is a full bar. *Time* is without Prep Counters.

| Meal | Ingredients | Serves | Time | Hunger | Saturation | Effect |
| --- | --- | --- | --- | --- | --- | --- |
| Field Stew | 2 Potatoes, 1 Carrot, 1 Beetroot | 4 | 12 s | 8 | 12.8 | Well Fed 3:00 |
| Harvest Pie | 3 Wheat, 1 Pumpkin, 1 Egg | 4 | 15 s | 10 | 16 | Well Fed 4:00 |
| Mushroom Risotto | 2 Wheat, 1 Brown Mushroom, 1 Red Mushroom | 3 | 12 s | 9 | 16.2 | Well Fed 4:00 |
| Sunfruit Salad | 2 Sunfruit, 1 Apple, 2 Sweet Berries | 3 | 6 s | 7 | 11.2 | Night Vision 8:00 |
| Emberroot Curry | 2 Emberroot, 1 Raw Chicken, 1 Potato | 3 | 15 s | 9 | 14.4 | Fire Resistance 6:00 |
| Magmagourd Soup | 1 Magmagourd, 2 Carrots, 1 Red Mushroom | 3 | 12 s | 8 | 12.8 | Haste II 5:00 |
| Frostberry Sorbet | 2 Frostberries, 2 Snowballs, 1 Sugar | 3 | 8 s | 6 | 7.2 | Freeze Immunity 8:00, Speed 2:00 |
| Glowcap Noodles | 2 Glowcaps, 2 Wheat, 1 Egg | 3 | 12 s | 9 | 14.4 | Night Vision 8:00, Haste 3:00 |
| Driftmelon Float | 1 Driftmelon, 2 Glow Berries, 1 Sugar | 2 | 6 s | 6 | 7.2 | Low-Gravity Adaptation 6:00, Jump Boost 2:00 |
| Lungmoss Broth | 2 Lungmoss, 1 Kelp, 1 Brown Mushroom | 3 | 12 s | 7 | 11.2 | Oxygen Efficiency 6:00, Water Breathing 6:00 |
| Oxyvine Wrap | 2 Oxyvine, 1 Bread, 1 Carrot | 3 | 8 s | 8 | 12.8 | Oxygen Efficiency 10:00 |
| Algae Crackers | 2 Earth Algae, 2 Wheat | 4 | 8 s | 5 | 6 | None |
| Sporepod Skewers | 2 Sporepods, 1 Raw Beef, 1 Stick | 3 | 12 s | 9 | 16.2 | Strength 3:00 |
| Gloomvine Gumbo | 2 Hybrid Gloomvine, 1 Raw Cod, 1 Potato, 1 Beetroot | 4 | 18 s | 10 | 18 | Resistance 3:00 |
| Void Chorus Tart | 2 Voidchorus, 1 Popped Chorus Fruit, 1 Sugar, 1 Egg | 3 | 15 s | 7 | 11.2 | Slow Falling 4:00, Regeneration 0:20 |
| Crew Feast | 2 Steaks, 4 Baked Potatoes, 3 Bread, 3 Apples, 1 Pumpkin, 4 Sweet Berries | 1 feast | 30 s | 8 a serving | 12.8 a serving | Well Fed 10:00 |

The special crops come from [Engineered foods](Engineered-Foods.md) and [Alien crops](Alien-Crops.md). The effects are
explained in [Food effects](Food-Effects.md). A meal with an effect can be eaten on a full stomach, and fresh meals
stack to 16.

### Crew Feast

The **Crew Feast** is a block. Set it down and everybody can take a serving, eight in all. You need to be hungry to eat
from it, and it is gone after the last serving. Break it before anyone has eaten and you get it back; a feast that has
been started drops nothing.

## Ration Wraps and packed meals

![The fifteen meals, packed](https://raw.githubusercontent.com/Neroland/neroagriculture/main/wiki/images/packed_meals.png)

Craft six **Ration Wraps** from two paper and one dried kelp, and put them in the wrap slot of the stove. The next batch
comes out packed and uses one wrap for each serving.

- Packed meals stack to 64 instead of 16. They are made for long trips.
- They feed you as well as a fresh plate, but their effects last three quarters of the time.
- A Crew Feast cannot be packed. It ignores the wraps and leaves them in the slot.

## Automate it

- **Into the stove:** pipes and hoppers bring ingredients and Ration Wraps. They keep each ingredient in one slot, so
  one crop cannot fill the stove, and they never touch the Cookbook.
- **Out of the stove:** only finished meals can be taken out.
- **Pantry:** pipes and hoppers can fill and empty it from every side.
- The stove uses the shared [side configuration](Side-Configuration.md).

A simple setup: a Harvester that feeds a Pantry, a stove with a picked dish, and a hopper from the stove into a Serving
Counter.

## Add a dish with a data pack

Each dish is one file: `data/<namespace>/neroagriculture/meals/<name>.json`. This one turns
Sunfruit, an egg and bread into two pumpkin pies:

```json
{
  "result": "minecraft:pumpkin_pie",
  "serves": 2,
  "time": 200,
  "ingredients": [
    {"species": "neroagriculture:food/earth_sunfruit", "count": 2},
    {"tag": "c:eggs"},
    {"item": "minecraft:bread"}
  ],
  "hint": "meal.mypack.sunfruit_pie.hint"
}
```

| Field | Meaning |
| --- | --- |
| `result` | The item that is made. It has to exist |
| `serves` | How many are made, 1 to 16 (default 1), but no more than one stack of the item holds |
| `time` | Cooking time in ticks, 20 to 12000 (default 200) |
| `ingredients` | One to six lines. Each has exactly one of `species`, `item` or `tag`, and a `count` from 1 to 16 (default 1). List an ingredient only once |
| `hint` | Optional translation key of the riddle. The default is `meal.<namespace>.<name>.hint` |

- A `species` line asks for engineered food or alien produce of that species.
- A bucket, bottle or bowl that an ingredient comes in is used up with it.
- A file with the same id in a later pack replaces the dish. A broken file is skipped and named in the server log.
- A server uses up to 250 dishes and sends them to its players, so clients do not need the data pack. The text of a hint
  comes from a resource pack.
- Only NeroAgriculture's own meals have a packed form.
- Add your food to the item tag `neroagriculture:meals` and villager guests will eat it too.

## Settings

`kitchen.energy_per_tick` sets the power a stove uses, from 0 to 100000 (default 12). See
[Configuration](Configuration.md#kitchens-and-restaurants).

See also: [Restaurant](Restaurant.md), [Food effects](Food-Effects.md), [Engineered foods](Engineered-Foods.md),
[Colony buildings](Colony-Seed-Nursery.md#mess-hall).
