package daripher.skilltree.data.generation;

import daripher.skilltree.SkillTreeMod;
import daripher.skilltree.init.PSTItems;
import daripher.skilltree.init.PSTTags;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.neoforge.common.Tags;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.NotNull;

public class PSTRecipesProvider extends RecipeProvider {
  protected PSTRecipesProvider(HolderLookup.Provider registries, RecipeOutput output) {
    super(registries, output);
  }

  public static class Runner extends RecipeProvider.Runner {
    public Runner(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> registries) {
      super(packOutput, registries);
    }

    @Override
    protected @NotNull RecipeProvider createRecipeProvider(
        HolderLookup.@NotNull Provider registries, @NotNull RecipeOutput output) {
      return new PSTRecipesProvider(registries, output);
    }

    @Override
    public @NotNull String getName() {
      return "Skill Tree Recipes";
    }
  }

  @Override
  protected void buildRecipes() {
    ring(PSTItems.GOLDEN_RING, Tags.Items.NUGGETS_GOLD);
    ring(PSTItems.COPPER_RING, PSTTags.NUGGETS_COPPER);
    ring(PSTItems.IRON_RING, Tags.Items.NUGGETS_IRON);
    packing(Items.COPPER_INGOT, PSTTags.NUGGETS_COPPER);
    unpacking(PSTItems.COPPER_NUGGET, Tags.Items.INGOTS_COPPER);
    necklace(PSTItems.ASSASSIN_NECKLACE, Items.BONE);
    necklace(PSTItems.TRAVELER_NECKLACE, Items.FEATHER);
    necklace(PSTItems.HEALER_NECKLACE, Items.GHAST_TEAR);
    necklace(PSTItems.SIMPLE_NECKLACE);
    necklace(PSTItems.SCHOLAR_NECKLACE, Items.ENDER_PEARL);
    necklace(PSTItems.ARSONIST_NECKLACE, Items.FIRE_CHARGE);
    necklace(PSTItems.FISHERMAN_NECKLACE, Items.TROPICAL_FISH);
    quiver(PSTItems.QUIVER);
    quiver(PSTItems.ARMORED_QUIVER, Tags.Items.INGOTS_IRON);
    quiver(PSTItems.DIAMOND_QUIVER, Tags.Items.GEMS_DIAMOND);
    quiver(PSTItems.FIERY_QUIVER, Items.BLAZE_POWDER);
    quiver(PSTItems.GILDED_QUIVER, Tags.Items.INGOTS_GOLD);
    quiver(PSTItems.HEALING_QUIVER, Items.GHAST_TEAR);
    quiver(PSTItems.TOXIC_QUIVER, Items.FERMENTED_SPIDER_EYE);
    quiver(PSTItems.SILENT_QUIVER, Items.FEATHER);
    quiver(PSTItems.BONE_QUIVER, Items.BONE);
  }

  protected void quiver(
      DeferredHolder<Item, Item> result, Item material) {
    shaped(RecipeCategory.COMBAT, result.get())
        .define('#', material)
        .define('l', Items.LEATHER)
        .define('s', Items.STRING)
        .pattern("#ls")
        .pattern("#ls")
        .pattern("#ls")
        .group(getItemName(result.get()))
        .unlockedBy(getHasName(material), has(material))
        .save(output, getRecipeId(result.get()));
  }

  protected void quiver(
      DeferredHolder<Item, Item> result, TagKey<Item> material) {
    shaped(RecipeCategory.COMBAT, result.get())
        .define('#', material)
        .define('l', Items.LEATHER)
        .define('s', Items.STRING)
        .pattern("#ls")
        .pattern("#ls")
        .pattern("#ls")
        .group(getItemName(result.get()))
        .unlockedBy(getHasName(material), has(material))
        .save(output, getRecipeId(result.get()));
  }

  protected void quiver(DeferredHolder<Item, Item> result) {
    shaped(RecipeCategory.COMBAT, result.get())
        .define('l', Items.LEATHER)
        .define('s', Items.STRING)
        .pattern("ls")
        .pattern("ls")
        .pattern("ls")
        .group(getItemName(result.get()))
        .unlockedBy(getHasName(Items.LEATHER), has(Items.LEATHER))
        .save(output, getRecipeId(result.get()));
  }

  protected void necklace(
      DeferredHolder<Item, Item> result, Item material) {
    shaped(RecipeCategory.MISC, result.get())
        .define('#', material)
        .define('n', Tags.Items.NUGGETS_GOLD)
        .pattern("nnn")
        .pattern("n n")
        .pattern("n#n")
        .group(getItemName(result.get()))
        .unlockedBy(getHasName(material), has(material))
        .save(output, getRecipeId(result.get()));
  }

  protected void necklace(DeferredHolder<Item, Item> result) {
    shaped(RecipeCategory.MISC, result.get())
        .define('n', Tags.Items.NUGGETS_GOLD)
        .pattern("nnn")
        .pattern("n n")
        .pattern("nnn")
        .group(getItemName(result.get()))
        .unlockedBy(getHasName(Tags.Items.NUGGETS_GOLD), has(Tags.Items.NUGGETS_GOLD))
        .save(output, getRecipeId(result.get()));
  }

  protected void ring(
      DeferredHolder<Item, Item> result, TagKey<Item> material) {
    shaped(RecipeCategory.MISC, result.get())
        .define('#', material)
        .pattern(" # ")
        .pattern("# #")
        .pattern(" # ")
        .group(getItemName(result.get()))
        .unlockedBy(getHasName(material), has(material))
        .save(output, getRecipeId(result.get()));
  }

  protected void packing(Item result, TagKey<Item> material) {
    shaped(RecipeCategory.MISC, result)
        .define('#', material)
        .pattern("###")
        .pattern("###")
        .pattern("###")
        .group(getItemName(result))
        .unlockedBy(getHasName(material), has(material))
        .save(output, getRecipeId(result));
  }

  protected void unpacking(
      DeferredHolder<Item, Item> result, TagKey<Item> material) {
    shapeless(RecipeCategory.MISC, result.get(), 9)
        .requires(material)
        .group(getItemName(result.get()))
        .unlockedBy(getHasName(material), has(material))
        .save(output, getRecipeId(result.get()));
  }

  protected String getHasName(TagKey<Item> material) {
    return "has_" + material.location().getPath().replaceAll("/", "_");
  }

  private ResourceKey<Recipe<?>> getRecipeId(Item item) {
    Identifier id = BuiltInRegistries.ITEM.getKey(item);
    return ResourceKey.create(
        Registries.RECIPE,
        Identifier.fromNamespaceAndPath(SkillTreeMod.MOD_ID, Objects.requireNonNull(id).getPath()));
  }
}
