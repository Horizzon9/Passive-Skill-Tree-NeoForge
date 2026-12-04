package daripher.skilltree.item.quiver;

import daripher.skilltree.item.ItemBonusProvider;
import daripher.skilltree.skill.bonus.condition.living.HasEffectCondition;
import daripher.skilltree.skill.bonus.item.ItemBonus;
import daripher.skilltree.skill.bonus.item.ItemSkillBonus;
import daripher.skilltree.skill.bonus.player.DamageBonus;
import java.util.List;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import org.jetbrains.annotations.NotNull;

public class ToxicQuiverItem extends QuiverItem implements ItemBonusProvider {
  public ToxicQuiverItem(Properties properties) {
    super(properties);
  }

  @Override
  public @NotNull List<ItemBonus<?>> getItemBonuses() {
    return List.of(
        new ItemSkillBonus(
            new DamageBonus(0.05f, Operation.ADD_MULTIPLIED_BASE)
                .setTargetCondition(new HasEffectCondition(MobEffects.POISON))));
  }
}
