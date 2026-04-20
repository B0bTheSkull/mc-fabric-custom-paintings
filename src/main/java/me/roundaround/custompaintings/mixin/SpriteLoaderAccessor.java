package me.roundaround.custompaintings.mixin;

// SpriteLoader.stitch() was removed in MC 26.1.2.
// Atlas stitching is now done directly via Stitcher + TextureAtlasSpriteAccessor.
// This file is kept as a placeholder; the mixin target below is valid but injects nothing.

import net.minecraft.client.renderer.texture.SpriteLoader;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(SpriteLoader.class)
public abstract class SpriteLoaderAccessor {
}
