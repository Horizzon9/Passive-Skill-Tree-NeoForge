package daripher.skilltree.container.menu;

import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import java.util.List;

public interface EnchantmentMenuExtension {
  int[] getCostsBeforeReduction();

  int getEnchantmentSeed();

  List<EnchantmentInstance> skilltree$getEnchantmentList(
      RegistryAccess registryAccess, ItemStack stack, int slot, int cost);
}
