package daripher.skilltree.gametest;

import daripher.skilltree.SkillTreeMod;
import daripher.skilltree.capability.skill.PlayerSkills;
import daripher.skilltree.data.reloader.SkillsReloader;
import daripher.skilltree.item.ItemHelper;
import daripher.skilltree.skill.PassiveSkill;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(SkillTreeMod.MOD_ID)
@PrefixGameTestTemplate(false)
public class SkillTests {
  @GameTest(template = "empty")
  public static void skillNeedsPositivePoints(GameTestHelper helper) {
    PassiveSkill skill = SkillsReloader.getSkills().values().iterator().next();
    PlayerSkills skills = new PlayerSkills();
    skills.setSkillPoints(-1);
    helper.assertFalse(skills.learnSkill(skill), "learned a skill with negative points");
    skills.setSkillPoints(2);
    helper.assertTrue(skills.learnSkill(skill), "can't learn a skill with points");
    helper.assertFalse(skills.learnSkill(skill), "learned the same skill twice");
    helper.succeed();
  }

  @GameTest(template = "empty")
  public static void weaponPoisonsAreCopied(GameTestHelper helper) {
    ItemStack potion = new ItemStack(Items.SPLASH_POTION);
    potion.set(DataComponents.POTION_CONTENTS, new PotionContents(Potions.POISON));
    ItemStack sword = new ItemStack(Items.IRON_SWORD);
    ItemHelper.setPoisons(sword, potion);
    Set<Integer> shared = new HashSet<>();
    for (MobEffectInstance effect : Potions.POISON.value().getEffects()) {
      shared.add(System.identityHashCode(effect));
    }
    for (MobEffectInstance effect : ItemHelper.getPoisons(sword)) {
      helper.assertFalse(
          shared.contains(System.identityHashCode(effect)), "poison shares the potion's effect");
    }
    helper.assertFalse(ItemHelper.getPoisons(sword).isEmpty(), "weapon has no poison");
    helper.succeed();
  }
}
