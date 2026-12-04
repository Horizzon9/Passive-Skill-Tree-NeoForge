package daripher.skilltree.recipe;

import daripher.skilltree.skill.bonus.SkillBonusHandler;
import daripher.skilltree.skill.bonus.player.RecipeUnlockBonus;
import java.util.Map;
import java.util.WeakHashMap;
import javax.annotation.Nullable;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.neoforge.common.CommonHooks;

public interface SkillRequiringRecipe {
  Map<Recipe<?>, Identifier> RECIPE_IDS = new WeakHashMap<>();

  default boolean isUncraftable(Recipe<?> recipe) {
    Player player = RecipePlayerHolder.get();
    if (player == null) player = CommonHooks.getCraftingPlayer();
    return isUncraftable(player, recipe);
  }

  default boolean isUncraftable(@Nullable Player player, Recipe<?> recipe) {
    if (player == null) return true;
    Identifier id = getRecipeId(player, recipe);
    if (id == null) return true;
    return SkillBonusHandler.getSkillBonuses(player, RecipeUnlockBonus.class).stream()
        .noneMatch(bonus -> id.equals(bonus.getRecipeId()));
  }

  private static @Nullable Identifier getRecipeId(Player player, Recipe<?> recipe) {
    synchronized (RECIPE_IDS) {
      Identifier cached = RECIPE_IDS.get(recipe);
      if (cached != null) return cached;
      if (!(player.level() instanceof ServerLevel serverLevel)) return null;
      Identifier id =
          serverLevel.recipeAccess().getRecipes().stream()
              .filter(holder -> holder.value() == recipe)
              .map(holder -> holder.id().identifier())
              .findFirst()
              .orElse(null);
      if (id != null) RECIPE_IDS.put(recipe, id);
      return id;
    }
  }
}
