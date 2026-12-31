package daripher.skilltree.gametest;

import daripher.skilltree.SkillTreeMod;
import daripher.skilltree.data.reloader.GemTypesReloader;
import daripher.skilltree.item.gem.GemItem;
import fuzs.easymagic.common.world.inventory.ModEnchantmentMenu;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber(modid = SkillTreeMod.MOD_ID)
public class SkillTreeGameTests {
  private static final Map<Identifier, Consumer<GameTestHelper>> TESTS =
      Map.of(
          id("socketed_item_can_be_taken"), SkillTreeGameTests::socketedItemCanBeTaken,
          id("easy_magic_offers_enchantments"), SkillTreeGameTests::easyMagicOffersEnchantments);

  @SubscribeEvent
  public static void registerFunctions(RegisterEvent event) {
    TESTS.forEach((id, test) -> event.register(Registries.TEST_FUNCTION, id, () -> test));
  }

  @SubscribeEvent
  public static void registerTests(RegisterGameTestsEvent event) {
    Holder<TestEnvironmentDefinition<?>> environment = event.registerEnvironment(id("default"));
    for (Identifier id : TESTS.keySet()) {
      event.registerTest(
          id,
          new FunctionGameTestInstance(
              ResourceKey.create(Registries.TEST_FUNCTION, id),
              new TestData<>(environment, id("empty"), 100, 0, true)));
    }
  }

  private static void socketedItemCanBeTaken(GameTestHelper helper) {
    Player player = helper.makeMockPlayer(GameType.SURVIVAL);
    SmithingMenu menu = new SmithingMenu(1, player.getInventory(), access(helper));
    menu.getSlot(SmithingMenu.BASE_SLOT).set(new ItemStack(Items.IRON_CHESTPLATE));
    menu.getSlot(SmithingMenu.ADDITIONAL_SLOT)
        .set(GemItem.getDefaultGemStack(GemTypesReloader.getGemTypeById(id("ruby_3"))));
    menu.clicked(SmithingMenu.RESULT_SLOT, 0, ContainerInput.PICKUP, player);
    helper.assertTrue(menu.getCarried().is(Items.IRON_CHESTPLATE), "result can't be picked up");
    helper.assertTrue(GemItem.hasGem(menu.getCarried(), 0), "taken item has no gem");
    helper.assertFalse(menu.getSlot(SmithingMenu.ADDITIONAL_SLOT).hasItem(), "gem left");
    helper.succeed();
  }

  private static void easyMagicOffersEnchantments(GameTestHelper helper) {
    Player player = helper.makeMockPlayer(GameType.SURVIVAL);
    SimpleContainer container = new SimpleContainer(3);
    ModEnchantmentMenu menu =
        new ModEnchantmentMenu(1, player.getInventory(), container, access(helper));
    player.containerMenu = menu;
    container.setItem(0, new ItemStack(Items.DIAMOND_SWORD));
    menu.slotsChanged(container);
    helper.assertTrue(menu.costs[0] > 0, "enchanting table has no offers");
    helper.succeed();
  }

  private static ContainerLevelAccess access(GameTestHelper helper) {
    return ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(BlockPos.ZERO));
  }

  private static Identifier id(String path) {
    return Identifier.fromNamespaceAndPath(SkillTreeMod.MOD_ID, path);
  }
}
