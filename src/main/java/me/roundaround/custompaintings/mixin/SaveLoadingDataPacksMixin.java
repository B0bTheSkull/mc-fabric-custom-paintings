package me.roundaround.custompaintings.mixin;

import com.mojang.datafixers.util.Pair;
import me.roundaround.custompaintings.server.registry.ServerPaintingRegistry;
import net.minecraft.server.WorldLoader; // TODO: verify - was SaveLoading
import net.minecraft.server.packs.resources.MultiPackResourceManager; // TODO: verify - was LifecycledResourceManager
import net.minecraft.world.level.DataPackConfig; // TODO: verify - was DataConfiguration
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WorldLoader.PackConfig.class) // TODO: verify - was SaveLoading.DataPacks
public abstract class SaveLoadingDataPacksMixin {
  @Shadow
  @Final
  private boolean safeMode;

  @Inject(method = "load", at = @At(value = "RETURN"))
  private void onLoad(CallbackInfoReturnable<Pair<DataPackConfig, MultiPackResourceManager>> cir) { // TODO: verify types
    ServerPaintingRegistry.getInstance().firstLoadPaintingPacks(this.safeMode);
  }
}
