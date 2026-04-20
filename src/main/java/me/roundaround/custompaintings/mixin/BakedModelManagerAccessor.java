package me.roundaround.custompaintings.mixin;

import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.renderer.item.ItemModel; // TODO: verify package path
import net.minecraft.client.resources.model.ModelManager; // TODO: verify - was BakedModelManager
import net.minecraft.resources.Identifier;

@Mixin(ModelManager.class) // TODO: verify - was BakedModelManager
public interface BakedModelManagerAccessor {
  @Accessor("bakedItemModels") // TODO: verify field name in 26.1.2
  Map<Identifier, ItemModel> getBakedItemModels();

  @Accessor("bakedItemModels") // TODO: verify field name in 26.1.2
  void setBakedItemModels(Map<Identifier, ItemModel> bakedItemModels);
}
