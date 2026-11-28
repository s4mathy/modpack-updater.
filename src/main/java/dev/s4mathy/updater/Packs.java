package dev.s4mathy.updater;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

/** Deja activados en options.txt los resource packs del modpack. */
final class Packs {
    // Version de datos de 1.21.1, para cuando options.txt todavia no existe.
    private static final String NEW_FILE_VERSION = "version:3955";

    /** Guarda la lista del modpack, para poder aplicarla tambien sin internet. */
    static void remember(Path game, Collection<String> names) throws IOException {
        Files.createDirectories(game.resolve("modpack-updater"));
        Files.write(game.resolve("modpack-updater/resourcepacks.txt"), names);
    }

    static void enforce(Path game) throws IOException {
        Path list = game.resolve("modpack-updater/resourcepacks.txt");
        if (!Files.exists(list)) return;
        List<String> ids = Files.readAllLines(list).stream()
                .filter(n -> !n.isBlank() && Files.exists(game.resolve("resourcepacks").resolve(n)))
                .map(n -> "file/" + n)
                .toList();
        if (ids.isEmpty()) return;
        Path options = game.resolve("options.txt");
        List<String> lines = Files.exists(options)
                ? new ArrayList<>(Files.readAllLines(options))
                : new ArrayList<>(List.of(NEW_FILE_VERSION));
        add(lines, "resourcePacks", List.of("vanilla", "fabric"), ids);
        // Sin esto Minecraft desactiva los packs hechos para otra version.
        // Si el pack es compatible, el propio juego lo quita de esta lista.
        add(lines, "incompatibleResourcePacks", List.of(), ids);
        Files.write(options, lines);
    }

    /** Pone los ids al final de la lista (maxima prioridad) conservando los demas. */
    private static void add(List<String> lines, String key, List<String> defaults, List<String> ids) {
        int index = -1;
        for (int i = 0; i < lines.size(); i++) if (lines.get(i).startsWith(key + ":")) index = i;
        List<String> values = new ArrayList<>(defaults);
        if (index >= 0) {
            Object parsed = Json.parse(lines.get(index).substring(key.length() + 1));
            values = new ArrayList<>(((List<?>) parsed).stream().map(String::valueOf).toList());
        }
        values.removeAll(ids);
        values.addAll(ids);
        String line = key + ":" + values.stream()
                .map(v -> "\"" + v.replace("\\", "\\\\").replace("\"", "\\\"") + "\"")
                .collect(Collectors.joining(",", "[", "]"));
        if (index >= 0) lines.set(index, line);
        else lines.add(line);
    }
}
