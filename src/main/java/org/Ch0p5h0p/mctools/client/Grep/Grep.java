package org.Ch0p5h0p.mctools.client.Grep;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.joml.Vector2d;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Grep {

    static int contextSize = 20;

    public static List<Component> grep(String input, String pattern) {
        List<MatchObj> matches = findMatches(input, pattern);
        matchesToContext(input, matches);
        return matches.stream().map(MatchObj::getContext).toList();
    }

    public static List<MatchObj> findMatches(String input, String pattern) {
        List<MatchObj> matches = new ArrayList<>();
        Pattern regex = Pattern.compile(pattern);
        Matcher matcher = regex.matcher(input);

        while (matcher.find()) {
            matches.add(new MatchObj(matcher.start(), matcher.end(), matcher.toString()));
        }

        return matches;

    }

    public static void matchesToContext(String original, List<MatchObj> matches) {
        boolean shouldUseNewlines = newlineDelimSelector(original, contextSize);
        for (MatchObj match : matches) {
            Component word = Component.literal(original.substring(match.start, match.end))
                    .withStyle(ChatFormatting.BOLD)
                    .withStyle(ChatFormatting.GOLD);
            MutableComponent finalComponent;
            List<Integer> nearestNewlines = findNearestNewlines(original, match.start);

            if (Math.abs(nearestNewlines.get(0)-match.start) < contextSize) {
                finalComponent = Component.literal("[\\n]").withStyle(ChatFormatting.GREEN);
                finalComponent.append(Component.literal(original.substring(nearestNewlines.get(0), match.start)).withStyle(ChatFormatting.WHITE));
            } else {
                finalComponent = Component.literal(original.substring(
                        Math.max(match.start-1-contextSize, 0),
                        Math.max(match.start-1, 0)
                ));
            }
            finalComponent.append(word);
            if (Math.abs(nearestNewlines.get(1)-match.end) < contextSize) {
                finalComponent.append(Component.literal(original.substring(match.end ,nearestNewlines.get(1))).withStyle(ChatFormatting.WHITE));
                finalComponent.append(Component.literal("[\\n]").withStyle(ChatFormatting.GREEN));
            } else {
                finalComponent.append(Component.literal(original.substring(
                        match.end,
                        Math.min(match.end+contextSize, original.length())
                )));
            }

            match.setContext(finalComponent);
        }
    }

    // Formatting things
    public static boolean newlineDelimSelector(String text, int contextSize) {
        if (!text.contains("\n")) return false;
        List<Integer> distances = new ArrayList<>();
        int median;
        int last=0;
        for (int i = 0; i<text.length(); i++) {
            if (text.charAt(i) == '\n') {
                distances.add(i-last);
                last = i;
            }
        }

        Collections.sort(distances);
        median = distances.get(distances.size()/2);
        if (median > contextSize) {
            return false;
        } else return false;
    }

    public static List<Integer> findNearestNewlines(String original, int position) {
        /*int start=-1, end=-1, distance=0;

        while (start==-1 || end==-1) {
            if (original.charAt(position+distance)=='\n' && end==-1) {
                end = position + distance;
            }
            if (original.charAt(position-distance)=='\n' && start==-1) {
                start = position - distance;
            }

            if ((position+distance) >= original.length()) {
                end = original.length();
            }
            if ((position-distance) <= 0 ) {
                start = 0;
            }
            distance++;
        }*/
        int start = original.lastIndexOf('\n', position);
        if (start == -1) {
            start = 0;
        } /*else {
            start = start+1; // Step past the actual \n character so it isn't printed literal
        }*/

        // Find the next newline after the match. If none exists, snap cleanly to string length
        int end = original.indexOf('\n', position);
        if (end == -1) {
            end = original.length();
        }

        return List.of(start, end);

    }
}
