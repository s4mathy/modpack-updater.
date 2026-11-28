package net.fabricmc.loader.api;
/** Stub solo para compilar; en el juego se usa el de Fabric Loader. */
public interface FabricLoader {
    static FabricLoader getInstance() { throw new UnsupportedOperationException(); }
    java.nio.file.Path getGameDir();
}
