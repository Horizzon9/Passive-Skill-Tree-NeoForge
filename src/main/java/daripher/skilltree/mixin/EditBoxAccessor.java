package daripher.skilltree.mixin;

import javax.annotation.Nullable;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(EditBox.class)
public interface EditBoxAccessor {
  @Accessor
  @Nullable
  String getSuggestion();

  @Accessor
  int getDisplayPos();

  @Accessor
  int getHighlightPos();

  @Accessor
  long getFocusedTime();

  @Accessor
  int getMaxLength();

  @Invoker
  FormattedCharSequence invokeApplyFormat(String text, int displayPos);
}
