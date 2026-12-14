# PORTING NOTES — Passive Skill Tree 1.20.1 Forge → 26.4 NeoForge

Unofficial port. Original mod by Daripher (GPL): https://github.com/Daripher/Passive-Skill-Tree
Source reference: original v0.6.14a sources (exact match for `PassiveSkillTree-1.20.1-BETA-0.6.14a-all.jar`), ported through 1.21.1, 1.21.11, 26.1, 26.1.1, 26.1.2, 26.2, and 26.3 NeoForge to 26.4 NeoForge (`0.6.14a.2`).
Target: Minecraft 26.4, NeoForge 26.4.0.9-beta, Java 25, Gradle 9.2.1, ModDevGradle 2.0.150 (vanilla unobfuscated — no Parchment).

## 26.3 → 26.4 Migration Summary
- **Coordinates & Metadata**: `minecraft_version=26.4`, `neo_version=26.4.0.9-beta`, `mod_file_name=PassiveSkillTree-26.4-NeoForge`, ModDevGradle `2.0.150`; `neoforge.mods.toml` (`neoforge [26.4.0,)`, `minecraft [26.4]`, `attributefix [26.4,)`, `easymagic [26.4,)`). The Modrinth coordinates of Curios, AttributeFix, Prickle, JEI, Easy Magic and Puzzles Lib are still the 26.3 builds and must be replaced with their 26.4 builds. `pack.mcmeta` is unchanged (`pack_format: 15`); MC 26.4 uses data pack format 129 and resource pack format 104.
- **Commands**: `PSTCommands` uses `Commands.hasPermission(new PermissionCheck.Require(new Permission.HasCommandLevel(PermissionLevel.byId(2))))` and `IntegerArgument` (`net.minecraft.commands.arguments`). `PSTClientCommands` uses `StringArgument.greedyString()` and wraps the tree id suggestions in `SuggestionProviders.serverOnly`.
- **GUI**: `Screen#extractRenderState(GuiGraphicsExtractor)` (mouse position and partial tick from `mouseX()`, `mouseY()`, `partialTicks()`) and `Screen#extractBackground(GuiGraphicsExtractor)` in `SkillTreeScreen` and `SkillTreeEditorScreen`. `RenderPipelines.GUI_TEXTURED` → `GuiPipeline.TEXTURED` in 12 files. `QuiverHud`: `RegisterGuiLayersEvent`/`GuiLayer` → `RegisterHudLayersEvent`/`HudLayer#render(GuiGraphicsExtractor)`; the partial tick comes from `Minecraft#getDeltaTracker()`.
- **Mixins**: `Slot` constructor takes a `Slot.Section` → dummy constructors of `ArmorSlotMixin` and `ResultSlotMixin` pass `Slot.Section.INVENTORY`. The other mixin targets were not checked against 26.4 jars.
- **Not applicable**: the mod has no blocks, block entities, entities, menus, fluids, spawn eggs or dispenser behaviours, so the `SoundType`/`BlockSoundSets`, renderer/screen registration, `getUpdateTag`, `spawns`, `DeferredBlock#key`, `Fluid.Properties` and `Item.Properties#dispensed` changes need no code.
- **Verification**: not built and not run (the NeoForge maven was not reachable). See the list of unverified API names in the commit that made this port.

## 26.2 → 26.3 Migration Summary
- **Coordinates & Metadata**: Updated `minecraft_version=26.3`, `neo_version=26.3.0.119`, `mod_file_name=PassiveSkillTree-26.3-NeoForge`, `neoforge.mods.toml` (`neoforge [26.3.0,)`, `minecraft [26.3]`, `curios [17.0,)`, `attributefix [26.3,)`, `jei [31.0,)`, `easymagic [26.3,)`). Updated Modrinth coordinates (`curios` `bSnCUKKF` / `17.0.2+26.3`, `attributefix` `FY3iBTbW` / `26.3.0.1`, `prickle` `DeR1vFsN` / `26.3.0.2`, `jei` `Hod891eG` / `31.24.0.132`, `easy-magic` `yR6ULA9W` / `26.3.1`, `puzzles-lib` `CgGKiu2a` / `26.3.19`). `pack.mcmeta` (`pack_format: 15`) verified clean against MC 26.3 (`version.json` resource `97.1` / data `121.0`). Apothic Attributes remains disabled (no 26.3 release).
- **LWJGL GLFW → SDL Input & Text Focus Migration**:
  - Removed all `org.lwjgl.glfw.GLFW` imports and migrated all 7 files to 26.3 SDL-backed `InputConstants`: `PSTKeybinds` (`InputConstants.KEY_O`, `InputConstants.PRESS` + `KeyMapping#matches(KeyEvent)`), `SkillTreeEditorScreen` (`InputConstants.KEY_ESCAPE`, `InputConstants.KEY_N`), `SelectionList` (`InputConstants.KEY_BACKSPACE`, `InputConstants.KEY_ESCAPE`), `TextField` (`InputConstants.KEY_TAB`), `SkillSelector` (`InputConstants.MOUSE_BUTTON_LEFT`), `SkillTreeEditor` (`InputConstants.KEY_ESCAPE`), and `ScrollableZoomableWidgetGroup` (`InputConstants.MOUSE_BUTTON_MIDDLE`).
  - Migrated hardcoded GLFW mouse button integers (`0`/`1`/`2` → SDL `1`/`3`/`2`) to `InputConstants.MOUSE_BUTTON_LEFT/RIGHT/MIDDLE` in `SkillTreeScreen` and `SkillDragger`.
  - Verified vanilla `EditBox#setFocused` (`TextField`) and `MultiLineEditBox#setFocused` (`TextArea`) invoke `Minecraft#onTextInputFocusChange` for SDL text input; added `Minecraft.getInstance().onTextInputFocusChange(this, focused)` in `SelectionList#setFocused` (live search typing) and unfocused text fields when clicking outside widgets in `SkillTreeScreen`.
  - `AbstractWidget#getFGColor()` → `getLabelTextColor()` in `Button` and `Label`.
