package core;

/** Recibe las lineas que el usuario escribe mientras la consola esta en modo captura (Wr, Ap). */
public interface LineCapture {
    /** Devuelve true si se debe seguir capturando, false para terminar el modo captura. */
    boolean onLine(String line);
}
