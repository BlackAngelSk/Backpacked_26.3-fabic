# Changelog

## [3.5.1 → 3.5.2] Colorized icons, feeding fixes (actually applied)

- The 3.5.1 feeding fixes were missing from the build: the feeding filter grid is now really food-only, and "Feed When Hurt" really is full-width (no more clipped label).
- Augment icons: the original shapes are back, now colorized — farmhand green, funnelling/lightweaver amber, hopper/reforge steel, hide/quiver/lootbound/capacity brown, immortal gold, recall blue; empty stays neutral, giant keeps its gold ring, magnet stays red, feeding stays brown.

## [3.5.0 → 3.5.1] Icon refresh and feeding fixes

- All augment icons refreshed: the whole set (including magnet, capacity and feeding) is now redrawn in the mod's four-colour palette so the icons are consistent.
- Feeding filter grid now lists food only.
- Feeding menu: "Feed When Hurt" gets its own full-width row so the label is no longer clipped.

## [3.4.0 → 3.5.0] Feeding augment

- New **Feeding** augment: feeds the player automatically from food stored in the backpack, with settings similar to Sophisticated Backpacks' feeding upgrade.
- **Waste limit** setting (0%, 25%, 50%, 75%, 100%): controls how much of a food's hunger value may be wasted. The default of 50% only feeds once at least half of the food's value would be used.
- **Feed When Hurt**: feeds immediately when health is not full, even if the waste limit isn't reached (on by default).
- Food filter grid: an allow list of foods to feed; empty means any food. Foods with containers (bowls, bottles) return the container to the player.

## [3.3.1 → 3.4.0] Magnet augment

- New **Magnet** augment: pulls items from a 4 block radius towards the player and funnels them straight into the backpack — funnelling with a magnet range.
- Four collection modes: **All**, **Match Backpack** (only items that already exist in the backpack), **Allow List** and **Deny List**. The filter grid works the same way as funnelling's.
- Items owned by other players (pickup targets) and items still on pickup delay (freshly thrown) are never pulled in.

## [3.3.0 → 3.3.1] Five augment bays, funnelling fix

- Backpacks now have **five augment bays** (two more than before), unlocked the same way with experience levels.
- The **Capacity** augment is now capped: only three copies are active at once (maximum multiplier x8) and equipping a fourth copy is prevented.
- **Funnelling** now funnels every picked up item by default. Previously a freshly equipped augment funnelled nothing until items were individually activated — augments saved earlier are also affected and now funnel everything again. Populated filters still behave as allow/disallow lists.
- **Quiverlink**: re-verified end to end (projectile lookup + vanilla ammo consumption both work on Fabric and NeoForge) — no code change needed.
- `Augments#has` now checks every bay (the fourth bay was previously skipped, and the new fifth bay is covered too).

## [3.2.0 → 3.3.0] Capacity augment, shulker storage

- New **Capacity** augment: doubles the stack size of every backpack slot. It is stackable — each additional copy doubles it again (x2 → x4 → x8).
- Backpack contents now persist in a custom component with an extended stack count range (vanilla caps a serialized stack at 99 items), keeping the vanilla `minecraft:container` component mirrored whenever possible for tooltips and third party compatibility. Old saves migrate automatically.
- Shulker boxes can now be stored inside backpacks (still removable via the `bannedItems` config list).

## [3.1.4 → 3.2.0] Port to Minecraft 26.3

Ported from Minecraft 26.2 to 26.3 (Fabric + NeoForge).

