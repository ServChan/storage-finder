package org.lts.storagefinder.qa;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import org.lts.storagefinder.gui.StorageSearchScreen;
import org.lts.storagefinder.gui.StorageStatisticsScreen;

import java.nio.file.Path;

public final class StorageGuiTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext ctx) {
        var origin = FabricLoader.getInstance().getModContainer("storagefinder").orElseThrow().getOrigin().getPaths();
        if (origin.size() != 1 || !origin.getFirst().toAbsolutePath().normalize().equals(Path.of(System.getProperty("storagefinder.test.jar")).toAbsolutePath().normalize())) {
            throw new AssertionError("The test must load the requested player JAR");
        }
        boolean before = Boolean.getBoolean("storagefinder.test.baseline");
        ctx.getInput().resizeWindow(1280, 720);
        try (var world = ctx.worldBuilder().create()) {
            world.getConnection().waitForChunksRender();
            ctx.runOnClient(c -> {
                c.options.guiScale().set(3);
                c.resizeGui();
                c.setScreenAndShow(null);
            });
            ctx.getInput().pressKey(InputConstants.KEY_RALT);
            ctx.waitFor(c -> c.gui.screen() instanceof StorageSearchScreen, 120);
            ctx.runOnClient(c -> field((StorageSearchScreen)c.gui.screen()).setValue("redstone"));
            ctx.getInput().setCursorPos(0, 0);
            ctx.waitTicks(4);
            ctx.takeScreenshot(before ? "before-search" : "after-search");
            if (before) return;
            ctx.getInput().resizeWindow(960, 720);
            ctx.waitTicks(4);
            ctx.runOnClient(c -> {
                c.options.guiScale().set(3);
                c.resizeGui();
                var screen = (StorageSearchScreen)c.gui.screen();
                var stats = button(screen,"statistics");
                var index = button(screen,"index");
                check(stats.getY() < index.getY(), "Narrow screen requires two rows of actions");
                screen.setFocused(stats);
            });
            ctx.getInput().pressKey(InputConstants.KEY_RETURN);
            ctx.waitFor(c -> c.gui.screen() instanceof StorageStatisticsScreen,120);
            ctx.getInput().pressKey(InputConstants.KEY_ESCAPE);
            ctx.waitFor(c -> c.gui.screen() instanceof StorageSearchScreen && field((StorageSearchScreen)c.gui.screen()).getValue().equals("redstone"),120);
            ctx.runOnClient(c -> field((StorageSearchScreen)c.gui.screen()).setValue("#missing:storage_finder_test"));
            ctx.waitTicks(4);
            ctx.takeScreenshot("after-narrow-empty");
            ctx.getInput().pressKey(InputConstants.KEY_ESCAPE);
            ctx.waitFor(c -> c.gui.screen() == null,120);
        }
    }
    private static EditBox field(StorageSearchScreen s) {
        return s.children().stream().filter(EditBox.class::isInstance).map(EditBox.class::cast).findFirst().orElseThrow();
    }
    private static Button button(StorageSearchScreen s, String key) {
        return s.children().stream().filter(Button.class::isInstance).map(Button.class::cast)
                .filter(b -> b.getMessage().getString().equals(Component.translatable("storagefinder.search." + key).getString())).findFirst().orElseThrow();
    }
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
