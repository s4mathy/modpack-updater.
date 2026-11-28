# Modpack Updater (Fabric 1.21.1)

## Para el dueño
1. Deja este repositorio en **Public** (si no, el mod no puede descargar).
2. Sube tus archivos con **Add file → Upload files** dentro de:
   - `modpack/mods` (`.jar`)
   - `modpack/resourcepacks` (`.zip`)
   - `modpack/shaderpacks` (`.zip`)
3. Para quitar algo, bórralo del repositorio. Para actualizarlo, borra el viejo y sube el nuevo.

La web de GitHub acepta archivos de hasta 25 MB. Sube solo mods cuya licencia permita redistribuirlos.

## Para los amigos (una sola vez)
1. Crear una instancia **nueva** de Minecraft 1.21.1 con Fabric.
2. Poner `modpack-updater-1.0.0.jar` en la carpeta `mods`.
3. Abrir el juego. Si hay cambios en mods, se cierra solo y avisa; se vuelve a abrir.

**Atención:** los mods, resource packs y shaders que no estén en el modpack se mueven a la carpeta `eliminados`.
