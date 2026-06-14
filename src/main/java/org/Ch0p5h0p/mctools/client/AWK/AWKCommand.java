package org.Ch0p5h0p.mctools.client.AWK;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.jawk.Awk;
import io.jawk.ExitException;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.WritableBookItem;
import net.minecraft.world.item.WrittenBookItem;
import org.Ch0p5h0p.mctools.client.scripting.ScriptManager;

import java.io.IOException;
import java.nio.file.Files;

public class AWKCommand {
    /* Command Planning
    awk
    ├── plain (For plaintext AWK code)
    │   └── <pattern>
    │       ├── players         [ name,UUID,x,y,z ]
    │       ├── book            [ pages ]
    │       ├── raw             [ raw ]
    │       ├── inventory       [ name,item,slot,count,dura,ench1|ench2|ench3 ]
    │       ├── entities        [ name,entity,x,y,z ]
    │       ├── blocks          [ type,x,y,z ]  ! FOR REMOVAL
    │       └── chat            [ raw text into hook ]
    ├── file (For using a script file)
    │   └── <filename>
    │       ├── players
    │       ├── book
    │       ├── raw
    │       ├── inventory
    │       ├── entities
    │       ├── blocks
    │       └── chat
    └── editor (for editing files)
        ├── list
        ├── edit
        │   └── <filename>
        └── delete
            └── <filename>

    Note: may move chat into a separate subgroup called "hook" if I can think of any more hooks.
    */

