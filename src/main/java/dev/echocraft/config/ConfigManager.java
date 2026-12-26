package dev.echocraft.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private ConfigManager() {}

    /** Never throws: a missing or broken file yields defaults. A broken file is kept as .bak. */
    public static EchoConfig load(Path file) {
        try {
            if (Files.exists(file)) {
                try {
                    EchoConfig c = GSON.fromJson(Files.readString(file), EchoConfig.class);
                    if (c != null) return c.sanitize();
                } catch (JsonParseException e) {
                    Files.move(file, file.resolveSibling(file.getFileName() + ".bak"),
                            StandardCopyOption.REPLACE_EXISTING);
                }
            }
        } catch (IOException e) {
            return new EchoConfig().sanitize();
        }
        EchoConfig defaults = new EchoConfig().sanitize();
        save(file, defaults);
        return defaults;
    }

    public static boolean save(Path file, EchoConfig config) {
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Files.writeString(file, GSON.toJson(config));
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
