package me.roundaround.custompaintings.client.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.Identifier;
// TODO: verify Mojang equivalents for ResourcePack/ResourcePackProfile/InputSupplier
// Yarn: net.minecraft.resource.ResourcePack, ResourcePackProfile, InputSupplier
// Mojang: net.minecraft.server.packs.PackResources, net.minecraft.server.packs.repository.Pack
import net.minecraft.server.packs.PackMetadataResources;
import net.minecraft.server.packs.repository.Pack;

import java.io.InputStream;

@Environment(EnvType.CLIENT)
public class VanillaIconSprite {
  public static SpriteContents create(Minecraft client, Identifier spriteId, String profileId) {
    Pack pack = client.getResourcePackRepository().getPack(profileId);
    if (pack == null) {
      return MissingTextureAtlasSprite.create();
    }

    try (PackMetadataResources resourcePack = pack.openMetadata()) {
      // TODO: verify openRoot equivalent - may be getRootResource or similar in Mojang 26.1.2
      var inputSupplier = resourcePack.getRootResource("pack.png");
      if (inputSupplier == null) {
        return MissingTextureAtlasSprite.create();
      }

      try (InputStream inputStream = inputSupplier.get()) {
        NativeImage nativeImage = NativeImage.read(inputStream);
        int width = nativeImage.getWidth();
        int height = nativeImage.getHeight();
        return new SpriteContents(spriteId, new FrameSize(width, height), nativeImage);
      }
    } catch (Exception e) {
      return MissingTextureAtlasSprite.create();
    }
  }
}
