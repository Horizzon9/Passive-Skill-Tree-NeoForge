package daripher.skilltree.recipe;

import com.mojang.serialization.MapCodec;
import daripher.skilltree.init.PSTRecipeSerializers;
import daripher.skilltree.item.ItemHelper;
import daripher.skilltree.potion.PotionHelper;
import daripher.skilltree.skill.bonus.condition.item.EquipmentCondition;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class WeaponPoisoningRecipe extends CustomRecipe implements SkillRequiringRecipe {
  public static final WeaponPoisoningRecipe INSTANCE = new WeaponPoisoningRecipe();
  public static final MapCodec<WeaponPoisoningRecipe> MAP_CODEC = MapCodec.unit(INSTANCE);
  public static final StreamCodec<RegistryFriendlyByteBuf, WeaponPoisoningRecipe> STREAM_CODEC =
      StreamCodec.unit(INSTANCE);
  public static final RecipeSerializer<WeaponPoisoningRecipe> SERIALIZER =
      new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

  public WeaponPoisoningRecipe() {
    super();
  }

  @Override
  public boolean matches(@NotNull CraftingInput input, @NotNull Level level) {
    if (isUncraftable(this)) return false;
    int weaponsCount = 0;
    int poisonsCount = 0;
    for (int slot = 0; slot < input.size(); slot++) {
      ItemStack stackInSlot = input.getItem(slot);
      if (stackInSlot.isEmpty()) continue;
      if (EquipmentCondition.isMeleeWeapon(stackInSlot)) {
        weaponsCount++;
        continue;
      }
      if (isPoison(stackInSlot)) {
        poisonsCount++;
        continue;
      }
      return false;
    }
    return weaponsCount == 1 && poisonsCount == 1;
  }

  @Override
  public @NotNull ItemStack assemble(@NotNull CraftingInput input) {
    if (isUncraftable(this)) return ItemStack.EMPTY;
    ItemStack weaponStack = ItemStack.EMPTY;
    ItemStack poisonStack = ItemStack.EMPTY;
    for (int slot = 0; slot < input.size(); slot++) {
      ItemStack stackInSlot = input.getItem(slot);
      if (stackInSlot.isEmpty()) continue;
      if (EquipmentCondition.isMeleeWeapon(stackInSlot)) weaponStack = stackInSlot;
      if (isPoison(stackInSlot)) poisonStack = stackInSlot;
    }
    ItemStack result = weaponStack.copy();
    ItemHelper.setPoisons(result, poisonStack);
    return result;
  }

  @Override
  public @NotNull RecipeSerializer<WeaponPoisoningRecipe> getSerializer() {
    return PSTRecipeSerializers.WEAPON_POISONING.get();
  }

  private boolean isPoison(ItemStack stack) {
    return PotionHelper.getMobEffects(stack).stream()
        .anyMatch(
            effect -> {
              MobEffectInstance instance = effect;
              return instance.getEffect().value().getCategory() == MobEffectCategory.HARMFUL;
            });
  }
}
