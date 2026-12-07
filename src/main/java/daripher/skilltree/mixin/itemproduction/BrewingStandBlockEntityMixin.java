package daripher.skilltree.mixin.itemproduction;

import daripher.itemproduction.ItemProductionLib;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BrewingStandBlockEntity.class)
public abstract class BrewingStandBlockEntityMixin {
  @Inject(method = "doBrew", at = @At("TAIL"))
  private static void itemProduced(
      ServerLevel level,
      BlockPos blockPos,
      BrewingStandBlockEntity entity,
      CallbackInfo callbackInfo) {
    for (int slot = 0; slot < 3; slot++) {
      entity.setItem(slot, ItemProductionLib.itemProduced(entity.getItem(slot), entity));
    }
  }
}
