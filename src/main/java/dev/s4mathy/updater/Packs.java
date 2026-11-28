package dev.s4mathy.updater;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;
import java.util.zip.ZipFile;

/** Deja activados en options.txt los resource packs del modpack. */
final class Packs {
    // Version de datos de 1.21.1, para cuando options.txt todavia no existe.
    private static final String NEW_FILE_VERSION = "version:3955";
    private static final int PACK_FORMAT = 34; // Formato de resource packs de 1.21.1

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
        update(lines, "resourcePacks", List.of("vanilla", "fabric"), ids, ids);
        // Solo los packs hechos para otra version van en esta lista. Si se pone uno compatible,
        // Minecraft lo saca de ella pero no lo activa.
        List<String> incompatible = ids.stream()
                .filter(id -> !compatible(game.resolve("resourcepacks").resolve(id.substring("file/".length()))))
                .toList();
        update(lines, "incompatibleResourcePacks", List.of(), ids, incompatible);
        Files.write(options, lines);
    }

    /** Lee pack.mcmeta y dice si el pack admite el formato de 1.21.1. */
    private static boolean compatible(Path pack) {
        try (ZipFile zip = new ZipFile(pack.toFile())) {
            var entry = zip.getEntry("pack.mcmeta");
            String text = new String(zip.getInputStream(entry).readAllBytes(), StandardCharsets.UTF_8);
            if (text.startsWith("\uFEFF")) text = text.substring(1);
            Map<?, ?> info = (Map<?, ?>) ((Map<?, ?>) Json.parse(text)).get("pack");
            Object range = info.get("supported_formats");
            if (range instanceof List<?> list) return within(list.get(0), list.get(1));
            if (range instanceof Map<?, ?> map) return within(map.get("min_inclusive"), map.get("max_inclusive"));
            Object single = range != null ? range : info.get("pack_format");
            return within(single, single);
        } catch (Exception e) {
            return true; // Si no se puede leer, se deja que Minecraft decida.
        }
    }

    private static boolean within(Object min, Object max) {
        return Integer.parseInt(min.toString()) <= PACK_FORMAT && PACK_FORMAT <= Integer.parseInt(max.toString());
    }

    /** Quita "managed" de la lista y agrega "ids" al final (maxima prioridad). */
    private static void update(List<String> lines, String key, List<String> defaults,
            List<String> managed, List<String> ids) {
        int index = -1;
        for (int i = 0; i < lines.size(); i++) if (lines.get(i).startsWith(key + ":")) index = i;
        List<String> values = new ArrayList<>(defaults);
        if (index >= 0) {
            Object parsed = Json.parse(lines.get(index).substring(key.length() + 1));
            values = new ArrayList<>(((List<?>) parsed).stream().map(String::valueOf).toList());
        }
        values.removeAll(managed);
        values.addAll(ids);
        String line = key + ":" + values.stream()
                .map(v -> "\"" + v.replace("\\", "\\\\").replace("\"", "\\\"") + "\"")
                .collect(Collectors.joining(",", "[", "]"));
        if (index >= 0) lines.set(index, line);
        else lines.add(line);
    }
}
