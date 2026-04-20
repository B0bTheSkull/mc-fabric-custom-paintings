package me.roundaround.custompaintings.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.roundaround.custompaintings.config.CustomPaintingsPerWorldConfig;
import me.roundaround.custompaintings.entity.decoration.painting.PaintingData;
import me.roundaround.roundalib.config.option.BooleanConfigOption;
import me.roundaround.custompaintings.server.registry.ServerPaintingRegistry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.ItemStack;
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
      method = "prepare", at = @At( // TODO: verify full method descriptor for 26.1.2 PreparedRecipes equivalent
      value = "INVOKE",
      target = "Lnet/minecraft/world/item/crafting/RecipeMap;create(Ljava/lang/Iterable;)Lnet/minecraft/world/item/crafting/RecipeMap;" // TODO: verify - PreparedRecipes may be RecipeMap or similar
  )
  )
  private RecipeMap appendPreparedRecipes(Iterable<RecipeHolder<?>> recipes, Operation<RecipeMap> original) { // TODO: verify RecipeEntry->RecipeHolder, PreparedRecipes->RecipeMap
    BooleanConfigOption config = CustomPaintingsPerWorldConfig.getInstance().pickPaintingWithStoneCutter;
    if (config == null || !config.getValue()) {
      return original.call(recipes);
    }

    Ingredient ingredient = Ingredient.of(Items.PAINTING);

    ArrayList<RecipeHolder<?>> expanded = new ArrayList<>(); // TODO: verify RecipeHolder vs RecipeEntry
    recipes.forEach(expanded::add);

    HashSet<Identifier> added = new HashSet<>();
    ServerPaintingRegistry.getInstance().getActivePacks().forEach((pack) -> {
      pack.paintings().forEach((painting) -> {
        Identifier id = painting.id().toIdentifier();
        if (added.contains(id)) {
          return;
        }

        ItemStack stack = new ItemStack(Items.PAINTING);

        CompoundTag nbt = new CompoundTag();
        nbt.putString(PaintingData.PACK_NBT_KEY, pack.name());
        nbt.putString(PaintingData.PAINTING_NBT_KEY, id.toString());

        stack.update(
            DataComponents.CUSTOM_DATA, CustomData.EMPTY, (existing) -> {
              return CustomData.of(existing.copyTag().merge(nbt));
            }
        );

        expanded.add(new RecipeHolder<>(
            ResourceKey.create(Registries.RECIPE, id),
            new StonecutterRecipe(new Recipe.CommonInfo(true), ingredient, ItemStackTemplate.fromNonEmptyStack(stack))
        ));
        added.add(id);
      });
    });

    return original.call(expanded);
  }
}
