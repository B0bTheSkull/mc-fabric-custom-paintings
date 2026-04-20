package me.roundaround.custompaintings.client.gui.widget;

import me.roundaround.roundalib.client.gui.util.GuiUtil;
import me.roundaround.roundalib.client.gui.layout.screen.ThreeSectionLayoutWidget;
import me.roundaround.roundalib.client.gui.widget.drawable.LabelWidget;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;

public class VersionStamp {
  private VersionStamp() {
  }

  public static LabelWidget create(Font font, ThreeSectionLayoutWidget layout) {
    return FabricLoader.getInstance().getModContainer("custompaintings").map((mod) -> {
      Component version = Component.literal("v" + mod.getMetadata().getVersion().getFriendlyString());
      return layout.addNonPositioned(LabelWidget.builder(font, version)
          .hideBackground()
          .showShadow()
          .alignSelfRight()
          .alignSelfTop()
          .alignTextRight()
          .build(), (parent, self) -> self.setPosition(layout.getWidth() - GuiUtil.PADDING, GuiUtil.PADDING));
    }).orElse(null);
  }
}