- **Core, Config, Curios 17.x, Loot, Datapack & DataGen APIs**:
  - FML 12 (`ModConfig.Type.COMMON` removed) → `ModConfig.Type.LOCAL` in `SkillTreeMod`; guarded `ModConfigEvent.Unloading` in `Config`.
  - Curios `17.0.2+26.3`: `ICuriosItemHandler#getEquippedCurios()` returns NeoForge `ResourceHandler<ItemResource>` → migrated `PlayerHelper#getCurios` to `inv.size()`, `inv.getResource(i)`, `inv.getAmountAsInt(i)`, and `ItemResource#toStack(int)`.
  - `ShovelItem`/`HoeItem`/`AxeItem` removed in 26.3 → `EquipmentCondition` now relies on `ItemTags.SHOVELS`/`HOES`/`AXES`.
  - `LootPoolSingletonContainer` split into `SingleEntryContainerBase`/`UniformContainerBase` → migrated `GemLootPoolEntry` (`uniformFields`, `Optional<Holder<LootItemCondition>>`, `Optional<Holder<LootItemFunction>>`, `UniformContainerBase.Builder`, `getCondition()`, `getModifier()`).
  - Reloadable registry datagen overhaul: migrated `PSTBlockLoot` (`LootTableSubProvider.Context` + `run()`), `PSTLootTablesProvider` (`SingleRegistryBootstrap`), `PSTRecipesProvider` (`BootstrapContext<Recipe<?>>`, `BootstrapContext<Advancement>`, `RecipeProvider.asBootstrap`), and `PSTDataGenerator` (`event.getDefaultPackGenerator().createReloadableRegistryObjects(...)`).
  - Recipe advancements: MC 26.3 `minecraft:recipe_unlocked` trigger renamed `"recipe"` → `"recipes"` → migrated all 21 recipe advancement JSONs under `data/skilltree/advancement/recipes/`.
- **Mixins (Full 30-mixin + `ModEnchantmentMenuMixin` bytecode audit against 26.3 jars)**:
  - `BrewingStandBlockEntity#doBrew` changed to `(ServerLevel, BlockPos, BrewingStandBlockEntity)V` (datapack brewing recipes) → updated `BrewingStandBlockEntityMixin`.
  - `LivingEntity#blockUsingItem` added 5th `boolean fullyBlocked` parameter → updated `LivingEntityAccessor` and `AttributeEvents#applyBlockingBonus` (passes `true`).
  - `ItemStack#addToTooltip` split into 5-arg delegator + 6-arg `TooltipProvider.Getter` overload → updated `ItemStackMixin#applyPotionTooltipBonuses` to `@ModifyExpressionValue` targeting `TooltipProvider$Getter#get(Object)TooltipProvider` on the 6-arg overload.
  - All other 27 mixins/accessors and `ModEnchantmentMenuMixin` (against `easy-magic-yR6ULA9W.jar`) verified matching 26.3 bytecode.
