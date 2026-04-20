package me.roundaround.custompaintings.mixin;

import net.minecraft.client.renderer.item.ItemModelResolver;
import org.spongepowered.asm.mixin.Mixin;

// TODO: Rewrite for MC 26.1.2 — ItemModelResolver has a completely different API.
// No modelGetter/propertiesGetter fields; update() method replaced with
// updateForLiving/updateForNonLiving/updateForTopItem/appendItemLayers.
// This stub keeps the mixin list valid; swapping custom painting item models is deferred.
@Mixin(ItemModelResolver.class)
public abstract class ItemModelManagerMixin {
}
