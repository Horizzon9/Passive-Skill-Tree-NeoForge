package daripher.skilltree.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import daripher.skilltree.SkillTreeMod;
import daripher.skilltree.capability.skill.IPlayerSkills;
import daripher.skilltree.capability.skill.PlayerSkillsProvider;
import daripher.skilltree.network.NetworkDispatcher;
import daripher.skilltree.network.message.SyncPlayerSkillsMessage;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionLevel;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = SkillTreeMod.MOD_ID)
public class PSTCommands {
  @SubscribeEvent
  public static void registerCommands(RegisterCommandsEvent event) {
    LiteralArgumentBuilder<CommandSourceStack> resetCommand =
        Commands.literal("skilltree")
            .then(
                Commands.literal("reset")
                    .then(
                        Commands.argument("player", EntityArgument.player())
                            .executes(PSTCommands::executeResetCommand)))
            .requires(
                Commands.hasPermission(
                    new PermissionCheck.Require(
                        new Permission.HasCommandLevel(PermissionLevel.byId(2)))));
    event.getDispatcher().register(resetCommand);
    LiteralArgumentBuilder<CommandSourceStack> addPointsCommand =
        Commands.literal("skilltree")
            .then(
                Commands.literal("points")
                    .then(
                        Commands.literal("add")
                            .then(
                                Commands.argument("player", EntityArgument.player())
                                    .then(
                                        Commands.argument("chance", IntegerArgument.integer())
                                            .executes(PSTCommands::executeAddPointsCommand)))))
            .requires(
                Commands.hasPermission(
                    new PermissionCheck.Require(
                        new Permission.HasCommandLevel(PermissionLevel.byId(2)))));
    event.getDispatcher().register(addPointsCommand);
    LiteralArgumentBuilder<CommandSourceStack> setPointsCommand =
        Commands.literal("skilltree")
            .then(
                Commands.literal("points")
                    .then(
                        Commands.literal("set")
                            .then(
                                Commands.argument("player", EntityArgument.player())
                                    .then(
                                        Commands.argument("chance", IntegerArgument.integer())
                                            .executes(PSTCommands::executeSetPointsCommand)))))
            .requires(
                Commands.hasPermission(
                    new PermissionCheck.Require(
                        new Permission.HasCommandLevel(PermissionLevel.byId(2)))));
    event.getDispatcher().register(setPointsCommand);
  }

  private static int executeResetCommand(CommandContext<CommandSourceStack> ctx)
      throws CommandSyntaxException {
    ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
    IPlayerSkills skillsCapability = PlayerSkillsProvider.get(player);
    skillsCapability.resetTree(player);
    player.sendSystemMessage(
        Component.translatable("skilltree.message.reset_command").withStyle(ChatFormatting.YELLOW));
    NetworkDispatcher.sendToPlayer((ServerPlayer) player, new SyncPlayerSkillsMessage(player));
    return 1;
  }

  private static int executeAddPointsCommand(CommandContext<CommandSourceStack> ctx)
      throws CommandSyntaxException {
    ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
    int amount = IntegerArgument.getInteger(ctx, "chance");
    IPlayerSkills skillsCapability = PlayerSkillsProvider.get(player);
    skillsCapability.setSkillPoints(amount + skillsCapability.getSkillPoints());
    player.sendSystemMessage(
        Component.translatable("skilltree.message.point_command").withStyle(ChatFormatting.YELLOW));
    NetworkDispatcher.sendToPlayer((ServerPlayer) player, new SyncPlayerSkillsMessage(player));
    return 1;
  }

  private static int executeSetPointsCommand(CommandContext<CommandSourceStack> ctx)
      throws CommandSyntaxException {
    ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
    int amount = IntegerArgument.getInteger(ctx, "chance");
    IPlayerSkills skillsCapability = PlayerSkillsProvider.get(player);
    skillsCapability.setSkillPoints(amount);
    NetworkDispatcher.sendToPlayer((ServerPlayer) player, new SyncPlayerSkillsMessage(player));
    return 1;
  }
}
