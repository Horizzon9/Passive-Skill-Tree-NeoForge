package daripher.skilltree.data.serializers;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import net.minecraft.IdentifierException;
import net.minecraft.resources.Identifier;

/** Replacement for the removed {@code ResourceLocation.Serializer} Gson adapter. */
public class IdentifierJsonSerializer
    implements JsonSerializer<Identifier>, JsonDeserializer<Identifier> {
  @Override
  public Identifier deserialize(JsonElement json, Type type, JsonDeserializationContext context)
      throws JsonParseException {
    try {
      return Identifier.parse(json.getAsString());
    } catch (IdentifierException | UnsupportedOperationException | IllegalStateException e) {
      throw new JsonParseException("Invalid identifier: " + json, e);
    }
  }

  @Override
  public JsonElement serialize(Identifier id, Type type, JsonSerializationContext context) {
    return new JsonPrimitive(id.toString());
  }
}
