package com.suiseika.solenoid;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.DoubleSupplier;
import java.util.function.IntSupplier;

/**
 * Solenoid Mod Configuration.
 * Reads and creates {@code config/solenoid-common.toml} with zero external config dependencies.
 */
public final class Config {
    private Config() {}

    public static final class IntValue implements IntSupplier {
        private final String section;
        private final String key;
        private final String comment;
        private final int defaultValue;
        private final int min;
        private final int max;
        private volatile int value;

        private IntValue(String section, String key, String comment, int defaultValue, int min, int max) {
            this.section = section;
            this.key = key;
            this.comment = comment;
            this.defaultValue = defaultValue;
            this.min = min;
            this.max = max;
            this.value = defaultValue;
        }

        public int get() {
            return value;
        }

        @Override
        public int getAsInt() {
            return value;
        }

        private void setClamped(int v) {
            this.value = Math.max(min, Math.min(max, v));
        }
    }

    public static final class DoubleValue implements DoubleSupplier {
        private final String section;
        private final String key;
        private final String comment;
        private final double defaultValue;
        private final double min;
        private final double max;
        private volatile double value;

        private DoubleValue(String section, String key, String comment, double defaultValue, double min, double max) {
            this.section = section;
            this.key = key;
            this.comment = comment;
            this.defaultValue = defaultValue;
            this.min = min;
            this.max = max;
            this.value = defaultValue;
        }

        public double get() {
            return value;
        }

        @Override
        public double getAsDouble() {
            return value;
        }

        private void setClamped(double v) {
            this.value = Math.max(min, Math.min(max, v));
        }
    }

    // ==========================================
    // Vacuum Tube Configuration
    // ==========================================
    public static final IntValue TUBE_EXTRACT_AMOUNT = new IntValue(
            "vacuum_tubes", "extractAmount",
            "Amount of items extracted per operation from connected containers.", 1, 1, 64);
    public static final IntValue TUBE_EXTRACT_INTERVAL_TICKS = new IntValue(
            "vacuum_tubes", "extractIntervalTicks",
            "Time in ticks between extractions (20 ticks = 1 second, 4 ticks = 5 transfers/sec).", 4, 1, 200);
    public static final DoubleValue TUBE_UNPOWERED_SPEED = new DoubleValue(
            "vacuum_tubes", "unpoweredSpeed",
            "Transit speed of items through unpowered vacuum tubes (progress per tick, 0.125 = 8 ticks/block).", 0.125, 0.01, 1.0);
    public static final DoubleValue TUBE_POWERED_SPEED = new DoubleValue(
            "vacuum_tubes", "poweredSpeed",
            "Transit speed of items through EMF-powered vacuum tubes (progress per tick, 0.25 = 4 ticks/block).", 0.25, 0.01, 1.0);
    public static final IntValue TUBE_ENERGY_PER_EXTRACT = new IntValue(
            "vacuum_tubes", "energyPerExtract",
            "EMF energy consumed per extraction (if available).", 1, 0, 1000);
    public static final IntValue TUBE_ENERGY_PER_TRANSIT = new IntValue(
            "vacuum_tubes", "energyPerTransit",
            "EMF energy consumed per tick per moving item to maintain high speed.", 1, 0, 1000);

    // ==========================================
    // Magnetic Crane Configuration
    // ==========================================
    public static final IntValue CRANE_RADIUS = new IntValue(
            "magnetic_crane", "radius",
            "Block radius within which the Magnetic Crane pulls ground items.", 6, 1, 32);
    public static final IntValue CRANE_INTERVAL_TICKS = new IntValue(
            "magnetic_crane", "intervalTicks",
            "Interval in ticks between crane collection scans.", 4, 1, 100);
    public static final IntValue CRANE_ENERGY_PER_PULL = new IntValue(
            "magnetic_crane", "energyPerPull",
            "EMF energy consumed per vacuum operation.", 2, 0, 1000);

    // ==========================================
    // Mob Magnet Configuration
    // ==========================================
    public static final IntValue MOB_MAGNET_RADIUS = new IntValue(
            "mob_magnet", "radius",
            "Block radius within which the Mob Magnet attracts entities.", 8, 1, 32);
    public static final DoubleValue MOB_MAGNET_STRENGTH = new DoubleValue(
            "mob_magnet", "strength",
            "Pull force multiplier applied to entities.", 0.08, 0.01, 1.0);
    public static final IntValue MOB_MAGNET_ENERGY_USAGE = new IntValue(
            "mob_magnet", "energyUsage",
            "EMF consumed per tick while the Mob Magnet is active.", 16, 0, 1000);

