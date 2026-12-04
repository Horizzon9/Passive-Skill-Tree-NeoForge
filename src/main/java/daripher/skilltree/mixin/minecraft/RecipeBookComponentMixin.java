package daripher.skilltree.mixin.minecraft;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.util.ArrayList;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(RecipeBookComponent.class)
public class RecipeBookComponentMixin {
  @ModifyExpressionValue(
      method = "updateCollections",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lcom/google/common/collect/Lists;newArrayList(Ljava/lang/Iterable;)Ljava/util/ArrayList;"))
  private ArrayList<RecipeCollection> removeUncraftableRecipes(
      ArrayList<RecipeCollection> original) {
    // Since MC 1.21.2, RecipeCollection holds opaque RecipeDisplayId entries rather than
    // RecipeHolder<?> instances, and the client no longer has access to Recipe<?> objects.
    // Skill-gated crafting restriction is enforced server-side in SkillRequiringRecipe.
    return original;
  }
}
