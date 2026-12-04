package daripher.skilltree.init;

import daripher.skilltree.SkillTreeMod;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class PSTTags {
  public static final TagKey<Item> GEMS =
      ItemTags.create(Identifier.fromNamespaceAndPath(SkillTreeMod.MOD_ID, "gems"));
  public static final TagKey<Item> RINGS = ItemTags.create(Identifier.fromNamespaceAndPath("curios", "ring"));
  public static final TagKey<Item> NECKLACES =
      ItemTags.create(Identifier.fromNamespaceAndPath("curios", "necklace"));
  public static final TagKey<Item> QUIVERS =
      ItemTags.create(Identifier.fromNamespaceAndPath("curios", "quiver"));
  public static final TagKey<Item> JEWELRY =
      ItemTags.create(Identifier.fromNamespaceAndPath("c", "curios/jewelry"));
  public static final TagKey<Item> NUGGETS_COPPER =
      ItemTags.create(Identifier.fromNamespaceAndPath("c", "nuggets/copper"));
  public static final TagKey<Item> MELEE_WEAPON =
      ItemTags.create(Identifier.fromNamespaceAndPath("skilltree", "melee_weapon"));
  public static final TagKey<Item> RANGED_WEAPON =
      ItemTags.create(Identifier.fromNamespaceAndPath("skilltree", "ranged_weapon"));
}
