package daripher.skilltree.data.generation;

import daripher.skilltree.SkillTreeMod;
import daripher.skilltree.data.generation.loot.PSTLootTablesProvider;
import daripher.skilltree.data.generation.skills.PSTSkillTreesProvider;
import daripher.skilltree.data.generation.skills.PSTSkillsProvider;
import daripher.skilltree.data.generation.translation.PSTEnglishTranslationProvider;
import daripher.skilltree.data.generation.translation.PSTRussianTranslationProvider;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

// Item models (assets/skilltree/models/item, assets/skilltree/items) are hand-maintained since
// 1.21.11; the old NeoForge ItemModelProvider no longer exists.
@EventBusSubscriber(modid = SkillTreeMod.MOD_ID)
public class PSTDataGenerator {
  @SubscribeEvent
  public static void onGatherData(GatherDataEvent.Client event) {
    DataGenerator dataGenerator = event.getGenerator();
    CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();

    event.createProvider(PSTBlockTagsProvider::new);
    event.createProvider(PSTItemTagsProvider::new);
    PSTGemTypesProvider gemTypesProvider = event.addProvider(new PSTGemTypesProvider(dataGenerator));
    event.addProvider(new PSTLootTablesProvider(dataGenerator, gemTypesProvider, lookupProvider));
    event.createProvider(PSTRecipesProvider.Runner::new);

    event.addProvider(new PSTEnglishTranslationProvider(dataGenerator));
    event.addProvider(new PSTRussianTranslationProvider(dataGenerator));

    PSTSkillsProvider skillsProvider = event.addProvider(new PSTSkillsProvider(dataGenerator));
    event.addProvider(new PSTSkillTreesProvider(dataGenerator, skillsProvider));
  }
}
