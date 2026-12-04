package daripher.skilltree.capability.skill;

import daripher.skilltree.skill.PassiveSkill;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.util.ValueIOSerializable;

public interface IPlayerSkills extends ValueIOSerializable {
  NonNullList<PassiveSkill> getPlayerSkills();

  boolean learnSkill(PassiveSkill passiveSkill);

  int getSkillPoints();

  void setSkillPoints(int skillPoints);

  void grantSkillPoints(int skillPoints);

  boolean isTreeReset();

  void setTreeReset(boolean reset);

  void resetTree(ServerPlayer player);

  CompoundTag serializeNBT(HolderLookup.Provider provider);

  void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag);
}