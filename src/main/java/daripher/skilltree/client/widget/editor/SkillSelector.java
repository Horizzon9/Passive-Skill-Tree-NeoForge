package daripher.skilltree.client.widget.editor;

import daripher.skilltree.client.screen.ScreenHelper;
import daripher.skilltree.client.widget.skill.SkillButton;
import daripher.skilltree.client.widget.skill.SkillButtons;
import daripher.skilltree.skill.PassiveSkill;
import java.awt.geom.Rectangle2D;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import com.mojang.blaze3d.platform.InputConstants;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SkillSelector extends AbstractWidget {
  private static final int SELECTION_COLOR = 0xEE95EB34;
  private final Set<PassiveSkill> selectedSkills = new HashSet<>();
  private final SkillButtons skillButtons;
  private final SkillTreeEditor editor;
  private int selectionStartX;
  private int selectionStartY;

  public SkillSelector(SkillTreeEditor editor, SkillButtons skillButtons) {
    super(0, 0, 0, 0, Component.empty());
    this.skillButtons = skillButtons;
    this.editor = editor;
    this.active = false;
  }

  @Override
  protected void extractWidgetRenderState(
      @NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
    if (active) {
      renderSelectionArea(graphics, mouseX, mouseY);
    }
    renderSelectedSkillsHighlight(graphics);
  }

  private void renderSelectedSkillsHighlight(@NotNull GuiGraphicsExtractor graphics) {
    graphics.pose().pushMatrix();
    graphics.pose().translate(skillButtons.getScrollX(), skillButtons.getScrollY());
    float zoom = skillButtons.getZoom();
    for (SkillButton widget : getSelectedButtons()) {
      renderSkillSelection(graphics, widget, zoom);
    }
    graphics.pose().popMatrix();
  }

  private void renderSkillSelection(
      @NotNull GuiGraphicsExtractor graphics, SkillButton widget, float zoom) {
    graphics.pose().pushMatrix();
    float widgetCenterX = widget.getX() + widget.getWidth() / 2f;
    float widgetCenterY = widget.getY() + widget.getHeight() / 2f;
    graphics.pose().translate(widgetCenterX, widgetCenterY);
    graphics.pose().scale(zoom, zoom);
    graphics.pose().translate(-widgetCenterX, -widgetCenterY);
    int x = widget.getX() - 1;
    int y = widget.getY() - 1;
    int width = widget.getWidth() + 2;
    int height = widget.getHeight() + 2;
    ScreenHelper.drawRectangle(graphics, x, y, width, height, SELECTION_COLOR);
    graphics.pose().popMatrix();
  }

  private void renderSelectionArea(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
    ScreenHelper.drawRectangle(
        graphics,
        selectionStartX,
        selectionStartY,
        mouseX - selectionStartX,
        mouseY - selectionStartY, SELECTION_COLOR);
  }

  @Override
  public boolean mouseClicked(@NotNull MouseButtonEvent event, boolean doubleClick) {
    double mouseX = event.x();
    double mouseY = event.y();
    if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) {
      return false;
    }
    if (editor.getArea().contains(mouseX, mouseY)) {
      return false;
    }
    if (event.hasControlDown()) {
      return false;
    }
    if (event.hasShiftDown()) {
      active = true;
      selectionStartX = (int) mouseX;
      selectionStartY = (int) mouseY;
    } else {
      if (!selectedSkills.isEmpty()) {
        clearSelection();
      }
      SkillButton clickedWidget = skillButtons.getWidgetAt(mouseX, mouseY);
      if (clickedWidget == null) {
        return false;
      }
      PassiveSkill clickedSkill = clickedWidget.skill;
      if (selectedSkills.contains(clickedSkill)) {
        selectedSkills.remove(clickedSkill);
      } else {
        selectedSkills.add(clickedSkill);
      }
      editor.rebuildWidgets();
    }
    return true;
  }

  @Override
  public boolean mouseReleased(@NotNull MouseButtonEvent event) {
    if (active) {
      addSelectedSkills(event.x(), event.y());
      active = false;
      editor.rebuildWidgets();
      return true;
    }
    return false;
  }

  private void addSelectedSkills(double mouseX, double mouseY) {
    Rectangle2D selectedArea = getSelectionArea(mouseX, mouseY);
    for (SkillButton skillButton : skillButtons.getWidgets()) {
      Rectangle2D skillArea = getSkillArea(skillButton);
      if (selectedArea.intersects(skillArea)) {
        selectedSkills.add(skillButton.skill);
      }
    }
    editor.rebuildWidgets();
  }

  @NotNull
  private Rectangle2D getSelectionArea(double mouseX, double mouseY) {
    double selectionX = selectionStartX - skillButtons.getScrollX();
    double selectionY = selectionStartY - skillButtons.getScrollY();
    double selectionWidth = Math.abs(mouseX - selectionStartX);
    double selectionHeight = Math.abs(mouseY - selectionStartY);
    return new Rectangle2D.Double(selectionX, selectionY, selectionWidth, selectionHeight);
  }

  @NotNull
  private Rectangle2D getSkillArea(SkillButton skill) {
    double skillSize = skill.skill.getSkillSize() * skillButtons.getZoom();
    double skillX = skill.x + skill.getWidth() / 2d - skillSize / 2;
    double skillY = skill.y + skill.getHeight() / 2d - skillSize / 2;
    return new Rectangle2D.Double(skillX, skillY, skillSize, skillSize);
  }

  public Set<PassiveSkill> getSelectedSkills() {
    return selectedSkills;
  }

  public void clearSelection() {
    selectedSkills.clear();
    editor.rebuildWidgets();
  }

  public @Nullable PassiveSkill getFirstSelectedSkill() {
    if (selectedSkills.isEmpty()) return null;
    return (PassiveSkill) selectedSkills.toArray()[0];
  }

  @NotNull
  private List<SkillButton> getSelectedButtons() {
    return selectedSkills.stream()
        .map(PassiveSkill::getId)
        .map(skillButtons::getWidgetById)
        .toList();
  }

  @Override
  protected void updateWidgetNarration(@NotNull NarrationElementOutput output) {}
}
