# Entomia

<img src="src/main/resources/entomia.png" alt="A ladybug sitting on a leaf" width="128">

Entomia is a Minecraft mod that brings insects into the world as part of the ecosystem, not just as decoration. Each one borrows a real habit and turns it into something you can use, or something you have to work around.

Made for **Minecraft 1.21.1** with **NeoForge 21.1**.

## What's inside

- **Aphids** show up on crowded fields with no flowers around, and they cut into your harvest.
- **Ladybugs** eat those aphids. You can carry them to your farm in a glass bottle. A few of them are yellow.
- **Butterflies** come in eight species. They pollinate crops and lay caterpillars on their favourite plants.
- **Earthworms** turn up when you hoe damp soil. Compost them, feed them to chickens or take them fishing.
- **Dung beetles** roll away what your cattle leave behind and give nearby crops a boost.
- **Moths** head for your torches, and you can collect them with a moth trap.
- **Fireflies** light up clean, wet places. In a bottle they make a small lamp.
- **Crickets** sing at night and go quiet before it rains.
- **Cicadas** buzz from tree trunks on warm days.

There is also an advancement tab that walks you through all of it.

The [wiki](docs/WIKI.md) has the details: where to find each insect, what it does and how to make use of it.

## Installing

1. Install NeoForge for Minecraft 1.21.1.
2. Put the Entomia jar in your `mods` folder.
3. Start the game. The mod is needed on both the server and the client.

The game text is available in English and Italian.

## Configuration

You can change two things in `config/entomia-common.toml`:

| Option | Default | What it does |
|---|---|---|
| `aphidChance` | `0.03` | How likely aphids are to appear on a crowded crop |
| `dungInterval` | `6000` | Average number of ticks between one animal's droppings |

## Building from source

You need Java 21.

```
./gradlew build              # the jar ends up in build/libs
./gradlew runClient          # start the game with the mod loaded
./gradlew runGameTestServer  # run the automated tests
```

On Windows, use `.\gradlew` instead of `./gradlew`.

Models are in `art/` as Blockbench files. After editing the entity textures, run `python art/make_vanilla_style.py` (it needs Pillow) to apply the shading again.

## License

Entomia is released under the [MIT License](LICENSE), so you're free to use it, change it and include it in modpacks. Just keep the copyright notice.

The cricket recording is CC BY 3.0 and needs its own credit. See [CREDITS](docs/CREDITS.md).
