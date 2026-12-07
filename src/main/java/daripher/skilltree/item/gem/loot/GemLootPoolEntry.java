package daripher.skilltree.item.gem.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import daripher.skilltree.SkillTreeMod;
import daripher.skilltree.compat.apotheosis.ApotheosisCompatibility;
import daripher.skilltree.data.reloader.GemTypesReloader;
import daripher.skilltree.item.gem.GemItem;
import daripher.skilltree.item.gem.GemType;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.entries.SingleEntryContainerBase;
import net.minecraft.world.level.storage.loot.entries.UniformContainerBase;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.jetbrains.annotations.NotNull;

public class GemLootPoolEntry extends SingleEntryContainerBase {
  public static final MapCodec<GemLootPoolEntry> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      Identifier.CODEC
                          .fieldOf("gem")
                          .forGetter(entry -> entry.gemTypeId))
                  .and(uniformFields(instance))
                  .apply(instance, GemLootPoolEntry::new));
  private final Identifier gemTypeId;

  private GemLootPoolEntry(
      Identifier gemTypeId,
      int weight,
      int quality,
      Optional<Holder<LootItemCondition>> condition,
      Optional<Holder<LootItemFunction>> modifier) {
    super(weight, quality, condition, modifier);
    this.gemTypeId = gemTypeId;
  }

  @Override
  protected void createItemStack(
      @NotNull Consumer<ItemStack> consumer, @NotNull LootContext context) {
    if (SkillTreeMod.apotheosisEnabled()) {
      ApotheosisCompatibility.INSTANCE.createGemStack(consumer, context, gemTypeId);
      return;
    }
    GemType gemType = GemTypesReloader.getGemTypeById(gemTypeId);
    consumer.accept(GemItem.getDefaultGemStack(gemType));
  }

  @Override
  public @NotNull MapCodec<GemLootPoolEntry> codec() {
    return CODEC;
  }

  public static class Builder extends UniformContainerBase.Builder<GemLootPoolEntry.Builder> {
    private final Identifier gemTypeId;

    public Builder(Identifier gemTypeId) {
      this.gemTypeId = gemTypeId;
    }

    @Override
    protected @NotNull Builder getThis() {
      return this;
    }

    @Override
    public @NotNull LootPoolEntryContainer build() {
      return new GemLootPoolEntry(
          gemTypeId,
          GemLootHandler.getGemLootWeight(gemTypeId),
          GemLootHandler.getGemLootQuality(gemTypeId),
          getCondition(),
          getModifier());
    }
  }
}