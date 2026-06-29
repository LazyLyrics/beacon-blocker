package com.lazylyrics.beaconblocker;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class BeaconBlockerConfig {

    // Static so any class can read without needing a config instance.
    public static boolean capBeamHeight = true;
    public static boolean capEffectHeight = false;

    // -------------------------------------------------------------------------

    // Gson is bundled with Minecraft — no extra dependency. Pretty printing for human-readable output.
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static final Path CONFIG_PATH =
        FabricLoader.getInstance().getConfigDir().resolve("beacon-blocker.json");

    // -------------------------------------------------------------------------

    // Called once on init. Always writes back after reading — creates the file on first
    // launch and ensures any new options get added to existing configs.
    public static void load() {
        if (Files.exists(CONFIG_PATH)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                Data saved = GSON.fromJson(reader, Data.class);
                if (saved != null) {
                    capBeamHeight   = saved.capBeamHeight;
                    capEffectHeight = saved.capEffectHeight;
                }
            } catch (IOException e) {
                BeaconBlocker.LOGGER.error("[BeaconBlocker] Failed to read config: {}", e.getMessage());
            }
        }

        save();
    }

    private static void save() {
        try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
            GSON.toJson(new Data(capBeamHeight, capEffectHeight), writer);
        } catch (IOException e) {
            BeaconBlocker.LOGGER.error("[BeaconBlocker] Failed to write config: {}", e.getMessage());
        }
    }

    // -------------------------------------------------------------------------

    // Gson serialisation target. Field names map directly to JSON keys.
    private record Data(boolean capBeamHeight, boolean capEffectHeight) {}
}
