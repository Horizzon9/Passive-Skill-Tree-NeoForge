package daripher.skilltree.mixin.itemproduction;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import daripher.itemproduction.ItemProductionLib;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractFurnaceBlockEntity.class)
public class AbstractFurnaceBlockEntityMixin {
  @Unique
  private static final ThreadLocal<AbstractFurnaceBlockEntity> skilltree$currentFurnace =
      new ThreadLocal<>();

  @Inject(
      method = "serverTick",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/world/level/block/entity/AbstractFurnaceBlockEntity;burn(Lnet/minecraft/core/RegistryAccess;Lnet/minecraft/world/item/crafting/RecipeHolder;Lnet/minecraft/world/item/crafting/SingleRecipeInput;Lnet/minecraft/core/NonNullList;I)Z",
              shift = At.Shift.BEFORE))
  private static void captureFurnaceBeforeBurn(
      ServerLevel level,
      BlockPos pos,
      BlockState state,
      AbstractFurnaceBlockEntity furnace,
      CallbackInfo ci) {
    skilltree$currentFurnace.set(furnace);
  }

  @Inject(
      method = "serverTick",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/world/level/block/entity/AbstractFurnaceBlockEntity;burn(Lnet/minecraft/core/RegistryAccess;Lnet/minecraft/world/item/crafting/RecipeHolder;Lnet/minecraft/world/item/crafting/SingleRecipeInput;Lnet/minecraft/core/NonNullList;I)Z",
              shift = At.Shift.AFTER))
  private static void clearFurnaceAfterBurn(
      ServerLevel level,
      BlockPos pos,
      BlockState state,
      AbstractFurnaceBlockEntity furnace,
      CallbackInfo ci) {
    skilltree$currentFurnace.remove();
  }

  @Inject(
      method = "burn",
      at =
          @At(
              value = "INVOKE",
              target = "Lnet/minecraft/core/NonNullList;get(I)Ljava/lang/Object;",
              shift = At.Shift.BEFORE,
              ordinal = 1))
  private static void itemProduced(
      RegistryAccess registryAccess,
      @Nullable RecipeHolder<? extends AbstractCookingRecipe> recipe,
      SingleRecipeInput recipeInput,
      NonNullList<ItemStack> inventory,
      int maxStackSize,
      CallbackInfoReturnable<Boolean> callbackInfo,
      @Local(ordinal = 1) LocalRef<ItemStack> stack) {
    AbstractFurnaceBlockEntity furnace = skilltree$currentFurnace.get();
    if (furnace != null) {
      stack.set(ItemProductionLib.itemProduced(stack.get(), furnace));
    }
  }
}
