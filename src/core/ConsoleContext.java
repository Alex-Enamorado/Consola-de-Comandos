package core;

import java.io.File;

/** Estado compartido por todos los comandos. */
public class ConsoleContext {

    private final Workspace workspace;
    private final ConsoleIO io;
    private File current;

    public ConsoleContext(Workspace workspace, ConsoleIO io) {
        this.workspace = workspace;
        this.io = io;
        this.current = workspace.root();
    }

    public Workspace workspace() {
        return workspace;
    }

    public ConsoleIO io() {
        return io;
    }

    public File current() {
        return current;
    }

    public void setCurrent(File dir) {
        current = dir;
    }

    public String prompt() {
        return workspace.display(current) + ">";
    }
}
