package daripher.skilltree.entity.player;

import com.google.common.collect.Streams;
import daripher.skilltree.skill.bonus.SkillBonusHandler;
import daripher.skilltree.skill.bonus.condition.item.EquipmentCondition;
import daripher.skilltree.skill.bonus.player.GemPowerBonus;
import daripher.skilltree.skill.bonus.player.PlayerSocketsBonus;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import javax.annotation.Nonnull;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jetbrains.annotations.NotNull;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

public class PlayerHelper {
  public static void hurtShield(Player player, final ItemStack shield, float amount) {
    if (!shield.has(DataComponents.BLOCKS_ATTACKS)) return;
    if (!player.level().isClientSide()) {
      player.awardStat(Stats.ITEM_USED.get(shield.getItem()));
    }
    if (amount < 3) return;
    amount = 1 + Mth.floor(amount);
    if (player.level() instanceof ServerLevel serverLevel && !player.hasInfiniteMaterials()) {
      shield.hurtAndBreak(
          (int) amount,
          serverLevel,
          player,
          item -> {
            player.onEquippedItemBroken(item, EquipmentSlot.OFFHAND);
            EventHooks.onPlayerDestroyItem(player, shield, InteractionHand.OFF_HAND);
          });
    }
    if (shield.isEmpty()) {
      player.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
      player.playSound(
          SoundEvents.SHIELD_BREAK.value(), 0.8F, 0.8F + player.level().getRandom().nextFloat() * 0.4F);
    }
  }

  public static int getPlayerSockets(ItemStack stack, @Nonnull Player player) {
    return SkillBonusHandler.getSkillBonuses(player, PlayerSocketsBonus.class).stream()
        .filter(bonus -> bonus.getItemCondition().met(stack))
        .map(PlayerSocketsBonus::getSockets)
        .reduce(Integer::sum)
        .orElse(0);
  }

  public static float getGemPower(Player player, ItemStack stack) {
    float power = 1f;
    power +=
        SkillBonusHandler.getSkillBonuses(player, GemPowerBonus.class).stream()
            .filter(bonus -> bonus.getItemCondition().met(stack))
            .map(GemPowerBonus::getMultiplier)
            .reduce(Float::sum)
            .orElse(0f);
    return power;
  }

  public static Stream<ItemStack> getAllEquipment(LivingEntity living) {
    return Streams.concat(getEquipment(living), getCurios(living));
  }

  public static Stream<ItemStack> getItemsInHands(LivingEntity living) {
    return Stream.of(living.getMainHandItem(), living.getOffhandItem());
  }

  public static Stream<ItemStack> getEquipment(LivingEntity living) {
    return Arrays.stream(EquipmentSlot.values()).map(slot -> getEquipment(living, slot));
  }

  @NotNull
  private static ItemStack getEquipment(LivingEntity living, EquipmentSlot slot) {
    ItemStack stack = living.getItemBySlot(slot);
    if (slot == EquipmentSlot.MAINHAND
        && !EquipmentCondition.isWeapon(stack)
        && !EquipmentCondition.isTool(stack)) {
      return ItemStack.EMPTY;
    }
    return stack;
  }

  public static Stream<ItemStack> getCurios(LivingEntity living) {
    List<ItemStack> curios = new ArrayList<>();
    CuriosApi.getCuriosInventory(living)
        .map(ICuriosItemHandler::getEquippedCurios)
        .ifPresent(
            inv -> {
              for (int i = 0; i < inv.size(); i++) {
                ItemResource resource = inv.getResource(i);
                int amount = inv.getAmountAsInt(i);
                curios.add(
                    resource.isEmpty() || amount <= 0 ? ItemStack.EMPTY : resource.toStack(amount));
              }
            });
    return curios.stream();
  }
}
