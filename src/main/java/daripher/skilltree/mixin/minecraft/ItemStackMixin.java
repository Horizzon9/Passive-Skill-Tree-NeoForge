package daripher.skilltree.mixin.minecraft;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import daripher.skilltree.item.ItemHelper;
import daripher.skilltree.potion.PotionHelper;
import daripher.skilltree.skill.bonus.item.ItemDurabilityBonus;
import java.util.List;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.TooltipProvider;
import net.neoforged.neoforge.common.extensions.IItemStackExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin implements IItemStackExtension {
  @SuppressWarnings({"DataFlowIssue", "lossy-conversions"})
  @ModifyReturnValue(method = "getMaxDamage", at = @At("RETURN"))
  private int applyDurabilityModifiers(int original) {
    List<ItemDurabilityBonus> durabilityBonuses =
        ItemHelper.getDurabilityBonuses((ItemStack) (Object) this);
    original += getDurabilityBonus(durabilityBonuses, AttributeModifier.Operation.ADD_VALUE);
    original *=
        getDurabilityBonus(durabilityBonuses, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    original *=
        getDurabilityBonus(durabilityBonuses, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    return original;
  }

  @ModifyExpressionValue(
      method =
          "addToTooltip(Lnet/minecraft/core/component/DataComponentType;Lnet/minecraft/world/item/component/TooltipProvider$Getter;Lnet/minecraft/world/item/Item$TooltipContext;Lnet/minecraft/world/item/component/TooltipDisplay;Ljava/util/function/Consumer;Lnet/minecraft/world/item/TooltipFlag;)V",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/world/item/component/TooltipProvider$Getter;get(Ljava/lang/Object;)Lnet/minecraft/world/item/component/TooltipProvider;"))
  private TooltipProvider applyPotionTooltipBonuses(TooltipProvider provider) {
    if (provider instanceof PotionContents contents) {
      return PotionHelper.applyEffectBonuses((ItemStack) (Object) this, contents);
    }
    return provider;
  }

  private static float getDurabilityBonus(
      List<ItemDurabilityBonus> durabilityBonuses, AttributeModifier.Operation operation) {
    float bonus = operation == AttributeModifier.Operation.ADD_VALUE ? 0f : 1f;
    bonus +=
        durabilityBonuses.stream()
            .filter(b -> b.getOperation() == operation)
            .map(ItemDurabilityBonus::getAmount)
            .reduce(Float::sum)
            .orElse(0f);
    return bonus;
  }
}
