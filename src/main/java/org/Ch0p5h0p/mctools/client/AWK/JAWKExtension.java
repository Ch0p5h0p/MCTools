package org.Ch0p5h0p.mctools.client.AWK;

import io.jawk.ext.AbstractExtension;
import io.jawk.ext.ExtensionRegistry;
import io.jawk.ext.annotations.JawkFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.Objects;

public class JAWKExtension extends AbstractExtension {
    static {
        ExtensionRegistry.register("mctools", new JAWKExtension());
    }

    @Override
    public String getExtensionName() {
        return "mctools";
    }

    @JawkFunction("runcommand")
    public void runCommand(String command) {
        Objects.requireNonNull(Minecraft.getInstance().getConnection()).sendCommand(command);
    }

    @JawkFunction("sendchat")
    public void sendChat(String message) {
        Minecraft.getInstance().getConnection().sendChat(message);
    }

    @JawkFunction("log")
    public void log(String message) {
        Minecraft.getInstance().player.displayClientMessage(Component.literal(message), false);
    }

    @JawkFunction("setyaw")
    public void setYaw(float degrees) {
        Minecraft.getInstance().player.setYRot(degrees);
    }

    @JawkFunction("setpitch")
    public void setPitch(float degrees) {
        Minecraft.getInstance().player.setXRot(degrees);
    }

    @JawkFunction("self_x")
    public double selfX() {
        return Minecraft.getInstance().player.position().x();
    }

    @JawkFunction("self_y")
    public double selfY() {
        return Minecraft.getInstance().player.position().y();
    }

    @JawkFunction("self_z")
    public double selfZ() {
        return Minecraft.getInstance().player.position().z();
    }

    @JawkFunction("self_pitch")
    public float selfPitch() {
        return Minecraft.getInstance().player.getXRot();
    }
    @JawkFunction("self_yaw")
    public float selfYaw() {
        return Minecraft.getInstance().player.getYRot();
    }
}