- Updated stack: NeoForm 26.3-1, NeoForge 26.3.0.3-beta, Fabric API 0.160.6+26.3, Fabric Loader 0.19.5, Framework 0.13.27+26.3, JEI 31.23.0.130, moddev-gradle 2.0.147 (Loom pinned to 1.17.11, Gradle wrapper on 9.5.1).
- Input moved from GLFW to SDL: keybind and widget code now uses `InputConstants` (`KEY_B`, `KEY_V`, `KEY_ESCAPE`, `MOUSE_BUTTON_LEFT`); the cursor restore feature uses `SDLMouse#SDL_WarpMouseInWindow`.
- Rendering API migrated to Renderpearl: `com.mojang.blaze3d.pipeline.RenderPipeline` → `com.mojang.renderpearl.api.pipeline.RenderPipeline`, `com.mojang.blaze3d.textures.*` → `com.mojang.renderpearl.api.textures.*`; `PoseStack#mulPose` → `rotate`.
- Recipes, recipe unlock advancements, and loot tables are reloadable datapack registries as of 26.3. `RecipeGen` now exposes a `MultiRegistryBootstrap` (mirroring vanilla's recipe provider), the NeoForge data event registers them through `RegistrySetBuilder` + `createReloadableRegistryObjects`, and Fabric uses the new `FabricRecipeGen` built on Fabric's `FabricRecipeProvider`. The NeoForge `LootTableGen` uses the new no-argument `LootTableProvider` constructor and `LootTableSubProvider$Context` via `BlockLootSubProvider`.
- Block codecs and the `block_type` registry were removed from vanilla: dropped the `CODEC` field and `codec()` override from `ShelfBlock` and `BackpackDockBlock`.
- Swing and attack animation rework: `LivingEntity#swing(hand)` → `swing(hand, SwingAnimation, sendToSwingingEntity)`; `LivingEntity#getAttackAnim` → `getSwingAnimation`; death drops mark themselves with the new `Prediction.SERVER_ONLY` on `drop`.
- `RegistryCodecs` moved to `net.minecraft.core.registries.codec` and `homogeneousList` was renamed to `holderSet` (`BlockSnapshotPredicate`).
- `Pack.ResourcesSupplier#openPrimary` → `PackMetadataResources#openMetadata` (addon pack reader); `AddServerReloadListenersEvent` now exposes registries through `getServerResources().fullRegistries().lookup()`.
- `GuiGraphicsExtractor#tooltip` gained an `extraSpaceAfterFirstLine` boolean; `FriendlyByteBuf`'s collection helpers were removed, so `UnlockTracker` encodes its identifier set with explicit loops.
- NeoForge mod metadata: `logoFile` renamed to `iconFile`.
- Fixed "hold to unlock": mouse button checks updated for the 26.3 SDL input rework (`InputConstants#MOUSE_BUTTON_LEFT` is now `1`) — left clicks were compared against `0`, so holding on a locked slot never started (also affected drag-select and the customisation screen click).
- Backpack unlock challenges: entity predicates updated to the new `entity_type` sub-predicate (`type` was renamed in 26.3) and `biome` → `biomes` in the location predicate.

## [3.0.4 → 3.1.4] Port to Minecraft 26.2

Ported from Minecraft 26.1.2 to 26.2 (Fabric + NeoForge). Confirmed working: game launches and the backpack recipe unlocks and shows on the crafting table.

- Updated Framework dependency to 0.14.1+26.2 (published locally to mavenLocal; not available via GitHub Packages without GPR credentials).
- Migrated rendering code to the new deferred `SubmitNodeCollector` pipeline (`MultiBufferSource` was removed entirely): `GuiBackpackRenderer`, `FirstPersonEffectsRenderer`, `ShelfRenderer`, `BackpackDockRenderer`, and the Fabric/NeoForge render-event hooks (NeoForge's old `RenderLevelStageEvent.AfterOpaqueBlocks` moved to `SubmitCustomGeometryEvent`).
- Updated `net.minecraft.advancements.criterion` predicate/trigger references (imports *and* hardcoded mixin `@At` target descriptors) to their new `advancements.predicates` / `advancements.predicates.entity` / `advancements.triggers` packages.
- Replaced `EntityType` constants with the new `EntityTypes` holder class; added explicit `<Player>`/`<TraderLlama>` type witnesses where generic inference needed help.
- Replaced removed `BlockPos.getCenter()` / `getBottomCenter()` with `Vec3.atCenterOf()` / `Vec3.atBottomCenterOf()`.
- Replaced removed `Minecraft.screen` / `setScreen()` / `getToastManager()` with their `Minecraft.gui` equivalents (`Gui#screen()`, `Gui#setScreen()`, `Gui#hud#getChat()`, `Hud#toastManager()`).
- Replaced removed `IntrinsicHolderTagsProvider` with `TagsProvider`. Fabric's data generator mixes into vanilla `TagsProvider` and requires the instance to actually be a `FabricTagsProvider`, so added a Fabric-specific `FabricBlockTagGen extends FabricTagsProvider.BlockTagsProvider`; NeoForge keeps the shared `CommonBlockTagGen`.
- `GuiMixin`: `overlayMessageTime` field and `setOverlayMessage` moved from `Gui` to the new `Hud` class — retargeted the mixin to `Hud.class`.
- `BitmapProviderDefinitionMixin`: the `Glyph` constructor now wraps `NativeImage` in a new package-private `ImageDataHolder` type. Updated the `@At` target descriptor, and switched from `@ModifyArgs` to `@ModifyArg` (singular) so the generated handler only touches the one `int` "advance" param we modify, instead of needing to box every constructor parameter (which threw `IllegalAccessError` against the inaccessible `ImageDataHolder` type).
- Other smaller API renames: `GameRenderer#getMainCamera()` → `mainCamera()`, `GameRenderer#getLighting()` → `lighting()`, `LevelRenderer.getLightCoords` → `LightCoordsUtil`, `ParticleRenderType` constructor now takes a shorthand string too, Fabric Loom's `includeInternal` configuration removed.
- Catalogue integration disabled for local builds (not published anywhere reachable without GitHub Packages credentials).
- Ran `:fabric:runDatagen` / `:neoforge:runData` to (re)generate recipes, recipe-unlock advancements, loot tables, and tags — this output is gitignored, so it must be regenerated on any fresh clone or the jar silently ships without that content.
