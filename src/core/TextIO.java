package core;

import java.io.BufferedReader;
import java.io.InputStreamReader;

/**
 * Consola en modo texto para probar comandos sin depender de la GUI.
 * Uso: java -cp out Main --text
 */
public class TextIO implements ConsoleIO {

    private final BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
    private String prompt = ">";
    private LineCapture capture;
    private boolean running = true;

    @Override
    public void println(String text) {
        System.out.println(text);
    }

    @Override
    public void clear() {
        System.out.println("\n---- (Cls) ----\n");
    }

    @Override
    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    @Override
    public void beginCapture(LineCapture capture) {
        this.capture = capture;
    }

    @Override
    public void close() {
        running = false;
    }

    public void loop() throws Exception {
        Workspace workspace = new Workspace();
        ConsoleContext ctx = new ConsoleContext(workspace, this);
        Dispatcher dispatcher = new Dispatcher(CommandRegistry.createDefault(), ctx);

        while (running) {
            setPrompt(ctx.prompt());
            System.out.print(capture == null ? prompt : "");
            String line = in.readLine();
            if (line == null) {
                break;
            }
            if (capture != null) {
                if (!capture.onLine(line)) {
                    capture = null;
                }
            } else {
                dispatcher.run(line);
            }
        }
    }
}
