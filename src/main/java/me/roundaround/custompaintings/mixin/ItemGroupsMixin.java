package me.roundaround.custompaintings.mixin;

import java.util.HashSet;
import java.util.function.Predicate;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import me.roundaround.custompaintings.entity.decoration.painting.PaintingData;
import me.roundaround.custompaintings.server.registry.ServerPaintingRegistry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;
import net.minecraft.world.entity.decoration.painting.PaintingVariants;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs; // TODO: verify class name - was ItemGroups
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Holder;

@Mixin(CreativeModeTabs.class)
public class ItemGroupsMixin {
  @Inject(method = "addPaintings", at = @At("RETURN")) // TODO: verify method name in 26.1.2
  private static void afterAddPaintings(
      CreativeModeTab.Output entries,
      HolderLookup.Provider registries,
      HolderLookup.RegistryLookup<PaintingVariant> registryWrapper,
      Predicate<Holder<PaintingVariant>> filter,
      CreativeModeTab.TabVisibility stackVisibility,
      CallbackInfo ci) {
    Holder<PaintingVariant> kebab = registryWrapper.getOrThrow(PaintingVariants.KEBAB);
    if (!filter.test(kebab)) {
      return;
    }

    HashSet<String> added = new HashSet<>();

    ServerPaintingRegistry.getInstance().getActivePacks().forEach((pack) -> {
      pack.paintings().forEach((painting) -> {
        String id = painting.id().toString();
        if (added.contains(id)) {
          return;
        }
        added.add(id);

        ItemStack stack = new ItemStack(Items.PAINTING);

        CompoundTag nbt = new CompoundTag();
        nbt.putString(PaintingData.PACK_NBT_KEY, pack.name());
        nbt.putString(PaintingData.PAINTING_NBT_KEY, id);

        stack.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, (existing) -> {
          return CustomData.of(existing.copyTag().merge(nbt));
        });

        entries.accept(stack, stackVisibility);
      });
    });
  }
}
