package me.roundaround.custompaintings.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import me.roundaround.custompaintings.client.registry.ClientPaintingRegistry;
import me.roundaround.custompaintings.client.render.entity.state.PaintingEntityRenderStateExtensions;
import me.roundaround.custompaintings.entity.decoration.painting.PaintingData;
import me.roundaround.custompaintings.entity.decoration.painting.PaintingEntityExtensions;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector; // TODO: verify class name - may have moved
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider; // TODO: verify - was EntityRendererFactory
import net.minecraft.client.renderer.entity.PaintingRenderer; // TODO: verify - was (Painting)Renderer
import net.minecraft.client.renderer.entity.state.PaintingRenderState; // TODO: verify - was (Painting)RenderState
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.decoration.painting.Painting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

// TODO: Verify all mixin target class names and method descriptors for MC 26.1.2
// (Painting)Renderer -> PaintingRenderer (or check actual name)
// (Painting)RenderState -> PaintingRenderState (or check actual name)
// EntityRendererFactory.Context -> EntityRendererProvider.Context (or check actual name)
@Mixin(PaintingRenderer.class)
public abstract class PaintingEntityRendererMixin extends EntityRenderer<Painting, PaintingRenderState> {
  public PaintingEntityRendererMixin(EntityRendererProvider.Context context) {
    super(context);
  }

  @ModifyExpressionValue(
      method = "updateRenderState(Lnet/minecraft/world/entity/decoration/painting/Painting;" +
               "Lnet/minecraft/client/renderer/entity/state/PaintingRenderState;F)V", at = @At( // TODO: verify descriptor
      value = "INVOKE", target = "Lnet/minecraft/core/Holder;value()Ljava/lang/Object;"
  )
  )
  private Object getAltVariant(Object original, @Local(argsOnly = true) Painting painting) {
    PaintingData data = ((PaintingEntityExtensions) painting).custompaintings$getData();
    if (data.isEmpty() || data.vanilla()) {
      return original;
    }
    return data.toVariant();
  }

  @Inject(
      method = "updateRenderState(Lnet/minecraft/world/entity/decoration/painting/Painting;" +
               "Lnet/minecraft/client/renderer/entity/state/PaintingRenderState;F)V", at = @At("RETURN") // TODO: verify descriptor
  )
  private void afterUpdateRenderState(
      Painting painting,
      PaintingRenderState renderState,
      float f,
      CallbackInfo ci
  ) {
    ((PaintingEntityRenderStateExtensions) renderState).custompaintings$setData(((PaintingEntityExtensions) painting).custompaintings$getData());
    List<Component> lines = this.getMultilineLabel(painting);
    ((PaintingEntityRenderStateExtensions) renderState).custompaintings$setLabel(lines);
    renderState.nameTag = lines == null ? null : this.joinLines(lines);
  }

  @Unique
  private Component joinLines(List<Component> lines) {
    if (lines.isEmpty()) {
      return null;
    }
    net.minecraft.network.chat.MutableComponent result = Component.empty().append(lines.get(0));
    for (int i = 1; i < lines.size(); i++) {
      result.append("\n").append(lines.get(i));
    }
    return result;
  }

  @WrapOperation(
      method = "render(Lnet/minecraft/client/renderer/entity/state/PaintingRenderState;" + // TODO: verify descriptor
               "Lcom/mojang/blaze3d/vertex/PoseStack;" +
               "Lnet/minecraft/client/render/command/SubmitNodeCollector;" + // TODO: verify
               "Lnet/minecraft/client/render/state/CameraRenderState;)V", at = @At( // TODO: verify
      value = "INVOKE", target = "Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;atlasLocation()Lnet/minecraft/resources/Identifier;" // TODO: verify method name
  )
  )
  private Identifier swapAtlasId(
      TextureAtlasSprite instance,
      Operation<Identifier> original,
      @Local(argsOnly = true) PaintingRenderState renderState
  ) {
    PaintingData data = ((PaintingEntityRenderStateExtensions) renderState).custompaintings$getData();
    if (data.vanilla()) {
      return original.call(instance);
    }
    return ClientPaintingRegistry.getInstance().getAtlasId();
  }

  @WrapOperation(
      method = "render(Lnet/minecraft/client/renderer/entity/state/PaintingRenderState;" + // TODO: verify descriptor
               "Lcom/mojang/blaze3d/vertex/PoseStack;" +
               "Lnet/minecraft/client/render/command/SubmitNodeCollector;" + // TODO: verify
               "Lnet/minecraft/client/render/state/CameraRenderState;)V", at = @At( // TODO: verify
      value = "INVOKE",
      target = "Lnet/minecraft/client/renderer/entity/PaintingRenderer;renderPainting" + // TODO: verify method signature
               "(Lcom/mojang/blaze3d/vertex/PoseStack;" +
               "Lnet/minecraft/client/render/command/SubmitNodeCollector;" + // TODO: verify
               "Lnet/minecraft/client/renderer/RenderType;[IIILnet/minecraft/client/renderer/texture/TextureAtlasSprite;" +
               "Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;)V"
  )
  )
  private void modifyRenderPaintingArgs(
      PaintingRenderer instance,
      PoseStack matrices,
      SubmitNodeCollector orderedRenderCommandQueue,
      RenderType renderLayer,
      int[] lightmapCoordinates,
      int width,
      int height,
      TextureAtlasSprite frontSprite,
      TextureAtlasSprite backSprite,
      Operation<Void> original,
      @Local(argsOnly = true) PaintingRenderState renderState
  ) {
    PaintingData data = ((PaintingEntityRenderStateExtensions) renderState).custompaintings$getData();
    if (!data.isEmpty() && !data.vanilla()) {
      ClientPaintingRegistry registry = ClientPaintingRegistry.getInstance();
      width = data.width();
      height = data.height();
      frontSprite = registry.getSprite(data);
      backSprite = registry.getBackSprite();
    }

    original.call(
        instance,
        matrices,
        orderedRenderCommandQueue,
        renderLayer,
        lightmapCoordinates,
        width,
        height,
        frontSprite,
        backSprite
    );
  }

  @Unique
  private List<Component> getMultilineLabel(Painting painting) {
    Component customName = painting.getCustomName();
    if (customName != null) {
      return List.of(customName);
    }

    PaintingData data = ((PaintingEntityExtensions) painting).custompaintings$getData();
    if (data.isEmpty()) {
      return null;
    }

    if (data.hasLabel()) {
      return data.getLabelAsLines();
    }

    return List.of(data.getIdText());
  }
}
