# Restaurant

The **Serving Counter** turns a kitchen into a restaurant. Stock it with meals, set a price, and players and villagers
come to eat.

![Serving Counters under an awning, with tables in front](https://raw.githubusercontent.com/Neroland/neroagriculture/main/wiki/images/restaurant.png)

Craft it from smooth stone, iron, a Territe Fragment and a barrel (see
[Crafting recipes](Crafting-Recipes.md#kitchen)). It has nine slots for dishes and a till with three slots.

## Run a counter

1. Place a Serving Counter. It is yours.
2. Put meals in the nine dish slots. Ordinary food works too, but villagers only want real meals.
3. Set the price with the buttons: 1, 10 or 100 up or down. It starts at 10 credits, and every dish on the counter costs
   the same.
4. Come back for the emeralds in the till.

![The Serving Counter as its owner sees it](https://raw.githubusercontent.com/Neroland/neroagriculture/main/wiki/images/serving_counter_owner_screen.png)

Pipes and hoppers can stock the dishes. They cannot take anything out: only the owner empties the till, by hand.
Breaking the counter drops everything in it.

### Whose counter is it?

The player who places the counter owns it. The owner sets the price, moves the dishes and empties the till; everybody
else can only buy. A counter without an owner belongs to the next player who opens it and is allowed to use that ground.

On a server that turned owner tracking off (`automation.track_owner`), counters have no owner. Then everybody can manage
every counter and take what is in it, so shops do not work there.

With the [NeroLink app](Link-Module.md) you can see your counters on your phone: the dishes left, what you sold and the
emeralds in the till. Prices and dishes are changed at the counter.

## Player customers

Other players open the counter and click a meal to buy one.

![The Serving Counter as a customer sees it](https://raw.githubusercontent.com/Neroland/neroagriculture/main/wiki/images/serving_counter_screen.png)

- **Credits:** the price is paid in credits and goes straight to the owner. This needs a mod that provides credits, such
  as NeroEconomy.
- **Or to a company:** see [Let a company run it](#let-a-company-run-it).
- **No credits on the server:** without such a mod, meals are free for players.
- **No surprises:** a customer pays the price they saw when they opened the counter. If it has changed since, nothing is
  sold and the screen closes so they can look again.

### Let a company run it

If you belong to a company, for example one founded with NeroEconomy, your counter can pay it instead of you. A strip above
the counter's screen says who is paid. Click the name to go through yourself and each of your companies.

![The owner's screen with "Paid to" and a company above it](https://raw.githubusercontent.com/Neroland/neroagriculture/main/wiki/images/serving_counter_company.png)

- Only the owner sees the strip and can change it. Customers are not told who gets the money.
- The credits players pay go to the company. Emeralds from villagers still go into the till.
- If the company closes or you leave it, the counter pays you again.
- When the counter gets a new owner, it starts without a company.

Without a mod that has companies, the strip is not there.

## Villager guests

Villagers near a counter with meals walk over and buy one. They pay in emeralds, which go into the till.

- An adult, awake villager within 12 blocks (4 up or down) can come. Each eats one meal a day.
- The counter invites one guest about every five seconds and serves up to 24 a day.
- **Variety pays.** The more different meals on the counter, the more a guest leaves:

| Different meals | Emeralds for each guest |
| --- | --- |
| 1 to 3 | 1 |
| 4 to 6 | 2 |
| 7 or more | 3 |

- A fresh meal and its packed form count as two different meals.
- Guests stop coming when the till has no room left for their emeralds.
- One guest in ten leaves a [Recipe Card](Kitchens-and-Cooking.md#the-cookbook) with a dish you may not know yet.

The Nerans of NeroColonies are guests as well. A data pack can add more creatures through the entity type tag
`neroagriculture:diners`.

## Settings

| Key | Default | Effect |
| --- | --- | --- |
| `restaurant.max_price` | `10000` | The highest price an owner can set, 0 to 30000 |
| `restaurant.villager_guests` | `true` | Villagers come to eat |
| `restaurant.guests_per_day` | `24` | Guests one counter serves in a day, 0 to 1000 |

## What a counter stores

- Its owner's player ID (UUID, never a name), unless owner tracking is off.
- The company it pays, if you chose one: the company's account number, not its name.
- Its price, how many dishes it has sold in total, and how many guests it has served today.
- The dishes and the till.

It never stores who bought a meal. Which villagers have eaten today is kept in memory until the server stops. See
[Privacy and erasure](Privacy-and-Erasure.md).

See also: [Kitchens and cooking](Kitchens-and-Cooking.md), [Configuration](Configuration.md).
