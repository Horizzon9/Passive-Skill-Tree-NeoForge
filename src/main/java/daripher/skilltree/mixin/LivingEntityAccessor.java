package daripher.skilltree.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingEntity.class)
public interface LivingEntityAccessor {
  @Invoker("blockUsingItem")
  void invokeBlockUsingItem(
      ServerLevel level,
      LivingEntity attacker,
      DamageSource source,
      float damage,
      boolean fullyBlocked);
}
