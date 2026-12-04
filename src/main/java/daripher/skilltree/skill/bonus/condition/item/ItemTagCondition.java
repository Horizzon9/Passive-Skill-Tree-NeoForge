package daripher.skilltree.skill.bonus.condition.item;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import daripher.skilltree.client.widget.editor.SkillTreeEditor;
import daripher.skilltree.init.PSTItemConditions;
import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.Tags;

public class ItemTagCondition implements ItemCondition {
  private Identifier tagId;

  public ItemTagCondition(Identifier tagId) {
    this.tagId = tagId;
  }

  @Override
  public boolean met(ItemStack stack) {
    return stack.is(ItemTags.create(tagId));
  }

  @Override
  public String getDescriptionId() {
    return "item_tag.%s".formatted(tagId.toString());
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    ItemTagCondition that = (ItemTagCondition) o;
    return Objects.equals(tagId, that.tagId);
  }

  @Override
  public int hashCode() {
    return Objects.hash(tagId);
  }

  @Override
  public ItemCondition.Serializer getSerializer() {
    return PSTItemConditions.TAG.get();
  }

  @Override
  public void addEditorWidgets(SkillTreeEditor editor, Consumer<ItemCondition> consumer) {
    editor.addLabel(0, 0, "Tag", ChatFormatting.GREEN);
    editor.increaseHeight(19);
    editor
        .addTextField(0, 0, 200, 14, tagId.toString())
        .setSoftFilter(text -> Identifier.tryParse(text) != null)
        .setResponder(text -> selectTagId(consumer, text));
    editor.increaseHeight(19);
  }

  private void selectTagId(Consumer<ItemCondition> consumer, String text) {
    setTagId(Identifier.parse(text));
    consumer.accept(this);
  }

  public void setTagId(Identifier tagId) {
    this.tagId = tagId;
  }

  public static class Serializer implements ItemCondition.Serializer {
    @Override
    public ItemCondition deserialize(JsonObject json) throws JsonParseException {
      Identifier tagId = migrateTagId(Identifier.parse(json.get("tag_id").getAsString()));
      return new ItemTagCondition(tagId);
    }

    @Override
    public void serialize(JsonObject json, ItemCondition condition) {
      if (!(condition instanceof ItemTagCondition aCondition)) {
        throw new IllegalArgumentException();
      }
      json.addProperty("tag_id", aCondition.tagId.toString());
    }

    @Override
    public ItemCondition deserialize(CompoundTag tag) {
      Identifier tagId = migrateTagId(Identifier.parse(tag.getStringOr("tag_id", "")));
      return new ItemTagCondition(tagId);
    }

    @Override
    public CompoundTag serialize(ItemCondition condition) {
      if (!(condition instanceof ItemTagCondition aCondition)) {
        throw new IllegalArgumentException();
      }
      CompoundTag tag = new CompoundTag();
      tag.putString("tag_id", aCondition.tagId.toString());
      return tag;
    }

    @Override
    public ItemCondition deserialize(FriendlyByteBuf buf) {
      Identifier tagId = Identifier.parse(buf.readUtf());
      return new ItemTagCondition(tagId);
    }

    @Override
    public void serialize(FriendlyByteBuf buf, ItemCondition condition) {
      if (!(condition instanceof ItemTagCondition aCondition)) {
        throw new IllegalArgumentException();
      }
      buf.writeUtf(aCondition.tagId.toString());
    }

    @Override
    public ItemCondition createDefaultInstance() {
      return new ItemTagCondition(Tags.Items.ARMORS.location());
    }
  }

  private static Identifier migrateTagId(Identifier id) {
    if (!id.getNamespace().equals("forge")) return id;
    String path =
        switch (id.getPath()) {
          case "tools/bows" -> "tools/bow";
          case "tools/crossbows" -> "tools/crossbow";
          case "tools/tridents" -> "tools/trident";
          case "tools/knives" -> "tools/knife";
          case "tools/shields" -> "tools/shield";
          default -> id.getPath();
        };
    return Identifier.fromNamespaceAndPath("c", path);
  }
}
