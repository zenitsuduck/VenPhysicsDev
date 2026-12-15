# VenPhysics

Experimental voxel-fluid and bubble physics for **Minecraft 1.21.1 + NeoForge 21.1.268**.

**Current version: 0.3.0 — first in-game fluid prototype.**

## What's included

- A small 3D fluid grid with partial cell fill (0–1000 units).
- Conservative first-pass fluid transfers: gravity first, then lateral equalization.
- A first bubble model with buoyancy, drag, and basic water/solid boundary handling.
- `PhysicsWorld` to step fluids and bubbles together.
- JUnit tests for volume conservation, solid barriers, and world ticks.
- GitHub Actions workflow that runs tests and builds the NeoForge mod JAR.

## Important prototype limits

The first `WorldBridge` is now connected to the server tick. It samples a small region around each player every four ticks, runs the cellular solver, and writes ordinary water/air changes back into the world. This is experimental: vanilla fluid updates may still interfere, sources can drain inside the simulated area, and waterlogged blocks/oceans far from players are not supported. Test in a disposable world and keep backups. The solver is a simple cellular approximation, not full Navier–Stokes fluid dynamics.

## Build on GitHub

1. Create a repository named `VenPhysics`.
2. Extract this archive.
3. Open the inner `VenPhysics-0.3.0-GitHub` folder.
4. Upload **everything inside it** to the root of the GitHub repository. Do not upload the outer folder as an extra nested directory. Make sure `.github/workflows/build.yml` is included.
5. Commit to `main` (or `master`).
6. Open the repository's **Actions** tab. The workflow runs tests and builds the mod.
7. When it finishes successfully, open the workflow run and download the `VenPhysics-0.3.0` artifact. The mod JAR is inside.

No local Gradle installation is needed for the GitHub Actions build. GitHub Actions installs Java 21 and Gradle 9.2.1 automatically.

## Local development

Requirements: JDK 21 and Gradle 9.2.1. Run:

```bash
gradle test build
```

Launch a development client with:

```bash
gradle runClient
```

## Project layout

```text
src/main/java/com/zenduck/venphysics/
├── VenPhysics.java
├── engine/       # PhysicsWorld
├── fluid/        # FluidGrid and FluidSimulator
├── bubble/       # Bubble and BubbleSimulator
└── minecraft/    # WorldBridge to Minecraft blocks
```

## Roadmap

- [x] 0.2.0 — standalone mini-engine prototype
- [x] 0.2.1 — fix volume-conservation test
- [x] 0.3.0 — first experimental connection to Minecraft water blocks
- [ ] 0.3.1 — in-game test room, debug visualization, and safer source handling
- [ ] 0.4.0 — puddles, runoff, viscosity profiles
- [ ] 0.5.0 — active-cell scheduling and performance budget

## License

MIT. See [LICENSE](LICENSE).

## In-game prototype (0.3.0)

Version 0.3.0 adds the first experimental Minecraft world bridge. Every four server ticks it samples a small block volume around each player, runs the cellular fluid solver, and writes ordinary water/air results back into the world. This is an early prototype: water sources are finite in the simulated area, vanilla fluid behavior may still interact with it, and performance/gameplay balance are not final. Back up test worlds before trying it.

To test: install the 0.3.0 JAR on Minecraft 1.21.1 with NeoForge 21.1.268, create a disposable world, and pour water near the player. The simulation is local to the player and only processes ordinary water blocks and air; it does not yet support waterlogged blocks, oceans far from players, or other fluids.
