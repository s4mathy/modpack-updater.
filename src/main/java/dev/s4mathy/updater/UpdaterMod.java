package dev.s4mathy.updater;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

/** Se ejecuta antes de que arranque Minecraft. */
public final class UpdaterMod implements PreLaunchEntrypoint {
    @Override
    public void onPreLaunch() {
        Path game = FabricLoader.getInstance().getGameDir().toAbsolutePath();
        boolean restart = false;
        try {
            restart = update(game);
        } catch (Exception e) {
            // Sin internet o con error no se cambian archivos y el juego abre normal.
            log("No se pudo actualizar: " + e);
        }
        try {
            Packs.enforce(game);
        } catch (Exception e) {
            log("No se pudieron activar los resource packs: " + e);
        }
        if (restart) System.exit(0);
    }

    /** Devuelve true si el juego debe cerrarse para terminar de actualizar. */
    private static boolean update(Path game) throws Exception {
        Path self = Path.of(UpdaterMod.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        Sync sync = new Sync(game, self.getFileName().toString(),
                "https://api.github.com/repos/s4mathy/modpack-updater.",
                "https://raw.githubusercontent.com/s4mathy/modpack-updater.");
        Sync.Plan plan = sync.prepare();
        Packs.remember(game, sync.resourcePacks);
        if (plan.isEmpty()) {
            log("Modpack al dia.");
            return false;
        }
        if (!plan.touchesMods()) {
            // Resource packs y shaders aun no estan en uso: se aplican ya.
            sync.apply(plan);
            log("Resource packs / shaders actualizados.");
            return false;
        }
        // Fuera de Windows (Android, Linux, macOS) se pueden mover aunque esten abiertos.
        // En celulares ademas no se puede dejar un proceso aparte, asi que se aplica ya.
        if (!System.getProperty("os.name").toLowerCase(Locale.ROOT).startsWith("windows")) {
            sync.apply(plan);
            log("Mods actualizados. Vuelve a abrir Minecraft.");
            return true;
        } else {
            // En Windows estan bloqueados: otro proceso los cambia cuando el juego se cierre.
            sync.save(plan);
            Path helper = game.resolve("modpack-updater/helper.jar");
            Files.copy(self, helper, StandardCopyOption.REPLACE_EXISTING);
            String java = ProcessHandle.current().info().command().orElse("java");
            new ProcessBuilder(java, "-cp", helper.toString(), Helper.class.getName(),
                    Long.toString(ProcessHandle.current().pid()), game.toString())
                    .redirectOutput(game.resolve("modpack-updater/helper.log").toFile())
                    .redirectErrorStream(true)
                    .start();
            log("Hay cambios en los mods. Cerrando para aplicarlos.");
            return true;
        }
    }

    private static void log(String message) {
        System.out.println("[ModpackUpdater] " + message);
    }
}
