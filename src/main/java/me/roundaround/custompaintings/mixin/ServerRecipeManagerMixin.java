package me.roundaround.custompaintings.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.roundaround.custompaintings.config.CustomPaintingsPerWorldConfig;
import me.roundaround.custompaintings.entity.decoration.painting.PaintingData;
import me.roundaround.roundalib.config.option.BooleanConfigOption;
import me.roundaround.custompaintings.server.registry.ServerPaintingRegistry;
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

import java.util.ArrayList;
import java.util.HashSet;

@Mixin(RecipeManager.class)
public abstract class ServerRecipeManagerMixin {
  @WrapOperation(
      method = "prepare", at = @At(
      value = "INVOKE",
      target = "Lnet/minecraft/world/item/crafting/RecipeMap;create(Ljava/lang/Iterable;)Lnet/minecraft/world/item/crafting/RecipeMap;"
  )
  )
  private RecipeMap appendPreparedRecipes(Iterable<RecipeHolder<?>> recipes, Operation<RecipeMap> original) {
    BooleanConfigOption config = CustomPaintingsPerWorldConfig.getInstance().pickPaintingWithStoneCutter;
    if (config == null || !config.getValue()) {
      return original.call(recipes);
    }

    Ingredient ingredient = Ingredient.of(Items.PAINTING);

    ArrayList<RecipeHolder<?>> expanded = new ArrayList<>();
    recipes.forEach(expanded::add);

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

        expanded.add(new RecipeHolder<>(
            ResourceKey.create(Registries.RECIPE, id),
            new StonecutterRecipe(new Recipe.CommonInfo(true), ingredient, template)
        ));
        added.add(id);
      });
    });

    return original.call(expanded);
  }
}
