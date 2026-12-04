package daripher.skilltree.data.reloader;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import daripher.skilltree.SkillTreeMod;
import daripher.skilltree.data.serializers.ComponentJsonSerializer;
import daripher.skilltree.data.serializers.SkillBonusSerializer;
import daripher.skilltree.network.NetworkHelper;
import daripher.skilltree.skill.PassiveSkill;
import daripher.skilltree.skill.bonus.SkillBonus;
import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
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
public class SkillsReloader extends SimpleJsonResourceReloadListener<JsonElement> {
  public static final Gson GSON =
      new GsonBuilder()
          .registerTypeAdapter(Identifier.class, new IdentifierJsonSerializer())
          .registerTypeAdapter(SkillBonus.class, new SkillBonusSerializer())
          .registerTypeAdapter(MutableComponent.class, new ComponentJsonSerializer())
          .setPrettyPrinting()
          .create();
  private static final Map<Identifier, PassiveSkill> SKILLS = new HashMap<>();

  public SkillsReloader() {
    super(ExtraCodecs.JSON, FileToIdConverter.json("skills"));
  }

  @SubscribeEvent
  public static void reloadSkills(AddServerReloadListenersEvent event) {
    event.addListener(Identifier.fromNamespaceAndPath(SkillTreeMod.MOD_ID, "skills"), new SkillsReloader());
  }

  public static Map<Identifier, PassiveSkill> getSkills() {
    return SKILLS;
  }

  public static @Nullable PassiveSkill getSkillById(Identifier id) {
    return SKILLS.get(id);
  }

  public static void loadFromByteBuf(FriendlyByteBuf buf) {
    SKILLS.clear();
    NetworkHelper.readPassiveSkills(buf).forEach(s -> SKILLS.put(s.getId(), s));
  }

  @Override
  protected void apply(
      Map<Identifier, JsonElement> map,
      @NotNull ResourceManager resourceManager,
      @NotNull ProfilerFiller profilerFiller) {
    SKILLS.clear();
    map.forEach(this::readSkill);
    SkillTreeMod.LOGGER.info("Loaded {} passive skills", SKILLS.size());
  }

  protected void readSkill(Identifier id, JsonElement json) {
    try {
      PassiveSkill skill = GSON.fromJson(json, PassiveSkill.class);
      SKILLS.put(skill.getId(), skill);
    } catch (Exception exception) {
      SkillTreeMod.LOGGER.error("Couldn't load passive skill {}", id);
      SkillTreeMod.LOGGER.error("Unexpected error", exception);
    }
  }
}
