<p align="center">
  <img src="docs/images/banner.webp" alt="Entomia: butterflies, a ladybug and fireflies over a flower meadow" width="100%">
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Minecraft-1.21.1-4f7a2a" alt="Minecraft 1.21.1">
  <img src="https://img.shields.io/badge/NeoForge-21.1-c9702a" alt="NeoForge 21.1">
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-5a6fa8" alt="MIT license"></a>
</p>

<p align="center">
  <b><a href="#meet-the-insects">Insects</a></b> &nbsp;&middot;&nbsp;
  <b><a href="#installing">Install</a></b> &nbsp;&middot;&nbsp;
  <b><a href="docs/WIKI.md">Wiki</a></b>
</p>


# Entomia

Entomia is a Minecraft mod that brings insects into the world as part of the ecosystem, not just as decoration. Each one borrows a real habit and turns it into something you can use, or something you have to work around.

## Meet the insects

<table>
<tr>
<td width="50%" valign="top"><img src="docs/images/butterflies.jpg" alt="Butterflies" width="100%"><br><b>Butterflies.</b> Eight species that pollinate your crops and lay caterpillars on their favourite plants.</td>
<td width="50%" valign="top"><img src="docs/images/aphids.jpg" alt="Aphids and ladybugs" width="100%"><br><b>Aphids and ladybugs.</b> Crowded fields with no flowers attract aphids. Ladybugs eat them, and you can carry one home in a bottle.</td>
</tr>
<tr>
<td width="50%" valign="top"><img src="docs/images/fireflies.jpg" alt="Fireflies" width="100%"><br><b>Fireflies.</b> They light up clean, wet places. Catch one and you have a small lamp.</td>
<td width="50%" valign="top"><img src="docs/images/moths.jpg" alt="Moths" width="100%"><br><b>Moths.</b> They head for your lights. A moth trap collects them for feed, bait or compost.</td>
</tr>
<tr>
<td width="50%" valign="top"><img src="docs/images/dung.jpg" alt="Dung beetles" width="100%"><br><b>Dung beetles.</b> They roll away what your cattle leave behind and give nearby crops a boost.</td>
<td width="50%" valign="top"><img src="docs/images/cicada.jpg" alt="Cicadas" width="100%"><br><b>Cicadas.</b> They buzz from tree trunks on warm days, and hush when you get close.</td>
</tr>
<tr>
<td width="50%" valign="top"><img src="docs/images/cricket.jpg" alt="Crickets" width="100%"><br><b>Crickets.</b> They sing at night. When they all stop, rain is coming.</td>
<td width="50%" valign="top"><img src="docs/images/farm.jpg" alt="A farm in balance" width="100%"><br><b>A farm in balance.</b> Mix your crops, plant flowers and let the ladybugs work.</td>
</tr>
</table>

**Earthworms** turn up when you hoe damp soil. Compost them, feed your chickens or take them fishing. An advancement tab walks you through everything, and the [wiki](docs/WIKI.md) has the details.

<sub>Screenshots taken in game with vanilla textures and no shaders, on scenes built for the shot, with light colour grading.</sub>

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
