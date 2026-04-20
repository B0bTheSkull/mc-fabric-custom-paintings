package me.roundaround.custompaintings.client.texture;

import com.mojang.blaze3d.platform.NativeImage;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;

import java.io.InputStream;
import java.util.Optional;

@Environment(EnvType.CLIENT)
public class BasicTextureSprite {
  public static SpriteContents fetch(Minecraft client, Identifier spriteId, Identifier textureId) {
    try {
      Optional<Resource> resource = client.getResourceManager().getResource(textureId);
      if (resource.isEmpty()) {
        return MissingTextureAtlasSprite.create();
      }
      try (InputStream stream = resource.get().open()) {
        NativeImage image = NativeImage.read(stream);
        return new SpriteContents(spriteId, new FrameSize(image.getWidth(), image.getHeight()), image);
      }
    } catch (Exception e) {
      return MissingTextureAtlasSprite.create();
    }
  }
}
