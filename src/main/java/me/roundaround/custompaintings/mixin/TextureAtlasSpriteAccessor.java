package me.roundaround.custompaintings.mixin;

import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(TextureAtlasSprite.class)
public interface TextureAtlasSpriteAccessor {
  @Invoker("<init>")
  static TextureAtlasSprite invokeNew(
      Identifier atlasLocation,
      SpriteContents contents,
      int atlasWidth,
      int atlasHeight,
      int x,
      int y,
      int mipLevel) {
    throw new AssertionError();
  }
}
