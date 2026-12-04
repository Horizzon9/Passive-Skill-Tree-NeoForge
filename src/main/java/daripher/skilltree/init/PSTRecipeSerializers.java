package daripher.skilltree.init;

import daripher.skilltree.SkillTreeMod;
import daripher.skilltree.recipe.*;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

public class PSTRecipeSerializers {
  public static final DeferredRegister<RecipeSerializer<?>> REGISTRY =
      DeferredRegister.create(BuiltInRegistries.RECIPE_SERIALIZER, SkillTreeMod.MOD_ID);

  public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<GemInsertionRecipe>>
      GEM_INSERTION = REGISTRY.register("gem_insertion", () -> GemInsertionRecipe.SERIALIZER);
  public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<WeaponPoisoningRecipe>>
      WEAPON_POISONING =
          REGISTRY.register("weapon_poisoning", () -> WeaponPoisoningRecipe.SERIALIZER);
  public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<MixtureRecipe>>
      POTION_MIXING = REGISTRY.register("potion_mixing", () -> MixtureRecipe.SERIALIZER);
  public static final DeferredHolder<
          RecipeSerializer<?>, RecipeSerializer<ShapedSkillRequiringRecipe>>
      SHAPED_CRAFTING =
          REGISTRY.register("crafting_shaped", () -> ShapedSkillRequiringRecipe.SERIALIZER);
  public static final DeferredHolder<
          RecipeSerializer<?>, RecipeSerializer<ShapelessSkillRequiringRecipe>>
      SHAPELESS_CRAFTING =
          REGISTRY.register("crafting_shapeless", () -> ShapelessSkillRequiringRecipe.SERIALIZER);
  public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<QuiverFillingRecipe>>
      QUIVER_FILLING = REGISTRY.register("quiver_filling", () -> QuiverFillingRecipe.SERIALIZER);
  public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<GemUpgradeRecipe>>
      GEM_UPGRADE = REGISTRY.register("gem_upgrade", () -> GemUpgradeRecipe.SERIALIZER);
}
