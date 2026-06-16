package me.roundaround.custompaintings.client.gui.screen;

import me.roundaround.custompaintings.CustomPaintingsMod;
import me.roundaround.custompaintings.client.gui.widget.VersionStamp;
import me.roundaround.custompaintings.client.registry.CacheManager;
import me.roundaround.custompaintings.config.CustomPaintingsConfig;
import me.roundaround.custompaintings.config.CustomPaintingsPerWorldConfig;
import me.roundaround.roundalib.client.gui.layout.linear.LinearLayoutWidget;
import me.roundaround.roundalib.client.gui.layout.screen.ThreeSectionLayoutWidget;
import me.roundaround.roundalib.client.gui.screen.ConfigScreen;
import me.roundaround.roundalib.client.gui.util.GuiUtil;
import me.roundaround.roundalib.client.gui.widget.FlowListWidget;
import me.roundaround.roundalib.client.gui.widget.NarratableEntryListWidget;
import me.roundaround.roundalib.client.gui.widget.drawable.LabelWidget;
import me.roundaround.custompaintings.util.StringUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.client.gui.screens.LoadingDotsText; // TODO: verify LoadingDisplay equivalent in 26.1.2
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonColors;
import net.minecraft.util.Util;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Supplier;
import java.util.stream.Stream;

public class CacheScreen extends Screen {
  private static final int BUTTON_WIDTH = Button.SMALL_WIDTH;
  private static final Component LABEL_SERVERS = Component.translatable("custompaintings.cache.servers");
  private static final Component LABEL_IMAGES = Component.translatable("custompaintings.cache.images");
  private static final Component LABEL_SHARED = Component.translatable("custompaintings.cache.shared");
  private static final Component LABEL_BYTES = Component.translatable("custompaintings.cache.bytes");

  private final ThreeSectionLayoutWidget layout = new ThreeSectionLayoutWidget(this);
  private final Screen parent;

  public CacheScreen(Screen parent) {
    super(Component.translatable("custompaintings.cache.title"));
    this.parent = parent;
  }

  @Override
  protected void init() {
    assert this.minecraft != null;

    this.layout.addHeader(this.font, this.title);

    StatsList list = this.layout.addBody(new StatsList(this.minecraft, this.layout));
    this.fetchStats(list, CacheManager.getInstance()::getStats);

    this.layout.addFooter(Button.builder(
        Component.translatable("custompaintings.cache.clear"),
        (b) -> this.clearCache(list)
    ).width(BUTTON_WIDTH).build());
    this.layout.addFooter(Button.builder(
            Component.translatable("custompaintings.cache.configure"),
            (b) -> this.navigateConfig()
        )
        .width(BUTTON_WIDTH)
        .build());
    this.layout.addFooter(Button.builder(CommonComponents.GUI_DONE, (b) -> this.onClose()).width(BUTTON_WIDTH).build());

    VersionStamp.create(this.font, this.layout);

    this.layout.visitWidgets(this::addRenderableWidget);
    this.repositionElements();
  }

  @Override
  protected void repositionElements() {
    this.layout.arrangeElements();
  }

  @Override
  public void onClose() {
    assert this.minecraft != null;
    this.minecraft.setScreenAndShow(this.parent);
  }

  private void clearCache(StatsList list) {
    this.fetchStats(list, CacheManager.getInstance()::clear);
  }

  private void fetchStats(StatsList list, Supplier<CacheManager.CacheStats> supplier) {
    CompletableFuture.supplyAsync(supplier, Util.ioPool())
        .orTimeout(30, TimeUnit.SECONDS)
        .whenCompleteAsync(
            (result, exception) -> {
              if (exception != null || result == null) {
                if (exception instanceof TimeoutException) {
                  CustomPaintingsMod.LOGGER.warn("Timeout while loading cache stats:", exception);
                } else if (exception != null) {
                  CustomPaintingsMod.LOGGER.warn("Exception raised while loading cache stats:", exception);
                }
                list.setError();
              } else {
                list.setStats(result.servers(), result.images(), result.shared(), result.bytes());
              }
            }, this.minecraft
        );
  }

  private void navigateConfig() {
    assert this.minecraft != null;
    this.minecraft.setScreenAndShow(new ConfigScreen(
        this,
        "custompaintings",
        CustomPaintingsConfig.getInstance(),
        CustomPaintingsPerWorldConfig.getInstance()
    ));
  }

  private static class StatsList extends NarratableEntryListWidget<StatsList.Entry> {
    public StatsList(Minecraft client, ThreeSectionLayoutWidget layout) {
      super(client, layout);

      this.setShouldHighlightHover(false);
      this.setShouldHighlightSelection(false);
      this.setAlternatingRowShading(true);

      this.addEntry(LoadingEntry.factory(client.font));
    }

    public void setError() {
      this.clearEntries();
      this.addEntry(ErrorEntry.factory(this.client.font));
      this.arrangeElements();
    }

