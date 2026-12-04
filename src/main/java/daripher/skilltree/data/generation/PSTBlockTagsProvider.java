package daripher.skilltree.data.generation;

import daripher.skilltree.SkillTreeMod;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import org.jetbrains.annotations.NotNull;

public class PSTBlockTagsProvider extends BlockTagsProvider {
  public PSTBlockTagsProvider(
      PackOutput output, CompletableFuture<HolderLookup.Provider> provider) {
    super(output, provider, SkillTreeMod.MOD_ID);
  }

  @Override
  protected void addTags(@NotNull HolderLookup.Provider provider) {}
}