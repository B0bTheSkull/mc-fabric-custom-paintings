package me.roundaround.custompaintings.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

public class CustomPaintingsCommand {
  private CustomPaintingsCommand() {
  }

  public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
    dispatcher.register(Commands.literal("custompaintings")
        .then(OpenSub.build())
        .then(ReloadSub.build())
        .then(EnableSub.build())
        .then(DisableSub.build())
        .then(InfoSub.build())
        .then(ListSub.build()));
  }
}
