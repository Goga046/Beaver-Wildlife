# Beaver Wildlife — Fabric project

Target: Minecraft Java 26.4.1 · Fabric Loader 0.20.1 · Fabric API 0.170.1+26.4.1 · Java 25.

## Build status

This is a development source project, **not yet a verified playable release**. The previous prototype contains temporary rendering/audio placeholders and its Java source has not been compiled against the 26.4.1 toolchain. Do not put this ZIP into `mods` or rename it to `.jar`.

## Automated build

A GitHub Actions workflow is included in `.github/workflows/build.yml`. Once the source is pushed to a GitHub repository, the workflow provisions Java 25 and Gradle 9.8, runs `gradle clean build`, and publishes the resulting JAR as a workflow artifact. Pushing a tag such as `v1.0.0` also attaches the JAR to a GitHub Release.

**Important:** a successful CI compilation is not the same as gameplay QA. Before calling the mod a release, verify it launches in a clean Minecraft 26.4.1 + Fabric instance and test spawning, rendering, breeding, dam placement, loot and sounds.

## Current prototype features and known gaps

- Beaver entity registration and basic natural spawning are scaffolded.
- Log temptation/breeding and occasional log removal are scaffolded.
- Dam block placement is a simple prototype, not a river-shaping dam ecosystem.
- Loot table is empty, preserving experience only.
- Renderer still uses a pig-model fallback and must be replaced with a dedicated vanilla-style beaver model.
- Ambient/hurt/death sounds are placeholders; licensed beaver recordings and custom sound events are not included.
- Dedicated swim, gnaw, tail-slap, dam-building animations and family AI need implementation and runtime testing.

## Install after a verified build

Copy the built mod JAR and a matching Fabric API JAR into the Minecraft `mods` folder. Fabric Loader must already be installed for Minecraft 26.4.1. Install the mod on both client and server in multiplayer.
