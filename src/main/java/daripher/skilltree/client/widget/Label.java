package daripher.skilltree.client.widget;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import daripher.skilltree.client.screen.ScreenHelper;
import org.jetbrains.annotations.NotNull;

public class Label extends AbstractWidget {
  public static final Identifier WIDGETS_TEXTURE =
      Identifier.parse("skilltree:textures/screen/widgets.png");
  private boolean hasBackground;

  public Label(int x, int y, Component message) {
    super(x, y, 0, 14, message);
  }

  public Label(int x, int y, int width, int height, Component message) {
    super(x, y, width, height, message);
    setHasBackground(true);
  }

  @Override
  public void extractWidgetRenderState(
      @NotNull GuiGraphicsExtractor graphics, int m, int pMouseY, float partialTick) {
    Minecraft minecraft = Minecraft.getInstance();
    Font font = minecraft.font;
    if (hasBackground) {
      graphics.blit(
          RenderPipelines.GUI_TEXTURED,
          WIDGETS_TEXTURE,
          getX(),
          getY(),
          0,
          14,
          width / 2,
          height,
          256,
          256);
      graphics.blit(
          RenderPipelines.GUI_TEXTURED,
          WIDGETS_TEXTURE,
          getX() + width / 2,
          getY(),
          256 - width / 2,
          14,
          width / 2,
          height,
          256,
          256);
      int textColor = ARGB.color(Mth.ceil(alpha * 255F), getLabelTextColor());
      graphics.centeredText(
          font, getMessage(), getX() + width / 2, getY() + (height - 8) / 2, textColor);
    } else {
      graphics.text(
          font, getMessage(), getX(), getY() + 3, ScreenHelper.adjustColor(getLabelTextColor()));
    }
  }

  @Override
  protected void updateWidgetNarration(@NotNull NarrationElementOutput output) {}

  public void setHasBackground(boolean hasBackground) {
    this.hasBackground = hasBackground;
  }
}
