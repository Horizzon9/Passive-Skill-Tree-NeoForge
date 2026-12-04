package daripher.skilltree.mixin.minecraft;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import daripher.skilltree.potion.PotionHelper;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownLingeringPotion;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin({AbstractThrownPotion.class, ThrownSplashPotion.class, ThrownLingeringPotion.class})
public abstract class ThrownPotionMixin {
  @ModifyExpressionValue(
      method = {"onHit", "onHitAsPotion"},
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/world/item/ItemStack;getOrDefault(Lnet/minecraft/core/component/DataComponentType;Ljava/lang/Object;)Ljava/lang/Object;"),
      require = 0)
  private Object applyEffectBonuses(Object original) {
    AbstractThrownPotion potion = (AbstractThrownPotion) (Object) this;
    ItemStack stack = potion.getItem();
    return original instanceof PotionContents contents
        ? PotionHelper.applyEffectBonuses(stack, contents)
        : original;
  }

  @ModifyArg(
      method = "onHitAsPotion",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/world/entity/AreaEffectCloud;applyComponentsFromItemStack(Lnet/minecraft/world/item/ItemStack;)V"),
      require = 0)
  private ItemStack applyLingeringEffectBonuses(ItemStack stack) {
    PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
    if (contents == null) return stack;
    PotionContents modified = PotionHelper.applyEffectBonuses(stack, contents);
    if (modified == contents) return stack;
    ItemStack copy = stack.copy();
    copy.set(DataComponents.POTION_CONTENTS, modified);
    return copy;
  }
}
