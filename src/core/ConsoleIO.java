package core;

/** Contrato entre los comandos y la interfaz. La GUI y el modo texto lo implementan. */
public interface ConsoleIO {
    void println(String text);
    void clear();
    void setPrompt(String prompt);

    /**
     * Entra en modo multilinea: cada linea que el usuario escriba se envia a capture
     * (y se muestra en la salida) hasta que capture.onLine devuelva false.
     */
    void beginCapture(LineCapture capture);

    void close();
}
