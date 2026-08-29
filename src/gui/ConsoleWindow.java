package gui;

import core.CommandRegistry;
import core.ConsoleContext;
import core.ConsoleIO;
import core.Dispatcher;
import core.LineCapture;
import core.Workspace;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;

/**
 * Responsable: Alex.
 *
 * Esqueleto minimo que ya compila y ejecuta comandos. Falta todo lo del enunciado:
 *  - fondo oscuro, texto claro, fuente monoespaciada
 *  - area de salida no editable con scroll automatico hacia abajo
 *  - etiqueta de prompt con la ruta actual al lado del campo de entrada
 *  - al presionar Enter, mostrar "prompt + comando" en la salida antes del resultado
 *  - limpiar el campo y devolverle el foco despues de cada comando
 *  - tamano minimo 700x450
 *  - implementar beginCapture para el modo multilinea de Wr y Ap
 */
public class ConsoleWindow extends JFrame implements ConsoleIO {

    private final JTextArea output = new JTextArea();
    private final JTextField input = new JTextField();
    private final Dispatcher dispatcher;
    private LineCapture capture;

    public ConsoleWindow() {
        super("Consola de Comandos");
        ConsoleContext ctx = new ConsoleContext(new Workspace(), this);
        dispatcher = new Dispatcher(CommandRegistry.createDefault(), ctx);

        output.setEditable(false);
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(output, BorderLayout.CENTER);
        panel.add(input, BorderLayout.SOUTH);
        setContentPane(panel);
        setSize(700, 450);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        input.addActionListener(e -> submit(input.getText()));

        // TODO(Alex): reemplazar por el banner y el prompt definitivos
        println("Consola de Comandos - Equipo 4");
        println("Escribe Help para ver los comandos disponibles.");
        setPrompt(dispatcher.context().prompt());
    }

    private void submit(String line) {
        input.setText("");
        if (capture != null) {
            println(line);
            if (!capture.onLine(line)) {
                capture = null;
            }
            return;
        }
        println(dispatcher.context().prompt() + line);
        dispatcher.run(line);
        setPrompt(dispatcher.context().prompt());
    }

    @Override
    public void println(String text) {
        output.append(text + "\n");
    }

    @Override
    public void clear() {
        output.setText("");
    }

    @Override
    public void setPrompt(String prompt) {
        // TODO: mostrar el prompt junto al campo de entrada
    }

    @Override
    public void beginCapture(LineCapture capture) {
        this.capture = capture;
    }

    @Override
    public void close() {
        dispose();
    }
}
