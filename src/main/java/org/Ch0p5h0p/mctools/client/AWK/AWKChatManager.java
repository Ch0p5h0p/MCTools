package org.Ch0p5h0p.mctools.client.AWK;

import io.jawk.ExitException;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;

public class AWKChatManager {
    private static String awkScript = "";
    private static Deque<String> history = new ArrayDeque<>();
    private static int size = 100;
    public static boolean shouldLog = true;

    public static void addMessage(String message) {
        if (shouldLog) history.addLast(message);

        while (history.size() > size) {
            history.removeFirst();
        }
    }

    public static String getChat() {
        StringBuilder chat = new StringBuilder();

        for (String message : history) {
            chat.append(message).append("\n");
        }
        return chat.toString();
    }

    public static void setSize(int newSize) {
        size = newSize;
    }
    public static int getSize() {
        return size;
    }

    public static String runHook(String input) throws IOException, ExitException {
        return AWK.runAwk(awkScript, input);
    }

    public static void setAwkScript(String script) {
        awkScript=script;
    }

    public static void clearAwkScript() {
        awkScript="";
    }
    public static boolean hasScript() {
        return !Objects.equals(awkScript, "");
    }
    public static String getAwkScript() {
        return awkScript;
    }
}
