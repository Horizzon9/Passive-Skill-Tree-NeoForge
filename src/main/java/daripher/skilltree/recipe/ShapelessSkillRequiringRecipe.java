package daripher.skilltree.recipe;

import com.mojang.serialization.MapCodec;
import daripher.skilltree.init.PSTRecipeSerializers;
import daripher.skilltree.mixin.ShapelessRecipeAccessor;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class ShapelessSkillRequiringRecipe extends ShapelessRecipe implements SkillRequiringRecipe {
  public ShapelessSkillRequiringRecipe(
      Recipe.CommonInfo commonInfo,
      CraftingRecipe.CraftingBookInfo bookInfo,
      ItemStackTemplate result,
      List<Ingredient> ingredients) {
    super(commonInfo, bookInfo, result, ingredients);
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
  public @NotNull RecipeSerializer<ShapelessRecipe> getSerializer() {
    return (RecipeSerializer<ShapelessRecipe>)
        (RecipeSerializer<?>) PSTRecipeSerializers.SHAPELESS_CRAFTING.get();
  }

  public static final MapCodec<ShapelessSkillRequiringRecipe> MAP_CODEC =
      ShapelessRecipe.MAP_CODEC.xmap(
          recipe ->
              new ShapelessSkillRequiringRecipe(
                  new Recipe.CommonInfo(recipe.showNotification()),
                  new CraftingRecipe.CraftingBookInfo(recipe.category(), recipe.group()),
                  recipe.result(),
                  ((ShapelessRecipeAccessor) recipe).getIngredients()),
          recipe -> recipe);

  public static final StreamCodec<RegistryFriendlyByteBuf, ShapelessSkillRequiringRecipe>
      STREAM_CODEC =
          ShapelessRecipe.STREAM_CODEC.map(
              recipe ->
                  new ShapelessSkillRequiringRecipe(
                      new Recipe.CommonInfo(recipe.showNotification()),
                      new CraftingRecipe.CraftingBookInfo(recipe.category(), recipe.group()),
                      recipe.result(),
                      ((ShapelessRecipeAccessor) recipe).getIngredients()),
              recipe -> recipe);

  public static final RecipeSerializer<ShapelessSkillRequiringRecipe> SERIALIZER =
      new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);
}
