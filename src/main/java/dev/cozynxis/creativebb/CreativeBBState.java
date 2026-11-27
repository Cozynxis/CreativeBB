package dev.cozynxis.creativebb;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;
import java.nio.file.*;
import java.util.*;

final class CreativeBBState {
    static final Set<Identifier> FAVORITES = new LinkedHashSet<>();
    static final LinkedHashSet<Identifier> RECENTS = new LinkedHashSet<>();
    static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("creativebb-favorites.txt");
    static void load() {
        FAVORITES.clear();
        try {
            if (Files.exists(FILE)) for (String line : Files.readAllLines(FILE)) {
                Identifier id = Identifier.tryParse(line.trim());
                if (id != null) FAVORITES.add(id);
            }
        } catch (Exception ignored) { }
    }
    static void toggle(Identifier id) {
        if (!FAVORITES.remove(id)) FAVORITES.add(id);
        try {
            Files.createDirectories(FILE.getParent());
            List<String> lines = new ArrayList<>();
            for (Identifier favorite : FAVORITES) lines.add(favorite.toString());
            Files.write(FILE, lines);
        } catch (Exception ignored) { }
    }
    static void record(Identifier id) {
        RECENTS.remove(id);
        RECENTS.add(id);
        if (RECENTS.size() > 72) RECENTS.remove(RECENTS.iterator().next());
    }
}
