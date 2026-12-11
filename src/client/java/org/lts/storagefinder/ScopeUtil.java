package org.lts.storagefinder;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;

public final class ScopeUtil {
    private ScopeUtil() {
    }

    public static String current(Minecraft minecraft) {
        String suffix = WorldScopeTracker.suffix(minecraft);
        if (suffix == null) {
            return "";
        }
        return server(minecraft) + "|" + minecraft.level.dimension().identifier() + suffix;
    }

    public static String ender(Minecraft minecraft) {
        String suffix = WorldScopeTracker.suffix(minecraft);
        if (suffix == null || minecraft.player == null) {
            return "";
        }
        return server(minecraft) + "|ender:" + minecraft.player.getUUID() + suffix;
    }

    public static boolean writable(Minecraft minecraft) {
        String suffix = WorldScopeTracker.suffix(minecraft);
        return suffix != null && !suffix.isEmpty();
    }

    private static String server(Minecraft minecraft) {
        ServerData data = minecraft.getCurrentServer();
        if (data != null) {
            return data.ip;
        }
        if (minecraft.getSingleplayerServer() != null) {
            return "singleplayer:" + minecraft.getSingleplayerServer().getWorldData().getLevelName();
        }
        return "local";
    }
}
