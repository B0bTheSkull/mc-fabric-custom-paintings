package me.roundaround.custompaintings.mixin;

import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.resources.Identifier;

@Mixin(ModelManager.class)
public interface BakedModelManagerAccessor {
  @Accessor("bakedItemStackModels")
  Map<Identifier, ItemModel> getBakedItemModels();

  @Accessor("bakedItemStackModels")
  void setBakedItemModels(Map<Identifier, ItemModel> bakedItemModels);
}
