package org.Ch0p5h0p.mctools.client.Grep;

import net.minecraft.network.chat.Component;

public class MatchObj {
    final int start, end;
    final String text;
    Component context;

    public MatchObj(int start, int end, String text) {
        this.start = start;
        this.end = end;
        this.text = text;
    }

    public void setContext(Component context) {
        this.context=context;
    }
    public Component getContext() {return this.context;}
}
