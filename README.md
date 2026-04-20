## Custom Paintings — MC 26.1.2 fork

Fork of [Roundaround/mc-fabric-custom-paintings](https://github.com/Roundaround/mc-fabric-custom-paintings) ported to **Minecraft 26.1.2** with Fabric.

Add your own custom paintings to Minecraft. Custom sizes, unlimited amount, GUI for placing and managing them.

### Status

- **MC**: 26.1.2
- **Fabric Loader**: ≥ 0.19.2
- **Fabric API**: 0.146.1+26.1.2
- **Java**: 25
- **Required dep**: bundled fork of [`mc-fabric-roundalib`](https://github.com/B0bTheSkull/mc-fabric-roundalib) (composite build)

### What's different from upstream

This fork ports the mod to MC 26.1.2 and adjusts placement UX:

- Mixin retargeting for new mappings (`Screen.handleComponentClicked` → `defaultHandleGameClickEvent`, `RecipeManager.prepare` updated for new `RecipeMap`/`ItemStackTemplate` API, `WorldLoader.PackConfig.load` → `createResourceManager`, `PaintingRenderer.updateRenderState` → `extractRenderState`, etc.)
- `BakedModelManagerAccessor` field rename (`bakedItemModels` → `bakedItemStackModels`)
- `ServerResourcePackLoaderMixin` removed (target class no longer exists)
- `ServerRecipeManagerMixin` rebuilt to use `ItemStackTemplate(Item, DataComponentPatch)` directly — vanilla `new ItemStack(Items.PAINTING)` now NPEs during recipe prepare phase because item component holders aren't bound yet
- **Bottom-left placement anchor**: clicked block becomes the bottom-left of the painting, painting extends up-and-right (vanilla centered them — confusing for non-square sizes)

### Building

Requires JDK 25. The Lutris/Prism bundled JDK works:

```bash
JAVA_HOME=/path/to/jdk-25 ./gradlew build
```

Output: `build/libs/custompaintings-1.0.0.jar`

You also need the roundalib jars built — they're in `../mc-fabric-roundalib/modules/*/build/libs/roundalib-*-4.0.0.jar`.

### Installing

Drop these jars in your Fabric mods folder:

- `custompaintings-1.0.0.jar`
- `roundalib-4.0.0.jar`
- `roundalib-config-4.0.0.jar`
- `roundalib-config-gui-4.0.0.jar`
- `roundalib-gui-4.0.0.jar`
- `roundalib-network-4.0.0.jar`
- `roundalib-observables-4.0.0.jar`

Plus the standard Fabric API for 26.1.2.

### Adding your own paintings

Painting packs live **per-world** at `<save>/custompaintings/<pack name>/`.

```
saves/MyWorld/custompaintings/MyPack/
├── custompaintings.json
└── images/
    ├── painting1.png
    └── painting2.png
```

`custompaintings.json` format:

```json
{
  "id": "mypack",
  "name": "My Pack",
  "description": "My paintings",
  "paintings": [
    {
      "id": "painting1",
      "name": "Sunset",
      "artist": "Me",
      "width": 4,
      "height": 3
    }
  ]
}
```

Width/height are in **blocks** (not pixels). The matching PNG goes in `images/<id>.png`.

### Image quality

Each painting block = 16 vanilla pixels. The mod uses your source image's native resolution in the texture atlas — bigger source = sharper. Practical sweet spot: source dimensions where each painting block ≈ 256–400 px (e.g., 1280×768 for a 5×3, 1600×1600 for a 4×4). The atlas stitcher caps at ~2048 per side, so going bigger than that gets downscaled.

### Aspect ratio

Images are **stretched** to fit the painting variant's dimensions. No auto-letterbox. Match your image aspect to the variant aspect or pre-process the PNG:

| Variant (W×H) | Aspect | Suggested image |
|---|---|---|
| 1×1 | 1:1 | square |
| 4×4 | 1:1 | square |
| 4×3 | 4:3 | landscape |
| 5×3 | 5:3 (~16:9.6) | landscape |
| 3×5 | 3:5 (portrait) | portrait |

### Placement

Right-click a wall with a painting → 1×1 placeholder appears + picker GUI opens → click an image → painting upgrades to its real size, anchored bottom-left at the clicked block.

If the painting drops off the wall after selecting: vanilla's `survives()` check failed because the wall isn't large enough to back the full painting. Build a wall at least as big as the largest variant you want to use (5×5 covers all current standard sizes).

### Sharing painting packs across worlds

Symlink the `custompaintings/` folder to a shared location so you don't have to copy per save:

```bash
mkdir -p ~/mc-painting-packs
mv saves/MyWorld/custompaintings/* ~/mc-painting-packs/
ln -s ~/mc-painting-packs saves/OtherWorld/custompaintings
```

### Credits

- Original mod: [Roundaround](https://github.com/Roundaround/mc-fabric-custom-paintings) (MIT)
- 26.1.2 port: [B0bTheSkull](https://github.com/B0bTheSkull)

### License

MIT — see `LICENSE`.
