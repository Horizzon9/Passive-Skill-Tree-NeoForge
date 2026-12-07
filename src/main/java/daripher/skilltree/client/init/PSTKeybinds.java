package daripher.skilltree.client.init;

import daripher.skilltree.SkillTreeMod;
import daripher.skilltree.client.screen.SkillTreeScreen;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = SkillTreeMod.MOD_ID, value = Dist.CLIENT)
public class PSTKeybinds {
  private static final KeyMapping.Category CATEGORY =
      new KeyMapping.Category(
          Identifier.fromNamespaceAndPath(SkillTreeMod.MOD_ID, SkillTreeMod.MOD_ID));
  private static final KeyMapping SKILL_TREE_KEY =
      new KeyMapping("key.display_skill_tree", GLFW.GLFW_KEY_O, CATEGORY);

  @SubscribeEvent
  public static void registerKeybinds(RegisterKeyMappingsEvent event) {
    event.registerCategory(CATEGORY);
    event.register(SKILL_TREE_KEY);
  }

  @EventBusSubscriber(modid = SkillTreeMod.MOD_ID, value = Dist.CLIENT)
  private static class KeyEvents {
    @SubscribeEvent
    public static void keyPressed(InputEvent.Key event) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player == null || minecraft.gui.screen() != null) return;
      if (event.getKey() == SKILL_TREE_KEY.getKey().getValue()) {
        minecraft.gui.setScreen(
            new SkillTreeScreen(Identifier.fromNamespaceAndPath(SkillTreeMod.MOD_ID, "main_tree")));
      }
    }
  }
}
