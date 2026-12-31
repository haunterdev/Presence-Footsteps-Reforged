# Presence Footsteps Reforged

A 1.12 port of [Presence Footsteps](https://www.curseforge.com/minecraft/mc-mods/presence-footsteps) by Hurricaaane
and Sollace, made from [Paint_Ninja's Forge version](https://modrinth.com/mod/presence-footsteps-forge).

Every block has its own footstep sounds. Stone is rough, planks creak, grass rustles, sand and snow crunch, and rain
makes every step wet.

This is a client side mod.

## What this version adds

- Rewritten block, mob and material lists, with polished and rough stone told apart.
- An option to leave footsteps to Dynamic Surroundings when it is installed.
- The `/pf` commands, for finding out what a block sounds like.

## Features

- More than 450 recordings, picked by the block under your feet and what grows on it.
- Walking and running have sounds of their own, and sneaking steps are silent.
- Mobs make the sounds of the block they walk on when they set off and stop.
- Set `locomotion` in the config to walk on four legs, or to fly with flapping wings.
- Wet steps in the rain.
- Blocks from other mods get the steps of their own material.
- Resource packs can replace the sounds and the block lists, in `assets/presencefootsteps/`.

## Commands

- `/pf toggle` turns an overlay on or off that names the sounds of the block you look at.
- `/pf report` writes every block and its sounds to a file in the `presence_footsteps_reforged` folder.
- `/pf reload` loads the sound lists again.

## Config

`config/presence_footsteps_reforged.cfg` has the volume of your own steps, other players' steps, running and wet
steps, which mobs and players make them, and `footstepAuthority`: set it to `DYNAMIC_SURROUNDINGS_ONLY` to leave footsteps to
Dynamic Surroundings.

## Requirements

- Forge 14.23.5.2860 or newer
- [MixinBooter](https://www.curseforge.com/minecraft/mc-mods/mixin-booter) 9.1 or newer

## Changes from the original

- Settings are in the config file, in place of a settings screen.

## Potential improvements

- Future MC compatibility: blocks from [Future MC](https://www.curseforge.com/minecraft/mc-mods/future-mc) get the steps
  of their material, and could get sounds of their own.

If you want that, or sounds for the blocks of another mod, open an issue.

## Building

```
./gradlew build
```

The jar lands in `build/libs/`. Requires JDK 8.

## License

MIT, the license of the Presence Footsteps version this port is made from. See [LICENSE](LICENSE).

Want a mod ported, or an old mod updated? Email me for a quote: thehaunterdev@gmail.com
