package daripher.skilltree.compat.attributeslib;

/**
 * Apothic Attributes (and its Placebo dependency) has no Minecraft 1.21.11 release, so this
 * integration is disabled in the 1.21.11 port. Kept as a no-op stub (like Apotheosis/Tetra) so
 * there is no compile-time or runtime dependency on it.
 */
public enum AttributesLibCompatibility {
  INSTANCE;

  public void register() {}
}
