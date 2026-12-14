package daripher.skilltree.client.screen;

import daripher.skilltree.SkillTreeMod;
import daripher.skilltree.client.data.SkillTreeClientData;
import daripher.skilltree.client.widget.editor.SkillTreeEditor;
import daripher.skilltree.client.widget.editor.menu.SkillNodeEditor;
import daripher.skilltree.client.widget.skill.SkillButtons;
import daripher.skilltree.skill.PassiveSkill;
import daripher.skilltree.skill.PassiveSkillTree;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.render.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import com.mojang.blaze3d.platform.InputConstants;
import org.jetbrains.annotations.NotNull;

public class SkillTreeEditorScreen extends Screen {
  private final PassiveSkillTree skillTree;
  private final SkillButtons skillButtons;
  private final SkillTreeEditor editorWidgets;
  private boolean shouldCloseOnEsc = true;
  private int prevMouseX;
  private int prevMouseY;

  public SkillTreeEditorScreen(Identifier skillTreeId) {
    super(Component.empty());
    this.skillTree = SkillTreeClientData.getOrCreateEditorTree(skillTreeId);
    this.skillButtons = new SkillButtons(skillTree, () -> 0f);
    this.editorWidgets = new SkillTreeEditor(skillButtons);
  }

  @Override
  public void init() {
    if (skillTree == null) {
      getMinecraft().gui.setScreen(null);
      return;
    }
    clearWidgets();
    skillButtons.setWidth(width);
    skillButtons.setHeight(height);
    editorWidgets.setWidth(210);
    editorWidgets.setHeight(10);
    editorWidgets.setX(width - editorWidgets.getWidth());
    editorWidgets.init();
    editorWidgets.increaseHeight(5);
    editorWidgets.setRebuildFunc(this::rebuildWidgets);
    skillButtons.setRebuildFunc(this::rebuildWidgets);
    skillButtons.clearWidgets();
    editorWidgets.getSkills().forEach(editorWidgets::addSkillButton);
    skillButtons.updateSkillConnections();
    calculateMaxScroll();
    addRenderableWidget(skillButtons);
    addRenderableWidget(editorWidgets);
  }

  @Override
  protected void rebuildWidgets() {
    getMinecraft().schedule(super::rebuildWidgets);
  }

  private void calculateMaxScroll() {
    skillButtons.setMaxScrollX(Math.min(0, width / 2 - 350));
    skillButtons.setMaxScrollY(Math.min(0, height / 2 - 350));
    skillButtons
        .getWidgets()
        .forEach(
            button -> {
              float skillX = button.skill.getPositionX();
              float skillY = button.skill.getPositionY();
              int maxScrollX = (int) Math.max(skillButtons.getMaxScrollX(), Mth.abs(skillX));
              int maxScrollY = (int) Math.max(skillButtons.getMaxScrollY(), Mth.abs(skillY));
              skillButtons.setMaxScrollX(maxScrollX);
              skillButtons.setMaxScrollY(maxScrollY);
            });
  }

  @Override
  public void extractRenderState(@NotNull GuiGraphicsExtractor graphics) {
    int mouseX = graphics.mouseX();
    int mouseY = graphics.mouseY();
    float partialTick = graphics.partialTicks();
    // background is rendered by Screen#extractRenderStateWithTooltipAndSubtitles
    skillButtons.extractRenderState(graphics, mouseX, mouseY, partialTick);
    renderOverlay(graphics);
    editorWidgets.extractRenderState(graphics, mouseX, mouseY, partialTick);
    if (mouseX < editorWidgets.getX() || mouseY > editorWidgets.getHeight()) {
      float tooltipX = mouseX + (prevMouseX - mouseX) * partialTick;
      float tooltipY = mouseY + (prevMouseY - mouseY) * partialTick;
      skillButtons.renderTooltip(graphics, tooltipX, tooltipY);
    }
    prevMouseX = mouseX;
    prevMouseY = mouseY;
  }

