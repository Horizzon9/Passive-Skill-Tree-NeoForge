package daripher.skilltree.skill;

import daripher.skilltree.skill.bonus.SkillBonus;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public class PassiveSkill {
  private final Identifier id;
  private final List<SkillBonus<?>> bonuses = new ArrayList<>();
  private @Nullable List<Identifier> directConnections = new ArrayList<>();
  private @Nullable List<Identifier> longConnections = new ArrayList<>();
  private @Nullable List<Identifier> oneWayConnections = new ArrayList<>();
  private @Nullable List<String> tags = new ArrayList<>();
  private Identifier backgroundTexture;
  private Identifier iconTexture;
  private Identifier borderTexture;
  private @Nullable Identifier connectedTreeId;
  private @Nullable String title;
  private @Nullable String titleColor;
  private float positionX, positionY;
  private int buttonSize;
  private boolean isStartingPoint;
  private @Nullable List<MutableComponent> description;

  public PassiveSkill(
      Identifier id,
      int buttonSize,
      Identifier backgroundTexture,
      Identifier iconTexture,
      Identifier borderTexture,
      boolean isStartingPoint) {
    this.id = id;
    this.backgroundTexture = backgroundTexture;
    this.iconTexture = iconTexture;
    this.borderTexture = borderTexture;
    this.buttonSize = buttonSize;
    this.isStartingPoint = isStartingPoint;
  }

  public Identifier getId() {
    return id;
  }

  public int getSkillSize() {
    return buttonSize;
  }

  public void setButtonSize(int buttonSize) {
    this.buttonSize = buttonSize;
  }

  public Identifier getFrameTexture() {
    return backgroundTexture;
  }

  public void setBackgroundTexture(Identifier texture) {
    this.backgroundTexture = texture;
  }

  public Identifier getIconTexture() {
    return iconTexture;
  }

  public void setIconTexture(Identifier texture) {
    this.iconTexture = texture;
  }

  public Identifier getTooltipFrameTexture() {
    return borderTexture;
  }

  public void setBorderTexture(Identifier texture) {
    this.borderTexture = texture;
  }

  public @Nullable Identifier getConnectedTreeId() {
    return connectedTreeId;
  }

  public void setConnectedTree(@Nullable Identifier treeId) {
    this.connectedTreeId = treeId;
  }

  public boolean isStartingPoint() {
    return isStartingPoint;
  }

  public void setStartingPoint(boolean isStartingPoint) {
    this.isStartingPoint = isStartingPoint;
  }

  public List<SkillBonus<?>> getBonuses() {
    return bonuses;
  }

  public void addSkillBonus(SkillBonus<?> bonus) {
    bonuses.add(bonus);
  }

  public void connect(PassiveSkill otherSkill) {
    getDirectConnections().add(otherSkill.getId());
  }

  public void setPosition(float x, float y) {
    positionX = x;
    positionY = y;
  }

  public float getPositionX() {
    return positionX;
  }

  public float getPositionY() {
    return positionY;
  }

  @Nonnull
  public List<Identifier> getDirectConnections() {
    if (directConnections == null) return directConnections = new ArrayList<>();
    return directConnections;
  }

  @Nonnull
  public List<Identifier> getLongConnections() {
    if (longConnections == null) return longConnections = new ArrayList<>();
    return longConnections;
  }

  @Nonnull
  public List<Identifier> getOneWayConnections() {
    if (oneWayConnections == null) return oneWayConnections = new ArrayList<>();
    return oneWayConnections;
  }

  @Nonnull
  public List<String> getTags() {
    if (tags == null) return tags = new ArrayList<>();
    return tags;
  }

  public @Nonnull String getTitle() {
    return title == null ? "" : title;
  }

  public void setTitle(@Nonnull String title) {
    this.title = title.isEmpty() ? null : title;
  }

  public void learn(ServerPlayer player, boolean firstTime) {
    getBonuses().forEach(b -> b.onSkillLearned(player, firstTime));
  }

  public void setTitleColor(@Nullable String color) {
    this.titleColor = color;
  }

  public @Nonnull String getTitleColor() {
    return titleColor == null ? "" : titleColor;
  }

  public @Nullable List<MutableComponent> getDescription() {
    return description;
  }

  public void setDescription(@Nullable List<MutableComponent> description) {
    this.description = description;
  }

  public void remove(ServerPlayer player) {
    getBonuses().forEach(b -> b.onSkillRemoved(player));
  }

  public boolean isInvalid() {
    return getId() == null
        || getBonuses() == null
        || getFrameTexture() == null
        || getIconTexture() == null
        || getTooltipFrameTexture() == null;
  }
}
