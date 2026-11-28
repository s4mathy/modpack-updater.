package dev.s4mathy.updater;

import java.awt.GraphicsEnvironment;
import java.nio.file.Path;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import javax.swing.JOptionPane;

/** Proceso aparte: espera a que Minecraft se cierre y cambia los archivos. */
public final class Helper {
    public static void main(String[] args) throws Exception {
        var game = ProcessHandle.of(Long.parseLong(args[0]));
        if (game.isPresent()) game.get().onExit().get(Duration.ofMinutes(2).toSeconds(), TimeUnit.SECONDS);
        Sync sync = new Sync(Path.of(args[1]), "", "", "");
        String message = "Modpack actualizado. Vuelve a abrir Minecraft.";
        try {
            Sync.Plan plan = sync.load();
            for (int attempt = 1; ; attempt++) {
                try {
                    sync.apply(plan);
                    break;
                } catch (Exception e) {
                    if (attempt == 10) throw e;
                    Thread.sleep(1000);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            message = "No se pudo actualizar el modpack. Revisa modpack-updater/helper.log";
        }
        System.out.println(message);
        if (!GraphicsEnvironment.isHeadless()) JOptionPane.showMessageDialog(null, message);
    }
}
