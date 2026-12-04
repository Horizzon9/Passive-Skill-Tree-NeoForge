package daripher.skilltree.init;

import daripher.skilltree.SkillTreeMod;
import daripher.skilltree.item.gem.bonus.GemBonusProvider;
import daripher.skilltree.item.gem.bonus.GemRemovalBonusProvider;
import daripher.skilltree.item.gem.bonus.RandomGemBonusProvider;
import daripher.skilltree.item.gem.bonus.SimpleGemBonusProvider;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class PSTGemBonuses {
  public static final Identifier REGISTRY_ID =
      Identifier.fromNamespaceAndPath(SkillTreeMod.MOD_ID, "gem_bonuses");
  public static final DeferredRegister<GemBonusProvider.Serializer> REGISTRY =
      DeferredRegister.create(REGISTRY_ID, SkillTreeMod.MOD_ID);

  public static final DeferredHolder<GemBonusProvider.Serializer, GemBonusProvider.Serializer> SIMPLE =
      REGISTRY.register("simple", SimpleGemBonusProvider.Serializer::new);
  public static final DeferredHolder<GemBonusProvider.Serializer, GemBonusProvider.Serializer> RANDOM =
      REGISTRY.register("random", RandomGemBonusProvider.Serializer::new);
  public static final DeferredHolder<GemBonusProvider.Serializer, GemBonusProvider.Serializer> GEM_REMOVAL =
      REGISTRY.register("gem_removal", GemRemovalBonusProvider.Serializer::new);
}
