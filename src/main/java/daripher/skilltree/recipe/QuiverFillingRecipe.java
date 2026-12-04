package daripher.skilltree.recipe;

import com.mojang.serialization.MapCodec;
import daripher.skilltree.init.PSTRecipeSerializers;
import daripher.skilltree.item.ItemHelper;
import daripher.skilltree.item.quiver.QuiverItem;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class QuiverFillingRecipe extends CustomRecipe {
  public static final QuiverFillingRecipe INSTANCE = new QuiverFillingRecipe();
  public static final MapCodec<QuiverFillingRecipe> MAP_CODEC = MapCodec.unit(INSTANCE);
  public static final StreamCodec<RegistryFriendlyByteBuf, QuiverFillingRecipe> STREAM_CODEC =
      StreamCodec.unit(INSTANCE);
  public static final RecipeSerializer<QuiverFillingRecipe> SERIALIZER =
      new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

  public QuiverFillingRecipe() {
    super();
  }

  @Override
  public boolean matches(CraftingInput input, @NotNull Level level) {
    ItemStack quiver = ItemStack.EMPTY;
    ItemStack arrows = ItemStack.EMPTY;
    int itemsCount = 0;
    for (int slot = 0; slot < input.size(); slot++) {
      ItemStack stack = input.getItem(slot);
      if (stack.isEmpty()) continue;
      itemsCount++;
      if (ItemHelper.isQuiver(stack)) quiver = stack;
      if (stack.is(ItemTags.ARROWS)) arrows = stack;
    }
    if (itemsCount != 2) return false;
    if (quiver.isEmpty() || arrows.isEmpty()) return false;
    if (QuiverItem.isFull(quiver)) return false;
    return !QuiverItem.containsArrows(quiver)
        || ItemStack.isSameItemSameComponents(QuiverItem.getArrows(quiver), arrows);
  }

  @Override
  public @NotNull ItemStack assemble(CraftingInput input) {
    ItemStack quiver = ItemStack.EMPTY;
    ItemStack arrows = ItemStack.EMPTY;
    for (int slot = 0; slot < input.size(); slot++) {
      ItemStack stack = input.getItem(slot);
      if (stack.isEmpty()) continue;
      if (ItemHelper.isQuiver(stack)) quiver = stack;
      if (stack.is(ItemTags.ARROWS)) arrows = stack;
    }
    ItemStack result = quiver.copy();
    int capacity = QuiverItem.getCapacity(result);
    int arrowsTaken = Math.min(capacity - QuiverItem.getArrowsCount(result), arrows.getCount());
    QuiverItem.addArrows(result, arrows, arrowsTaken);
    return result;
  }

  @Override
  public @NotNull NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
    NonNullList<ItemStack> remaining = NonNullList.withSize(input.size(), ItemStack.EMPTY);
    ItemStack quiver = ItemStack.EMPTY;
    for (int slot = 0; slot < input.size(); slot++) {
      ItemStack stack = input.getItem(slot);
      if (stack.isEmpty()) continue;
      if (ItemHelper.isQuiver(stack)) {
        quiver = stack;
        continue;
      }
      if (stack.is(ItemTags.ARROWS)) {
        int capacity = QuiverItem.getCapacity(quiver);
        int arrowsTaken = Math.min(capacity - QuiverItem.getArrowsCount(quiver), stack.getCount());
        if (arrowsTaken < stack.getCount()) {
          ItemStack leftover = stack.copy();
          leftover.setCount(stack.getCount() - arrowsTaken);
          remaining.set(slot, leftover);
        }
      } else {
        ItemStackTemplate remainder = stack.getCraftingRemainder();
        if (remainder != null) {
          remaining.set(slot, remainder.create());
        }
      }
    }
    return remaining;
  }

  @Override
  public @NotNull RecipeSerializer<QuiverFillingRecipe> getSerializer() {
    return PSTRecipeSerializers.QUIVER_FILLING.get();
  }
}
