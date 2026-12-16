# Entomia Wiki

![Entomia](images/banner.webp)

Entomia adds insects to Minecraft 1.21.1 (NeoForge). Every one of them does something a real insect does, simplified so it's fun to play with.

- [Aphids](#aphids)
- [Ladybug](#ladybug)
- [Butterflies](#butterflies)
- [Earthworm](#earthworm)
- [Dung and dung beetle](#dung-and-dung-beetle)
- [Moth](#moth)
- [Firefly](#firefly)
- [Cricket](#cricket)
- [Cicada](#cicada)
- [Where and when insects appear](#where-and-when-insects-appear)
- [Advancements](#advancements)
- [Looking after your farm](#looking-after-your-farm)

## Aphids

![Aphids on wheat with a ladybug](images/aphids.jpg)

Aphids aren't creatures you can hit. They live on crops (wheat, carrots, potatoes and beetroot), and you'll spot them as little green bugs on the plants.

**When they appear.** Only on crops that are still growing, when at least 4 of the 8 plants around them are the same kind and there are no flowers within 4 blocks. The `aphidChance` option controls how often it happens.

**What they do**

- The plant grows about four times more slowly.
- It can slip back a growth stage.
- They spread to the plants next to it, unless there are flowers nearby.
- You get roughly half the harvest.

**How to deal with them**

- Plant flowers near the field.
- Mix different crops.
- Release some ladybugs.
- Pull up the affected plants.

## Ladybug

![Ladybugs over a farm](images/farm.jpg)

Found on grass in plains, sunflower plains, meadows, forests and flower forests.

Ladybugs fly from place to place and land when they have nothing to do. They look for crops with aphids and eat them. With no aphids around, they hang out near flowers. They keep away from spiders.

**Breeding.** After four meals a ladybug has a baby, as long as there are fewer than six of them nearby.

**Predators.** Spiders hunt them and frogs eat them. Chickens and parrots leave them alone, because in real life those bright colours tell birds that ladybugs taste awful.

**Ladybug in a bottle.** Use a glass bottle on a ladybug to catch it, then use it on a block to let it out where you need it. You get the bottle back, and a ladybug you release this way won't disappear when you walk off.

**Yellow ladybugs.** About 3 in 100 are yellow. The babies of a yellow one have a 1 in 4 chance of taking after their parent. They stay yellow in the bottle too.

## Butterflies

![Butterflies among flowers](images/butterflies.jpg)

Butterflies drift between flowers and crops. A visit to a growing crop can push it forward one stage. After three visits they leave a caterpillar on their host plant, if there's one within 4 blocks and the area isn't already crowded.

| Species | Where to find it | Host plant |
|---|---|---|
| Cabbage White | plains, forests, swamps, rivers | beetroot |
| Swallowtail | plains, meadows, savannas | carrots |
| Peacock | forests, taigas | ferns |
| Monarch | sunflower plains, savannas, flower forests | dandelions, sunflowers |
| Blue Morpho | jungles | vines, jungle leaves |
| Orange Tip | flower forests, meadows, birch forests | allium |
| Apollo | meadows, cherry groves, high ground | moss carpet |
| Camberwell Beauty | taigas, birch forests | birch leaves |

**Life cycle.** A caterpillar turns into a chrysalis after two minutes, and two minutes later a butterfly of the same species comes out.

**Watch your crops.** Caterpillars nibble their host plant. On carrots and beetroot this can set the crop back.

**Predators.** Chickens peck at caterpillars and chrysalises. Frogs eat caterpillars and butterflies.

## Earthworm

Hoe dirt or grass and you might turn one up. It's rare on dry ground, more likely near water and most likely in the rain.

- **Composting:** it almost always adds a layer.
- **Bait:** hold it in your other hand while fishing. Each fish you catch uses one, and half the time you get a second fish.
- **Chicken feed:** you can breed chickens with it.

## Dung and dung beetle

![A dung beetle rolling its ball](images/dung.jpg)

**Dung.** Cows, sheep, pigs and horses leave it on the grass every now and then, about once every five minutes each. You won't get more than four piles in one spot, and they weather away over time. You can pick them up and compost them. Turning off `mobGriefing` stops animals from leaving any.

**Dung beetle.** The smell brings them in. A beetle cuts out a ball, rolls it away and buries it, and crops within 2 blocks of that spot may grow a stage.

**Predators.** Frogs.

**Tip.** Keep your pasture next to your field.

## Moth

![Moths around a moth trap](images/moths.jpg)

Moths fly over meadows and woods at night, and they're drawn to bright lights such as torches and lanterns.

**Moth trap.** Craft it with a lantern in the middle and a piece of string on each of its four sides. It holds up to four moths. Right-click it with an empty hand to collect them.

A collected moth works as chicken feed, fishing bait (like the earthworm) or compost.

## Firefly

![Fireflies over a pond at dusk](images/fireflies.jpg)

Fireflies come out at night near water and away from artificial light, so seeing them is a good sign about the place. They flash as they float around, and they're gone by day.

**Firefly in a bottle.** Catch one with a glass bottle and you get a little lamp you can place anywhere.

## Cricket

![A cricket in the grass](images/cricket.jpg)

Crickets live in the grass and sing at night, faster in warm places. They fall silent about two minutes before rain. If they all stop at once, find a roof.

## Cicada

![A cicada on an oak trunk](images/cicada.jpg)

Cicadas cling to tree trunks and buzz on dry days. Get closer than 4 blocks and they stop. If their log is broken, they die.

## Where and when insects appear

Insects appear on the surface, between 12 and 48 blocks from you, in groups of one to three. Each species has its own limit.

| Insect | When | Notes |
|---|---|---|
| Ladybugs and butterflies | day | open sky, on grass |
| Moths | night | open sky, on grass |
| Fireflies | night | near water, away from lamps |
| Crickets | night | on grass |
| Cicadas | day | on tree trunks |
| Dung beetles | any time | drawn by dung |

The `doMobSpawning` game rule turns natural spawning off.

## Advancements

You'll find them in the **Entomia** tab.

| Advancement | How to get it |
|---|---|
| Unwanted Guests | Harvest a crop infested with aphids |
| Natural Remedy | Catch a ladybug in a glass bottle |
| Golden Rarity | Catch a yellow ladybug |
| Wings in the Meadow | Get close to a butterfly |
| Lepidopterist | Observe all eight butterfly species |
| Living Soil | Find an earthworm by hoeing |
| Nothing Goes to Waste | Collect the dung of a grazing animal |
| Night Light | Craft a moth trap |
| Moth to a Flame | Collect a moth from a trap |
| A Light in a Bottle | Catch a firefly |
| Better Than a Forecast | Be near crickets as they fall silent before rain |

## Looking after your farm

A packed field with no flowers invites aphids, and aphids mean a poor harvest. Flowers and ladybugs set things right. Spiders and frogs near the field will thin out your ladybugs, so keep the area well lit and think twice before building next to a swamp.

Sound recordings and their licenses are listed in [CREDITS](CREDITS.md).
