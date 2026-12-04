package daripher.skilltree.data.reloader;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import daripher.skilltree.SkillTreeMod;
import daripher.skilltree.network.NetworkHelper;
import daripher.skilltree.skill.PassiveSkillTree;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.util.ExtraCodecs;
import daripher.skilltree.data.serializers.IdentifierJsonSerializer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(modid = SkillTreeMod.MOD_ID)
public class SkillTreesReloader extends SimpleJsonResourceReloadListener<JsonElement> {
  public static final Gson GSON =
      new GsonBuilder()
          .registerTypeAdapter(Identifier.class, new IdentifierJsonSerializer())
          .setPrettyPrinting()
          .create();
  private static final Map<Identifier, PassiveSkillTree> SKILL_TREES = new HashMap<>();

  public SkillTreesReloader() {
    super(ExtraCodecs.JSON, FileToIdConverter.json("skill_trees"));
  }

  @SubscribeEvent
  public static void reloadSkillTrees(AddServerReloadListenersEvent event) {
    event.addListener(Identifier.fromNamespaceAndPath(SkillTreeMod.MOD_ID, "skill_trees"), new SkillTreesReloader());
  }

  public static Map<Identifier, PassiveSkillTree> getSkillTrees() {
    return SKILL_TREES;
  }

  public static PassiveSkillTree getSkillTreeById(Identifier id) {
    return SKILL_TREES.getOrDefault(id, new PassiveSkillTree(id));
  }

  public static void loadFromByteBuf(FriendlyByteBuf buf) {
    SKILL_TREES.clear();
    NetworkHelper.readPassiveSkillTrees(buf).forEach(t -> SKILL_TREES.put(t.getId(), t));
  }

  @Override
  protected void apply(
      Map<Identifier, JsonElement> map,
      @NotNull ResourceManager resourceManager,
      @NotNull ProfilerFiller profilerFiller) {
    SKILL_TREES.clear();
    map.forEach(this::readSkillTree);
    SkillTreeMod.LOGGER.info("Loaded {} skill trees", SKILL_TREES.size());
  }

  protected void readSkillTree(Identifier id, JsonElement json) {
    try {
      PassiveSkillTree tree = GSON.fromJson(json, PassiveSkillTree.class);
      SKILL_TREES.put(tree.getId(), tree);
    } catch (Exception exception) {
      SkillTreeMod.LOGGER.error("Couldn't load passive skill tree {}", id);
      SkillTreeMod.LOGGER.error("Unexpected error", exception);
    }
  }
}
