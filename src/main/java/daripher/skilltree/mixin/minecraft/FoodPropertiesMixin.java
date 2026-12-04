package daripher.skilltree.mixin.minecraft;

import com.llamalad7.mixinextras.sugar.Local;
import daripher.skilltree.item.ItemHelper;
import daripher.skilltree.skill.bonus.item.FoodEffectBonus;
import daripher.skilltree.skill.bonus.item.FoodSaturationBonus;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FoodProperties.class)
public abstract class FoodPropertiesMixin {
  @Inject(method = "onConsume", at = @At("HEAD"))
  private void applyFoodEffectBonuses(
      Level level,
      LivingEntity entity,
      ItemStack stack,
      Consumable consumable,
      CallbackInfo callbackInfo) {
    if (level.isClientSide()) return;
    for (FoodEffectBonus bonus : ItemHelper.getItemBonuses(stack, FoodEffectBonus.class)) {
      entity.addEffect(new MobEffectInstance(bonus.getEffectInstance()));
    }
  }

  @ModifyArg(
      method = "onConsume",
      at =
          @At(
              value = "INVOKE",
              target = "Lnet/minecraft/world/food/FoodData;eat(Lnet/minecraft/world/food/FoodProperties;)V"))
  private FoodProperties applyFoodSaturationBonuses(
      FoodProperties original, @Local(argsOnly = true) ItemStack stack) {
    float restorationMultiplier = 1f;
    restorationMultiplier +=
        ItemHelper.getItemBonuses(stack, FoodSaturationBonus.class).stream()
            .map(FoodSaturationBonus::getMultiplier)
            .reduce(Float::sum)
            .orElse(0f);
    if (restorationMultiplier == 1f) return original;
    return new FoodProperties(
        (int) (original.nutrition() * restorationMultiplier),
        original.saturation() * restorationMultiplier,
        original.canAlwaysEat());
  }
}
