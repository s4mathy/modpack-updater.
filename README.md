# Modpack Updater (Fabric 1.21.1)

Mod que mantiene tu instancia igual al modpack publicado en este repositorio.

## Qué hace
Cada vez que abres el juego, antes de que cargue Minecraft:

1. **Revisa GitHub:** las carpetas de `modpack/` y las releases `mods`, `resourcepacks` y `shaderpacks`.
2. **Compara** esos archivos con los que tienes, por su contenido y no solo por el nombre.
3. **Descarga solo lo que falta o cambió** y comprueba que cada descarga llegó completa.
4. **Retira lo que no está en el modpack** (incluido lo que hayas agregado tú) y lo guarda en `eliminados/`, por fecha. No lo borra.
5. **Aplica los cambios:**
   - Solo resource packs o shaders: se aplican al momento y el juego sigue abriendo.
   - Mods en Windows: el juego se cierra, se cambian los archivos y sale un aviso.
   - Mods en Android, Linux o macOS: se cambian y el juego se cierra, sin aviso.
6. **Activa siempre los resource packs del modpack**, aunque los hayas desactivado (con prioridad sobre los demás, en orden alfabético).
7. Si no hay cambios, el juego abre normal.

## Qué no toca
- Tus mundos, la configuración de mods y los ajustes de shaders (`.txt`). En `options.txt` solo cambia las listas de resource packs.
- El propio actualizador.
- Nada, si no puede leer la lista o completar las descargas, o si el modpack no tiene ningún mod.

## Limitaciones
- No es un anticheat.
- No tiene barra de progreso: con archivos grandes puede parecer congelado.
- Si falta una dependencia o hay mods incompatibles, Fabric no arranca y el actualizador no llega a ejecutarse. Hay que quitar a mano el mod que da error y corregir el modpack.
- El actualizador no se actualiza a sí mismo: su `.jar` se reemplaza a mano.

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
2. Poner `modpack-updater-1.3.0.jar` en la carpeta `mods`.
3. Abrir el juego. Si hay cambios en mods, se cierra solo y avisa; se vuelve a abrir.

**Atención:** los mods, resource packs y shaders que no estén en el modpack se mueven a la carpeta `eliminados`.

En Android no sale aviso: si el juego se cierra solo despues de descargar, vuelve a abrirlo.

## Créditos
"Impossible Difficulty Resourcepack v1.1" por McMakistein (https://www.youtube.com/user/McMakistein), sin modificaciones, bajo CC BY-NC-ND 4.0. Ver `creditos/impossible-dragon/`.
