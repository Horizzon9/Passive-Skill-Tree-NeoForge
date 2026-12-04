package daripher.skilltree.mixin.minecraft;

import daripher.skilltree.entity.player.PlayerExtension;
import daripher.skilltree.skill.bonus.SkillBonusHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerMixin extends LivingEntity implements PlayerExtension {
  private int rainbowJewelInsertionSeed;

  @SuppressWarnings("DataFlowIssue")
  protected PlayerMixin() {
    super(null, null);
  }

  @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
  private void readRainbowJewelInsertionSeed(ValueInput input, CallbackInfo callbackInfo) {
    rainbowJewelInsertionSeed = input.getIntOr("RainbowJewelInsertionSeed", 0);
  }

  @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
  private void writeRainbowJewelInsertionSeed(ValueOutput output, CallbackInfo callbackInfo) {
    output.putInt("RainbowJewelInsertionSeed", rainbowJewelInsertionSeed);
  }

  @SuppressWarnings("DataFlowIssue")
  @Inject(method = "onEnchantmentPerformed", at = @At("HEAD"))
  private void restoreEnchantmentExperience(
      ItemStack itemStack, int enchantmentCost, CallbackInfo callbackInfo) {
    Player player = (Player) (Object) this;
    float freeEnchantmentChance = SkillBonusHandler.getFreeEnchantmentChance(player);
    if (player.getRandom().nextFloat() < freeEnchantmentChance) {
      player.giveExperienceLevels(enchantmentCost);
    }
  }

  @Override
  public int getGemsRandomSeed() {
    return rainbowJewelInsertionSeed;
  }

  @Override
  public void updateGemsRandomSeed() {
    rainbowJewelInsertionSeed = random.nextInt();
  }
}
