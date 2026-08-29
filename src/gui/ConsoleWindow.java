package gui;
//Alex Enamorado
import core.CommandRegistry;
import core.ConsoleContext;
import core.ConsoleIO;
import core.Dispatcher;
import core.LineCapture;
import core.Workspace;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

/**
 * Responsable: Alex.
 *
 * Esqueleto minimo que ya compila y ejecuta comandos. Falta todo lo del enunciado:
// *  - fondo oscuro, texto claro, fuente monoespaciada
// *  - area de salida no editable con scroll automatico hacia abajo
// *  - etiqueta de prompt con la ruta actual al lado del campo de entrada
// *  - al presionar Enter, mostrar "prompt + comando" en la salida antes del resultado
// *  - limpiar el campo y devolverle el foco despues de cada comando
 *  - tamano minimo 700x450
 *  - implementar beginCapture para el modo multilinea de Wr y Ap
 */
public class ConsoleWindow extends JFrame implements ConsoleIO {

    private final JTextArea output = new JTextArea();
    private final JTextField input = new JTextField();
    private final JLabel promptLabel = new JLabel();
    private final Dispatcher dispatcher;
    private LineCapture capture;

    public ConsoleWindow() {
        super("Consola de Comandos");
        ConsoleContext ctx = new ConsoleContext(new Workspace(), this);
        dispatcher = new Dispatcher(CommandRegistry.createDefault(), ctx);

        output.setEditable(false);
        output.setLineWrap(true);
        output.setWrapStyleWord(true);

        Color background = Color.BLACK;
        Color foreground = Color.WHITE;
        Font mono = new Font(Font.MONOSPACED, Font.PLAIN, 14);

        output.setBackground(background);
        output.setForeground(foreground);
        output.setFont(mono);


        input.setBackground(background);
        input.setForeground(foreground);
        input.setCaretColor(foreground);
        input.setFont(mono);
        input.setBorder(null);

        promptLabel.setBackground(background);
        promptLabel.setForeground(foreground);
        promptLabel.setFont(mono);
        promptLabel.setOpaque(true);

        JScrollPane scroll = new JScrollPane(output);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(background);

        JPanel inputLine = new JPanel(new BorderLayout());
        inputLine.setBackground(background);
        inputLine.add(promptLabel, BorderLayout.WEST);
        inputLine.add(input, BorderLayout.CENTER);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(background);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(inputLine, BorderLayout.SOUTH);
        setContentPane(panel);
        setSize(700, 450);
        setMinimumSize(new Dimension(700, 450));
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        input.addActionListener(e -> submit(input.getText()));

        // TODO(Alex): reemplazar por el banner y el prompt definitivos
        println("Consola de Comandos - Equipo 4");
        println("Escribe Help para ver los comandos disponibles.");
        setPrompt(dispatcher.context().prompt());

        SwingUtilities.invokeLater(input::requestFocusInWindow);
    }

    private void submit(String line) {
        input.setText("");
        if (capture != null) {
            println(line);
            if (!capture.onLine(line)) {
                capture = null;
            }
            input.requestFocusInWindow();
            return;
        }
        println(dispatcher.context().prompt() + line);
        dispatcher.run(line);
        setPrompt(dispatcher.context().prompt());
        input.requestFocusInWindow();
    }

    @Override
    public void println(String text) {
        output.append(text + "\n");
        output.setCaretPosition(output.getDocument().getLength());
    }

    @Override
    public void clear() {
        output.setText("");
    }

    @Override
    public void setPrompt(String prompt) {
        promptLabel.setText(" " + prompt + " ");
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