    private static final IntValue[] INT_VALUES = {
            TUBE_EXTRACT_AMOUNT, TUBE_EXTRACT_INTERVAL_TICKS, TUBE_ENERGY_PER_EXTRACT, TUBE_ENERGY_PER_TRANSIT,
            CRANE_RADIUS, CRANE_INTERVAL_TICKS, CRANE_ENERGY_PER_PULL,
            MOB_MAGNET_RADIUS, MOB_MAGNET_ENERGY_USAGE
    };

    private static final DoubleValue[] DOUBLE_VALUES = {
            TUBE_UNPOWERED_SPEED, TUBE_POWERED_SPEED, MOB_MAGNET_STRENGTH
    };

    public static void load() {
        Path configPath = FabricLoader.getInstance().getConfigDir().resolve("solenoid-common.toml");
        if (Files.exists(configPath)) {
            parse(configPath);
        } else {
            writeDefault(configPath);
        }
    }

    private static void parse(Path path) {
        try {
            Map<String, String> parsed = new LinkedHashMap<>();
            String currentSection = "";
            for (String rawLine : Files.readAllLines(path, StandardCharsets.UTF_8)) {
                String line = rawLine.trim();
                int hashIdx = line.indexOf('#');
                if (hashIdx >= 0) {
                    line = line.substring(0, hashIdx).trim();
                }
                if (line.isEmpty()) continue;

                if (line.startsWith("[") && line.endsWith("]")) {
                    currentSection = line.substring(1, line.length() - 1).trim();
                    continue;
                }
                int eq = line.indexOf('=');
                if (eq > 0) {
                    String key = line.substring(0, eq).trim();
                    String val = line.substring(eq + 1).trim();
                    parsed.put(currentSection + "." + key, val);
                }
            }

            for (IntValue iv : INT_VALUES) {
                String raw = parsed.get(iv.section + "." + iv.key);
                if (raw != null) {
                    try {
                        iv.setClamped(Integer.parseInt(raw));
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
            for (DoubleValue dv : DOUBLE_VALUES) {
                String raw = parsed.get(dv.section + "." + dv.key);
                if (raw != null) {
                    try {
                        dv.setClamped(Double.parseDouble(raw));
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        } catch (IOException e) {
            Solenoid.LOGGER.warn("Failed to read solenoid-common.toml, using defaults", e);
        }
    }

    private static void writeDefault(Path path) {
        StringBuilder sb = new StringBuilder();
        writeSection(sb, "vacuum_tubes",
                TUBE_EXTRACT_AMOUNT, TUBE_EXTRACT_INTERVAL_TICKS,
                TUBE_UNPOWERED_SPEED, TUBE_POWERED_SPEED,
                TUBE_ENERGY_PER_EXTRACT, TUBE_ENERGY_PER_TRANSIT);
        writeSection(sb, "magnetic_crane",
                CRANE_RADIUS, CRANE_INTERVAL_TICKS, CRANE_ENERGY_PER_PULL);
        writeSection(sb, "mob_magnet",
                MOB_MAGNET_RADIUS, MOB_MAGNET_STRENGTH, MOB_MAGNET_ENERGY_USAGE);
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, sb.toString(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            Solenoid.LOGGER.warn("Failed to write default solenoid-common.toml", e);
        }
    }

    private static void writeSection(StringBuilder sb, String section, Object... entries) {
        if (!sb.isEmpty()) sb.append('\n');
        sb.append('[').append(section).append("]\n");
        for (Object entry : entries) {
            if (entry instanceof IntValue iv) {
                sb.append("# ").append(iv.comment).append(" Range: ").append(iv.min).append(" ~ ").append(iv.max).append('\n');
                sb.append(iv.key).append(" = ").append(iv.defaultValue).append('\n');
            } else if (entry instanceof DoubleValue dv) {
                sb.append("# ").append(dv.comment).append(" Range: ").append(dv.min).append(" ~ ").append(dv.max).append('\n');
                sb.append(dv.key).append(" = ").append(dv.defaultValue).append('\n');
            }
        }
    }
}
