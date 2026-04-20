package me.roundaround.custompaintings.client.gui.widget;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.LoadingDotsText;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonColors;
import net.minecraft.util.Util;

public class LoadingButtonWidget extends Button {
  private boolean loading = false;

  public LoadingButtonWidget(
      int x, int y, int width, int height, Component message, OnPress onPress
  ) {
    super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
  }

  public void setLoading(boolean loading) {
    this.loading = loading;
    this.active = !loading;
  }

  public boolean isLoading() {
    return this.loading;
  }

  @Override
  protected void extractContents(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
    this.extractDefaultSprite(context);
    Font font = Minecraft.getInstance().font;
    if (!this.loading) {
      context.centeredText(font, this.getMessage(),
          this.getX() + this.getWidth() / 2,
          this.getY() + (this.getHeight() - font.lineHeight) / 2 + 1,
          this.active ? CommonColors.WHITE : CommonColors.DARK_GRAY);
    } else {
      String spinner = LoadingDotsText.get(Util.getMillis());
      context.centeredText(font, spinner,
          this.getX() + this.getWidth() / 2,
          this.getY() + (this.getHeight() - font.lineHeight) / 2 + 1,
          CommonColors.WHITE);
    }
  }
}
