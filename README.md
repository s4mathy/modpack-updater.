# Modpack Updater (Fabric 1.21.1)

Mod que mantiene tu instancia igual al modpack publicado en este repositorio.

## Qué hace
- Revisa GitHub cada vez que abres el juego.
- Descarga solo los mods, resource packs y shaders nuevos o cambiados, incluidos los archivos grandes de Releases.
- Mueve a la carpeta `eliminados` lo que no esté en el modpack.
- Si cambian los mods, cierra el juego para aplicarlos; solo hay que volver a abrirlo.
- Sin internet o si algo falla al revisar o descargar, deja el modpack como estaba.

## Para el dueño
1. Deja este repositorio en **Public** (si no, el mod no puede descargar).
2. Sube tus archivos con **Add file → Upload files** dentro de:
   - `modpack/mods` (`.jar`)
   - `modpack/resourcepacks` (`.zip`)
   - `modpack/shaderpacks` (`.zip`)
3. Para quitar algo, bórralo del repositorio. Para actualizarlo, borra el viejo y sube el nuevo.

La web de GitHub acepta archivos de hasta 25 MB en las carpetas.

### Archivos grandes
Crea una release con la etiqueta `mods` (o `resourcepacks` / `shaderpacks`) y adjunta ahí los archivos (menos de 2 GB cada uno). No la marques como borrador. No subas el mismo archivo también a la carpeta.

Sube solo mods cuya licencia permita redistribuirlos.

## Para los amigos (una sola vez)
1. Crear una instancia **nueva** de Minecraft 1.21.1 con Fabric.
2. Poner `modpack-updater-1.2.0.jar` en la carpeta `mods`.
3. Abrir el juego. Si hay cambios en mods, se cierra solo y avisa; se vuelve a abrir.

**Atención:** los mods, resource packs y shaders que no estén en el modpack se mueven a la carpeta `eliminados`.

En Android no sale aviso: si el juego se cierra solo despues de descargar, vuelve a abrirlo.
