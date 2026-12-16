# Irregular Tanks

**Connect face-adjacent Create fluid tanks across irregular shapes.**

Irregular Tanks is a [Create](https://modrinth.com/mod/create)-compatibility addon for Minecraft 1.21.1 (NeoForge). It lets any cluster of Create fluid tanks — no matter how oddly shaped — behave as **one single fluid storage**, so you can build L-shapes, T-shapes, staircases, or sprawling multi-controller structures without fighting the vanilla tank rules.

## Features

### 🔄 Tank networks
Every time a tank's fluid capability is queried, the mod flood-fills (breadth-first) across all face-adjacent fluid tanks and builds a **network**. All tanks in the network share one logical fluid inventory:

- Fill or drain **any tank** in the structure and the fluid comes from / goes to the whole group.
- The network's reported capacity is the **sum of all member tanks** (8,000 L per block).
- Pipes, pumps and filters can connect anywhere in the structure — the network exposes itself on every tank.

### ⚖️ Automatic balancing
Contents are **evenly redistributed** across the network every tick (server-side, controller tanks only). Fill one corner of a big irregular build and the fluid spreads uniformly through the whole structure — no half-full tanks left behind.

### 🧪 Mixed fluids handled safely
If the network holds more than one fluid type, each fluid is kept in its own logical tank inside the network — no accidental mixing, and draining only pulls from the matching fluid.

### 🎨 Cleaner connectivity visuals
Tanks render connection overlays **only against directly adjacent tanks**, instead of following Create's general (often surprising) connectivity rules. Large irregular builds look the way you'd expect.

### 🩹 Lid texture fix
Repairs Create's `fluid_tank_top_connected` / `fluid_tank_inner_connected` sprites client-side, so tank lids render fully on connected structures.

### 🔧 Safe structure changes
- Removing or breaking a tank instantly detaches it from its network — no dangling references.
- Placing or updating tanks rebuilds connectivity automatically.
- **Optional Sable integration:** if the [Sable](https://modrinth.com/mod/sable) assembly mod is installed, tank networks are split before a structure is moved and rebuilt correctly at the new location. Without Sable, the integration is simply skipped.

## Requirements

| Dependency | Version |
|---|---|
| Minecraft | 1.21.1 |
| NeoForge | 21.1.247+ |
| Create | 6.0.10 – 6.0.x |

Sable is **optional** (only improves behavior with schematic assembly).

## Installation

1. Install Minecraft 1.21.1 with NeoForge and Create 6.0.10+.
2. Drop `irregulartanks-1.3.0.jar` into your `mods` folder.
3. Build fluid tanks in any shape — they network automatically.

## Building from source

```bash
./gradlew build
```

The jar is produced in `build/libs/`. The build uses the Java 21 toolchain (auto-provisioned) and pulls Create's API jar from the Create maven repository.

## Credits

- [Create](https://modrinth.com/mod/create) by simibubi — the base mod this addon extends.
- Reconstructed and ported from the original `irregular_tanks` 1.2.0 build.

## License

All Rights Reserved — source is public for reference; please don't redistribute builds.