package de.z4.cosmetics;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Speichert, welche Cosmetics an sind (config/z4cosmetics.properties). */
public final class Config {
    public static boolean wings = true;
    public static boolean cape = true;
    public static boolean shield = true;

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("z4cosmetics.properties");

    public static void load() {
        if (!Files.exists(FILE)) return;
        try (Reader reader = Files.newBufferedReader(FILE)) {
            Properties p = new Properties();
            p.load(reader);
            wings = Boolean.parseBoolean(p.getProperty("wings", "true"));
            cape = Boolean.parseBoolean(p.getProperty("cape", "true"));
            shield = Boolean.parseBoolean(p.getProperty("shield", "true"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("wings", Boolean.toString(wings));
        p.setProperty("cape", Boolean.toString(cape));
        p.setProperty("shield", Boolean.toString(shield));
        try (Writer writer = Files.newBufferedWriter(FILE)) {
            p.store(writer, "Z4 Cosmetics");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
