package daripher.skilltree.recipe;

import com.mojang.serialization.MapCodec;
import daripher.skilltree.init.PSTRecipeSerializers;
import daripher.skilltree.mixin.ShapedRecipeAccessor;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class ShapedSkillRequiringRecipe extends ShapedRecipe implements SkillRequiringRecipe {
  public ShapedSkillRequiringRecipe(
      Recipe.CommonInfo commonInfo,
      CraftingRecipe.CraftingBookInfo bookInfo,
      ShapedRecipePattern pattern,
      ItemStackTemplate result) {
    super(commonInfo, bookInfo, pattern, result);
  }

  @Override
  public boolean matches(@NotNull CraftingInput input, @NotNull Level level) {
    if (isUncraftable(this)) return false;
    return super.matches(input, level);
  }

  @Override
  public @NotNull ItemStack assemble(@NotNull CraftingInput input) {
    if (isUncraftable(this)) return ItemStack.EMPTY;
    return super.assemble(input);
  }

  @Override
  @SuppressWarnings("unchecked")
  public @NotNull RecipeSerializer<ShapedRecipe> getSerializer() {
    return (RecipeSerializer<ShapedRecipe>)
        (RecipeSerializer<?>) PSTRecipeSerializers.SHAPED_CRAFTING.get();
  }

  public static final MapCodec<ShapedSkillRequiringRecipe> MAP_CODEC =
      ShapedRecipe.MAP_CODEC.xmap(
          recipe ->
              new ShapedSkillRequiringRecipe(
                  new Recipe.CommonInfo(recipe.showNotification()),
                  new CraftingRecipe.CraftingBookInfo(recipe.category(), recipe.group()),
                  recipe.pattern,
                  ((ShapedRecipeAccessor) recipe).getResult()),
          recipe -> recipe);

  public static final StreamCodec<RegistryFriendlyByteBuf, ShapedSkillRequiringRecipe>
      STREAM_CODEC =
          ShapedRecipe.STREAM_CODEC.map(
              recipe ->
                  new ShapedSkillRequiringRecipe(
                      new Recipe.CommonInfo(recipe.showNotification()),
                      new CraftingRecipe.CraftingBookInfo(recipe.category(), recipe.group()),
                      recipe.pattern,
                      ((ShapedRecipeAccessor) recipe).getResult()),
              recipe -> recipe);

  public static final RecipeSerializer<ShapedSkillRequiringRecipe> SERIALIZER =
      new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);
}
