package me.roundaround.custompaintings.mixin;

import me.roundaround.custompaintings.CustomPaintingsMod;
import me.roundaround.custompaintings.client.gui.screen.LegacyConvertScreen;
import me.roundaround.custompaintings.config.CustomPaintingsPerWorldConfig;
import me.roundaround.roundalib.client.gui.util.GuiUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.ClickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class ScreenMixin {
  @Inject(
      method = "defaultHandleGameClickEvent(Lnet/minecraft/network/chat/ClickEvent;Lnet/minecraft/client/Minecraft;Lnet/minecraft/client/gui/screens/Screen;)V",
      require = 0,
      at = @At("HEAD"),
      cancellable = true
  )
  private static void custompaintings$interceptTextClick(ClickEvent clickEvent, Minecraft client, Screen screen, CallbackInfo ci) {
    if (!(clickEvent instanceof ClickEvent.RunCommand runCommand)) {
      return;
    }

    switch (runCommand.command()) {
      case CustomPaintingsMod.MSG_CMD_IGNORE -> {
        GuiUtil.playClickSound();
        ignore(client);
        ci.cancel();
      }
      case CustomPaintingsMod.MSG_CMD_OPEN_CONVERT_SCREEN -> {
        GuiUtil.playClickSound();
        openConvertScreen(client);
        ci.cancel();
      }
      default -> {
      }
    }
  }

  @Unique
  private static void ignore(Minecraft client) {
    CustomPaintingsPerWorldConfig.getInstance().silenceConvertPrompt.setValue(true);
    CustomPaintingsPerWorldConfig.getInstance().writeToStore();

    if (client.gui.screen() instanceof ChatScreen) {
      client.setScreenAndShow(null);
    }
  }

  @Unique
  private static void openConvertScreen(Minecraft client) {
    client.setScreenAndShow(new LegacyConvertScreen(client, null));
  }
}
