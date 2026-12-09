# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

Surface Mushrooms (`surfacemushrooms`, by Serilum): a Minecraft mod (currently MC 26.4, Java 25) that lets mushrooms be placed and survive on any solid surface, at any light level, and stops them spreading. Multiloader build: Fabric, Forge and NeoForge from one shared `Common` module. Depends on the external "Collective" library (`com.natamus.collective`).

## Commands

```bash
./gradlew build                 # build all loaders (jars land in each module's build/libs)
./gradlew :Fabric:build         # a single loader (also :Forge, :NeoForge, :Common)
./gradlew :Fabric:runClient     # dev client, if the loader plugin exposes it
```

There are no tests and no lint config. Versions (Minecraft, loaders, Collective, Java) live in `gradle.properties`; `settings.gradle` pulls the `com.serilum.tether` plugin from `maven.serilum.com`. Note `rootProject.name` in `settings.gradle` embeds the version and should match the folder name (IDEA quirk).

## Architecture

- `Common/`: loader-agnostic logic. `MushroomBlockEvent.onMushroomPlace(...)` is the real feature: on right-click of a solid block while holding a mushroom with air above, it places the mushroom directly. It returns `false` to mean "handled, cancel the vanilla interaction". `ModCommon.init()` is currently empty.
- `Fabric/`, `Forge/`, `NeoForge/`: thin loader adapters. Each hooks its loader's right-click-block event and forwards to `MushroomBlockEvent`; NeoForge cancels the event, and Fabric registers via Collective's `CollectiveBlockEvents.BLOCK_RIGHT_CLICK`. New behaviour goes in Common, with only event wiring in the loaders.
- Mixins are split by where they can compile:
  - `Common` `MushroomSpreadMixin` (listed in `surfacemushrooms.mixins.json`) cancels `MushroomBlock.randomTick` to prevent spreading.
  - `Fabric` `MushroomBlockMixin` (listed in `surfacemushrooms.fabric.mixins.json`) overrides `canSurvive` so mushrooms survive on solid blocks. Only Fabric has this one, so check that the Forge/NeoForge paths get equivalent behaviour before assuming parity.
  - Mixin configs use `defaultRequire: 1`, so a bad target/method name fails at load. Add any new mixin class to the matching JSON.
- Build logic is in `buildSrc/` (`multiloader-common.gradle`, `multiloader-loader.gradle`), which every module applies. It also substitutes properties into `pack.mcmeta`, `fabric.mod.json` and `*.mixins.json` at resource processing, so edit versions in `gradle.properties` rather than those files.
