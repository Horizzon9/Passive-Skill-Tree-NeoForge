package daripher.skilltree.item.necklace;

import daripher.skilltree.item.HasAdditionalSockets;

public class SimpleNecklace extends NecklaceItem implements HasAdditionalSockets {
  public SimpleNecklace(Properties properties) {
    super(properties);
  }

  @Override
  public int getAdditionalSockets() {
    return 1;
  }
}
