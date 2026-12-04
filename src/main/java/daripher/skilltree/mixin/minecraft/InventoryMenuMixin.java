package daripher.skilltree.mixin.minecraft;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractCraftingMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(InventoryMenu.class)
public abstract class InventoryMenuMixin extends AbstractCraftingMenu {
  private @Shadow @Final Player owner;

  @SuppressWarnings("DataFlowIssue")
  public InventoryMenuMixin() {
    super(null, 0, 2, 2);
  }

  @Override
  protected boolean moveItemStackTo(
      @NotNull ItemStack itemStack, int fromSlot, int toSlot, boolean beginFromEnd) {
    if (itemStack == resultSlots.getItem(0)) {
      EventHooks.firePlayerCraftingEvent(owner, itemStack, craftSlots);
    }
    return super.moveItemStackTo(itemStack, fromSlot, toSlot, beginFromEnd);
  }
}
