package oas.dreyka.customclearlag.clean;

import com.mojang.serialization.DataResult;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import oas.dreyka.customclearlag.ClearLag;

/**
 * What a world remembers between two starts: the time already counted and whether the clean-ups are stopped.
 *
 * <p>Same file and same names as the published versions. It is read and written here rather than through the game's
 * saved data, whose API changes with almost every Minecraft version while this format does not.
 */
record WorldState(int elapsedTicks, boolean stopped) {
    private static final WorldState NEW = new WorldState(0, false);

    static WorldState load(MinecraftServer server) {
        Path file = file(server);
        if (!Files.exists(file)) {
            return NEW;
        }
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(new GZIPInputStream(Files.newInputStream(file))))) {
            if (NbtIo.read(in).get("data") instanceof CompoundTag data) {
                return new WorldState(number(data.get("time")), number(data.get("stop")) != 0);
            }
        } catch (IOException | RuntimeException e) {
            ClearLag.LOGGER.warn("Cannot read {}, the countdown starts again", file, e);
        }
        return NEW;
    }

    void save(MinecraftServer server) {
        CompoundTag data = new CompoundTag();
        data.putDouble("time", elapsedTicks);
        data.putBoolean("stop", stopped);
        CompoundTag root = new CompoundTag();
        root.put("data", data);
        Path file = file(server);
        try {
            Files.createDirectories(file.getParent());
            try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(new GZIPOutputStream(Files.newOutputStream(file))))) {
                NbtIo.write(root, out);
            }
        } catch (IOException e) {
            ClearLag.LOGGER.error("Cannot write {}", file, e);
        }
    }

    private static Path file(MinecraftServer server) {
        return server.getWorldPath(LevelResource.ROOT).resolve("data").resolve("custom_clear_lag_mapvars.dat");
    }

    private static int number(Tag tag) {
        if (tag == null) {
            return 0;
        }
        DataResult<Number> value = NbtOps.INSTANCE.getNumberValue(tag);
        return value.result().map(Number::intValue).orElse(0);
    }
}
