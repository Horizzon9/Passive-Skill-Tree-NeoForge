package daripher.skilltree.init;

import daripher.skilltree.SkillTreeMod;
import daripher.skilltree.item.AmnesiaScrollItem;
import daripher.skilltree.item.ResourceItem;
import daripher.skilltree.item.WisdomScrollItem;
import daripher.skilltree.item.gem.GemItem;
import daripher.skilltree.item.necklace.ArsonistNecklace;
import daripher.skilltree.item.necklace.AssassinNecklace;
import daripher.skilltree.item.necklace.FishermanNecklace;
import daripher.skilltree.item.necklace.HealerNecklace;
import daripher.skilltree.item.necklace.ScholarNecklace;
import daripher.skilltree.item.necklace.SimpleNecklace;
import daripher.skilltree.item.necklace.TravelerNecklace;
import daripher.skilltree.item.quiver.ArmoredQuiverItem;
import daripher.skilltree.item.quiver.BoneQuiverItem;
import daripher.skilltree.item.quiver.DiamondQuiverItem;
import daripher.skilltree.item.quiver.FieryQuiverItem;
import daripher.skilltree.item.quiver.GildedQuiverItem;
import daripher.skilltree.item.quiver.HealingQuiverItem;
import daripher.skilltree.item.quiver.QuiverItem;
import daripher.skilltree.item.quiver.SilentQuiverItem;
import daripher.skilltree.item.quiver.ToxicQuiverItem;
import daripher.skilltree.item.ring.CopperRingItem;
import daripher.skilltree.item.ring.GoldenRingItem;
import daripher.skilltree.item.ring.IronRingItem;
import java.util.function.Function;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

public class PSTItems {
  public static final DeferredRegister<Item> REGISTRY =
      DeferredRegister.create(BuiltInRegistries.ITEM, SkillTreeMod.MOD_ID);

  public static final DeferredHolder<Item, Item> GEM = register("gem", GemItem::new);
  public static final DeferredHolder<Item, Item> WISDOM_SCROLL =
      register("wisdom_scroll", WisdomScrollItem::new);
  public static final DeferredHolder<Item, Item> AMNESIA_SCROLL =
      register("amnesia_scroll", AmnesiaScrollItem::new);
  public static final DeferredHolder<Item, Item> COPPER_RING =
      register("copper_ring", CopperRingItem::new);
  public static final DeferredHolder<Item, Item> IRON_RING =
      register("iron_ring", IronRingItem::new);
  public static final DeferredHolder<Item, Item> GOLDEN_RING =
      register("golden_ring", GoldenRingItem::new);
  public static final DeferredHolder<Item, Item> SIMPLE_NECKLACE =
      register("simple_necklace", SimpleNecklace::new);
  public static final DeferredHolder<Item, Item> TRAVELER_NECKLACE =
      register("traveler_necklace", TravelerNecklace::new);
  public static final DeferredHolder<Item, Item> FISHERMAN_NECKLACE =
      register("fisherman_necklace", FishermanNecklace::new);
  public static final DeferredHolder<Item, Item> ASSASSIN_NECKLACE =
      register("assassin_necklace", AssassinNecklace::new);
  public static final DeferredHolder<Item, Item> HEALER_NECKLACE =
      register("healer_necklace", HealerNecklace::new);
  public static final DeferredHolder<Item, Item> SCHOLAR_NECKLACE =
      register("scholar_necklace", ScholarNecklace::new);
  public static final DeferredHolder<Item, Item> ARSONIST_NECKLACE =
      register("arsonist_necklace", ArsonistNecklace::new);
  public static final DeferredHolder<Item, Item> QUIVER = register("quiver", QuiverItem::new);
  public static final DeferredHolder<Item, Item> FIERY_QUIVER =
      register("fiery_quiver", FieryQuiverItem::new);
  public static final DeferredHolder<Item, Item> ARMORED_QUIVER =
      register("armored_quiver", ArmoredQuiverItem::new);
  public static final DeferredHolder<Item, Item> GILDED_QUIVER =
      register("gilded_quiver", GildedQuiverItem::new);
  public static final DeferredHolder<Item, Item> TOXIC_QUIVER =
      register("toxic_quiver", ToxicQuiverItem::new);
  public static final DeferredHolder<Item, Item> DIAMOND_QUIVER =
      register("diamond_quiver", DiamondQuiverItem::new);
  public static final DeferredHolder<Item, Item> HEALING_QUIVER =
      register("healing_quiver", HealingQuiverItem::new);
  public static final DeferredHolder<Item, Item> SILENT_QUIVER =
      register("silent_quiver", SilentQuiverItem::new);
  public static final DeferredHolder<Item, Item> BONE_QUIVER =
      register("bone_quiver", BoneQuiverItem::new);
  public static final DeferredHolder<Item, Item> COPPER_NUGGET =
      register("copper_nugget", ResourceItem::new);

  private static DeferredHolder<Item, Item> register(
      String name, Function<Item.Properties, ? extends Item> factory) {
    return REGISTRY.register(
        name,
        id -> factory.apply(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id))));
  }
}
