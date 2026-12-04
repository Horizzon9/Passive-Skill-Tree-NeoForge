package daripher.skilltree.client.widget.group;

import daripher.skilltree.client.widget.TickingWidget;
import java.awt.geom.Rectangle2D;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

public class WidgetGroup<T extends AbstractWidget> extends AbstractWidget implements TickingWidget {
  protected final Set<T> widgets = new HashSet<>();
  protected Runnable rebuildFunc = () -> {};

  public WidgetGroup(int x, int y, int width, int height) {
    super(x, y, width, height, Component.empty());
  }

  @Override
  protected void extractWidgetRenderState(
      @NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
    widgetsCopy().forEach(widget -> widget.extractRenderState(graphics, mouseX, mouseY, partialTick));
  }

  @Override
  protected void updateWidgetNarration(@NotNull NarrationElementOutput output) {}

  @Override
  public boolean keyPressed(@NotNull KeyEvent event) {
    boolean result = false;
    for (T widget : widgetsCopy()) {
      if (widget.keyPressed(event)) {
        result = true;
      }
    }
    return result;
  }

  @Override
  public boolean keyReleased(@NotNull KeyEvent event) {
    boolean result = false;
    for (T widget : widgetsCopy()) {
      if (widget.keyReleased(event)) {
        result = true;
      }
    }
    return result;
  }

  @Override
  public boolean mouseClicked(@NotNull MouseButtonEvent event, boolean doubleClick) {
    boolean result = false;
    for (T widget : widgetsCopy()) {
      if (widget.mouseClicked(event, doubleClick)) {
        result = true;
      }
    }
    return result;
  }

  @Override
  public boolean mouseDragged(@NotNull MouseButtonEvent event, double dragX, double dragY) {
    boolean result = false;
    for (T widget : widgetsCopy()) {
      if (widget.mouseDragged(event, dragX, dragY)) {
        result = true;
      }
    }
    return result;
  }

  @Override
  public boolean mouseReleased(@NotNull MouseButtonEvent event) {
    boolean result = false;
    for (T widget : widgetsCopy()) {
      if (widget.mouseReleased(event)) {
        result = true;
      }
    }
    return result;
  }

  @Override
  public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double delta) {
    boolean result = false;
    for (T widget : widgetsCopy()) {
      if (widget.mouseScrolled(mouseX, mouseY, scrollX, delta)) {
        result = true;
      }
    }
    return result;
  }

  @Override
  public boolean charTyped(@NotNull CharacterEvent event) {
    boolean result = false;
    for (T widget : widgetsCopy()) {
      if (widget.charTyped(event)) {
        result = true;
      }
    }
    return result;
  }

  @Override
  public void mouseMoved(double mouseX, double mouseY) {
    widgetsCopy().forEach(widget -> widget.mouseMoved(mouseX, mouseY));
  }

  public void onWidgetTick() {
    for (T t : widgetsCopy()) {
      if (t instanceof TickingWidget tickingWidget) {
        tickingWidget.onWidgetTick();
      }
    }
  }

  public <W extends T> @NotNull W addWidget(@NotNull W widget) {
    widgets.add(widget);
    return widget;
  }

  public Set<T> getWidgets() {
    return widgets;
  }

  public void clearWidgets() {
    widgets.clear();
  }

  public void setRebuildFunc(Runnable rebuildFunc) {
    this.rebuildFunc = rebuildFunc;
  }

  public void rebuildWidgets() {
    rebuildFunc.run();
  }

  protected HashSet<T> widgetsCopy() {
    return new HashSet<>(widgets);
  }

  public Rectangle2D.Float getArea() {
    return new Rectangle2D.Float(getX(), getY(), width, height);
  }
}