- **Verification**:
  - `./gradlew build`: exit 0 (`build/libs/PassiveSkillTree-26.3-NeoForge-0.6.14a.2.jar`); 0 errors, only 12 deprecation warnings.
  - `./gradlew runServer`: NeoForge `26.3.0.119` for MC `26.3`, `Done (2.520s)!`, 1887 advancements, 31 gem types, 588 passive skills, 1 skill tree, 12 curio slots, 1 curio entity, zero ERROR/FATAL/Exception lines (only expected skipped `ModEnchantmentMenuMixin` WARN when EasyMagic is absent).
  - `./gradlew runClient`: clean startup to title screen (LWJGL `3.4.3+4`, SDL video driver `windows`, OpenGL 3.3.0 on RX 560, all 12 texture atlases including `items.png-atlas` built, zero mod/resource/mixin ERROR/FATAL/Exception/Missing/Couldn't lines; only harmless FML early-display `SDL_Init` timing note and expected skipped `ModEnchantmentMenuMixin` WARN). Not tested interactively in-game or with JEI/EasyMagic loaded at runtime.

## 26.1.2 → 26.2 Migration Summary
- **Coordinates & Metadata**: Updated `minecraft_version=26.2`, `neo_version=26.2.0.95`, `mod_file_name=PassiveSkillTree-26.2-NeoForge`, `neoforge.mods.toml` (`neoforge [26.2.0,)`, `minecraft [26.2]`, `curios [16.0,)`, `attributefix [26.2,)`, `jei [30.0,)`, `easymagic [26.2,)`). Updated Modrinth coordinates (`curios` `16.0.0+26.2`, `attributefix` `26.2.0.1`, `prickle` `26.2.0.3`, `jei` `30.48.0.244`, `easy-magic` `26.2.0`, `puzzles-lib` `26.2.5`). `pack.mcmeta` (`pack_format: 15`) verified clean against MC 26.2 (`version.json` resource 88.0 / data 107.1).
- **Apothic Attributes Compat Disabled**: No 26.2 release of `apothic-attributes` or `placebo` exists. Removed `apothic_attributes` / `placebo` from `gradle.properties`, `build.gradle`, and `neoforge.mods.toml`; deleted `SkillModifierSource.java` and `SkillModifierSourceType.java`; replaced `AttributesLibCompatibility` with a no-op stub and removed client-setup registration in `SkillTreeMod`.
- **GUI Reorganization (`Minecraft#screen` / `setScreen` → `Minecraft#gui`)**:
  - Migrated `minecraft.screen` → `minecraft.gui.screen()` and `minecraft.setScreen(...)` → `minecraft.gui.setScreen(...)` in `ClientMessageHandler`, `PSTClientCommands`, `PSTKeybinds`, `SkillTreeEditorScreen`, and `SkillTreeScreen`.
- **Core, Entity, Event, Potion & DataGen APIs**:
  - `EntityType.PLAYER` / `EntityType.ENDER_DRAGON` moved to `net.minecraft.world.entity.EntityTypes` → updated `PSTAttributes`, `ModEvents`, and `AllAttributesBonus`.
  - `PlayerInteractEvent.EntityInteractSpecific` removed/merged into `EntityInteract` in NeoForge 26.2 → removed the duplicate handler in `SkillBonusHandler` (`EntityInteract` handler retained).
  - `MobEffect#isInstantenous()` typo fixed to `isInstantaneous()` → updated `PotionHelper`.
  - `ItemTagsProvider` now extends `TagsProvider<Item>` keyed by `ResourceKey<Item>` → updated `PSTItemTagsProvider` helpers to pass `ResourceKey<Item>`.
- **Mixins**:
  - `LivingEntity#blockUsingItem` now takes `(ServerLevel, LivingEntity, DamageSource, float)` → updated `LivingEntityAccessor#invokeBlockUsingItem` and caller in `AttributeEvents`.
  - All 30 mixins/accessors (27 common/server + 3 client) and `ModEnchantmentMenuMixin` (against `easy-magic-53T0C4GG.jar`) audited via `javap` against 26.2 jars; all targets match.
- **Verification**:
  - `./gradlew build`: exit 0 (`build/libs/PassiveSkillTree-26.2-NeoForge-0.6.14a.2.jar`, 2,190,096 B); 0 errors, only the 4 pre-existing deprecation warnings.
  - `./gradlew runServer`: NeoForge `26.2.0.95` for MC `26.2`, `Done (4.923s)!`, 1635 recipes, 1709 advancements, 31 gem types, 588 passive skills, 1 skill tree, 12 curio slots, 1 curio entity, zero ERROR/FATAL/Exception lines in `run/logs/latest.log` (only expected skipped `ModEnchantmentMenuMixin` WARN when EasyMagic is absent). Not tested in `runClient` or in-game.

## 26.1.1 → 26.1.2 Migration Summary
- **Coordinates & Metadata**: Updated `minecraft_version=26.1.2`, `neo_version=26.1.2.130`, `mod_file_name=PassiveSkillTree-26.1.2-NeoForge`, `neoforge.mods.toml` (`neoforge [26.1.2,)`, `minecraft [26.1.2]`, added optional `apothic_attributes [3.0,)`). Added `compileOnly` dependencies for `apothic-attributes` (`lLLTcZXk`, `26.1.2-3.1.0`) and `placebo` (`c4uzJQYp`, `26.1.2-10.0.2`).
- **NeoForge 26.1.2 Event API**: `BlockEvent.BreakEvent` moved/replaced by `net.neoforged.neoforge.event.level.block.BreakBlockEvent` → updated `GemLootHandler`.
- **Apothic Attributes Compat Re-enabled**:
  - Restored `AttributesLibCompatibility`, `SkillModifierSource`, and `SkillModifierSourceType` against `apothic-attributes` `26.1.2-3.1.0`.
  - Updated `SkillModifierSource#render` for 26.1.2 `GuiGraphicsExtractor` + `Matrix3x2fStack` (`pushMatrix`/`scale`/`translate`/`popMatrix`) + `RenderPipelines.GUI_TEXTURED`.
  - Registered client-only safely in `SkillTreeMod#addCompatibilities` via `isModLoaded("apothic_attributes") && FMLEnvironment.getDist().isClient()` → `FMLClientSetupEvent` + `event.enqueueWork(...)` (main-thread safe against `ModifierSourceType.SOURCE_TYPES` `ArrayList`, never class-loaded on dedicated server).
- **Verification**:
  - `./gradlew build`: exit 0 (`build/libs/PassiveSkillTree-26.1.2-NeoForge-0.6.14a.2.jar`, 2,193,734 B); only the 4 pre-existing deprecation warnings.
  - `./gradlew runServer`: NeoForge `26.1.2.130` for MC `26.1.2`, `Done (1.125s)!`, 1565 recipes, 1638 advancements, 31 gem types, 588 passive skills, 1 skill tree, 12 curio slots, zero ERROR/FATAL/Exception lines in `run/logs/latest.log` (only expected skipped `ModEnchantmentMenuMixin` WARN when EasyMagic is absent). Not tested in `runClient` or with Apothic Attributes installed at runtime.

## 26.1 → 26.1.1 (patch update)
- Only coordinates changed: `minecraft_version=26.1.1`, `neo_version=26.1.1.15-beta`, `mod_file_name=PassiveSkillTree-26.1.1-NeoForge`, `neoforge.mods.toml` (`neoforge [26.1.1,)`, `minecraft [26.1.1]`). No source, mixin or data changes were needed; `pack.mcmeta` unchanged. Dependency jars stay the 26.1.x Modrinth builds (they are tagged for 26.1/26.1.1/26.1.2).
- **Verification**: `./gradlew build` exit 0 (`build/libs/PassiveSkillTree-26.1.1-NeoForge-0.6.14a.2.jar`); `./gradlew runServer` `Done (12.012s)!` with 588 passive skills, 31 gem types, 1 skill tree, 1565 recipes, no ERROR/FATAL/Exception lines. Only mixin WARN is the expected skipped `ModEnchantmentMenuMixin` (EasyMagic absent). Not tested in `runClient`.

## 1.21.11 → 26.1 Migration Summary
- **Build & Toolchain**: Upgraded Gradle wrapper to `9.2.1`, Java toolchain to `25` (with `org.gradle.toolchains.foojay-resolver-convention` `1.0.0`), `minecraft_version=26.1`, `neo_version=26.1.0.19-beta`, removed Parchment block/properties (26.1 ships unobfuscated official names), `skilltree.mixins.json` `compatibilityLevel` → `JAVA_25`, `neoforge.mods.toml` updated for `26.1` (`neoforge [26.1.0,)`, `minecraft [26.1]`, `curios [15.0,)`, `attributefix [26.1,)`, `jei [29.0,)`, `easymagic [26.1,)`).
- **Dependencies**:
  - `curios` 15.0.0+26.1.2 (required)
  - `attributefix` 26.1.2.3 + `prickle` 26.1.2.6 (required)
  - `jei` 29.54.0.123 (optional)
  - `easy-magic` 26.1.0 + `puzzles-lib` 26.1.16 (optional): `ModEnchantmentMenu` moved to `fuzs.easymagic.common.world.inventory.ModEnchantmentMenu`; `ModEnchantmentMenuMixin` target & redirect updated.
  - `apothic_attributes` / `placebo`: **disabled** (no 26.1 release exists).
- **Loot Type Unrolling & Validation Overhaul**:
  - `LootPoolEntryType` removed; `BuiltInRegistries.LOOT_POOL_ENTRY_TYPE` now registers `MapCodec<? extends LootPoolEntryContainer>` directly (`PSTLootPoolEntries`, `GemLootPoolEntry#codec()`).
  - `PSTLootTablesProvider#validate` updated to take `ValidationContextSource`.
- **Recipes, Serializers & `ItemStackTemplate`**:
  - `RecipeSerializer` is now a `record(MapCodec, StreamCodec)`; all 7 custom recipes (`GemInsertionRecipe`, `GemUpgradeRecipe`, `MixtureRecipe`, `WeaponPoisoningRecipe`, `QuiverFillingRecipe`, `ShapedSkillRequiringRecipe`, `ShapelessSkillRequiringRecipe`) migrated to `new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC)` and registered via `PSTRecipeSerializers`.
  - `Recipe#assemble` dropped `HolderLookup.Provider`; `GemInsertionRecipe` and `GemUpgradeRecipe` implement `group()` / `showNotification()`.
  - `CustomRecipe` constructor is now no-arg; `QuiverFillingRecipe#getRemainingItems` converts `@Nullable ItemStackTemplate` from `ItemStack#getCraftingRemainder()` via `.create()`.
  - `ShapedSkillRequiringRecipe` & `ShapelessSkillRequiringRecipe` pass `Recipe.CommonInfo`, `CraftingRecipe.CraftingBookInfo`, and `ItemStackTemplate` (via `ShapedRecipe.MAP_CODEC`/`STREAM_CODEC` and `ShapelessRecipe.MAP_CODEC`/`STREAM_CODEC`); `ShapedRecipeAccessor` & `ShapelessRecipeAccessor` return `ItemStackTemplate`.
  - `GemUpgradeRecipe#display` wraps stacks with `ItemStackTemplate.fromNonEmptyStack(...)` for `SlotDisplay.ItemStackSlotDisplay`.
- **GUI Extractor & Client APIs**:
  - `GuiGraphics` → `GuiGraphicsExtractor` across all 22 client GUI/HUD/tooltip/widget files (`SkillTreeScreen`, `SkillTreeEditorScreen`, `ScreenHelper`, `QuiverHud`, `SocketTooltipRenderer`, `Button`, `CheckBox`, `Label`, `ProgressBar`, `ScrollableComponentList`, `SelectionList`, `TextArea`, `TextField`, `WidgetGroup`, `ScrollableZoomableWidgetGroup`, `SkillButton`, `SkillButtons`, `SkillTreeEditor`, `SkillSelector`, `SkillMirrorer`, `SkillDragger`).
  - `GuiGraphicsExtractor` method renames: `drawString` → `text`, `drawCenteredString` → `centeredText`, `renderItem` → `item`, `renderFakeItem` → `fakeItem`, `renderItemDecorations` → `itemDecorations`.
  - Lifecycle renames: `Screen#render`/`Renderable#render` → `extractRenderState`, `Screen#renderBackground` → `extractBackground`, `AbstractWidget#renderWidget` → `extractWidgetRenderState`, `AbstractButton#renderContents` → `extractContents`, `ClientTooltipComponent#renderImage`/`renderText` → `extractImage`/`extractText`.
  - `SkillTreeClientData`: `LocalPlayer#displayClientMessage` → `sendSystemMessage`.
- **Core / Tags / Mixins**:
  - `PlayerHelper`: `Level#random` is protected → `player.level().getRandom()`.
  - `UnderwaterCondition`: `getEyeInFluidType()` removed → `living.isEyeInFluid(FluidTags.WATER)`.
  - `Tags.Items.TOOLS_SPEAR` removed in NeoForge 26.1 → replaced with `ItemTags.SPEARS` + `Tags.Items.TOOLS_TRIDENT` in `PSTItemTagsProvider`, `EquipmentCondition`, `ItemTagCondition`, and `data/skilltree/tags/item/melee_weapon.json`.
  - `AbstractContainerMenuMixin`: `ClickType` → `ContainerInput`.
  - `AbstractFurnaceBlockEntityMixin`: `AbstractFurnaceBlockEntity#burn` changed to `(NonNullList, ItemStack, ItemStack)V`; simplified to `@ModifyArg` on `serverTick` index 2.
  - `SmithingMenuMixin` & `SmithingMenuProductionMixin`: lambda target updated `lambda$createResult$1` → `lambda$createResult$0`.
  - `EnchantmentMenuMixin`: lambda target updated `lambda$clickMenuButton$1` → `lambda$clickMenuButton$0`.
- **Verification**:
  - `./gradlew build`: exit 0 (`build/libs/PassiveSkillTree-26.1-NeoForge-0.6.14a.2.jar`).
  - `./gradlew runServer`: clean startup (`Done (0.642s)!`), 588 passive skills, 31 gem types, 1 skill tree, 1565 recipes, 1638 advancements, 12 Curios slots, zero mod/mixin errors.
  - `./gradlew runClient`: clean startup to title screen, all 15 texture atlases built, zero `ERROR`/`FATAL`/`Exception`/`Missing`/`Couldn't` lines in `run/logs/latest.log`.

---

## 1.21.1 → 1.21.11 Migration Summary
- **Build & Metadata**: ModDevGradle `2.0.149`, NeoForge `21.11.48`, Parchment `1.21.11`/`2025.12.20`, `pack.mcmeta` `pack_format: 15` (compatible with both client resource and server data pack validation in 1.21.11; avoids the format-65+ `supported_formats` conflict), `neoforge.mods.toml` updated for `1.21.11` (`curios [14.0,)`, `attributefix [21.11,)`, `jei [27.0,)`, `easymagic [21.11,)`).
- **Data JSONs**: Converted 21 recipe JSONs from `{"item": ...}`/`{"tag": ...}` ingredient objects to 1.21.2+ string ingredients (`"id"` / `"#tag"`) and migrated 222 skill/gem/affix JSONs from `minecraft:generic.*` attribute ids to `minecraft:*`.
- **Known third-party note (Turkish OS locale)**: Curios `14.0.0+1.21.11` calls `toLowerCase()` without `Locale.ROOT` in `CuriosSlotTypes.Preset#id()` (`CURIO` → `curıo` on Turkish locale). On Turkish Windows, pass `-Duser.language=en -Duser.country=US` (or `JAVA_TOOL_OPTIONS`) when launching with Curios 14.0.0.
- **Dependencies**:
  - `curios` 14.0.0+1.21.11 (required): `ICurioStacksHandler#grow/shrink` removed → `addPermanentModifier`/`removeModifier`; `CurioAttributeModifierEvent` no longer carries `SlotContext`.
  - `attributefix` 21.11.1 + `prickle` 21.11.1 (required; `bookshelf-lib` dropped as it is not required on 1.21.11).
  - `jei` 27.55.0.122 (optional): verified compatible.
  - `easy-magic` 21.11.0 + `puzzles-lib` 21.11.13 (optional): `ModEnchantmentMenuMixin` updated to invoke `getEnchantmentList` via `EnchantmentMenuExtension` (EasyMagic's internal accessor was removed).
  - `apothic_attributes` / `placebo`: **disabled** (no 1.21.11 release exists); `AttributesLibCompatibility` replaced with a no-op stub.
- **Core / Registry / NBT / Attachment APIs**:
  - `ResourceLocation` → `net.minecraft.resources.Identifier` everywhere; custom `IdentifierJsonSerializer` Gson adapter replaces removed `ResourceLocation.Serializer`.
  - `Registry#get(id)` → `getValue(id)`, `getHolder(id)` → `get(id)`, `holders()` → `listElements()`, `registryOrThrow` → `lookupOrThrow`.
  - `Level#isClientSide` → `isClientSide()`; `PacketDistributor.sendToServer` → `ClientPacketDistributor.sendToServer`.
  - `CompoundTag` optional getters (`getIntOr`/`getFloatOr`/`getDoubleOr`/`getStringOr`/`getBooleanOr`/`getCompoundOrEmpty`/`getListOrEmpty`).
  - `IPlayerSkills`/`PlayerSkills`: migrated from `INBTSerializable<CompoundTag>` to `ValueIOSerializable` (`serialize(ValueOutput)`/`deserialize(ValueInput)`), preserving `serializeNBT`/`deserializeNBT` for network sync; `PlayerMixin` save/load hooks updated to `ValueInput`/`ValueOutput`.
  - Reload listeners (`SkillsReloader`, `GemTypesReloader`, `SkillTreesReloader`): migrated from `AddReloadListenerEvent` to `AddServerReloadListenersEvent` and `SimpleJsonResourceReloadListener<JsonElement>` using `ExtraCodecs.JSON` + `FileToIdConverter.json(...)`.
  - Vanilla attribute IDs in datapack JSONs migrated from `minecraft:generic.*` to `minecraft:*`, with `SerializationHelper.fixLegacyAttributeId` remapping old IDs on load.
  - Permissions (`PSTCommands`): `hasPermission(2)` → `Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)`.
- **Items, Client Items, Equipment, Tooltips & Potions**:
  - All 23 mod items now pass `Item.Properties.setId(...)` in `PSTItems` and ship 1.21.4+ client item definitions under `assets/skilltree/items/*.json`.
  - `GemItem` + `GemModel` migrated away from `ModelEvent.RegisterAdditional`/`ModifyBakingResult`/`BakedModel` to a data-driven `minecraft:select` (`minecraft:component` on `skilltree:gem_type`) client item definition covering all 31 gem variants (`assets/skilltree/items/gem.json`).
  - `Item#use` returns `InteractionResult`; `Item#appendHoverText` takes `(ItemStack, Item.TooltipContext, TooltipDisplay, Consumer<Component>, TooltipFlag)` (adapted via `TooltipConsumerList`); `GemItem` overrides `getName(ItemStack)`.
  - `EquipmentCondition` & `SkillBonusHandler` migrated from removed `ArmorItem`/`SwordItem`/`PickaxeItem`/`DiggerItem`/`Equipable` to `DataComponents.EQUIPPABLE`/`DataComponents.TOOL`/`ItemTags`.
  - `ItemMixin` replaced with `FoodPropertiesMixin` (food saturation/effect bonuses via `FoodProperties#onConsume`); `PotionItemMixin` + `PotionContentsMixin` + `ItemStackMixin` handle potion drink & tooltip bonuses; `ThrownPotionMixin` targets `AbstractThrownPotion`/`ThrownSplashPotion`/`ThrownLingeringPotion`.
- **Recipes**:
  - `GemInsertionRecipe` implements `SmithingRecipe` directly (`Optional<Ingredient>` + `PlacementInfo`); `SmithingMenuMixin` extends smithing slot predicates and `canMoveIntoInputSlots` so socketable items and gems can be placed in 1.21.11's `RecipePropertySet`-gated smithing slots, and hooks `lambda$createResult$1`.
  - `GemUpgradeRecipe` implements `PlacementInfo` + `ShapedCraftingRecipeDisplay`; `MixtureRecipe`, `WeaponPoisoningRecipe`, `QuiverFillingRecipe` use `CustomRecipe.Serializer`; `ShapedSkillRequiringRecipe`/`ShapelessSkillRequiringRecipe` use `ShapedRecipeAccessor`/`ShapelessRecipeAccessor`; `SkillRequiringRecipe` uses `ServerLevel#recipeAccess()`.
- **GUI, Input, HUD & Keybinds**:
  - Migrated all screens/widgets (`SkillTreeScreen`, `SkillTreeEditorScreen`, `ScreenHelper`, `SkillButton`, `TextField`, `TextArea`, `QuiverHud`, `SocketTooltipRenderer`, etc.) to 1.21.6–1.21.11 `GuiGraphics` (`Matrix3x2fStack`, `RenderPipelines.GUI_TEXTURED`, ARGB alpha colors) and 1.21.9+ consolidated input events (`MouseButtonEvent`, `KeyEvent`, `CharacterEvent`).
  - `PSTKeybinds` registers a `KeyMapping.Category` (`key.category.skilltree.skilltree` added to all lang files); `SkillTexturesData` uses `AddClientReloadListenersEvent`.
  - `RecipeBookComponentMixin` updated to safe pass-through (client `RecipeCollection` only exposes opaque `RecipeDisplayId`s; skill gating remains enforced server-side).
- **Mixins**: All mixins audited against 1.21.11 bytecode (`AbstractFurnaceBlockEntityMixin`, `CampfireBlockEntityMixin`, `CraftingMenuMixin`, `InventoryMenuMixin`, `LivingEntityAccessor` → `blockUsingItem`, `SmithingMenuMixin`, `SmithingMenuProductionMixin`, `ThrownPotionMixin`, `FoodPropertiesMixin`, `PotionContentsMixin`, `ModEnchantmentMenuMixin`, etc.).

---

## Original 1.20.1 → 1.21.1 Notes

### Build
- ModDevGradle 2.0.148 (`net.neoforged.moddev`), Gradle 8.12.1, toolchain Java 21.
- Mixins: `[[mixins]] config = "skilltree.mixins.json"` in `neoforge.mods.toml`. No refmap
  (NeoForge runs Mojang mappings at runtime). MixinExtras comes bundled with NeoForge 21.1.
- `pack.mcmeta` → `pack_format: 34`.

## Dependency status (1.21.1 NeoForge)
| Mod | Status | Notes |
|---|---|---|
| curios (9.5.1+1.21.1) | required, ported | SlotAttribute/ICurioItem/SlotResult APIs changed |
| attributefix (21.1.3) | required, no code | declared only; needs Bookshelf + Prickle at runtime (dev `runtimeOnly` from the Modrinth maven) |
| itemproductionlib | **inlined** | no 1.21.1 build. Only `Interactive`, `ItemProducedEvent` and the vanilla producer hooks are used: classes copied into `daripher.itemproduction` (original by Daripher, github.com/Daripher/Item-Production-Lib) and the vanilla mixins (block entity user, furnace, brewing stand, campfire, crafting table, smithing) ported under `daripher.skilltree.mixin.itemproduction`. The Farmer's Delight / Dave's Potioneering / Visual Workbench hooks are not ported. |
| apotheosis (8.9.0) | **disabled** | 1.21.1 Apotheosis moved `adventure.*` → `apotheosis.socket/affix/loot` and changed gem/affix data formats + GemBonus API; the mod's own gem/socket system takes over (`apotheosisEnabled()` = false). `ApotheosisCompatibility` is a stub. 5 apotheosis mixins removed. |
| attributeslib → apothic_attributes (2.11.0) | ported | package rename `dev.shadowsoffire.attributeslib.client` → `dev.shadowsoffire.apothic_attributes.client`; ModifierSource API unchanged. Mod id is `apothic_attributes` |
| tetra | **disabled** | no 1.21.1 NeoForge build exists; `TetraCompatibility` is a stub |
| jei (19.x) | ported | API unchanged |
| easymagic (21.1.4) | ported | see the Mixins table |

## Core API migrations
- Packages: `net.minecraftforge.*` → `net.neoforged.neoforge.*`; `net.minecraftforge.fml.*` → `net.neoforged.fml.*`;
  `net.minecraftforge.eventbus.api` → `net.neoforged.bus.api`; `net.minecraftforge.api.distmarker` → `net.neoforged.api.distmarker`.
- `@Mod.EventBusSubscriber(bus=...)` → `net.neoforged.fml.common.EventBusSubscriber` (the `bus` attribute is
  ignored in FML 4: IModBusEvent handlers go to the mod bus, the rest to the game bus automatically).
- `@Mod` constructor receives `IEventBus` + `ModContainer`; `ModLoadingContext.registerConfig` → `ModContainer.registerConfig`.
- `MinecraftForge.EVENT_BUS` → `NeoForge.EVENT_BUS`; `ForgeConfigSpec` → `ModConfigSpec`.
- `ResourceLocation` ctor → `ResourceLocation.fromNamespaceAndPath(ns, path)` / `ResourceLocation.parse(str)`.
- `RegistryObject<T>` → `DeferredHolder<T, T>`; `ForgeRegistries.X` → `BuiltInRegistries.X` (singular names:
  `ITEM`, `BLOCK`, `ENTITY_TYPE`, `ATTRIBUTE`, `MOB_EFFECT`, `RECIPE_SERIALIZER`, `LOOT_POOL_ENTRY_TYPE`).
- Custom registries (`PSTRegistries`): `DeferredRegister.makeRegistry` is gone; each registry is created in
  `NewRegistryEvent` with `new RegistryBuilder<>(ResourceKey.createRegistryKey(id))` and looked up through
  `BuiltInRegistries.REGISTRY` (kept as `Supplier<Registry<T>>` so call sites still use `.get()`).
- Capabilities → data attachments: `IPlayerSkills`/`PlayerSkills` registered as `AttachmentType` in `PSTAttachments`
  with `AttachmentType.serializable(PlayerSkills::new).copyOnDeath().build()`; access via `player.getData(...)` /
  `player.hasData(...)`. `AttachCapabilitiesEvent`/`PlayerEvent.Clone` handling removed (copyOnDeath covers it).
  `INBTSerializable` methods now take `HolderLookup.Provider`.
- Networking: `SimpleChannel` → `CustomPacketPayload` records with `StreamCodec`, registered in
  `RegisterPayloadHandlersEvent` via `PayloadRegistrar.playToClient/playToServer`; send with
  `PacketDistributor.sendToPlayer(player, payload)` / `sendToServer(payload)`. Client-only handling lives in
  `client.ClientMessageHandler`.

## Attribute / effect API
- `AttributeModifier` is a record `(ResourceLocation id, double amount, Operation operation)`.
  `Operation`: `ADDITION→ADD_VALUE`, `MULTIPLY_BASE→ADD_MULTIPLIED_BASE`, `MULTIPLY_TOTAL→ADD_MULTIPLIED_TOTAL`;
  `toValue()/fromValue(v)` → `id()` / `Operation.BY_ID.apply(id)`.
- Attributes are `Holder<Attribute>` everywhere (registries, `player.getAttribute(Holder)`, `getAttributeValue`).
  `Attribute instanceof SlotAttribute` → `attribute.value() instanceof SlotAttribute`.
- `UUID` modifier ids → `ResourceLocation`. Data-format compatible: JSON/NBT `"id"` still accepts and writes plain
  UUID strings (mapped to `skilltree:<uuid>`); `SerializationHelper.deserializeModifierId/serializeModifierId`.
- Mob effects are `Holder<MobEffect>`; `MobEffectInstance` ctor takes `Holder<MobEffect>`.
- Curios slot growth: `CuriosApi.getSlotHelper().growSlotType(...)` is gone →
  `CuriosApi.getCuriosInventory(p).ifPresent(inv -> inv.getStacksHandler(id).ifPresent(h -> h.grow(n)))` (and `shrink`).

## Item stack NBT → data components (`PSTComponents`)
| Old NBT | Component |
|---|---|
| `SkillBonuses` list | `skilltree:skill_bonuses` (`List<CompoundTag>`, bonus serialization unchanged) |
| `DurabilityBonuses` list | `skilltree:durability_bonuses` |
| `gem_bonuses` list | `skilltree:gem_bonuses` |
| `gems` (gem type ids) | `skilltree:gems` (`List<ResourceLocation>`) |
| gem item `type` | `skilltree:gem_type` (`ResourceLocation`) |
| `Poisons` list | `skilltree:poisons` (`List<MobEffectInstance>`) |
| `Arrows` stack + `ArrowsCount` | `skilltree:arrows` + `skilltree:arrows_count` |
| `MixedPotion` flag | `skilltree:mixed_potion` |
| `CustomPotionColor` | vanilla `minecraft:potion_contents` (`PotionContents.customColor`) |

## Enchantments / potions / recipes
- `EnchantmentCategory` removed. `EnchantmentCondition.met(ItemStack, Holder<Enchantment>)` now tests the item
  being enchanted (`EquipmentCondition.isArmor/isWeapon/...`). JSON format unchanged.
- `PotionUtils` removed → `DataComponents.POTION_CONTENTS` (`PotionContents`); `PotionHelper` rewritten.
- Recipes: `Recipe` now needs `MapCodec` + `StreamCodec`; `matches`/`assemble` take `RecipeInput`
  (`CraftingInput` for crafting). `RecipeSerializer.createCodec/serializer(...)` replaces `fromJson`/`fromNetwork`.
- Loot: `LootPoolEntryType` built from `MapCodec`; `LootPoolSingletonContainer.Serializer` → codec-based.

## Events (renames)
- `LivingAttackEvent` / `LivingHurtEvent` → `LivingIncomingDamageEvent` (cancellable, `getAmount/setAmount`).
- `TickEvent.PlayerTickEvent` → `net.neoforged.neoforge.event.tick.PlayerTickEvent.Pre` (`getEntity()`).
- `TickEvent.ClientTickEvent` → `net.neoforged.neoforge.client.event.ClientTickEvent.Pre/Post`.
- `EntityItemPickupEvent` → `ItemEntityPickupEvent.Pre` (`setCanPickup(TriState)`).
- `ShieldBlockEvent` via `ForgeHooks.onShieldBlock` → removed; blocking logic applied directly.
- `RegisterGuiOverlaysEvent`/`IGuiOverlay`/`ForgeGui` → `RegisterGuiLayersEvent` + `net.minecraft.client.gui.LayeredDraw.Layer`.
- `ForgeEventFactory.onPlayerDestroyItem` → `EventHooks.onPlayerDestroyItem`; `ToolActions` → `ItemAbilities`.
- `Item.appendHoverText(stack, Item.TooltipContext, List, TooltipFlag)`; `ItemStack.isSameItemSameTags` → `isSameItemSameComponents`.
- `IForgeItem` → `net.neoforged.neoforge.common.extensions.IItemExtension` (`canApplyAtEnchantingTable` →
  `supportsEnchantment`/`isPrimaryItemFor`).

## Data folders (1.21 renames)
- `data/<ns>/recipes` → `recipe`; `loot_tables` → `loot_table`; `advancements` → `advancement`;
  `tags/items` → `tags/item`. Recipe results use `"id"` instead of `"item"`.
- `data/forge/tags/items/...` → `data/c/tags/item/...` (convention tags).
- Curios 1.21.1 (9.x): slot defs `data/<ns>/curios/slots/<id>.json` (fields `size`, `icon`, `order`,
  `validators`), entity assignment `data/<ns>/curios/entities/<id>.json` (`entities`, `slots`).
  Slot item tags stay `curios:<slot>` under `data/curios/tags/item/`.

## Mixins (1.21.1 status)
| Mixin | Status |
|---|---|
| `EnchantmentMenuMixin` | targets `lambda$slotsChanged$0` / `lambda$clickMenuButton$1`, `EventHooks.onEnchantmentLevelSet`, `getEnchantmentList(RegistryAccess, ...)` |
| `PotionItemMixin` | `PotionUtils` is gone: `@ModifyExpressionValue` on the `POTION_CONTENTS` lookup in `finishUsingItem` / `appendHoverText` applies the duration/amplifier bonuses |
| `PotionUtilsMixin` | replaced by `ThrownPotionMixin` (splash and lingering potions) |
| `InventoryMenuMixin` | superclass is now `RecipeBookMenu<CraftingInput, CraftingRecipe>`; `EventHooks.firePlayerCraftingEvent` |
| `ItemMixin` | food bonuses rebuild the `FoodProperties` record (nutrition and saturation scaled) |
| `LivingEntityMixin` | `dropAllDeathLoot(ServerLevel, DamageSource)`; jump bonus only on `getJumpPower(F)F` (the no-arg overload delegates to it) |
| `AnvilMenuMixin` | `getAllEnchantments()` → `EnchantmentHelper.getEnchantmentsForCrafting`; `require = 0` removed |
| `ArmorSlotMixin` | armor slots are the package-private `net.minecraft.world.inventory.ArmorSlot` since 1.20.5 |
| `RecipeBookComponentMixin` (client) | `RecipeCollection.craftable` holds `RecipeHolder`s |
| `CraftingMenuMixin`, `ResultSlotMixin` (new) | set the crafting player for skill-gated recipes (1.21 `CraftingInput` has no container or player) |
| `EditBoxAccessor` | `frame` field removed → `focusedTime` (cursor blink) |
| `PlayerMixin`, `SmithingMenuMixin`, `SimpleContainerMixin`, `AbstractContainerMenuMixin`, `CraftingContainerMixin`, `AbstractArrowMixin`, `FishingHookMixin`, `ItemStackMixin`, other accessors | targets unchanged |
| Apotheosis mixins (5) | removed, compat disabled |
| `easymagic/ModEnchantmentMenuMixin` | EasyMagic 21.1 merged `updateLevels`/`createEnchantmentInstance` into `updateLevelsAndClues`; the mixin redirects `getEnchantmentCost` and `getEnchantmentList` there. It is applied only when EasyMagic is loaded (`PSTMixinPlugin`). |

All mixins were checked with a forced `MixinEnvironment.audit()` at server start. None failed.

## Other runtime fixes
- Skill-gated recipes: 1.21 recipes no longer know their id, so `SkillRequiringRecipe` resolves it through the recipe
  manager (cached). The player comes from a thread-local set in `CraftingMenu.slotChangedCraftingGrid` and `ResultSlot.onTake`.
- Gson `Component.Serializer` is private in 1.21 → `ComponentJsonSerializer` (via `ComponentSerialization.CODEC`).
- `PlayerInteractEvent` is abstract → one listener per cancellable subclass.
- `ItemAttributeModifierEvent` slot: `ItemStack#getEquipmentSlot` is null for non-armor items; it now falls back to `Equipable` or `MAINHAND`.
- All `toUpperCase()`/`toLowerCase()` calls use `Locale.ROOT` (on a Turkish system locale enum parsing broke: `SHIELD` → `SHİELD`).
- Forge tags in data and item conditions migrate automatically: `forge:x` → `c:x` (`tools/bows→tools/bow`,
  `tools/crossbows→tools/crossbow`, `tools/tridents→tools/spear`, `tools/knives→tools/knife`).
- Custom registries are created statically with `RegistryBuilder.create()` and registered in `NewRegistryEvent`.
- `neoforge.mods.toml` lives in `src/main/templates` (ModDevGradle `generateModMetadata` task).
- Deprecated `bus = Bus.MOD` removed from all `@EventBusSubscriber`s (FML 4 routes `IModBusEvent`s to the mod bus).
- Resources missing from the source tree were restored from the 1.20.1 jar in the 1.21 layout: 588 skills, skill tree,
  31 gem types, recipes (`recipe/`, result `item`→`id`), advancements (`advancement/`), `loot_table/gems.json`,
  `tags/item`, `c` convention tags, Curios item tags, item models and the `en_us` / `ru_ru` lang files.

## Verification done
- `./gradlew build` → `build/libs/PassiveSkillTree-1.21.1-NeoForge-0.6.14a.jar`.
- `runServer` starts with no errors. The datapack loads 588 skills, 1 tree, 31 gem types, 50 recipes, 21 advancements and the gem loot table.
- `runClient` in singleplayer, with a scripted test that was removed afterwards: all 588 skills learned and removed on a player
  without errors; attribute bonuses apply and revert; XP → skill points → learning a skill through the real network payloads;
  client sync; data attachment round-trip; skills kept after death and respawn; Curios ring (2), necklace and quiver slots present;
  the skill tree screen, the editor screen, item models, gem models and tooltips render.
- Multiplayer: a client connected to the dedicated server and stayed connected.

## Known issues / disabled compat
- **Apotheosis compat disabled**: Apotheosis 1.21.1 (8.x) moved `adventure.*` to `apotheosis.socket/affix/loot` and changed the
  gem/affix data formats and the GemBonus API. The mod's own gem/socket system is used instead. `data/skilltree/affixes`,
  `data/skilltree/gems` and `assets/apotheosis/models/item/gems` ship but are inert; the `apotheosis_gems` loot table is not shipped.
- **Tetra compat disabled**: there is no NeoForge 1.21.1 Tetra.
- **ItemProductionLib third-party hooks** (Farmer's Delight, Dave's Potioneering, Visual Workbench) are not ported, so items made
  there get no crafted-item skill bonuses.
- The shield-block skill no longer fires `LivingShieldBlockEvent` (NeoForge 21.1 has no public hook for it). The block
  outcome (cancelled damage, shield damage, shield-block animation) is applied directly.
- Curios slot-size growth uses `ICurioStacksHandler.grow/shrink` instead of the removed `SlotHelper`.
- When EasyMagic is absent, Mixin logs a harmless WARN (`@Mixin target ... ModEnchantmentMenu was not found`); the mixin is skipped.
- Not exercised in-game: editing in the skill tree editor, gem insertion at the smithing table, quiver filling, potion mixing,
  weapon poisoning, JEI and Apothic Attributes integration.