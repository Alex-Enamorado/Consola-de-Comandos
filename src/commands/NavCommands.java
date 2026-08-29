package commands;

import core.Command;
import core.CommandRegistry;
import core.ConsoleContext;

/**
 * Responsable: Douglas.
 * Comandos: Mkdir, Mfile, Rm, Cd, .., Dir, Ren, Tree.
 * Solo se permite File / FileWriter / FileReader.
 * Antes de tocar el disco valida con ctx.workspace().isInside(destino).
 */
public class NavCommands {

    public static void register(CommandRegistry registry) {
        registry.register(new Pendiente("Mkdir", "Crea una nueva carpeta."));
        registry.register(new Pendiente("Mfile", "Crea un nuevo archivo."));
        registry.register(new Pendiente("Rm", "Elimina un archivo o carpeta y su contenido."));
        registry.register(new Pendiente("Cd", "Cambia a la carpeta indicada."));
        registry.register(new Pendiente("..", "Regresa a la carpeta anterior."));
        registry.register(new Pendiente("Dir", "Lista archivos y carpetas de la carpeta actual."));
        registry.register(new Pendiente("Ren", "Renombra un archivo o carpeta."));
        registry.register(new Pendiente("Tree", "Muestra la estructura en forma de arbol."));
    }

    static class Pendiente implements Command {
        private final String name;
        private final String description;

        Pendiente(String name, String description) {
            this.name = name;
            this.description = description;
        }

        public String name() { return name; }
        public String description() { return description; }

        public void execute(String[] args, ConsoleContext ctx) {
            ctx.io().println(name + ": pendiente de implementar.");
        }
    }
}
