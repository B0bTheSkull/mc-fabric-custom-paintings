# Maintaining someone else's Minecraft mod across a breaking API

> Picking up an orphaned port is mostly archaeology. You're reading the diff between what the code expected and what the game became.

## TL;DR

I ported [Roundaround's mc-fabric-custom-paintings](https://github.com/Roundaround/mc-fabric-custom-paintings) — a Fabric mod that adds fully custom paintings with a GUI picker — to Minecraft 26.1.2. The original mod is clever and well-structured. The port wasn't a rewrite; it was a targeted excavation of every place where Mojang quietly renamed, removed, or semantically changed an API between versions. I also added a small UX fix (bottom-left anchor on placement) that makes non-square paintings actually intuitive to place.

---

## Why I took this on

I wanted custom art in my Minecraft world. The upstream mod hadn't been updated to 26.1.2. The gap between "I want this thing" and "the thing exists and works" is usually a weekend of reading crash logs, so I closed the gap.

That's the whole reason. Not glamorous. Just: the mod was good, the version support wasn't there, and I had the time.

---

## What the mod does (credit where it's due)

Roundaround built something genuinely useful here. Vanilla Minecraft paintings are baked-in assets — fixed sizes, fixed images, no runtime configuration. This mod replaces that system with:

- **Per-world painting packs**: images live in `<save>/custompaintings/<pack>/images/`, described by a JSON manifest
- **A GUI picker** that opens when you place a painting and shows every available variant, filterable by pack
- **A management screen** for handling pack migrations, cache clearing, and legacy data
- **Custom sizes**: paintings can be any W×H in blocks, not just the vanilla presets
- **Stonecutter integration** (optional): use a stonecutter to pre-assign a painting variant to an item stack before placing

I wrote none of that. My job was to make it survive a Minecraft version jump.

---

## What the port actually involved

Mojang doesn't publish migration guides. You find out what changed by running the game, watching it crash, reading the stack trace, finding the renamed method or restructured class, and patching the Mixin target. Then repeat.

### Mixin retargeting

Fabric Mixins inject into specific methods and fields by name. When Mojang renames something, the Mixin silently stops injecting — or crashes at load. The notable retargets for 26.1.2:

- `Screen.handleComponentClicked` → `defaultHandleGameClickEvent`
- `RecipeManager.prepare` — target signature changed around the `RecipeMap` API
- `WorldLoader.PackConfig.load` → `createResourceManager`
- `PaintingRenderer.updateRenderState` → `extractRenderState`
- `BakedModelManagerAccessor` field: `bakedItemModels` → `bakedItemStackModels`

Each of these is a one-line change in the source, but you don't know it's wrong until the game crashes at load with a MixinError that tells you the target wasn't found.

### The recipe manager NPE

The worst one: `ServerRecipeManagerMixin` was calling `new ItemStack(Items.PAINTING)` during the recipe prepare phase. In 26.1.2 this NPEs because item component holders aren't bound yet when `prepare` runs. The fix was to switch to `ItemStackTemplate(Item, DataComponentPatch)` — a newer API that defers component resolution to use-time rather than construction-time.

```java
DataComponentPatch patch = DataComponentPatch.builder()
    .set(DataComponents.CUSTOM_DATA, CustomData.of(nbt))
    .build();
ItemStackTemplate template = new ItemStackTemplate(Items.PAINTING, patch);

expanded.add(new RecipeHolder<>(
    ResourceKey.create(Registries.RECIPE, id),
    new StonecutterRecipe(new Recipe.CommonInfo(true), ingredient, template)
));
```

That's the kind of change that takes two minutes to write and two hours to arrive at.

### ServerResourcePackLoaderMixin removed entirely

The target class it was injecting into no longer exists in 26.1.2. Removed the Mixin. The server-side pack loading path had been restructured enough that the injection site was gone — and the functionality it gated was covered elsewhere.

---

## The placement anchor change

This one is a UX opinion, not a compatibility fix. Vanilla centers a painting on the clicked block. The original mod preserved that behavior. I changed it: the clicked block becomes the **bottom-left** corner of the painting, which extends up and to the right.

For non-square paintings, centering is confusing. You click a spot, the painting appears, and it overlaps blocks you didn't expect because the center offset shifted it. Bottom-left anchor means what you click is what you get — the painting goes where you aimed it.

---

## Screenshots

The picker GUI — opens immediately after placing a painting:

![Painting selection GUI](assets/screenshots/3_0_0/painting-select.png)

Pack management screen — handles migration from older pack formats, cache clearing, and viewing loaded packs:

![Pack management screen](assets/screenshots/3_0_0/manage-packs.png)

A finished hallway with custom art placed across multiple sizes:

![Paintings hallway](assets/screenshots/3_0_0/paintings-hallway.png)

---

## What I learned

**Maintaining someone else's code is a skill.** You have to understand the original design well enough to know what you can change and what you'd break. Roundaround's mod has a clean separation between client registry, server registry, and the Mixin layer — which made the port tractable. A messier codebase would have meant rewriting more than retargeting.

**Mixin debugging is pattern recognition.** After the third "target not found" crash, you stop being surprised and start being systematic: check the mapping changes, check the MCP/Yarn diff, check whether the class was renamed or the method was pulled up into a superclass.

**Mojang breaks things for reasons.** The `ItemStack` constructor NPE during recipe prepare isn't an accident — it's a consequence of moving component binding later in the load sequence, probably for performance or correctness reasons. Once I understood *why* the old pattern broke, the fix was obvious. Reading what changed, not just where it crashed, is faster in the long run.

---

## Tech

- **Fabric Loader** ≥ 0.19.2 on **MC 26.1.2**
- **Fabric API** 0.146.1+26.1.2
- **Java 25**
- Composite build with a bundled fork of [`mc-fabric-roundalib`](https://github.com/B0bTheSkull/mc-fabric-roundalib) (Roundaround's UI/config library)
- Mixins via SpongePowered ASM + MixinExtras (WrapOperation, Local injection)

---

## What's next

The fork is functional and I use it in my current world. If upstream picks up 26.1.2 support natively, I'd fold back in rather than maintain a parallel branch indefinitely. In the meantime:

- Test the stonecutter recipe path more thoroughly — there are TODO comments in `DecorationItemMixin` around class names that changed and need verification against the live mappings
- Investigate whether the `TooltipDisplay`/`TooltipFlag` type names are final or still provisional in 26.1.2

---

## Credits

- Original mod and all core architecture: [Roundaround](https://github.com/Roundaround/mc-fabric-custom-paintings) (MIT)
- 26.1.2 port and placement anchor change: [B0bTheSkull](https://github.com/B0bTheSkull)

Source: [github.com/B0bTheSkull/mc-fabric-custom-paintings](https://github.com/B0bTheSkull/mc-fabric-custom-paintings)
