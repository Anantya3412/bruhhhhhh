package dev.zyphervision.armourhudplus;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class ArmourHudConfig {
    public enum DisplayMode {
        NUMERICAL, PERCENTAGE, BAR
    }

    public static boolean enabled = true;
    public static boolean useDurabilityColors = true;
    public static int textColor = 0xFF55FF55;
    public static DisplayMode displayMode = DisplayMode.NUMERICAL;

    private static final Path FILE = FabricLoader.getInstance()
            .getConfigDir().resolve("armourhudplus.properties");

    private ArmourHudConfig() {}

    public static void load() {
        if (!Files.exists(FILE)) return;

        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(FILE)) {
            properties.load(input);
            enabled = Boolean.parseBoolean(properties.getProperty("enabled", "true"));
            useDurabilityColors = Boolean.parseBoolean(
                    properties.getProperty("useDurabilityColors", "true"));
            textColor = Integer.decode(properties.getProperty("textColor", "0xFF55FF55"));
            try {
                displayMode = DisplayMode.valueOf(
                        properties.getProperty("displayMode", "NUMERICAL"));
            } catch (IllegalArgumentException ignored) {
                displayMode = DisplayMode.NUMERICAL;
            }
        } catch (IOException | NumberFormatException ignored) {
            // Keep safe defaults if the config file cannot be read.
        }
    }

    public static void save() {
        Properties properties = new Properties();
        properties.setProperty("enabled", Boolean.toString(enabled));
        properties.setProperty("useDurabilityColors", Boolean.toString(useDurabilityColors));
        properties.setProperty("textColor", String.format("0x%08X", textColor));
        properties.setProperty("displayMode", displayMode.name());

        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream output = Files.newOutputStream(FILE)) {
                properties.store(output, "ArmourHud+ settings");
            }
        } catch (IOException exception) {
            exception.printStackTrace();
        }
    }
}
