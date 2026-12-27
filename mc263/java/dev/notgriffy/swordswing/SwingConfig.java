package dev.notgriffy.swordswing;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Settings stored as JSON. */
public final class SwingConfig {
    public static final int MIN_SPEED = 10;
    public static final int MAX_SPEED = 300;
    public static final int DEFAULT_SPEED = 100;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public boolean enabled = true;
    public int speed = DEFAULT_SPEED;

    public void setSpeed(int value) {
        speed = Math.max(MIN_SPEED, Math.min(MAX_SPEED, value));
    }

    public void reset() {
        enabled = true;
        speed = DEFAULT_SPEED;
    }

    /** Returns defaults if the file is missing or unreadable. */
    public static SwingConfig load(Path file) {
        if (Files.isRegularFile(file)) {
            try {
                SwingConfig config = GSON.fromJson(Files.readString(file), SwingConfig.class);
                if (config != null) {
                    config.setSpeed(config.speed);
                    return config;
                }
            } catch (IOException | RuntimeException e) {
                System.err.println("[NotGriffy Sword Swing] Could not read config, using defaults: " + e);
            }
        }
        return new SwingConfig();
    }

    public void save(Path file) {
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Path temp = file.resolveSibling(file.getFileName() + ".tmp");
            Files.writeString(temp, GSON.toJson(this));
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            System.err.println("[NotGriffy Sword Swing] Could not save config: " + e);
        }
    }
}
