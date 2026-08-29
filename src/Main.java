import core.TextIO;
import gui.ConsoleWindow;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equals("--text")) {
            new TextIO().loop();
            return;
        }
        SwingUtilities.invokeLater(() -> new ConsoleWindow().setVisible(true));
    }
}
