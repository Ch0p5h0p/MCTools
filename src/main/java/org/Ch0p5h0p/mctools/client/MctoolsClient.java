package org.Ch0p5h0p.mctools.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import org.Ch0p5h0p.mctools.client.AWK.AWK;
import org.Ch0p5h0p.mctools.client.AWK.AWKChatManager;
import org.Ch0p5h0p.mctools.client.AWK.AWKCommand;
import org.Ch0p5h0p.mctools.client.Grep.GrepCommand;

import java.util.concurrent.atomic.AtomicBoolean;

public class MctoolsClient implements ClientModInitializer {


    // TODO:
    // - Grep [DONE]
    // - AWK [in progress]
    // - Gzip
    // - SHA-256
    // - Bash or some other form of scripting
    // - AES-256-GCM encryption
    @Override
    public void onInitializeClient() {
        AWK.init();
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            GrepCommand.register(dispatcher);
            AWKCommand.register(dispatcher);
        });

        AtomicBoolean inHook = new AtomicBoolean(false);

        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> {
            AWKChatManager.addMessage(message.getString());
            return true;
        });

        ClientReceiveMessageEvents.ALLOW_CHAT.register((component, playerChatMessage, gameProfile, bound, instant) -> {
            AWKChatManager.addMessage(component.getString());
            return true;
        });
    }
}
