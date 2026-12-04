package daripher.skilltree.mixin.minecraft;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import daripher.skilltree.potion.PotionHelper;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PotionItem.class)
public class PotionItemMixin extends Item {
  @SuppressWarnings("DataFlowIssue")
  private PotionItemMixin() {
    super(null);
  }

  @ModifyReturnValue(method = "getName", at = @At("RETURN"))
  private Component applyCustomPotionName(Component original, ItemStack stack) {
    if (PotionHelper.isMixture(stack)) return getMixtureName(stack);
    if (PotionHelper.getDurationMultiplier(stack) != 1f
        || PotionHelper.getAmplifierBonus(stack) != 0) {
      return Component.translatable("potion.superior", original);
    }
    return original;
  }

  protected Component getMixtureName(ItemStack stack) {
    String mixtureId = getMixtureId(stack);
    MutableComponent translatedName = Component.translatable(mixtureId);
    if (translatedName.getString().equals(mixtureId)) {
      return Component.translatable(getDescriptionId() + ".mixture");
    }
    return translatedName;
  }

  @Override
  public void appendHoverText(
      @NotNull ItemStack itemStack,
      @NotNull Item.TooltipContext context,
      @NotNull TooltipDisplay tooltipDisplay,
      @NotNull Consumer<Component> tooltipAdder,
      @NotNull TooltipFlag tooltipFlag) {
    super.appendHoverText(itemStack, context, tooltipDisplay, tooltipAdder, tooltipFlag);
    if (tooltipFlag != TooltipFlag.Default.ADVANCED) return;
    if (PotionHelper.isMixture(itemStack)) {
      PotionHelper.getMobEffects(itemStack).stream()
          .map(MobEffectInstance::getEffect)
          .map(Holder::value)
          .map(MobEffect::getDescriptionId)
          .map(s -> s.replaceAll("effect.", ""))
          .map(Component::literal)
          .map(c -> c.withStyle(ChatFormatting.DARK_GRAY))
          .forEach(tooltipAdder);
    }
  }

  protected String getMixtureId(ItemStack itemStack) {
    StringBuilder name = new StringBuilder(getDescriptionId() + ".mixture");
    PotionHelper.getMobEffects(itemStack).stream()
        .map(MobEffectInstance::getEffect)
        .map(Holder::value)
        .map(MobEffect::getDescriptionId)
        .map(id -> id.replaceAll("effect.", ""))
        .forEach(id -> name.append(".").append(id));
    return name.toString();
  }
}
