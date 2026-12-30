# Simulated Rivets

Just the **rivet** from [Create: Coasters Simulated](https://www.curseforge.com/minecraft/mc-mods/create-coasters-simulated) by SilverGold — none of the coaster tracks, carts, or balloons.

A rivet is placed on a block face and becomes its own little [Sable](https://modrinth.com/mod/sable) sub-level: whatever you attach to it can sit at any angle or offset from the grid. Perfect for skewed signs and decorations, and for holding sub-levels together.

- Tap/hold **Alt** during placement to rotate in 15° steps; hold Alt for precise 360° rotation (scroll for fine rotation).
- Hold **Ctrl** during placement to disable position snapping and place freely.
- Crafted from an iron sheet over an iron nugget (an iron ingot instead of the sheet when Create is not installed).

## Requirements

- Minecraft **1.21.1**, NeoForge **21.1.228+**
- [Sable](https://modrinth.com/mod/sable) **2.0.0+**
- [Create](https://modrinth.com/mod/create) **6.0.10+** is **optional**. With it, the rivet uses Create's rebindable Alt/Ctrl keys, placement outline, tooltip, and wrench handling, and crafts from an iron sheet. Without it, the same features run on vanilla fallbacks (physical Alt/Ctrl, own outline renderer and tooltip) and it crafts from an iron ingot.

Install on both client and server.

## Notes

- This is an extraction of the rivet feature from Create: Coasters Simulated **0.1.6** (MIT License; see [NOTICE](NOTICE)). It is not affiliated with SilverGold.
- The mod id is `simulatedrivets`, so it can be installed alongside Create: Coasters Simulated. If both are present you will have two rivet items; this mod's rivets still refuse balloon hosts and still get universal-drag compensation on cart sub-levels.
- It is **not** a drop-in replacement for worlds built with the original: existing `simulatedcoasters:rivet` blocks/items do not convert to `simulatedrivets:rivet`.
- One config option is kept from the original: `universalDragCompensationFraction` in `simulatedrivets-common.toml` (only relevant with coaster carts present).

## Building

```
./gradlew build
```

The jar lands in `build/libs/simulatedrivets-1.1.0.jar`. Create and Sable are pulled from their Mavens for compilation/dev runs and are not bundled. Add `-PwithCreate=false` to a dev run to test without Create.

## License

MIT. Original rivet code and assets © 2026 SilverGold; extraction and modifications © 2026 AshrielV. See [LICENSE](LICENSE) and [NOTICE](NOTICE).
