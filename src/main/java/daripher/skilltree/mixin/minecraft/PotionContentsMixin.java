package daripher.skilltree.mixin.minecraft;

import daripher.skilltree.potion.PotionHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PotionContents.class)
public abstract class PotionContentsMixin {
  @Inject(method = "onConsume", at = @At("HEAD"), cancellable = true)
  private void applyEffectBonusesOnDrink(
      Level level,
      LivingEntity entity,
      ItemStack stack,
      Consumable consumable,
      CallbackInfo callbackInfo) {
    PotionContents self = (PotionContents) (Object) this;
    PotionContents modified = PotionHelper.applyEffectBonuses(stack, self);
    if (modified != self) {
      callbackInfo.cancel();
      modified.applyToLivingEntity(
          entity, stack.getOrDefault(net.minecraft.core.component.DataComponents.POTION_DURATION_SCALE, 1.0F));
    }
  }
}