    static LiteralArgumentBuilder<FabricClientCommandSource> awkCommand = ClientCommandManager.literal("awk")
            .then(ClientCommandManager.literal("plain")
                    .then(ClientCommandManager.argument("script", StringArgumentType.string())
                            .then(ClientCommandManager.literal("players")
                                    .executes(context -> {
                                        AWKChatManager.shouldLog = false;
                                        String result = "";
                                        try {
                                            result = AWK.runAwk(
                                                    StringArgumentType.getString(context, "script"),
                                                    AWK.encodePlayers()
                                            );
                                        } catch (IOException | ExitException e) {
                                            context.getSource().sendError(Component.literal(e.toString()));
                                        }

                                        context.getSource().sendFeedback(Component.literal(result));
                                        AWKChatManager.shouldLog = true;
                                        return 1;
                                    })
                            )
                            .then(ClientCommandManager.literal("book")
                                    .executes(context -> {
                                        AWKChatManager.shouldLog = false;
                                        String result = "";
                                        assert Minecraft.getInstance().player != null;
                                        ItemStack book = Minecraft.getInstance().player.getMainHandItem();
                                        if (!(book.getItem() instanceof WritableBookItem || book.getItem() instanceof WrittenBookItem)) {
                                            context.getSource().sendError(Component.literal("You're not holding a book!"));
                                            return 1;
                                        }
                                        try {
                                            result = AWK.runAwk(
                                                    StringArgumentType.getString(context, "script"),
                                                    AWK.encodeBook(book)
                                            );
                                        } catch (IOException | ExitException e) {
                                            context.getSource().sendError(Component.literal(e.toString()));
                                        }

                                        context.getSource().sendFeedback(Component.literal(result));
                                        AWKChatManager.shouldLog = true;
                                        return 1;
                                    })
                            )
                            .then(ClientCommandManager.literal("raw")
                                    .then(ClientCommandManager.argument("text", StringArgumentType.greedyString())
                                            .executes(context -> {
                                                AWKChatManager.shouldLog = false;
                                                String result = "";
                                                try {
                                                    result = AWK.runAwk(
                                                            StringArgumentType.getString(context, "script"),
                                                            StringArgumentType.getString(context, "text")
                                                    );
                                                } catch (IOException | ExitException e) {
                                                    context.getSource().sendError(Component.literal(e.toString()));
                                                }

                                                context.getSource().sendFeedback(Component.literal(result));
                                                AWKChatManager.shouldLog = true;
                                                return 1;
                                            })
                                    )
                            )
                            .then(ClientCommandManager.literal("entities")
                                    .executes(context -> {
                                        AWKChatManager.shouldLog = false;
                                        String result = "";
                                        try {
                                            result = AWK.runAwk(
                                                    StringArgumentType.getString(context, "script"),
                                                    AWK.encodeEntities()
                                            );
                                        } catch (IOException | ExitException e) {
                                            context.getSource().sendError(Component.literal(e.toString()));
                                        }

                                        context.getSource().sendFeedback(Component.literal(result));
                                        AWKChatManager.shouldLog = true;
                                        return 1;

                                    })
                            )
                            .then(ClientCommandManager.literal("chat")
                                    .executes(context -> {
                                        //context.getSource().sendError(Component.literal("Not Implemented!"));
                                        AWKChatManager.shouldLog = false;
                                        String result = "";
                                        try {
                                            result = AWK.runAwk(
                                                    StringArgumentType.getString(context, "script"),
                                                    AWKChatManager.getChat()
                                            );
                                        } catch (IOException | ExitException e) {
                                            context.getSource().sendError(Component.literal(e.toString()));
                                        }

                                        context.getSource().sendFeedback(Component.literal(result));
                                        AWKChatManager.shouldLog = true;
                                        return 1;
                                    })
                            )
                            .executes(context -> {
                                AWKChatManager.shouldLog = false;
                                String result = "";
                                try {
                                    result = AWK.runAwk(
                                            StringArgumentType.getString(context, "script"),
                                            ""
                                    );
                                } catch (IOException | ExitException e) {
                                    context.getSource().sendError(Component.literal(e.toString()));
                                }
                                context.getSource().sendFeedback(Component.literal(result));
                                AWKChatManager.shouldLog = true;
                                return 1;
                            })
                    )
            )
            .then(ClientCommandManager.literal("file")
                    .then(ClientCommandManager.argument("filename", StringArgumentType.string())
                            .then(ClientCommandManager.literal("players")
                                    .executes(context -> {
                                        AWKChatManager.shouldLog = false;
                                        String result = "";
                                        try {
                                            result = AWK.runAwk(
                                                    Files.readString(ScriptManager.getFile(StringArgumentType.getString(context, "filename")).toPath()),
                                                    AWK.encodePlayers()
                                            );
                                        } catch (IOException | ExitException e) {
                                            context.getSource().sendError(Component.literal(e.toString()));
                                        }

                                        context.getSource().sendFeedback(Component.literal(result));
                                        AWKChatManager.shouldLog = true;
                                        return 1;
                                    })
                            )
                            .then(ClientCommandManager.literal("book")
                                    .executes(context -> {
                                        AWKChatManager.shouldLog = false;
                                        String result = "";
                                        assert Minecraft.getInstance().player != null;
                                        ItemStack book = Minecraft.getInstance().player.getMainHandItem();
                                        if (!(book.getItem() instanceof WritableBookItem || book.getItem() instanceof WrittenBookItem)) {
                                            context.getSource().sendError(Component.literal("You're not holding a book!"));
                                            return 1;
                                        }
                                        try {
                                            result = AWK.runAwk(
                                                    Files.readString(ScriptManager.getFile(StringArgumentType.getString(context, "filename")).toPath()),
                                                    AWK.encodeBook(book)
                                            );
                                        } catch (IOException | ExitException e) {
                                            context.getSource().sendError(Component.literal(e.toString()));
                                        }

                                        context.getSource().sendFeedback(Component.literal(result));
                                        AWKChatManager.shouldLog = true;
                                        return 1;
                                    })
                            )
                            .then(ClientCommandManager.literal("raw")
                                    .then(ClientCommandManager.argument("text", StringArgumentType.greedyString())
                                            .executes(context -> {
                                                AWKChatManager.shouldLog = false;
                                                String result = "";
                                                try {
                                                    result = AWK.runAwk(
                                                            Files.readString(ScriptManager.getFile(StringArgumentType.getString(context, "filename")).toPath()),
                                                            StringArgumentType.getString(context, "text")
                                                    );
                                                } catch (IOException | ExitException e) {
                                                    context.getSource().sendError(Component.literal(e.toString()));
                                                }

                                                context.getSource().sendFeedback(Component.literal(result));
                                                AWKChatManager.shouldLog = true;
                                                return 1;
                                            })
                                    )
                            )
                            .then(ClientCommandManager.literal("entities")
                                    .executes(context -> {
                                        AWKChatManager.shouldLog = false;
                                        String result = "";
                                        try {
                                            result = AWK.runAwk(
                                                    Files.readString(ScriptManager.getFile(StringArgumentType.getString(context, "filename")).toPath()),
                                                    AWK.encodeEntities()
                                            );
                                        } catch (IOException | ExitException e) {
                                            context.getSource().sendError(Component.literal(e.toString()));
                                        }

                                        context.getSource().sendFeedback(Component.literal(result));
                                        AWKChatManager.shouldLog = true;
                                        return 1;
                                    })
                            )
                            .then(ClientCommandManager.literal("chat")
                                    .executes(context -> {
                                        AWKChatManager.shouldLog = false;
                                        String result = "";
                                        try {
                                            result = AWK.runAwk(
                                                    Files.readString(ScriptManager.getFile(StringArgumentType.getString(context, "filename")).toPath()),
                                                    AWKChatManager.getChat()
                                            );
                                        } catch (IOException | ExitException e) {
                                            context.getSource().sendError(Component.literal(e.toString()));
                                        }

                                        context.getSource().sendFeedback(Component.literal(result));
                                        AWKChatManager.shouldLog = true;
                                        return 1;
                                    })
                            )
                            .executes(context -> {
                                AWKChatManager.shouldLog = false;
                                String result = "";
                                try {
                                    result = AWK.runAwk(
                                            Files.readString(ScriptManager.getFile(StringArgumentType.getString(context, "filename")).toPath()),
                                            ""
                                    );
                                } catch (IOException | ExitException e) {
                                    context.getSource().sendError(Component.literal(e.toString()));
                                }

                                context.getSource().sendFeedback(Component.literal(result));
                                AWKChatManager.shouldLog = true;
                                return 1;
                            })
                    )
            )
            .then(ClientCommandManager.literal("editor")
                    .then(ClientCommandManager.literal("edit")
                            .then(ClientCommandManager.argument("filename", StringArgumentType.string())
                                    .executes(context -> {
                                        ScriptManager.openFile(StringArgumentType.getString(context, "filename"));
                                        return 1;
                                    })
                            )
                    )
                    .then(ClientCommandManager.literal("delete")
                            .then(ClientCommandManager.argument("filename", StringArgumentType.string())
                                    .executes(context -> {
                                        ScriptManager.deleteFile(ScriptManager.getFile(StringArgumentType.getString(context, "filename")));
                                        return 1;
                                    })
                            )
                    )
                    .then(ClientCommandManager.literal("list")
                                    .executes(context -> {
                                        AWKChatManager.shouldLog = false;
                                        try {
                                            context.getSource().sendFeedback(Component.literal(ScriptManager.listFiles()));
                                        } catch (IOException e) {
                                            context.getSource().sendError(Component.literal(e.toString()));
                                        }
                                        AWKChatManager.shouldLog = true;
                                        return 1;
                                    })
                            )

            )
            .then(ClientCommandManager.literal("functions")
                    .executes(context -> {
                        Awk.listAvailableExtensions().forEach((name, extension) -> {
                            AWKChatManager.shouldLog = false;
                            context.getSource().sendFeedback(Component.literal(name));
                            AWKChatManager.shouldLog = true;
                        });
                        return 1;
                    })
            )
            .then(ClientCommandManager.literal("getchat")
                    .executes(context -> {
                        AWKChatManager.shouldLog = false;
                        context.getSource().sendFeedback(Component.literal(AWKChatManager.getChat()));
                        AWKChatManager.shouldLog = true;
                        return 1;
                    })
            )
            .then(ClientCommandManager.literal("settings")
                    .then(ClientCommandManager.literal("chat-context-size")
                            .then(ClientCommandManager.argument("size", IntegerArgumentType.integer(1))
                                    .executes(context -> {
                                        AWKChatManager.setSize(IntegerArgumentType.getInteger(context, "size"));
                                        return 1;
                                    })
                            )
                    )
                    .executes(context -> {
                        AWKChatManager.shouldLog = false;
                        context.getSource().sendFeedback(Component.literal(String.valueOf(AWKChatManager.getSize())));
                        AWKChatManager.shouldLog = true;
                        return 1;
                    })
            );
            /*.then(ClientCommandManager.literal("clearchathook")
                    .executes(context -> {
                        AWKChatManager.clearAwkScript();
                        return 1;
                    })
            )
            .then(ClientCommandManager.literal("getchathook")
                    .executes(context -> {
                        context.getSource().sendFeedback(Component.literal(AWKChatManager.getAwkScript()));
                        return 1;
                    })
            );*/

    public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
        dispatcher.register(awkCommand);
    }
}
