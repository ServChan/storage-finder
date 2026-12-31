package org.lts.storagefinder;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.storage.LevelResource;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;

public final class WorldScopeTracker {
    private static final WorldScopeSession SESSION = new WorldScopeSession();

    private WorldScopeTracker() {
    }

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registry) -> dispatcher.register(
                ClientCommands.literal("storagefinder")
                        .then(ClientCommands.literal("world")
                                .executes(context -> show(context.getSource().getClient()))
                                .then(ClientCommands.literal("use")
                                        .then(ClientCommands.argument("profile", StringArgumentType.greedyString())
                                                .executes(context -> select(context.getSource().getClient(),
                                                        StringArgumentType.getString(context, "profile"))))))));
    }

    public static void transition(ClientPacketListener listener) {
        SESSION.transition(listener == null ? null : listener.getConnection());
    }

    public static void suspend() {
        SESSION.suspend();
    }

    public static String suffix(Minecraft client) {
        ClientPacketListener listener = client.getConnection();
        if (client.level == null || listener == null) {
            return null;
        }
        String selected = SESSION.suffix(listener.getConnection(), listener);
        if (selected != null) {
            return selected;
        }
        var server = client.getSingleplayerServer();
        if (server == null || server.overworld() == null) {
            return null;
        }
        String identity = server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize()
                + "|" + BiomeManager.obfuscateSeed(server.overworld().getSeed());
        return "|local:" + UUID.nameUUIDFromBytes(identity.getBytes(StandardCharsets.UTF_8));
    }

    public static void remind(Minecraft client) {
        ClientPacketListener listener = client.getConnection();
        if (client.player != null && client.level != null && listener != null && suffix(client) == null
                && SESSION.automaticNotice(listener.getConnection(), listener)) {
            show(client);
        }
    }

    /** Called only on deliberate search or storage interaction, never by a render/tick scan. */
    public static void remindForUse(Minecraft client) {
        ClientPacketListener listener = client.getConnection();
        if (client.player != null && client.level != null && listener != null && suffix(client) == null
                && SESSION.actionNotice(listener.getConnection(), listener)) {
            show(client);
        }
    }

    private static int show(Minecraft client) {
        String scope = suffix(client);
        message(client, scope == null ? "unset" : "selected", scope == null ? "/storagefinder world use " : scope);
        return scope == null ? 0 : 1;
    }

    private static int select(Minecraft client, String raw) {
        ClientPacketListener listener = client.getConnection();
        if (listener == null || client.level == null) {
            return 0;
        }
        String profile = raw.strip().toLowerCase(Locale.ROOT);
        String scope = profileSuffix(profile);
        if (scope == null) {
            message(client, "invalid", profile);
            return 0;
        }
        SESSION.select(listener.getConnection(), listener, scope);
        message(client, "selected", profile);
        return 1;
    }

    static String profileSuffix(String profile) {
        if (profile.equals("legacy")) {
            return "";
        }
        if (profile.matches("seed:[0-9a-f]{1,16}")) {
            return "|seed:" + Long.toUnsignedString(Long.parseUnsignedLong(profile.substring(5), 16), 16);
        }
        return profile.matches("[a-z0-9._-]{1,48}") ? "|world:" + profile : null;
    }

    private static void message(Minecraft client, String key, String value) {
        if (client.player != null) {
            client.player.sendSystemMessage(Component.translatable("storagefinder.world." + key, value));
        }
    }

}
