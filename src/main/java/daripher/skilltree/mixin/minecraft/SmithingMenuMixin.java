package daripher.skilltree.mixin.minecraft;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import daripher.itemproduction.block.entity.Interactive;
import daripher.skilltree.SkillTreeMod;
import daripher.skilltree.entity.player.PlayerExtension;
import daripher.skilltree.init.PSTItems;
import daripher.skilltree.item.ItemHelper;
import daripher.skilltree.item.gem.GemItem;
import daripher.skilltree.item.gem.bonus.GemBonusProvider;
import daripher.skilltree.item.gem.bonus.RandomGemBonusProvider;
import daripher.skilltree.recipe.RecipePlayerHolder;
import java.util.function.Predicate;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SmithingMenu.class)
public abstract class SmithingMenuMixin extends ItemCombinerMenu {
  @SuppressWarnings("DataFlowIssue")
  private SmithingMenuMixin() {
    super(null, 0, null, null, null);
  }

  @Inject(
      method =
          "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;)V",
      at = @At("TAIL"))
  private void setPlayerIntoContainer(
      int windowId,
      Inventory inventory,
      ContainerLevelAccess levelAccess,
      CallbackInfo callbackInfo) {
    ((Interactive) inputSlots).setUser(inventory.player);
  }

  @Redirect(
      method = "createInputSlotDefinitions",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/world/inventory/ItemCombinerMenuSlotDefinition$Builder;withSlot(IIILjava/util/function/Predicate;)Lnet/minecraft/world/inventory/ItemCombinerMenuSlotDefinition$Builder;"))
  private static ItemCombinerMenuSlotDefinition.Builder allowSocketableItemsInSmithingSlots(
      ItemCombinerMenuSlotDefinition.Builder builder,
      int slotIndex,
      int x,
      int y,
      Predicate<ItemStack> originalPredicate) {
    if (slotIndex == SmithingMenu.BASE_SLOT) {
      return builder.withSlot(
          slotIndex,
          x,
          y,
          stack ->
              originalPredicate.test(stack)
                  || (!SkillTreeMod.apotheosisEnabled() && ItemHelper.canInsertGem(stack)));
    }
    if (slotIndex == SmithingMenu.ADDITIONAL_SLOT) {
      return builder.withSlot(
          slotIndex,
          x,
          y,
          stack ->
              originalPredicate.test(stack)
                  || (!SkillTreeMod.apotheosisEnabled() && stack.getItem() instanceof GemItem));
    }
    return builder.withSlot(slotIndex, x, y, originalPredicate);
  }

  @Inject(method = "canMoveIntoInputSlots", at = @At("HEAD"), cancellable = true)
  private void allowQuickMoveSocketableItems(
      ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
    if (SkillTreeMod.apotheosisEnabled()) return;
    if (ItemHelper.canInsertGem(stack) && !this.getSlot(SmithingMenu.BASE_SLOT).hasItem()) {
      cir.setReturnValue(true);
    } else if (stack.getItem() instanceof GemItem
        && !this.getSlot(SmithingMenu.ADDITIONAL_SLOT).hasItem()) {
      cir.setReturnValue(true);
    }
  }

  @Inject(method = "onTake", at = @At("HEAD"))
  private void changeRainbowJewelInsertionSeed(
      Player player, ItemStack itemStack, CallbackInfo callbackInfo) {
    ItemStack gemStack = inputSlots.getItem(SmithingMenu.ADDITIONAL_SLOT);
    if (gemStack.getItem() != PSTItems.GEM.get()) return;
    GemBonusProvider bonusProvider = GemItem.getGemType(gemStack).getBonusProvider(itemStack);
    if (bonusProvider instanceof RandomGemBonusProvider) {
      ((PlayerExtension) player).updateGemsRandomSeed();
    }
  }

  @Inject(method = "createResult", at = @At("HEAD"))
  private void setRecipePlayer(CallbackInfo callbackInfo) {
    RecipePlayerHolder.set(player);
  }

  @Inject(method = "createResult", at = @At("RETURN"))
  private void clearRecipePlayer(CallbackInfo callbackInfo) {
    RecipePlayerHolder.clear();
  }

  @Inject(
      method = "lambda$createResult$1",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/world/inventory/ResultContainer;"
                      + "setItem(ILnet/minecraft/world/item/ItemStack;)V",
              shift = At.Shift.BEFORE))
  private void itemProduced(
      SmithingRecipeInput input,
      RecipeHolder<?> holder,
      CallbackInfo callbackInfo,
      @Local(ordinal = 0) LocalRef<ItemStack> stack) {
    ItemHelper.refreshDurabilityBonuses(stack.get());
    ItemHelper.refreshGemsAmount(stack.get());
  }
}
