package org.lts.storagefinder;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public final class StorageFinderConfig {
    public static final int MAX_SEARCH_CHUNKS = 8;
    public static final int MAX_HUD_OFFSET = 1_000;
    public static final String COMPLETE_ON_TAKE = "TAKEN";
    public static final String COMPLETE_ON_OPEN = "OPENED";
    public static final String COMPLETE_NEVER = "NEVER";
    public static final java.util.List<String> COMPLETION_MODES =
            java.util.List.of(COMPLETE_ON_TAKE, COMPLETE_ON_OPEN, COMPLETE_NEVER);
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("storage_finder.json");
    private static final Path BACKUP_PATH = PATH.resolveSibling("storage_finder.json.bak");
    private static final ScheduledExecutorService WATCHER = Executors.newSingleThreadScheduledExecutor(task -> {
        Thread thread = new Thread(task, "StorageFinder-Config");
        thread.setDaemon(true);
        return thread;
    });
    private static volatile StorageFinderConfig instance = defaults();
    private static boolean primaryValid = true;
    private static boolean readOnly;
    private static long lastModified = -1L;

    public boolean enabled = true;
    public boolean indexContainers = true;
    public boolean searchItemFrames = true;
    public boolean searchRememberedContents = true;
    public boolean highlightEnabled = true;
    public boolean routeEnabled = true;
    public boolean avoidHazards = true;
    public boolean routeAllowSwimming = true;
    public boolean routeThroughDoors = true;
    public boolean showMessages = true;
    public boolean shulkerPreview = true;
    public String searchCompletion = COMPLETE_ON_TAKE;
    public int routeMaxRoutes = 3;
    public int routeNodeBudget = 800;
    public int searchRadiusChunks = MAX_SEARCH_CHUNKS;
    public String hudAnchor = "BOTTOM_RIGHT";
    public int hudOffsetX = 0;
    public int hudOffsetY = 48;
    public boolean hudCompact = false;
    public boolean hudShowDistance = true;
    public boolean hudShowFreshness = true;
    public int hudMaxVisible = 6;
    public int hudOpacityPercent = 72;

    static void startWatcher() {
        load();
        WATCHER.scheduleWithFixedDelay(StorageFinderConfig::reloadIfChanged, 1, 1, TimeUnit.SECONDS);
    }

    static void stopWatcher() {
        WATCHER.shutdownNow();
    }

    private static void load() {
        readOnly = false;
        try {
            instance = readConfig(PATH);
            primaryValid = true;
        } catch (NoSuchFileException missing) {
            primaryValid = false;
            try {
                instance = readConfig(BACKUP_PATH);
                save(instance);
            } catch (NoSuchFileException noBackup) {
                instance = defaults();
                save(instance);
            } catch (Exception backupProblem) {
                instance = defaults();
                readOnly = true;
                StorageFinderClient.LOGGER.warn("Could not read {}; settings are read-only", BACKUP_PATH, backupProblem);
            }
        } catch (Exception primaryProblem) {
            primaryValid = false;
            readOnly = true;
            StorageFinderClient.LOGGER.warn("Could not read {}; settings are read-only", PATH, primaryProblem);
            try {
                instance = readConfig(BACKUP_PATH);
            } catch (NoSuchFileException noBackup) {
                // In-memory defaults or the previous configuration remain available.
            } catch (Exception backupProblem) {
                StorageFinderClient.LOGGER.warn("Could not read {}", BACKUP_PATH, backupProblem);
            }
        }
        lastModified = modifiedTime();
    }

    private static StorageFinderConfig readConfig(Path path) throws IOException {
        try (Reader reader = Files.newBufferedReader(path)) {
            StorageFinderConfig config = GSON.fromJson(reader, StorageFinderConfig.class);
            if (config == null) {
                throw new IOException("Empty configuration");
            }
            return sanitize(config);
        }
    }

    private static synchronized void reloadIfChanged() {
        if (modifiedTime() != lastModified) {
            load();
        }
    }

    public static StorageFinderConfig current() {
        return instance;
    }

    public static StorageFinderConfig currentCopy() {
        return instance.copy();
    }

    public static StorageFinderConfig defaultsCopy() {
        return defaults();
    }

    public static synchronized boolean save(StorageFinderConfig config) {
        if (readOnly) {
            StorageFinderClient.LOGGER.warn("Settings were not saved; resolve the failed configuration read first");
            return false;
        }
        StorageFinderConfig sanitized = sanitize(config.copy());
        Path temporary = PATH.resolveSibling(PATH.getFileName() + ".tmp");
        try {
            Files.createDirectories(PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(temporary)) {
                GSON.toJson(sanitized, writer);
            }
            if (primaryValid && Files.isRegularFile(PATH)) {
                IndexSnapshot.copy(PATH, BACKUP_PATH);
            }
            try {
                Files.move(temporary, PATH, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temporary, PATH, StandardCopyOption.REPLACE_EXISTING);
            }
            instance = sanitized;
            primaryValid = true;
            lastModified = Files.getLastModifiedTime(PATH).toMillis();
            return true;
        } catch (Exception exception) {
            StorageFinderClient.LOGGER.warn("Could not save {}", PATH, exception);
            try {
                Files.deleteIfExists(temporary);
            } catch (IOException cleanup) {
                StorageFinderClient.LOGGER.warn("Could not remove temporary storage settings {}", temporary, cleanup);
            }
            return false;
        }
    }

    public double radiusBlocks() {
        return searchRadiusChunks * 16.0;
    }

    public boolean sameAs(StorageFinderConfig other) {
        return other != null && GSON.toJson(this).equals(GSON.toJson(other));
    }

    private StorageFinderConfig copy() {
        StorageFinderConfig copy = new StorageFinderConfig();
        copy.enabled = enabled;
        copy.indexContainers = indexContainers;
        copy.searchItemFrames = searchItemFrames;
        copy.searchRememberedContents = searchRememberedContents;
        copy.highlightEnabled = highlightEnabled;
        copy.routeEnabled = routeEnabled;
        copy.avoidHazards = avoidHazards;
        copy.routeAllowSwimming = routeAllowSwimming;
        copy.routeThroughDoors = routeThroughDoors;
        copy.showMessages = showMessages;
        copy.shulkerPreview = shulkerPreview;
        copy.searchCompletion = searchCompletion;
        copy.routeMaxRoutes = routeMaxRoutes;
        copy.routeNodeBudget = routeNodeBudget;
        copy.searchRadiusChunks = searchRadiusChunks;
        copy.hudAnchor = hudAnchor;
        copy.hudOffsetX = hudOffsetX;
        copy.hudOffsetY = hudOffsetY;
        copy.hudCompact = hudCompact;
        copy.hudShowDistance = hudShowDistance;
        copy.hudShowFreshness = hudShowFreshness;
        copy.hudMaxVisible = hudMaxVisible;
        copy.hudOpacityPercent = hudOpacityPercent;
        return copy;
    }

    private static StorageFinderConfig defaults() {
        return new StorageFinderConfig();
    }

    private static StorageFinderConfig sanitize(StorageFinderConfig config) {
        if (config == null) {
            return defaults();
        }
        config.searchRadiusChunks = Math.max(1, Math.min(MAX_SEARCH_CHUNKS, config.searchRadiusChunks));
        if (!java.util.Set.of("TOP_LEFT", "TOP_RIGHT", "BOTTOM_LEFT", "BOTTOM_RIGHT")
                .contains(config.hudAnchor)) {
            config.hudAnchor = "BOTTOM_RIGHT";
        }
        if (!COMPLETION_MODES.contains(config.searchCompletion)) {
            config.searchCompletion = COMPLETE_ON_TAKE;
        }
        config.hudOffsetX = Math.max(0, Math.min(MAX_HUD_OFFSET, config.hudOffsetX));
        config.hudOffsetY = Math.max(0, Math.min(MAX_HUD_OFFSET, config.hudOffsetY));
        config.hudMaxVisible = Math.max(1, Math.min(12, config.hudMaxVisible));
        config.hudOpacityPercent = Math.max(30, Math.min(100, config.hudOpacityPercent));
        config.routeMaxRoutes = Math.max(1, Math.min(5, config.routeMaxRoutes));
        config.routeNodeBudget = Math.max(200, Math.min(2_000, config.routeNodeBudget));
        return config;
    }

    private static long modifiedTime() {
        try {
            return Files.exists(PATH) ? Files.getLastModifiedTime(PATH).toMillis() : -1L;
        } catch (Exception ignored) {
            return -1L;
        }
    }
}
