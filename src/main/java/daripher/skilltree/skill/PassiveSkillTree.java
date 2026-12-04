package daripher.skilltree.skill;

import java.util.*;
import javax.annotation.Nullable;
import net.minecraft.resources.Identifier;

public class PassiveSkillTree {
  private final List<Identifier> skillIds = new ArrayList<>();
  private final Identifier id;
  private @Nullable Map<String, Integer> skillLimitations;

  public PassiveSkillTree(Identifier id) {
    this.id = id;
  }

  public Identifier getId() {
    return id;
  }

  public List<Identifier> getSkillIds() {
    return skillIds;
  }

  public Map<String, Integer> getSkillLimitations() {
    if (skillLimitations == null) return skillLimitations = new LinkedHashMap<>();
    return skillLimitations;
  }
}
