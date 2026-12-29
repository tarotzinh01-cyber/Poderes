package com.elementalmastery.command;

import com.elementalmastery.ElementalMastery;
import com.elementalmastery.capability.ElementDataHelper;
import com.elementalmastery.config.ServerConfig;
import com.elementalmastery.data.Element;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Arrays;

@Mod.EventBusSubscriber(modid = ElementalMastery.MOD_ID)
public final class ElementoCommand {
    private ElementoCommand() {}

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("elemento")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("set")
                        .then(Commands.argument("jogador", EntityArgument.player())
                                .then(Commands.argument("elemento", StringArgumentType.word())
                                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                                Arrays.stream(Element.values()).map(Element::getCommandName), builder))
                                        .executes(ElementoCommand::set)))));
    }

    private static int set(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(context, "jogador");
        String name = StringArgumentType.getString(context, "elemento");

        for (Element element : Element.values()) {
            if (element.getCommandName().equalsIgnoreCase(name)) {
                ElementDataHelper.modify(target,
                        data -> data.setElement(element, ServerConfig.RESET_ON_CHANGE.get()));
                context.getSource().sendSuccess(() -> Component.translatable(
                        "command.elementalmastery.set", target.getDisplayName(), element.getDisplayName()), true);
                return 1;
            }
        }
        context.getSource().sendFailure(Component.translatable("command.elementalmastery.unknown", name));
        return 0;
    }
}
