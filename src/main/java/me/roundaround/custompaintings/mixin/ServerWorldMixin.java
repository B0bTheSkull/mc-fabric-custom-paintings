package me.roundaround.custompaintings.mixin;

import me.roundaround.custompaintings.server.ServerPaintingManager;
import me.roundaround.custompaintings.server.world.ServerWorldExtensions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.SavedDataStorage; // TODO: verify - was PersistentStateManager
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(ServerLevel.class)
public abstract class ServerWorldMixin implements ServerWorldExtensions {
  @Shadow
  public abstract SavedDataStorage getDataStorage(); // TODO: verify method name - was getPersistentStateManager

  @Override
  public ServerPaintingManager custompaintings$getPaintingManager() {
    return this.getDataStorage().computeIfAbsent(ServerPaintingManager.STATE_TYPE); // TODO: verify method name - was getOrCreate
  }
}
