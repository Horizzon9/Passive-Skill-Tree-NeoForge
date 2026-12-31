package daripher.skilltree.network.message;

import daripher.skilltree.SkillTreeMod;
import daripher.skilltree.capability.skill.IPlayerSkills;
import daripher.skilltree.capability.skill.PlayerSkillsProvider;
import daripher.skilltree.config.Config;
import daripher.skilltree.data.reloader.SkillTreesReloader;
import daripher.skilltree.data.reloader.SkillsReloader;
import daripher.skilltree.network.NetworkDispatcher;
import daripher.skilltree.skill.PassiveSkill;
import daripher.skilltree.skill.PassiveSkillTree;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record LearnSkillMessage(ResourceLocation skillId) implements CustomPacketPayload {
  public static final Type<LearnSkillMessage> TYPE =
      new Type<>(ResourceLocation.fromNamespaceAndPath(SkillTreeMod.MOD_ID, "learn_skill"));
  public static final StreamCodec<ByteBuf, LearnSkillMessage> STREAM_CODEC =
      StreamCodec.composite(
          ResourceLocation.STREAM_CODEC, LearnSkillMessage::skillId, LearnSkillMessage::new);

  public LearnSkillMessage(PassiveSkill skill) {
    this(skill.getId());
  }

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void handle(LearnSkillMessage message, IPayloadContext context) {
    ServerPlayer player = (ServerPlayer) context.player();
    context.enqueueWork(
        () -> {
          IPlayerSkills skills = PlayerSkillsProvider.get(player);
          PassiveSkill skill = SkillsReloader.getSkillById(message.skillId());
          if (skill != null
              && canLearnSkill(skills.getPlayerSkills(), skill)
              && skills.learnSkill(skill)) {
            skill.learn(player, true);
          }
          NetworkDispatcher.sendToPlayer(player, new SyncPlayerSkillsMessage(player));
        });
  }

  private static boolean canLearnSkill(List<PassiveSkill> learnedSkills, PassiveSkill skill) {
    if (learnedSkills.isEmpty()) return skill.isStartingPoint();
    if (learnedSkills.size() >= Config.max_skill_points) return false;
    if (!isConnectedToLearnedSkill(learnedSkills, skill)) return false;
    return !exceedsSkillLimitations(learnedSkills, skill);
  }

  private static boolean isConnectedToLearnedSkill(
      List<PassiveSkill> learnedSkills, PassiveSkill skill) {
    ResourceLocation skillId = skill.getId();
    for (PassiveSkill learnedSkill : learnedSkills) {
      ResourceLocation learnedId = learnedSkill.getId();
      if (learnedSkill.getDirectConnections().contains(skillId)
          || learnedSkill.getLongConnections().contains(skillId)
          || learnedSkill.getOneWayConnections().contains(skillId)) {
        return true;
      }
      if (skill.getDirectConnections().contains(learnedId)
          || skill.getLongConnections().contains(learnedId)) {
        return true;
      }
    }
    return false;
  }

  private static boolean exceedsSkillLimitations(
      List<PassiveSkill> learnedSkills, PassiveSkill skill) {
    for (PassiveSkillTree skillTree : SkillTreesReloader.getSkillTrees().values()) {
      if (!skillTree.getSkillIds().contains(skill.getId())) continue;
      for (String tag : skill.getTags()) {
        int limit = skillTree.getSkillLimitations().getOrDefault(tag, 0);
        if (limit <= 0) continue;
        long learnedWithTag =
            learnedSkills.stream().filter(s -> s.getTags().contains(tag)).count();
        if (learnedWithTag >= limit) return true;
      }
    }
    return false;
  }
}