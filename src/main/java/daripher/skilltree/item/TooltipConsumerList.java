package daripher.skilltree.item;

import java.util.AbstractList;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;

/**
 * Minecraft 1.21.5 changed {@code Item#appendHoverText} to take a {@code Consumer<Component>}
 * instead of a {@code List<Component>}. This write-only list adapter forwards every added line to
 * the consumer so existing tooltip code that appends to a list keeps working.
 */
public class TooltipConsumerList extends AbstractList<Component> {
  private final Consumer<Component> consumer;
  private int size;

  public TooltipConsumerList(Consumer<Component> consumer) {
    this.consumer = consumer;
  }

  @Override
  public boolean add(Component component) {
    consumer.accept(component);
    size++;
    return true;
  }

  @Override
  public Component get(int index) {
    throw new UnsupportedOperationException("Tooltip lines can only be appended");
  }

  @Override
  public int size() {
    return size;
  }
}
