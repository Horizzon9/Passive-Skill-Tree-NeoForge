package daripher.skilltree.client.widget;

import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

/**
 * Multi-line text input. Since 1.21.5 the {@link MultiLineEditBox} constructor is package-private,
 * so this widget wraps an instance created through its builder and forwards input/rendering to it.
 */
public class TextArea extends AbstractWidget implements TickingWidget {
  private final MultiLineEditBox editBox;

  public TextArea(int x, int y, int width, int height, String defaultValue) {
    super(x, y, width, height, Component.empty());
    this.editBox =
        MultiLineEditBox.builder()
            .setX(x)
            .setY(y)
            .setPlaceholder(Component.empty())
            .build(Minecraft.getInstance().font, width, height, Component.empty());
    editBox.setValue(defaultValue);
  }

  @Override
  protected void extractWidgetRenderState(
      @NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
    syncState();
    editBox.extractRenderState(graphics, mouseX, mouseY, partialTick);
  }

  @Override
  public boolean keyPressed(@NotNull KeyEvent event) {
    return isFocused() && editBox.keyPressed(event);
  }

  @Override
  public boolean charTyped(@NotNull CharacterEvent event) {
    return editBox.charTyped(event);
  }

  @Override
  public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double delta) {
    return isFocused() && editBox.mouseScrolled(mouseX, mouseY, scrollX, delta);
  }

  @Override
  public boolean mouseClicked(@NotNull MouseButtonEvent event, boolean doubleClick) {
    syncState();
    setFocused(clicked(event.x(), event.y()));
    return editBox.mouseClicked(event, doubleClick);
  }

  @Override
  public boolean mouseDragged(@NotNull MouseButtonEvent event, double dragX, double dragY) {
    return editBox.mouseDragged(event, dragX, dragY);
  }

  @Override
  public boolean mouseReleased(@NotNull MouseButtonEvent event) {
    return editBox.mouseReleased(event);
  }

  @Override
  public boolean isMouseOver(double mouseX, double mouseY) {
    return editBox.isMouseOver(mouseX, mouseY);
  }

  @Override
  public void setFocused(boolean focused) {
    super.setFocused(focused);
    editBox.setFocused(focused);
  }

  @Override
  public void setX(int x) {
    super.setX(x);
    editBox.setX(x);
  }

  @Override
  public void setY(int y) {
    super.setY(y);
    editBox.setY(y);
  }

  private boolean clicked(double mouseX, double mouseY) {
    return active
        && visible
        && mouseX >= getX()
        && mouseY >= getY()
        && mouseX < getX() + width
        && mouseY < getY() + height;
  }

  private void syncState() {
    editBox.setX(getX());
    editBox.setY(getY());
    editBox.visible = visible;
    editBox.active = active;
  }

  public String getValue() {
    return editBox.getValue();
  }

  public void setValue(String value) {
    editBox.setValue(value);
  }

  public TextArea setResponder(@NotNull Consumer<String> responder) {
    editBox.setValueListener(responder);
    return this;
  }

  @Override
  protected void updateWidgetNarration(@NotNull NarrationElementOutput output) {
    editBox.updateNarration(output);
  }

  @Override
  public void onWidgetTick() {}
}
