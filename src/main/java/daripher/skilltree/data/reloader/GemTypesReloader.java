package daripher.skilltree.data.reloader;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import daripher.skilltree.SkillTreeMod;
import daripher.skilltree.data.serializers.GemTypeSerializer;
import daripher.skilltree.item.gem.GemType;
import daripher.skilltree.network.NetworkHelper;
import java.util.Map;
import java.util.TreeMap;
import javax.annotation.Nonnull;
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
import net.neoforged.fml.common.Mod;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(modid = SkillTreeMod.MOD_ID)
public class GemTypesReloader extends SimpleJsonResourceReloadListener<JsonElement> {
  public static final Gson GSON =
      new GsonBuilder()
          .registerTypeAdapter(Identifier.class, new IdentifierJsonSerializer())
          .registerTypeAdapter(GemType.class, new GemTypeSerializer())
          .setPrettyPrinting()
          .create();

  private static final Map<Identifier, GemType> GEM_TYPES = new TreeMap<>();
  public static final GemType NO_TYPE =
      new GemType(Identifier.fromNamespaceAndPath(SkillTreeMod.MOD_ID, "none"), Map.of());

  public GemTypesReloader() {
    super(ExtraCodecs.JSON, FileToIdConverter.json("gem_types"));
  }

  @SubscribeEvent
  public static void reloadSkills(AddServerReloadListenersEvent event) {
    event.addListener(Identifier.fromNamespaceAndPath(SkillTreeMod.MOD_ID, "gem_types"), new GemTypesReloader());
  }

  public static Map<Identifier, GemType> getGemTypes() {
    return GEM_TYPES;
  }

  public static @Nonnull GemType getGemTypeById(Identifier id) {
    return GEM_TYPES.getOrDefault(id, NO_TYPE);
  }

  public static void loadFromByteBuf(FriendlyByteBuf buf) {
    GEM_TYPES.clear();
    NetworkHelper.readGemTypes(buf).forEach(t -> GEM_TYPES.put(t.id(), t));
  }

  @Override
  protected void apply(
      Map<Identifier, JsonElement> map,
      @NotNull ResourceManager resourceManager,
      @NotNull ProfilerFiller profilerFiller) {
    GEM_TYPES.clear();
    map.forEach(this::readGemType);
    SkillTreeMod.LOGGER.info("Loaded {} gem types", GEM_TYPES.size());
  }

  protected void readGemType(Identifier id, JsonElement json) {
    try {
      GemType gemType = GSON.fromJson(json, GemType.class);
      GEM_TYPES.put(gemType.id(), gemType);
    } catch (Exception exception) {
      SkillTreeMod.LOGGER.error("Couldn't load gem type {}", id);
      SkillTreeMod.LOGGER.error("Unexpected error", exception);
    }
  }
}