  private void createBlankSkill() {
    Identifier background =
        Identifier.fromNamespaceAndPath(SkillTreeMod.MOD_ID, "textures/icons/background/lesser.png");
    Identifier icon = Identifier.fromNamespaceAndPath(SkillTreeMod.MOD_ID, "textures/icons/void.png");
    Identifier border =
        Identifier.fromNamespaceAndPath(SkillTreeMod.MOD_ID, "textures/tooltip/lesser.png");
    Identifier skillId = SkillNodeEditor.createNewSkillId();
    PassiveSkill skill = new PassiveSkill(skillId, 16, background, icon, border, false);
    skill.setPosition(0, 0);
    SkillTreeClientData.saveEditorSkill(skill);
    SkillTreeClientData.loadEditorSkill(skill.getId());
    editorWidgets.getSkillTree().getSkillIds().add(skill.getId());
    SkillTreeClientData.saveEditorSkillTree(editorWidgets.getSkillTree());
  }

  @Override
  public boolean shouldCloseOnEsc() {
    if (!shouldCloseOnEsc) {
      shouldCloseOnEsc = true;
      return false;
    }
    return super.shouldCloseOnEsc();
  }

  @Override
  public void tick() {
    editorWidgets.onWidgetTick();
  }

  private void renderOverlay(GuiGraphicsExtractor graphics) {
    Identifier texture =
        Identifier.parse("skilltree:textures/screen/skill_tree_overlay.png");
    graphics.blit(
        GuiPipeline.TEXTURED, texture, 0, 0, 0F, 0F, width, height, width, height);
  }

  @Override
  public void extractBackground(@NotNull GuiGraphicsExtractor graphics) {
    Identifier texture =
        Identifier.parse("skilltree:textures/screen/skill_tree_background.png");
    graphics.pose().pushMatrix();
    graphics.pose().translate(skillButtons.getScrollX() / 3F, skillButtons.getScrollY() / 3F);
    int size = SkillTreeScreen.BACKGROUND_SIZE;
    graphics.blit(
        GuiPipeline.TEXTURED,
        texture,
        (width - size) / 2,
        (height - size) / 2,
        0F,
        0F,
        size,
        size,
        size,
        size);
    graphics.pose().popMatrix();
  }

  @Override
  public boolean mouseClicked(@NotNull MouseButtonEvent event, boolean doubleClick) {
    return editorWidgets.mouseClicked(event, doubleClick);
  }

  @Override
  public boolean mouseReleased(@NotNull MouseButtonEvent event) {
    return editorWidgets.mouseReleased(event);
  }

  @Override
  public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double amount) {
    return editorWidgets.mouseScrolled(mouseX, mouseY, scrollX, amount)
        || skillButtons.mouseScrolled(mouseX, mouseY, scrollX, amount);
  }

  @Override
  public boolean mouseDragged(@NotNull MouseButtonEvent event, double dragX, double dragY) {
    return editorWidgets.mouseDragged(event, dragX, dragY)
        | skillButtons.mouseDragged(event, dragX, dragY);
  }

  @Override
  public boolean keyPressed(@NotNull KeyEvent event) {
    int keyCode = event.key();
    if (editorWidgets.keyPressed(event)) {
      if (keyCode == InputConstants.KEY_ESCAPE) {
        shouldCloseOnEsc = false;
      }
      return true;
    }
    if (keyCode == InputConstants.KEY_ESCAPE) {
      if (shouldCloseOnEsc()) {
        onClose();
        return true;
      }
    }
    if (keyCode == InputConstants.KEY_N && event.hasControlDown()) {
      createBlankSkill();
      rebuildWidgets();
      return true;
    }
    return false;
  }

  @Override
  public boolean charTyped(@NotNull CharacterEvent event) {
    return editorWidgets.charTyped(event);
  }
}
