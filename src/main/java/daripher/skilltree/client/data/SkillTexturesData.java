package daripher.skilltree.client.data;

import daripher.skilltree.SkillTreeMod;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(
    modid = SkillTreeMod.MOD_ID,
        value = Dist.CLIENT)
public class SkillTexturesData implements ResourceManagerReloadListener {
  public static final Set<Identifier> TOOLTIP_BACKGROUNDS = new TreeSet<>();
  public static final Set<Identifier> BORDERS = new TreeSet<>();
  public static final Set<Identifier> ICONS = new TreeSet<>();

  @SubscribeEvent
  public static void registerReloadListener(AddClientReloadListenersEvent event) {
    event.addListener(
        Identifier.fromNamespaceAndPath(SkillTreeMod.MOD_ID, "skill_textures"),
        new SkillTexturesData());
  }

  @Override
  public void onResourceManagerReload(@NotNull ResourceManager resourceManager) {
    reloadTextures(TOOLTIP_BACKGROUNDS, "tooltip", resourceManager);
    reloadTextures(BORDERS, "icons/background", resourceManager);
    reloadTextures(ICONS, "icons", resourceManager);
    ICONS.removeAll(BORDERS);
  }

  private void reloadTextures(
      Set<Identifier> storage, String folder, ResourceManager resourceManager) {
    storage.clear();
    storage.addAll(
        resourceManager
            .listResources("textures/" + folder, l -> l.getPath().endsWith(".png"))
            .keySet());
  }
}
