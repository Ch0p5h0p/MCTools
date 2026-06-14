package org.Ch0p5h0p.mctools.client.Grep;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.WritableBookItem;
import net.minecraft.world.item.WrittenBookItem;
import net.minecraft.world.item.component.WritableBookContent;
import net.minecraft.world.item.component.WrittenBookContent;

import java.util.ArrayList;
import java.util.List;

public class GrepCommand {
    static LiteralArgumentBuilder<FabricClientCommandSource> grepCommand = ClientCommandManager.literal("grep")
            .then(ClientCommandManager.argument("pattern", StringArgumentType.string())
                    .then(ClientCommandManager.literal("run")
                                    /*.redirect(
                                            ClientCommandManager.getActiveDispatcher().getRoot(), context -> {
                                                GrepCommandSource wrappedSource = new GrepCommandSource(
                                                        context.getSource(),
                                                        StringArgumentType.getString(context, "pattern")
                                                );
                                                return (FabricClientCommandSource) (Object) wrappedSource;
                                            }

                                    )*/

                    )
                    .then(ClientCommandManager.literal("text")
                            .then(ClientCommandManager.argument("string", StringArgumentType.greedyString())
                                    .executes(context -> {

                                        List<Component> results = Grep.grep(
                                                StringArgumentType.getString(context, "string"),
                                                StringArgumentType.getString(context, "pattern")
                                        );

                                        for (Component result : results) {
                                            context.getSource().sendFeedback(result);
                                        }

                                        return 1;
                                    })
                            )
                    )
                    .then(ClientCommandManager.literal("book")
                            .executes(context -> {
                                Minecraft client = Minecraft.getInstance();
                                ItemStack mainHand = client.player.getMainHandItem();
                                if (!(mainHand.getItem() instanceof WritableBookItem
                                        || mainHand.getItem() instanceof WrittenBookItem)) {
                                    context.getSource().sendError(Component.literal("Held item is not a book"));
                                    return 0;
                                }

                                List<String> rawPages = new ArrayList<>();

                                if (mainHand.getItem() instanceof WrittenBookItem) {
                                    WrittenBookContent content = mainHand.get(DataComponents.WRITTEN_BOOK_CONTENT);

                                    assert content != null;
                                    for (Filterable<Component> page : content.pages()) {
                                        rawPages.add(page.raw().getString());
                                        //context.getSource().sendFeedback(Component.literal(page.raw().getString()));
                                    }

                                } else if (mainHand.getItem() instanceof WritableBookItem) {
                                    WritableBookContent content = mainHand.get(DataComponents.WRITABLE_BOOK_CONTENT);

                                    assert content != null;
                                    content.pages().forEach(page -> rawPages.add(page.raw()));
                                } else {
                                    context.getSource().sendError(Component.literal("Unexpected error while acquiring book content"));

                                    return 0;
                                }

                                StringBuilder sb = new StringBuilder();
                                for (String page : rawPages) {
                                    sb.append(page+" ");
                                }
                                List<Component> results = Grep.grep(sb.toString(), StringArgumentType.getString(context, "pattern"));

                                for (Component result: results) {
                                    context.getSource().sendFeedback(result);
                                }


                                return 1;
                            })
                    )
                    .then(ClientCommandManager.literal("inventory")
                            .executes(context -> {
                                context.getSource().sendError(Component.literal("Not implemented!"));
                                return 1;
                            })
                    )
            );
    public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
        dispatcher.register(grepCommand);
    }
}
