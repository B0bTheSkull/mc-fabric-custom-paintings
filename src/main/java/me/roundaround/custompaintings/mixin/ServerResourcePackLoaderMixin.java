package me.roundaround.custompaintings.mixin;

import me.roundaround.custompaintings.client.registry.ItemManager;
import net.minecraft.client.server.IntegratedServer; // TODO: verify - ServerResourcePackLoader may have different Mojang path
// TODO: The actual Mojang class for ServerResourcePackLoader needs verification
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.server.ServerResourcePackLoader") // TODO: verify actual Mojang class path
public class ServerResourcePackLoaderMixin {
  @Inject(method = "onReloadSuccess", at = @At("HEAD")) // TODO: verify method name in 26.1.2
  private void onResourcePackReload(CallbackInfo ci) {
    ItemManager.getInstance().rebuild();
  }
}
