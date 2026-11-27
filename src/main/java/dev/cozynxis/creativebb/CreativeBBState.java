package dev.cozynxis.creativebb;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.ResourceLocation;
import java.nio.file.*;
import java.util.*;

final class CreativeBBState {
    static final Set<ResourceLocation> FAVORITES = new LinkedHashSet<>();
    static final LinkedHashSet<ResourceLocation> RECENTS = new LinkedHashSet<>();
    static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("creativebb-favorites.txt");
    static void load() {
        FAVORITES.clear();
        try {
            if (Files.exists(FILE)) for (String line : Files.readAllLines(FILE)) {
                ResourceLocation id = ResourceLocation.tryParse(line.trim());
                if (id != null) FAVORITES.add(id);
            }
        } catch (Exception ignored) { }
    }
    static void toggle(ResourceLocation id) {
        if (!FAVORITES.remove(id)) FAVORITES.add(id);
        try {
            Files.createDirectories(FILE.getParent());
            List<String> lines = new ArrayList<>();
            for (ResourceLocation favorite : FAVORITES) lines.add(favorite.toString());
            Files.write(FILE, lines);
        } catch (Exception ignored) { }
    }
    static void record(ResourceLocation id) {
        RECENTS.remove(id);
        RECENTS.add(id);
        if (RECENTS.size() > 72) RECENTS.remove(RECENTS.iterator().next());
    }
}
