package daripher.skilltree.client.widget;

import daripher.skilltree.mixin.EditBoxAccessor;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import com.mojang.blaze3d.platform.InputConstants;
import daripher.skilltree.client.screen.ScreenHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class TextField extends EditBox implements TickingWidget {
  public static final int INVALID_TEXT_COLOR = 0xD80000;
  private static final int HINT_COLOR = 0x575757;
  private Predicate<String> softFilter = Objects::nonNull;
  private Function<String, @Nullable String> suggestionProvider = s -> null;
  private String hint = null;

  public TextField(int x, int y, int width, int height, String defaultText) {
    super(Minecraft.getInstance().font, x, y, width, height, Component.empty());
    setMaxLength(80);
    setValue(defaultText);
  }

  @Override
  public boolean keyPressed(@NotNull KeyEvent event) {
    EditBoxAccessor accessor = (EditBoxAccessor) this;
    if (event.key() == InputConstants.KEY_TAB && accessor.getSuggestion() != null) {
      setValue(getValue() + accessor.getSuggestion());
      setSuggestion(null);
      return true;
    }
    boolean result = super.keyPressed(event);
    setSuggestion(suggestionProvider.apply(getValue()));
    return result;
  }

  @Override
  public boolean charTyped(@NotNull CharacterEvent event) {
    boolean result = super.charTyped(event);
    setSuggestion(suggestionProvider.apply(getValue()));
    return result;
  }

  @Override
  public void setResponder(@NotNull Consumer<String> responder) {
    super.setResponder(
        s -> {
          if (!isValueValid()) return;
          responder.accept(s);
        });
  }

  public void setSuggestionProvider(Function<String, @Nullable String> suggestionProvider) {
    this.suggestionProvider = suggestionProvider;
  }

  public TextField setSoftFilter(Predicate<String> filter) {
    this.softFilter = filter;
    return this;
  }

  @Override
  public void extractWidgetRenderState(
      @NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
    EditBoxAccessor accessor = (EditBoxAccessor) this;
    if (!isVisible()) return;
    Identifier texture = Identifier.parse("skilltree:textures/screen/widgets.png");
    int v = isHoveredOrFocused() ? 42 : 56;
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
    int textColor = getTextColor();
    int cursorVisiblePosition = getCursorPosition() - accessor.getDisplayPos();
    int highlightWidth = accessor.getHighlightPos() - accessor.getDisplayPos();
    Minecraft minecraft = Minecraft.getInstance();
    Font font = minecraft.font;
    String visibleText =
        font.plainSubstrByWidth(getValue().substring(accessor.getDisplayPos()), getInnerWidth());
    boolean isTextSplitByCursor =
        cursorVisiblePosition >= 0 && cursorVisiblePosition <= visibleText.length();
    boolean isCursorVisible =
        isFocused() && (net.minecraft.util.Util.getMillis() - accessor.getFocusedTime()) / 300L % 2L == 0L && isTextSplitByCursor;
    if (visibleText.isEmpty() && hint != null && !isFocused()) {
      visibleText = hint;
    }
    int textX = getX() + 5;
    int textStartX = textX;
    int textY = getY() + 3;
    if (highlightWidth > visibleText.length()) highlightWidth = visibleText.length();
    if (!visibleText.isEmpty()) {
      String s1 =
          isTextSplitByCursor ? visibleText.substring(0, cursorVisiblePosition) : visibleText;
      FormattedCharSequence formatted = accessor.invokeApplyFormat(s1, accessor.getDisplayPos());
      graphics.text(font, formatted, textX, textY, textColor, true);
      textX += font.width(formatted) + 1;
    }
    boolean isCursorSurrounded =
        getCursorPosition() < getValue().length() || getValue().length() >= accessor.getMaxLength();
    int cursorX = textX;
    if (!isTextSplitByCursor) {
      cursorX = cursorVisiblePosition > 0 ? getX() + this.width : getX();
    } else if (isCursorSurrounded) {
      cursorX = textX - 1;
      --textX;
    }
    if (!visibleText.isEmpty()
        && isTextSplitByCursor
        && cursorVisiblePosition < visibleText.length()) {
      graphics.text(
          font,
          accessor.invokeApplyFormat(
              visibleText.substring(cursorVisiblePosition), getCursorPosition()),
          textX,
          textY,
          textColor,
          true);
    }
    if (!isCursorSurrounded && accessor.getSuggestion() != null) {
      graphics.text(font, accessor.getSuggestion(), cursorX - 1, textY, -8355712, true);
    }
    if (isCursorVisible) {
      if (isCursorSurrounded) graphics.fill(cursorX, textY - 1, cursorX + 1, textY + 9, -3092272);
      else graphics.text(font, "_", cursorX, textY, textColor, true);
    }
    if (highlightWidth != cursorVisiblePosition) {
      int highlightEndX = textStartX + font.width(visibleText.substring(0, highlightWidth));
      renderHighlight(graphics, cursorX, textY - 1, highlightEndX - 1, textY + 9);
    }
  }

  private void renderHighlight(GuiGraphicsExtractor graphics, int minX, int minY, int maxX, int maxY) {
    if (minX < maxX) {
      int i = minX;
      minX = maxX;
      maxX = i;
    }
    if (minY < maxY) {
      int j = minY;
      minY = maxY;
      maxY = j;
    }
    if (maxX > getX() + width) maxX = getX() + width;
    if (minX > getX() + width) minX = getX() + width;
    graphics.textHighlight(minX, minY, maxX, maxY, true);
  }

  public boolean isValueValid() {
    return softFilter.test(getValue());
  }

  public TextField setHint(@Nullable String hint) {
    this.hint = hint;
    return this;
  }

  private int getTextColor() {
    return ScreenHelper.adjustColor(
        getValue().isEmpty()
            ? HINT_COLOR
            : isValueValid() ? DEFAULT_TEXT_COLOR : INVALID_TEXT_COLOR);
  }

  @Override
  public boolean mouseClicked(@NotNull MouseButtonEvent event, boolean doubleClick) {
    setFocused(clicked(event.x(), event.y()));
    return super.mouseClicked(event, doubleClick);
  }

  private boolean clicked(double mouseX, double mouseY) {
    return active
        && visible
        && mouseX >= getX()
        && mouseY >= getY()
        && mouseX < getX() + width
        && mouseY < getY() + height;
  }

  @Override
  public void onWidgetTick() {}
}
