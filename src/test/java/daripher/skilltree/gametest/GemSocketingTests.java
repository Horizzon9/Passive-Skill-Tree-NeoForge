package daripher.skilltree.gametest;

import daripher.skilltree.SkillTreeMod;
import daripher.skilltree.data.reloader.GemTypesReloader;
import daripher.skilltree.item.gem.GemItem;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(SkillTreeMod.MOD_ID)
@PrefixGameTestTemplate(false)
public class GemSocketingTests {
  private static final ResourceLocation RUBY =
      ResourceLocation.fromNamespaceAndPath(SkillTreeMod.MOD_ID, "ruby_3");

  @GameTest(template = "empty")
  public static void socketedItemCanBeTaken(GameTestHelper helper) {
    Player player = helper.makeMockPlayer(GameType.SURVIVAL);
    SmithingMenu menu = openSmithingTable(helper, player);
    ItemStack result = menu.getSlot(SmithingMenu.RESULT_SLOT).getItem();
    helper.assertTrue(GemItem.hasGem(result, 0), "result has no gem");

    menu.clicked(SmithingMenu.RESULT_SLOT, 0, ClickType.PICKUP, player);

    helper.assertTrue(menu.getCarried().is(Items.IRON_CHESTPLATE), "result can't be picked up");
    helper.assertTrue(GemItem.hasGem(menu.getCarried(), 0), "taken item has no gem");
    assertIngredientsUsed(helper, menu);
    helper.succeed();
  }

  @GameTest(template = "empty")
  public static void socketedItemCanBeShiftClicked(GameTestHelper helper) {
    Player player = helper.makeMockPlayer(GameType.SURVIVAL);
    SmithingMenu menu = openSmithingTable(helper, player);

    menu.clicked(SmithingMenu.RESULT_SLOT, 0, ClickType.QUICK_MOVE, player);

    int amount = player.getInventory().countItem(Items.IRON_CHESTPLATE);
    helper.assertTrue(amount == 1, "result can't be shift-clicked");
    assertIngredientsUsed(helper, menu);
    helper.succeed();
  }

  private static SmithingMenu openSmithingTable(GameTestHelper helper, Player player) {
    ContainerLevelAccess access =
        ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(BlockPos.ZERO));
    SmithingMenu menu = new SmithingMenu(1, player.getInventory(), access);
    ItemStack gem = GemItem.getDefaultGemStack(GemTypesReloader.getGemTypeById(RUBY));
    menu.getSlot(SmithingMenu.BASE_SLOT).set(new ItemStack(Items.IRON_CHESTPLATE));
    menu.getSlot(SmithingMenu.ADDITIONAL_SLOT).set(gem);
    return menu;
  }

  private static void assertIngredientsUsed(GameTestHelper helper, SmithingMenu menu) {
    helper.assertFalse(menu.getSlot(SmithingMenu.BASE_SLOT).hasItem(), "base item left");
    helper.assertFalse(menu.getSlot(SmithingMenu.ADDITIONAL_SLOT).hasItem(), "gem left");
  }
}
