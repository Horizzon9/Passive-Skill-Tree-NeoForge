package daripher.skilltree.gametest;

import daripher.skilltree.SkillTreeMod;
import fuzs.easymagic.world.inventory.ModEnchantmentMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(SkillTreeMod.MOD_ID)
@PrefixGameTestTemplate(false)
public class EasyMagicTests {
  @GameTest(template = "empty")
  public static void enchantingTableOffersEnchantments(GameTestHelper helper) {
    Player player = helper.makeMockPlayer(GameType.SURVIVAL);
    ContainerLevelAccess access =
        ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(BlockPos.ZERO));
    SimpleContainer container = new SimpleContainer(3);
    ModEnchantmentMenu menu =
        new ModEnchantmentMenu(1, player.getInventory(), container, access);
    player.containerMenu = menu;
    container.setItem(0, new ItemStack(Items.DIAMOND_SWORD));
    menu.slotsChanged(container);
    helper.assertTrue(menu.costs[0] > 0, "enchanting table has no offers");
    helper.succeed();
  }
}