    public void setStats(int servers, int images, int shared, long bytes) {
      this.clearEntries();

      Component valueServers = Component.literal(String.valueOf(servers));
      Component valueImages = Component.literal(String.valueOf(images));
      Component valueShared = Component.literal(String.valueOf(shared));
      Component valueBytes = Component.literal(StringUtil.formatBytes(bytes));
      int maxValueWidth = Stream.of(valueServers, valueImages, valueBytes)
          .mapToInt(this.client.font::width)
          .max()
          .orElse(1);

      this.addEntry(StatEntry.factory(this.client.font, LABEL_SERVERS, valueServers, maxValueWidth));
      this.addEntry(StatEntry.factory(this.client.font, LABEL_IMAGES, valueImages, maxValueWidth));
      this.addEntry(StatEntry.factory(this.client.font, LABEL_SHARED, valueShared, maxValueWidth));
      this.addEntry(StatEntry.factory(this.client.font, LABEL_BYTES, valueBytes, maxValueWidth));
      this.arrangeElements();
    }

    private abstract static class Entry extends NarratableEntryListWidget.Entry {
      protected Entry(int index, int left, int top, int width) {
        super(index, left, top, width, 11);
      }
    }

    private static class LoadingEntry extends Entry {
      private static final Component LOADING_TEXT = Component.translatable("custompaintings.cache.loading");

      private final Font font;

      protected LoadingEntry(int index, int left, int top, int width, Font font) {
        super(index, left, top, width);
        this.font = font;
      }

      public static FlowListWidget.EntryFactory<LoadingEntry> factory(Font font) {
        return (index, left, top, width) -> new LoadingEntry(index, left, top, width, font);
      }

      @Override
      protected void renderContent(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        int x = this.getContentCenterX() - this.font.width(LOADING_TEXT) / 2;
        int y = this.getContentTop() + (this.getContentHeight() - this.font.lineHeight) / 2;
        context.text(this.font, LOADING_TEXT, x, y, GuiUtil.LABEL_COLOR, false);

        // TODO: verify LoadingDisplay.get equivalent in 26.1.2
        String spinner = LoadingDotsText.get(Util.getMillis());
        x = this.getContentCenterX() - this.font.width(spinner) / 2;
        y += this.font.lineHeight;
        context.text(this.font, spinner, x, y, CommonColors.GRAY, false);
      }

      @Override
      public Component getNarration() {
        return LOADING_TEXT;
      }
    }

    private static class ErrorEntry extends Entry {
      private static final Component MESSAGE_LINE_1 = Component.translatable("custompaintings.cache.error1");
      private static final Component MESSAGE_LINE_2 = Component.translatable("custompaintings.cache.error2");

      private final LabelWidget label;

      protected ErrorEntry(int index, int left, int top, int width, Font font) {
        super(index, left, top, width);

        this.label = LabelWidget.builder(font, List.of(MESSAGE_LINE_1, MESSAGE_LINE_2))
            .position(this.getContentCenterX(), this.getContentCenterY())
            .dimensions(this.getContentWidth(), this.getContentHeight())
            .alignSelfCenterX()
            .alignSelfCenterY()
            .alignTextCenterX()
            .alignTextCenterY()
            .hideBackground()
            .showShadow()
            .color(CommonColors.RED)
            .build();

        this.addDrawable(this.label);
      }

      @Override
      public Component getNarration() {
        return this.label.getText();
      }

      public static FlowListWidget.EntryFactory<ErrorEntry> factory(Font font) {
        return (index, left, top, width) -> new ErrorEntry(index, left, top, width, font);
      }

      @Override
      public void arrangeElements() {
        this.label.batchUpdates(() -> {
          this.label.setPosition(this.getContentCenterX(), this.getContentCenterY());
          this.label.setSize(this.getContentWidth(), this.getContentHeight());
        });
      }
    }

    private static class StatEntry extends Entry {
      private final Component label;
      private final Component value;

      public StatEntry(
          int index,
          int left,
          int top,
          int width,
          Font font,
          Component label,
          Component value,
          int valueColumnWidth
      ) {
        super(index, left, top, width);
        this.label = label;
        this.value = value;

        LinearLayoutWidget layout = this.addLayout(
            LinearLayoutWidget.horizontal().spacing(GuiUtil.PADDING).defaultOffAxisContentAlignCenter(), (self) -> {
              self.setPositionAndDimensions(
                  this.getContentLeft(),
                  this.getContentTop(),
                  this.getContentWidth(),
                  this.getContentHeight()
              );
            }
        );

        layout.add(
            LabelWidget.builder(font, this.label)
                .alignTextLeft()
                .hideBackground()
                .showShadow()
                .overflowBehavior(LabelWidget.OverflowBehavior.SCROLL)
                .build(),
            (parent, self) -> self.setWidth(this.getContentWidth() - parent.getSpacing() - valueColumnWidth)
        );

        layout.add(LabelWidget.builder(font, this.value)
            .alignTextRight()
            .hideBackground()
            .showShadow()
            .width(valueColumnWidth)
            .build());

        layout.visitWidgets(this::addDrawable);
      }

      @Override
      public Component getNarration() {
        return this.label.copy().append(this.value);
      }

      public static FlowListWidget.EntryFactory<StatEntry> factory(
          Font font,
          Component label,
          Component value,
          int valueColumnWidth
      ) {
        return (index, left, top, width) -> new StatEntry(
            index,
            left,
            top,
            width,
            font,
            label,
            value,
            valueColumnWidth
        );
      }
    }
  }
}
