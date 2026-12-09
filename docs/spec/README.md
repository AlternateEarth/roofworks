# Roofworks specification

What the mod does, how each part behaves, and why it was built that way. It describes the current
state (version **1.5.0**, not yet released). For the workflow and where things live, see
[CONTRIBUTING.md](../CONTRIBUTING.md).

| Page | Covers |
|------|--------|
| [01-overview.md](01-overview.md) | Purpose, scope, supported versions, design principles |
| [02-materials.md](02-materials.md) | The 20 roofing materials: look, source block, tool, fire, crafting |
| [03-blocks-and-shapes.md](03-blocks-and-shapes.md) | Block, stairs, slab and slope behaviour; corners; collision; drops and tags |
| [04-slope-rendering.md](04-slope-rendering.md) | The true-slope renderer, its geometry and UVs, and the per-version hooks |
| [05-glass.md](05-glass.md) | Glass Roof Tiles: translucency, face hiding, texture |
| [06-assets-and-data.md](06-assets-and-data.md) | The asset generator, texture rules, recipes and data formats |
| [07-multiversion.md](07-multiversion.md) | One source tree for 8 targets: Stonecutter, mappings, API differences |
| [08-tooling-and-release.md](08-tooling-and-release.md) | Screenshots, the Modrinth page, CI and releasing |
| [decisions.md](decisions.md) | Decision log: what was chosen, what was rejected, and why |
| [backlog.md](backlog.md) | Known limitations, open questions and proposals not yet built |

## Status at a glance

| Area | State |
|------|-------|
| 20 materials × 4 shapes (80 blocks) | Done |
| True slope rendering, hips and valleys | Done; checked in game on 26.2 Fabric, 1.21.1 and 1.21.11 NeoForge |
| Glass Roof Tiles, linked glass slopes | Done; checked in game on 26.2 Fabric |
| Modrinth page, icon, 54-image gallery | Done (`assets/modrinth/`) |
| Release 1.5.0 | Not yet tagged; publishing switched off (`DO_PUBLISH: "false"`) |

"Checked in game" means someone looked at it in a running client. The other targets build and
launch, but haven't been looked at for these features. See [backlog.md](backlog.md).
