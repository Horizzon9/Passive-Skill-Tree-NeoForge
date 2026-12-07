package daripher.skilltree.client.widget;

import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class Button extends net.minecraft.client.gui.components.Button {
  protected net.minecraft.client.gui.components.Button.OnPress pressFunc;

  public Button(int x, int y, int width, int height, Component message) {
    super(x, y, width, height, message, b -> {}, Supplier::get);
    this.pressFunc = b -> {};
  }

  public void setPressFunc(net.minecraft.client.gui.components.Button.OnPress pressFunc) {
    this.pressFunc = pressFunc;
  }

  @Override
  public void onPress(@NotNull InputWithModifiers input) {
    onPress();
  }

  public void onPress() {
    pressFunc.onPress(this);
  }

  @Override
  protected void extractContents(
      @NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
    renderBackground(graphics);
    renderText(graphics);
  }

  protected void renderBackground(@NotNull GuiGraphicsExtractor graphics) {
    Identifier texture = Identifier.parse("skilltree:textures/screen/widgets.png");
    int v = getTextureVariant() * 14;
    graphics.blit(
        RenderPipelines.GUI_TEXTURED, texture, getX(), getY(), 0, v, width / 2, height, 256, 256);
    graphics.blit(
        RenderPipelines.GUI_TEXTURED,
        texture,
        getX() + width / 2,
        getY(),
        -width / 2,
        v,
        width / 2,
        height,
        256,
        256);
  }

  protected void renderText(@NotNull GuiGraphicsExtractor graphics) {
    Minecraft minecraft = Minecraft.getInstance();
    Font font = minecraft.font;
    int textColor = ARGB.color(Mth.ceil(alpha * 255F), getLabelTextColor());
    graphics.centeredText(
        font, getMessage(), getX() + width / 2, getY() + (height - 8) / 2, textColor);
  }

  protected int getTextureVariant() {
    return !isActive() ? 0 : isHoveredOrFocused() ? 2 : 1;
  }

  @Override
  public boolean keyPressed(@NotNull KeyEvent event) {
    return false;
  }

  @Override
  public boolean isMouseOver(double mouseX, double mouseY) {
    return visible
        && mouseX >= getX()
        && mouseY >= getY()
        && mouseX < getX() + width
        && mouseY < getY() + height;
  }
}
