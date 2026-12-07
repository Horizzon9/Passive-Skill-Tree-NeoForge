package daripher.skilltree.data.generation;

import daripher.skilltree.SkillTreeMod;
import daripher.skilltree.init.PSTItems;
import daripher.skilltree.init.PSTTags;
import daripher.skilltree.item.gem.GemItem;
import daripher.skilltree.item.necklace.NecklaceItem;
import daripher.skilltree.item.quiver.QuiverItem;
import daripher.skilltree.item.ring.RingItem;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ItemTagsProvider;
import org.jetbrains.annotations.NotNull;

public class PSTItemTagsProvider extends ItemTagsProvider {
  public static final Identifier KNIVES = Identifier.fromNamespaceAndPath("c", "tools/knife");

  public PSTItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> provider) {
    super(output, provider, SkillTreeMod.MOD_ID);
  }

  @Override
  protected void addTags(HolderLookup.@NotNull Provider provider) {
    add(PSTTags.GEMS, GemItem.class);
    add(PSTTags.RINGS, RingItem.class);
    add(PSTTags.NECKLACES, NecklaceItem.class);
    add(PSTTags.QUIVERS, QuiverItem.class);
    add(PSTTags.NUGGETS_COPPER, PSTItems.COPPER_NUGGET.get());
    tag(PSTTags.JEWELRY).addTags(PSTTags.RINGS, PSTTags.NECKLACES);
    tag(Tags.Items.TOOLS).addOptionalTag(TagKey.create(Registries.ITEM, KNIVES));
    tag(PSTTags.MELEE_WEAPON)
        .addTags(ItemTags.SWORDS, ItemTags.AXES, ItemTags.SPEARS, Tags.Items.TOOLS_TRIDENT);
    tag(PSTTags.RANGED_WEAPON).addTags(Tags.Items.TOOLS_BOW, Tags.Items.TOOLS_CROSSBOW);
  }

  private void add(TagKey<Item> itemTag, Class<? extends Item> itemClass) {
    tag(itemTag)
        .addAll(
            BuiltInRegistries.ITEM
                .listElements()
                .filter(holder -> itemClass.isInstance(holder.value()))
                .map(Holder.Reference::key));
  }

  private void add(TagKey<Item> itemTag, Item item) {
    tag(itemTag).add(BuiltInRegistries.ITEM.getResourceKey(item).orElseThrow());
  }
}