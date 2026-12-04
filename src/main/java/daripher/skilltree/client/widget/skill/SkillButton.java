package daripher.skilltree.client.widget.skill;

import daripher.skilltree.client.tooltip.TooltipHelper;
import daripher.skilltree.config.ClientConfig;
import daripher.skilltree.skill.PassiveSkill;
import daripher.skilltree.skill.PassiveSkillTree;
import daripher.skilltree.skill.bonus.SkillBonus;
import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class SkillButton extends Button {
  private static final Style LESSER_TITLE_STYLE = Style.EMPTY.withColor(0xEAA169);
  private static final Style NOTABLE_TITLE_STYLE = Style.EMPTY.withColor(0x9B66D8);
  private static final Style CLASS_TITLE_STYLE = Style.EMPTY.withColor(0xFFD75F);
  private static final Style KEYSTONE_TITLE_STYLE = Style.EMPTY.withColor(0xEB7530);
  private static final Style GATEWAY_TITLE_STYLE = Style.EMPTY.withColor(0x849696);
  private static final Style DESCRIPTION_STYLE = Style.EMPTY.withColor(0x7B7BE5);
  private static final Style ID_STYLE = Style.EMPTY.withColor(0x545454);
  private final Supplier<Float> animationFunction;
  public final PassiveSkill skill;
  public float x;
  public float y;
  public boolean skillLearned;
  public boolean canLearn;
  public boolean searched;
  public boolean selected;

  public SkillButton(Supplier<Float> animationFunc, float x, float y, PassiveSkill skill) {
    super(
        (int) x,
        (int) y,
        skill.getSkillSize(),
        skill.getSkillSize(),
        Component.empty(),
        b -> {},
        Supplier::get);
    this.x = x;
    this.y = y;
    this.skill = skill;
    this.animationFunction = animationFunc;
    this.active = false;
  }

  @Override
  protected void extractContents(
      @NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
    graphics.pose().pushMatrix();
    graphics.pose().translate(x, y);
    renderFavoriteSkillHighlight(graphics);
    renderBackground(graphics);
    graphics.pose().pushMatrix();
    graphics.pose().translate(width / 2f, height / 2f);
    graphics.pose().scale(0.5F, 0.5F);
    if (width == 32) {
      graphics.pose().scale(0.75F, 0.75F);
    }
    graphics.pose().translate(-width / 2f, -height / 2f);
    renderIcon(graphics);
    graphics.pose().popMatrix();
    float animation = (Mth.sin(animationFunction.get() / 3F) + 1) / 2;
    float rb = searched ? 0.1f : 1f;
    int color = -1;
    if (canLearn || searched) {
      color = ARGB.colorFromFloat(1 - animation, rb, 1F, rb);
    }
    if (!skillLearned) {
      renderDarkening(graphics, color);
    }
    if (canLearn || searched) {
      color = ARGB.colorFromFloat(animation, rb, 1F, rb);
    }
    if (skillLearned || canLearn || searched) {
      renderFrame(graphics, color);
    }
    graphics.pose().popMatrix();
  }

  private void renderFavoriteSkillHighlight(GuiGraphicsExtractor graphics) {
    if (!ClientConfig.favorite_skills.contains(skill.getId())) return;
    Identifier texture = Identifier.parse("skilltree:textures/screen/favorite_skill.png");
    int color;
    if (ClientConfig.favorite_color_is_rainbow) {
      color = Color.getHSBColor(animationFunction.get() / 240f, 1f, 1f).getRGB();
    } else {
      color = ClientConfig.favorite_color;
    }
    int size = (int) (width * 1.4);
    graphics.pose().pushMatrix();
    graphics.pose().translate(width / 2f, height / 2f);
    float animation = 1 + 0.3f * (Mth.sin(animationFunction.get() / 3F) + 1) / 2;
    graphics.pose().scale(animation, animation);
    graphics.pose().rotate(animationFunction.get() * Mth.DEG_TO_RAD);
    graphics.pose().translate(-size / 2f, -size / 2f);
    graphics.blit(
        RenderPipelines.GUI_TEXTURED,
        texture,
        0,
        0,
        0,
        0,
        size,
        size,
        80,
        80,
        80,
        80,
        ARGB.opaque(color));
    graphics.pose().popMatrix();
  }

  private void renderFrame(GuiGraphicsExtractor graphics, int color) {
    Identifier texture = skill.getFrameTexture();
    graphics.blit(
        RenderPipelines.GUI_TEXTURED,
        texture,
        0,
        0,
        width * 2,
        0,
        width,
        height,
        width,
        height,
        width * 3,
        height,
        color);
  }

  private void renderDarkening(GuiGraphicsExtractor graphics, int color) {
    Identifier texture = skill.getFrameTexture();
    graphics.blit(
        RenderPipelines.GUI_TEXTURED,
        texture,
        0,
        0,
        width,
        0,
        width,
        height,
        width,
        height,
        width * 3,
        height,
        color);
  }

  private void renderIcon(GuiGraphicsExtractor graphics) {
    Identifier texture = skill.getIconTexture();
    graphics.blit(
        RenderPipelines.GUI_TEXTURED,
        texture,
        0,
        0,
        0,
        0,
        width,
        height,
        width,
        height,
        width,
        height);
  }

  private void renderBackground(GuiGraphicsExtractor graphics) {
    Identifier texture = skill.getFrameTexture();
    graphics.blit(
        RenderPipelines.GUI_TEXTURED,
        texture,
        0,
        0,
        0,
        0,
        width,
        height,
        width,
        height,
        width * 3,
        height);
  }

  public void setButtonSize(int size) {
    width = height = size;
  }

  public List<MutableComponent> getSkillTooltip(PassiveSkillTree skillTree) {
    ArrayList<MutableComponent> tooltip = new ArrayList<>();
    addTitleTooltip(tooltip);
    addLimitationsTooltip(skillTree, tooltip);
    List<MutableComponent> description = skill.getDescription();
    if (description != null) {
      tooltip.addAll(description);
    } else {
      addSkillBonusTooltip(tooltip);
    }
    addAdvancedTooltip(tooltip);
    return tooltip;
  }

  public void addSkillBonusTooltip(List<MutableComponent> tooltip) {
    addDescriptionTooltip(tooltip);
    addInfoTooltip(tooltip);
  }

  private void addInfoTooltip(List<MutableComponent> tooltip) {
    List<MutableComponent> info = new ArrayList<>();
    for (SkillBonus<?> skillBonus : skill.getBonuses()) {
      skillBonus.gatherInfo(
          component -> {
            component = component.withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY);
            info.add(component);
          });
    }
    if (!info.isEmpty()) {
      tooltip.add(Component.empty());
      tooltip.addAll(info);
    }
  }

  protected void addAdvancedTooltip(List<MutableComponent> tooltip) {
    Minecraft minecraft = Minecraft.getInstance();
    if (!minecraft.options.advancedItemTooltips) return;
    addIdTooltip(tooltip);
  }

  protected void addDescriptionTooltip(List<MutableComponent> tooltip) {
    skill.getBonuses().stream().map(SkillBonus::getTooltip).forEach(tooltip::add);
    String descriptionId = getSkillId() + ".description";
    String description = Component.translatable(descriptionId).getString();
    if (!description.equals(descriptionId)) {
      List<String> descriptionStrings = Arrays.asList(description.split("/n"));
      descriptionStrings.stream()
          .map(Component::translatable)
          .map(this::applyDescriptionStyle)
          .forEach(tooltip::add);
    }
  }

  private void addLimitationsTooltip(
      PassiveSkillTree skillTree, ArrayList<MutableComponent> tooltips) {
    boolean addedLimitTooltip = false;
    for (String tag : skill.getTags()) {
      int limit = skillTree.getSkillLimitations().getOrDefault(tag, 0);
      if (limit <= 0) continue;
      addedLimitTooltip = true;
      AtomicReference<MutableComponent> tagTooltip = new AtomicReference<>(Component.literal(tag));
      TooltipHelper.consumeTranslated("skill.tag.%s.name".formatted(tag), tagTooltip::set);
      tagTooltip.set(Component.literal(limit + " " + tagTooltip.get().getString()));
      tagTooltip.set(tagTooltip.get().withStyle(TooltipHelper.getItemBonusStyle(true)));
      MutableComponent tooltip = Component.translatable("skill.limitation", tagTooltip.get());
      tooltip = tooltip.withStyle(TooltipHelper.getSkillBonusStyle(true));
      tooltips.add(tooltip);
    }
    if (addedLimitTooltip) {
      tooltips.add(Component.empty());
    }
  }

  protected void addTitleTooltip(List<MutableComponent> tooltip) {
    MutableComponent title;
    if (skill.getTitle().isEmpty()) {
      title = Component.translatable(getSkillId() + ".name");
    } else {
      title = Component.literal(skill.getTitle());
    }
    tooltip.add(title.withStyle(getTitleStyle()));
  }

  private Style getTitleStyle() {
    String titleColor = skill.getTitleColor();
    if (titleColor.isEmpty()) {
      return width == 30
          ? GATEWAY_TITLE_STYLE
          : width == 24
              ? CLASS_TITLE_STYLE
              : width == 20
                  ? NOTABLE_TITLE_STYLE
                  : width == 32 ? KEYSTONE_TITLE_STYLE : LESSER_TITLE_STYLE;
    } else {
      try {
        return Style.EMPTY.withColor(Integer.parseInt(titleColor, 16));
      } catch (NumberFormatException e) {
        return Style.EMPTY;
      }
    }
  }

  protected void addIdTooltip(List<MutableComponent> tooltip) {
    MutableComponent idComponent = Component.literal(skill.getId().toString()).withStyle(ID_STYLE);
    tooltip.add(idComponent);
  }

  protected MutableComponent applyDescriptionStyle(MutableComponent component) {
    return component.withStyle(DESCRIPTION_STYLE);
  }

  public void setCanLearn() {
    canLearn = true;
  }

  public void setActive() {
    active = true;
  }

  private String getSkillId() {
    return "skill." + skill.getId().getNamespace() + "." + skill.getId().getPath();
  }
}
