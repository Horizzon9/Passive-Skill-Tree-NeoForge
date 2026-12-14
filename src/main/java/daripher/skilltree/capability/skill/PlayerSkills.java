package daripher.skilltree.capability.skill;

import com.mojang.serialization.Codec;
import daripher.skilltree.data.reloader.SkillsReloader;
import daripher.skilltree.skill.PassiveSkill;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nonnull;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class PlayerSkills implements IPlayerSkills {
  private static final UUID TREE_VERSION = UUID.fromString("fd21c2a9-7ab5-4a1e-b06d-ddb87b56047f");
  private final NonNullList<PassiveSkill> skills = NonNullList.create();
  private int skillPoints;
  private boolean treeReset;

  @Override
  public NonNullList<PassiveSkill> getPlayerSkills() {
    return skills;
  }

  @Override
  public int getSkillPoints() {
    return skillPoints;
  }

  @Override
  public void setSkillPoints(int skillPoints) {
    this.skillPoints = skillPoints;
  }

  @Override
  public void grantSkillPoints(int skillPoints) {
    this.skillPoints += skillPoints;
  }

  @Override
  public boolean learnSkill(@Nonnull PassiveSkill passiveSkill) {
    if (skillPoints <= 0) return false;
    for (PassiveSkill skill : skills) {
      if (skill.getId().equals(passiveSkill.getId())) return false;
    }
    skillPoints--;
    return skills.add(passiveSkill);
  }

  @Override
  public boolean isTreeReset() {
    return treeReset;
  }

  @Override
  public void setTreeReset(boolean reset) {
    treeReset = reset;
  }

  @Override
  public void resetTree(ServerPlayer player) {
    skillPoints += getPlayerSkills().size();
    getPlayerSkills().forEach(skill -> skill.remove(player));
    getPlayerSkills().clear();
  }

  @Override
  public CompoundTag serializeNBT(HolderLookup.Provider provider) {
    CompoundTag tag = new CompoundTag();
    tag.store("TreeVersion", UUIDUtil.CODEC, TREE_VERSION);
    tag.putInt("Points", skillPoints);
    tag.putBoolean("TreeReset", treeReset);
    ListTag skillsTag = new ListTag();
    skills.forEach(skill -> skillsTag.add(StringTag.valueOf(skill.getId().toString())));
    tag.put("Skills", skillsTag);
    return tag;
  }

  @Override
  public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
    UUID treeVersion = tag.read("TreeVersion", UUIDUtil.CODEC).orElse(null);
    List<String> skillIds = new ArrayList<>();
    for (Tag skillTag : tag.getListOrEmpty("Skills")) {
      skillTag.asString().ifPresent(skillIds::add);
    }
    load(treeVersion, tag.getIntOr("Points", 0), skillIds);
  }

  @Override
  public void serialize(ValueOutput output) {
    output.store("TreeVersion", UUIDUtil.CODEC, TREE_VERSION);
    output.putInt("Points", skillPoints);
    output.putBoolean("TreeReset", treeReset);
    ValueOutput.TypedOutputList<String> skillsList = output.list("Skills", Codec.STRING);
    skills.forEach(skill -> skillsList.add(skill.getId().toString()));
  }

  @Override
  public void deserialize(ValueInput input) {
    UUID treeVersion = input.read("TreeVersion", UUIDUtil.CODEC).orElse(null);
    List<String> skillIds = input.listOrEmpty("Skills", Codec.STRING).stream().toList();
    load(treeVersion, input.getIntOr("Points", 0), skillIds);
  }

  private void load(UUID treeVersion, int points, List<String> skillIds) {
    skills.clear();
    skillPoints = points;
    if (!TREE_VERSION.equals(treeVersion)) {
      skillPoints += skillIds.size();
      treeReset = true;
      return;
    }
    for (String id : skillIds) {
      Identifier skillId = Identifier.tryParse(id);
      PassiveSkill passiveSkill = skillId == null ? null : SkillsReloader.getSkillById(skillId);
      if (passiveSkill == null || passiveSkill.isInvalid()) {
        skills.clear();
        treeReset = true;
        skillPoints += skillIds.size();
        return;
      }
      skills.add(passiveSkill);
    }
  }
}
