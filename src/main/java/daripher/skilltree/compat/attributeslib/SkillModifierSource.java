package daripher.skilltree.compat.attributeslib;

import daripher.skilltree.skill.PassiveSkill;
import dev.shadowsoffire.apothic_attributes.client.ModifierSource;
import java.util.Comparator;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import org.joml.Matrix3x2fStack;

public class SkillModifierSource extends ModifierSource<PassiveSkill> {
  public SkillModifierSource(PassiveSkill skill) {
    super(
        AttributesLibCompatibility.SKILL_MODIFIER_TYPE,
        Comparator.comparing(PassiveSkill::getId),
        skill);
  }

  @Override
  public void render(GuiGraphicsExtractor graphics, Font font, int x, int y) {
    float scale = 0.5f;
    Matrix3x2fStack stack = graphics.pose();
    stack.pushMatrix();
    stack.scale(scale, scale);
    stack.translate(x / scale, y / scale);
    graphics.blit(
        RenderPipelines.GUI_TEXTURED, data.getIconTexture(), 0, 0, 0, 0, 16, 16, 16, 16);
    stack.popMatrix();
  }
}
