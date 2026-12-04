package daripher.skilltree.mixin.itemproduction;

import com.llamalad7.mixinextras.sugar.Local;
import daripher.itemproduction.ItemProductionLib;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(AbstractFurnaceBlockEntity.class)
public class AbstractFurnaceBlockEntityMixin {
  @ModifyArg(
      method = "serverTick",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/world/level/block/entity/AbstractFurnaceBlockEntity;burn(Lnet/minecraft/core/NonNullList;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)V"),
      index = 2)
  private static ItemStack itemProduced(
      ItemStack stack, @Local(argsOnly = true) AbstractFurnaceBlockEntity furnace) {
    return ItemProductionLib.itemProduced(stack, furnace);
  }
}
