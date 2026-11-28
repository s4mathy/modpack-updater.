package dev.s4mathy.updater;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/** Compara las carpetas del juego con modpack/ en GitHub. */
final class Sync {
    static final List<String> FOLDERS = List.of("mods", "resourcepacks", "shaderpacks");

    /** Rutas relativas a la carpeta del juego: las que salen y las que entran. */
    record Plan(List<String> out, List<String> in) {
        boolean isEmpty() { return out.isEmpty() && in.isEmpty(); }
        boolean touchesMods() {
            return Stream.concat(out.stream(), in.stream()).anyMatch(p -> p.startsWith("mods/"));
        }
    }

    private final Path game, work, staging;
    private final String selfName, api, raw;
    private HttpClient http;

    Sync(Path game, String selfName, String api, String raw) {
        this.game = game;
        this.work = game.resolve("modpack-updater");
        this.staging = work.resolve("descargas");
        this.selfName = selfName;
        this.api = api;
        this.raw = raw;
    }

    /** Lee la lista de GitHub y descarga (sin instalar) lo que falte o haya cambiado. */
    Plan prepare() throws Exception {
        http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10))
                .followRedirects(HttpClient.Redirect.NORMAL).build();
        String commit = text(api + "/commits/main", "application/vnd.github.sha").trim();
        if (!commit.matches("[0-9a-f]{40}")) throw new IOException("Respuesta inesperada de GitHub");
        Map<String, String> wanted = parseTree(text(api + "/git/trees/" + commit + "?recursive=1",
                "application/vnd.github+json"));
        // Protege contra borrar todo si la lista esta vacia por error.
        if (wanted.keySet().stream().noneMatch(p -> p.startsWith("mods/")))
            throw new IOException("El repositorio no tiene mods en modpack/mods; no se toca nada");

        List<String> out = new ArrayList<>(), in = new ArrayList<>();
        for (String folder : FOLDERS) {
            Path dir = game.resolve(folder);
            if (!Files.isDirectory(dir)) continue;
            try (Stream<Path> files = Files.list(dir)) {
                for (Path file : files.toList()) {
                    String name = file.getFileName().toString();
                    if (managed(folder, file, name) && !wanted.containsKey(folder + "/" + name))
                        out.add(folder + "/" + name);
                }
            }
        }
        deleteTree(staging);
        for (var entry : wanted.entrySet()) {
            String path = entry.getKey(), sha = entry.getValue();
            Path installed = game.resolve(path);
            if (Files.isRegularFile(installed) && blobSha(installed).equals(sha)) continue;
            Path target = staging.resolve(path);
            Files.createDirectories(target.getParent());
            download(commit, path, target);
            if (!blobSha(target).equals(sha)) throw new IOException("Descarga danada: " + path);
            if (Files.exists(installed)) out.add(path);
            in.add(path);
        }
        return new Plan(out, in);
    }

    /** Que cosas de cada carpeta controla el actualizador. */
    private boolean managed(String folder, Path file, String name) {
        if (name.startsWith(".") || name.equals(selfName) || name.startsWith("modpack-updater")) return false;
        String lower = name.toLowerCase(Locale.ROOT);
        return switch (folder) {
            case "mods" -> Files.isRegularFile(file) && lower.endsWith(".jar");
            case "resourcepacks" -> lower.endsWith(".zip") || Files.exists(file.resolve("pack.mcmeta"));
            // Los .txt de shaderpacks son ajustes del jugador y se conservan.
            default -> lower.endsWith(".zip") || Files.isDirectory(file);
        };
    }

    /** Devuelve ruta -> sha de los archivos dentro de modpack/{mods,resourcepacks,shaderpacks}. */
    static Map<String, String> parseTree(String json) throws IOException {
        if (Pattern.compile("\"truncated\"\\s*:\\s*true").matcher(json).find())
            throw new IOException("La lista de GitHub llego incompleta");
        Map<String, String> result = new TreeMap<>();
        Matcher objects = Pattern.compile("\\{\\s*\"path\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"([^{}]*?\"sha\"\\s*:\\s*\"([0-9a-f]{40})\")")
                .matcher(json);
        while (objects.find()) {
            if (!objects.group(2).matches("(?s).*\"type\"\\s*:\\s*\"blob\".*")) continue;
            String[] parts = objects.group(1).split("/");
            if (parts.length != 3 || !parts[0].equals("modpack") || !FOLDERS.contains(parts[1])) continue;
            String name = parts[2];
            if (name.startsWith(".") || name.contains("\\") || name.contains(":")
                    || name.startsWith("modpack-updater")) continue;
            String lower = name.toLowerCase(Locale.ROOT);
            if (!lower.endsWith(parts[1].equals("mods") ? ".jar" : ".zip")) continue;
            result.put(parts[1] + "/" + name, objects.group(3));
        }
        return result;
    }

    /** Mueve lo sobrante a eliminados/ e instala lo descargado. Se puede repetir si falla. */
    void apply(Plan plan) throws IOException {
        Path removed = game.resolve("eliminados")
                .resolve(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS")));
        for (String path : plan.out()) {
            Path source = game.resolve(path);
            // Si ya se instalo la version nueva en un intento anterior, no se retira.
            if (!Files.exists(source) || (plan.in().contains(path) && !Files.exists(staging.resolve(path))))
                continue;
            Path target = removed.resolve(path);
            Files.createDirectories(target.getParent());
            Files.move(source, target);
        }
        for (String path : plan.in()) {
            Path source = staging.resolve(path);
            if (!Files.exists(source)) continue;
            Path target = game.resolve(path);
            Files.createDirectories(target.getParent());
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    void save(Plan plan) throws IOException {
        List<String> lines = new ArrayList<>();
        plan.out().forEach(p -> lines.add("-" + p));
        plan.in().forEach(p -> lines.add("+" + p));
        Files.createDirectories(work);
        Files.write(work.resolve("plan.txt"), lines);
    }

    Plan load() throws IOException {
        List<String> lines = Files.readAllLines(work.resolve("plan.txt"));
        return new Plan(
                lines.stream().filter(l -> l.startsWith("-")).map(l -> l.substring(1)).toList(),
                lines.stream().filter(l -> l.startsWith("+")).map(l -> l.substring(1)).toList());
    }

    private HttpRequest request(String url, String accept) {
        return HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofMinutes(5))
                .header("User-Agent", "modpack-updater").header("Accept", accept).build();
    }

    private String text(String url, String accept) throws Exception {
        var response = http.send(request(url, accept), HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) throw new IOException("GitHub respondio " + response.statusCode());
        return response.body();
    }

    private void download(String commit, String path, Path target) throws Exception {
        String[] parts = path.split("/");
        String name = URLEncoder.encode(parts[1], StandardCharsets.UTF_8).replace("+", "%20");
        System.out.println("[ModpackUpdater] Descargando " + path);
        var response = http.send(request(raw + "/" + commit + "/modpack/" + parts[0] + "/" + name, "*/*"),
                HttpResponse.BodyHandlers.ofFile(target));
        if (response.statusCode() != 200) throw new IOException("No se pudo descargar " + path);
    }

    /** El mismo identificador que usa Git para cada archivo. */
    static String blobSha(Path file) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-1");
        digest.update(("blob " + Files.size(file) + "\0").getBytes(StandardCharsets.UTF_8));
        try (InputStream in = Files.newInputStream(file)) {
            byte[] buffer = new byte[65536];
            for (int read; (read = in.read(buffer)) > 0; ) digest.update(buffer, 0, read);
        }
        return HexFormat.of().formatHex(digest.digest());
    }

    private static void deleteTree(Path root) throws IOException {
        if (!Files.exists(root)) return;
        try (Stream<Path> paths = Files.walk(root)) {
            for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) Files.delete(path);
        }
    }
}
