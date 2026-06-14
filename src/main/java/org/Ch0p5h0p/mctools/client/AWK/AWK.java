package org.Ch0p5h0p.mctools.client.AWK;


import io.jawk.Awk;
import io.jawk.ExitException;
import io.jawk.ext.StdinExtension;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.WritableBookItem;
import net.minecraft.world.item.WrittenBookItem;
import net.minecraft.world.item.component.WritableBookContent;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.phys.AABB;

import java.io.IOException;
import java.util.Collection;
import java.util.List;

public class AWK {
    static Awk awk;

    public static void init() {
        /*AwkSettings settings = new AwkSettings();
        settings.setFieldSeparator(",");*/

        awk = new Awk(StdinExtension.INSTANCE, new JAWKExtension());
        awk.getSettings().setFieldSeparator(",");
    }

    public static String runAwk(String awkScript, String inputData) throws IOException, ExitException {
        return awk.script(awkScript).input(inputData).execute();
    }

    public static String encodePlayers() {
        assert Minecraft.getInstance().level != null;
        Collection<AbstractClientPlayer> players = Minecraft.getInstance().level.players();
        StringBuilder encoded = new StringBuilder();

        for (AbstractClientPlayer player : players) {

            String playerString = player.nameAndId().name() + "," +
                    player.nameAndId().id() + "," +
                    player.position().x() + "," +
                    player.position().y() + "," +
                    player.position().z() + "," +
                    player.getHealth();

            encoded.append(playerString).append("\n");
        }

        return encoded.toString();
    }

    public static String encodeBook(ItemStack book) {
        StringBuilder bookString = new StringBuilder();

        if (book.getItem() instanceof WrittenBookItem) {
            WrittenBookContent content = book.get(DataComponents.WRITTEN_BOOK_CONTENT);

            assert content != null;
            for (Filterable<Component> page : content.pages()) {
                bookString.append(page.raw().getString()).append("\n");
            }

        } else if (book.getItem() instanceof WritableBookItem) {
            WritableBookContent content = book.get(DataComponents.WRITABLE_BOOK_CONTENT);

            assert content != null;
            for (Filterable<String> page : content.pages()) {
                bookString.append(page.raw());
            }
        }

        return bookString.toString();
    }

    public static String encodeEntities() {
        StringBuilder encoded = new StringBuilder();
        assert Minecraft.getInstance().level != null;
        assert Minecraft.getInstance().player != null;

        AABB boundingBox = Minecraft.getInstance().player.getBoundingBox().inflate(12*16);
        List<Entity> entities = Minecraft.getInstance().level.getEntities(null, boundingBox);

        for (Entity entity : entities) {

            String entityString = entity.getName().getString() + "," +
                    entity.getType().toShortString() + "," +
                    entity.position().x() + "," +
                    entity.position().y() + "," +
                    entity.position().z();

            encoded.append(entityString).append("\n");

        }

        return encoded.toString();

    }

    public static String encodeInventory() {
        StringBuilder encoded = new StringBuilder();
        assert Minecraft.getInstance().player != null;
        // Item encoding style: name,item,slot,count,dura,ench1|ench2|ench3


        return "";
    }

    public static String encodeBlocks() {
        // as of now: encode every block within four chunks
        return "";
    }
}
