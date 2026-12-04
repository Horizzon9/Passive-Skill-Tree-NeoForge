package daripher.skilltree.client.tooltip;

import daripher.skilltree.SkillTreeMod;
import daripher.skilltree.item.ItemHelper;

import java.util.List;

import daripher.skilltree.item.gem.GemItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix3x2fStack;

public class SocketTooltipRenderer implements ClientTooltipComponent {
  private final SocketComponent component;
  private final int spacing = Minecraft.getInstance().font.lineHeight + 2;

  public SocketTooltipRenderer(SocketComponent comp) {
    this.component = comp;
  }

  public static Component getSocketDesc(ItemStack stack, int socket) {
    if (!GemItem.hasGem(stack, socket)) {
      return Component.translatable("gem.socket");
    }
    return GemItem.getGemBonuses(stack).get(socket).getTooltip();
  }

  @Override
  public int getHeight(@NotNull Font font) {
    return spacing * component.sockets;
  }

  @Override
  public int getWidth(@NotNull Font font) {
    int width = 0;
    for (int i = 0; i < component.sockets; i++) {
      width = Math.max(width, font.width(getSocketDesc(component.stack, i)) + 12);
    }
    return width;
  }

  @Override
  public void extractImage(
      @NotNull Font font, int x, int y, int width, int height, @NotNull GuiGraphicsExtractor graphics) {
    Identifier texture =
        Identifier.fromNamespaceAndPath(SkillTreeMod.MOD_ID, "textures/screen/socket.png");
    for (int i = 0; i < component.sockets; i++) {
      graphics.blit(
          RenderPipelines.GUI_TEXTURED, texture, x, y + spacing * i, 0, 0, 9, 9, 9, 9);
    }
    for (ItemStack gem : component.gems) {
      if (!gem.isEmpty()) {
        Matrix3x2fStack pose = graphics.pose();
        pose.pushMatrix();
        pose.scale(0.5f, 0.5f);
        graphics.fakeItem(gem, 2 * x + 1, 2 * y + 1);
        pose.popMatrix();
      }
      y += spacing;
    }
  }

  @Override
  public void extractText(@NotNull GuiGraphicsExtractor graphics, @NotNull Font font, int x, int y) {
    for (int i = 0; i < component.sockets; i++) {
      graphics.text(
          font,
          getSocketDesc(component.stack, i),
          x + 12,
          y + 1 + this.spacing * i,
          0xFFAABBCC,
          true);
    }
  }

  public static class SocketComponent implements TooltipComponent {
    private final ItemStack stack;
    private final List<ItemStack> gems;
    private int sockets;

    public SocketComponent(ItemStack stack) {
      this.stack = stack;
      this.gems = GemItem.getGems(stack);
      this.sockets = ItemHelper.getMaximumSockets(stack, Minecraft.getInstance().player);
      if (sockets < gems.size()) sockets = gems.size();
    }
  }
}
