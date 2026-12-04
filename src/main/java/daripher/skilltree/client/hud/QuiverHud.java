package daripher.skilltree.client.hud;

import daripher.skilltree.SkillTreeMod;
import daripher.skilltree.item.ItemHelper;
import daripher.skilltree.item.quiver.QuiverItem;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.GuiLayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

@EventBusSubscriber(modid = SkillTreeMod.MOD_ID, value = Dist.CLIENT)
public enum QuiverHud implements GuiLayer {
  INSTANCE;

  private static final Identifier HOTBAR_OFFHAND_LEFT_SPRITE =
      Identifier.withDefaultNamespace("hud/hotbar_offhand_left");
  private static final Identifier HOTBAR_OFFHAND_RIGHT_SPRITE =
      Identifier.withDefaultNamespace("hud/hotbar_offhand_right");

  @SubscribeEvent
  public static void register(RegisterGuiLayersEvent event) {
    event.registerBelowAll(Identifier.fromNamespaceAndPath(SkillTreeMod.MOD_ID, "quiver_contents"), INSTANCE);
  }

  @Override
  public void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
    LocalPlayer player = Minecraft.getInstance().player;
    Objects.requireNonNull(player);
    float partialTick = deltaTracker.getGameTimeDeltaPartialTick(false);
    int screenWidth = Minecraft.getInstance().getWindow().getGuiScaledWidth();
    int screenHeight = Minecraft.getInstance().getWindow().getGuiScaledHeight();
    CuriosApi.getCuriosInventory(player)
        .ifPresent(
            inv -> {
              Optional<SlotResult> curio = inv.findFirstCurio(ItemHelper::isQuiver);
              if (curio.isEmpty()) return;
              ItemStack quiver = curio.get().stack();
              if (quiver.isEmpty()) return;
              renderArrows(graphics, partialTick, screenWidth, screenHeight, quiver, player);
            });
  }

  private void renderArrows(
      GuiGraphicsExtractor graphics,
      float partialTick,
      int screenWidth,
      int screenHeight,
      ItemStack quiver,
      LocalPlayer player) {
    if (!QuiverItem.containsArrows(quiver)) return;
    HumanoidArm offhand = player.getMainArm().getOpposite();
    int center = screenWidth / 2;
    ItemStack arrows = QuiverItem.getArrows(quiver);
    int slotY = screenHeight - 16 - 3;
    boolean hasOffhandItem = !player.getOffhandItem().isEmpty();
    int arrowsCount = QuiverItem.getArrowsCount(quiver);
    if (offhand == HumanoidArm.LEFT) {
      int slotX = center - 91 - 29 - (hasOffhandItem ? 29 : 0);
      graphics.blitSprite(
          RenderPipelines.GUI_TEXTURED, HOTBAR_OFFHAND_LEFT_SPRITE, slotX, screenHeight - 23, 29, 24);
    } else {
      int slotX = center + 91 + (hasOffhandItem ? 29 : 0);
      graphics.blitSprite(
          RenderPipelines.GUI_TEXTURED, HOTBAR_OFFHAND_RIGHT_SPRITE, slotX, screenHeight - 23, 29, 24);
    }
    if (offhand == HumanoidArm.LEFT) {
      int slotX = center - 91 - 29 - (hasOffhandItem ? 29 : 0);
      renderSlot(graphics, slotX + 3, slotY, partialTick, player, arrows, 1, arrowsCount);
    } else {
      int slotX = center + 91 + (hasOffhandItem ? 29 : 0);
      renderSlot(graphics, slotX + 10, slotY, partialTick, player, arrows, 1, arrowsCount);
    }
  }

  private void renderSlot(
      GuiGraphicsExtractor graphics,
      int x,
      int y,
      float partialTick,
      Player player,
      ItemStack stack,
      int seed,
      int count) {
    if (stack.isEmpty()) return;
    float f = stack.getPopTime() - partialTick;
    if (f > 0) {
      float f1 = 1f + f / 5f;
      graphics.pose().pushMatrix();
      graphics.pose().translate(x + 8, y + 12);
      graphics.pose().scale(1f / f1, f1 / 2f + 0.5f);
      graphics.pose().translate(-x - 8, -y - 12);
    }
    graphics.item(player, stack, x, y, seed);
    if (f > 0) {
      graphics.pose().popMatrix();
    }
    graphics.itemDecorations(Minecraft.getInstance().font, stack, x, y, "" + count);
  }
}