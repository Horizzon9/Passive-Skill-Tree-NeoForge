package daripher.skilltree.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import daripher.skilltree.SkillTreeMod;
import daripher.skilltree.compat.apotheosis.ApotheosisCompatibility;
import daripher.skilltree.data.reloader.GemTypesReloader;
import daripher.skilltree.init.PSTItems;
import daripher.skilltree.init.PSTRecipeSerializers;
import daripher.skilltree.item.gem.GemItem;
import java.util.Collections;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class GemUpgradeRecipe implements CraftingRecipe {
  private final Identifier ingredient;
  private final Identifier result;
  private PlacementInfo placementInfo;

  public GemUpgradeRecipe(Identifier ingredient, Identifier result) {
    this.ingredient = ingredient;
    this.result = result;
  }

  @Override
  public @NotNull String group() {
    return "gem_upgrades";
  }

  public ItemStack getResultStack() {
    if (SkillTreeMod.apotheosisEnabled()) {
      return ApotheosisCompatibility.INSTANCE.getGemStack(result);
    }
    return GemItem.getDefaultGemStack(GemTypesReloader.getGemTypeById(result));
  }

  public ItemStack getIngredientStack() {
    if (SkillTreeMod.apotheosisEnabled()) {
      return ApotheosisCompatibility.INSTANCE.getGemStack(this.ingredient);
    }
    return GemItem.getDefaultGemStack(GemTypesReloader.getGemTypeById(this.ingredient));
  }

  @Override
  public @NotNull PlacementInfo placementInfo() {
    if (placementInfo == null) {
      placementInfo =
          PlacementInfo.create(Collections.nCopies(9, Ingredient.of(PSTItems.GEM.get())));
    }
    return placementInfo;
  }

  @Override
  public @NotNull List<RecipeDisplay> display() {
    ItemStack ingStack = getIngredientStack();
    ItemStack resStack = getResultStack();
    if (ingStack.isEmpty() || resStack.isEmpty()) return List.of();
    return List.of(
        new ShapedCraftingRecipeDisplay(
            3,
            3,
            Collections.nCopies(9, new SlotDisplay.ItemStackSlotDisplay(ingStack)),
            new SlotDisplay.ItemStackSlotDisplay(resStack),
            new SlotDisplay.ItemSlotDisplay(Items.CRAFTING_TABLE)));
  }

  @Override
  public boolean matches(CraftingInput input, @NotNull Level level) {
    if (input.size() < 9) return false;
    int gemsCount = 0;
    for (int j = 0; j < input.size(); j++) {
      ItemStack stack = input.getItem(j);
      if (!isIngredient(stack)) return false;
      gemsCount++;
    }
    return gemsCount == 9;
  }

  private boolean isIngredient(ItemStack stack) {
    if (SkillTreeMod.apotheosisEnabled()) {
      return ingredient.equals(ApotheosisCompatibility.INSTANCE.getGemId(stack));
    }
    return GemTypesReloader.getGemTypeById(ingredient) == GemItem.getGemType(stack);
  }

  @Override
  public @NotNull ItemStack assemble(
      CraftingInput input, @NotNull HolderLookup.Provider registries) {
    return getResultStack().copy();
  }

  @Override
  public @NotNull CraftingBookCategory category() {
    return CraftingBookCategory.MISC;
  }

  @Override
  public @NotNull RecipeSerializer<GemUpgradeRecipe> getSerializer() {
    return PSTRecipeSerializers.GEM_UPGRADE.get();
  }

  public static class Serializer implements RecipeSerializer<GemUpgradeRecipe> {
    public static final MapCodec<GemUpgradeRecipe> CODEC =
        RecordCodecBuilder.mapCodec(
            instance ->
                instance
                    .group(
                        Codec.STRING
                            .fieldOf("ingredient")
                            .forGetter(recipe -> recipe.ingredient.toString()),
                        Codec.STRING.fieldOf("result").forGetter(recipe -> recipe.result.toString()))
                    .apply(
                        instance,
                        (ingredient, result) ->
                            new GemUpgradeRecipe(
                                Identifier.parse(ingredient), Identifier.parse(result))));

    public static final StreamCodec<RegistryFriendlyByteBuf, GemUpgradeRecipe> STREAM_CODEC =
        StreamCodec.composite(
            Identifier.STREAM_CODEC,
            recipe -> recipe.ingredient,
            Identifier.STREAM_CODEC,
            recipe -> recipe.result,
            GemUpgradeRecipe::new);

    @Override
    public @NotNull MapCodec<GemUpgradeRecipe> codec() {
      return CODEC;
    }

    @Override
    public @NotNull StreamCodec<RegistryFriendlyByteBuf, GemUpgradeRecipe> streamCodec() {
      return STREAM_CODEC;
    }
  }
}
