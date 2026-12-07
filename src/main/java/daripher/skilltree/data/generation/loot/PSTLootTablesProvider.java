package daripher.skilltree.data.generation.loot;

import daripher.skilltree.data.generation.PSTGemTypesProvider;
import java.util.List;
import java.util.Set;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

public class PSTLootTablesProvider extends LootTableProvider {

  public PSTLootTablesProvider(PSTGemTypesProvider gemTypesProvider) {
    super(
        Set.of(),
        List.of(
            new SubProviderEntry(
                output -> new PSTBlockLoot(output, gemTypesProvider), LootContextParamSets.BLOCK)));
  }
}
