package me.roundaround.custompaintings.mixin;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMultimap;
import com.llamalad7.mixinextras.sugar.Local;
import me.roundaround.custompaintings.config.CustomPaintingsPerWorldConfig;
import me.roundaround.custompaintings.entity.decoration.painting.PaintingData;
import me.roundaround.roundalib.config.option.BooleanConfigOption;
import me.roundaround.custompaintings.server.registry.ServerPaintingRegistry;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.Items;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.*;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashSet;

// MC 26.3: RecipeManager is no longer a reload listener (RecipeManager.prepare and
// RecipeMap.create(Iterable) are gone). Recipes now come from the reloadable RECIPE registry, and
// RecipeManager's constructor (its only caller) builds the map via RecipeMap.create(HolderLookup).
// So this mixin now targets RecipeMap.create and appends the painting stonecutter recipes to its
// builders just before they are built: vanilla still constructs the RecipeMap, and Fabric API's own
// RecipeMap.create RETURN hook (recipe sync) still sees the extra recipes, as it did on 26.2.
@Mixin(RecipeMap.class)
public abstract class ServerRecipeManagerMixin {
  @Inject(
      method = "create", at = @At(
      value = "INVOKE",
      target = "Lcom/google/common/collect/ImmutableMultimap$Builder;build()Lcom/google/common/collect/ImmutableMultimap;"
  )
  )
  private static void appendPreparedRecipes(
      HolderLookup<Recipe<?>> recipes,
      CallbackInfoReturnable<RecipeMap> cir,
      @Local ImmutableMultimap.Builder<RecipeType<?>, RecipeHolder<?>> byType,
      @Local ImmutableMap.Builder<ResourceKey<Recipe<?>>, RecipeHolder<?>> byKey) {
    BooleanConfigOption config = CustomPaintingsPerWorldConfig.getInstance().pickPaintingWithStoneCutter;
    if (config == null || !config.getValue()) {
      return;
    }

    Ingredient ingredient = Ingredient.of(Items.PAINTING);

    HashSet<Identifier> added = new HashSet<>();
    ServerPaintingRegistry.getInstance().getActivePacks().forEach((pack) -> {
      pack.paintings().forEach((painting) -> {
        Identifier id = painting.id().toIdentifier();
        if (added.contains(id)) {
          return;
        }

        CompoundTag nbt = new CompoundTag();
        nbt.putString(PaintingData.PACK_NBT_KEY, pack.name());
        nbt.putString(PaintingData.PAINTING_NBT_KEY, id.toString());

        DataComponentPatch patch = DataComponentPatch.builder()
            .set(DataComponents.CUSTOM_DATA, CustomData.of(nbt))
            .build();
        ItemStackTemplate template = new ItemStackTemplate(Items.PAINTING, patch);

        RecipeHolder<?> holder = new RecipeHolder<>(
            ResourceKey.create(Registries.RECIPE, id),
            new StonecutterRecipe(new Recipe.CommonInfo(true), ingredient, template)
        );
        // Same per-recipe insertion RecipeMap.create(Iterable) did on 26.2.
        byType.put(holder.value().getType(), holder);
        byKey.put(holder.id(), holder);
        added.add(id);
      });
    });
  }
}
