package me.roundaround.custompaintings.mixin;

import java.util.Optional;
import java.util.function.Consumer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import me.roundaround.custompaintings.client.registry.ClientPaintingRegistry;
import me.roundaround.custompaintings.entity.decoration.painting.PaintingData;
import me.roundaround.custompaintings.entity.decoration.painting.PaintingEntityExtensions;
import me.roundaround.custompaintings.network.Networking;
import me.roundaround.custompaintings.server.network.ServerNetworking;
import me.roundaround.custompaintings.util.CustomId;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay; // TODO: verify class name - was TooltipDisplayComponent
import net.minecraft.world.entity.decoration.painting.Painting;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;
import net.minecraft.world.entity.decoration.painting.PaintingVariants;
import net.minecraft.world.item.HangingEntityItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.TooltipFlag; // TODO: verify - was tooltip.TooltipType
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

@Mixin(HangingEntityItem.class)
public abstract class DecorationItemMixin {
  @WrapOperation(method = "useOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/decoration/painting/Painting;create" +
      "(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;)" +
      "Ljava/util/Optional;"))
  private Optional<Painting> wrapPlacePainting(
      Level world,
      BlockPos pos,
      Direction facing,
      Operation<Optional<Painting>> original,
      @Local(argsOnly = true) UseOnContext context,
      @Local ItemStack stack) {
    if (!(context.getPlayer() instanceof ServerPlayer player) ||
        !ServerPlayNetworking.canSend(player, Networking.EditPaintingS2C.ID)) {
      return original.call(world, pos, facing);
    }

    Optional<Holder.Reference<PaintingVariant>> placeholderVariant = world.registryAccess()
        .lookupOrThrow(Registries.PAINTING_VARIANT)
        .get(PaintingVariants.KEBAB);
    if (placeholderVariant.isEmpty()) {
      return Optional.empty();
    }

    Painting painting = new Painting(world, pos, facing, placeholderVariant.get());

    PaintingData data = getStackPainting(stack);
    if (data != null && !data.isEmpty()) {
      ((PaintingEntityExtensions) painting).custompaintings$setData(data);
      return Optional.of(painting);
    }

    if (!painting.survives()) {
      return Optional.empty();
    }

    ((PaintingEntityExtensions) painting).custompaintings$setEditor(player.getUUID());

    ServerNetworking.sendEditPaintingPacket(player, painting.getUUID(), painting.getId(), pos, facing);

    return Optional.of(painting);
  }

  @Inject(method = "appendHoverText", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;get(Lnet/minecraft/core/component/DataComponentType;)Ljava/lang/Object;"), cancellable = true) // TODO: verify method name appendHoverText
  private void appendCustomTooltip(
      ItemStack stack,
      Item.TooltipContext context,
      TooltipDisplay displayComponent, // TODO: verify class name
      Consumer<Component> textConsumer,
      TooltipFlag type, // TODO: verify TooltipFlag
      CallbackInfo ci) {
    PaintingData painting = getStackPainting(stack);
    if (painting == null || painting.isEmpty()) {
      return;
    }

    textConsumer.accept(painting.getTooltipNameText());
    painting.getTooltipArtistText().ifPresent(textConsumer);

    getStackPackName(stack).ifPresent((pack) -> {
      textConsumer.accept(Component.literal(pack).withStyle(ChatFormatting.AQUA));
    });

    textConsumer.accept(painting.getTooltipDimensionsText());
    ci.cancel();
  }

  @Unique
  private static PaintingData getStackPainting(ItemStack stack) {
    CustomData component = stack.get(DataComponents.CUSTOM_DATA);
    if (component == null || component.isEmpty()) {
      return null;
    }

    CompoundTag nbt = component.copyTag();
    String id = nbt.getString(PaintingData.PAINTING_NBT_KEY).orElse(null);
    if (id == null || id.isEmpty()) {
      return null;
    }

    PaintingData painting = ClientPaintingRegistry.getInstance().get(CustomId.parse(id));
    if (painting == null || painting.isEmpty()) {
      return null;
    }

    return painting;
  }

  @Unique
  private static Optional<String> getStackPackName(ItemStack stack) {
    CustomData component = stack.get(DataComponents.CUSTOM_DATA);
    if (component == null || component.isEmpty()) {
      return null;
    }

    CompoundTag nbt = component.copyTag();
    return nbt.getString(PaintingData.PACK_NBT_KEY);
  }
}
