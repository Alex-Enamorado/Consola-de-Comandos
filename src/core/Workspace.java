package core;

import java.io.File;
import java.io.IOException;

/** Carpeta raiz simulada. Ninguna operacion puede salir de aqui. */
public class Workspace {

    public static final String ROOT_NAME = "ConsolaSimulada";
    private static final String DRIVE = "C:";

    private final File root;

    public Workspace() {
        root = new File(ROOT_NAME).getAbsoluteFile();
        if (!root.exists()) {
            root.mkdirs();
        }
    }

    public File root() {
        return root;
    }

    public File child(File dir, String name) {
        return new File(dir, name);
    }

    /** Evita que comandos como Cd o Rm escapen de la carpeta raiz. */
    public boolean isInside(File file) {
        try {
            String rootPath = root.getCanonicalPath();
            String filePath = file.getCanonicalPath();
            return filePath.equals(rootPath) || filePath.startsWith(rootPath + File.separator);
        } catch (IOException e) {
            return false;
        }
    }

    /** Ruta al estilo CMD: C:\\ConsolaSimulada\\Documentos */
    public String display(File file) {
        String rootPath = root.getAbsolutePath();
        String filePath = file.getAbsolutePath();
        String relative = filePath.length() > rootPath.length()
                ? filePath.substring(rootPath.length() + 1)
                : "";
        String tail = relative.isEmpty() ? "" : "\\" + relative.replace(File.separator, "\\");
        return DRIVE + "\\" + ROOT_NAME + tail;
    }
}
