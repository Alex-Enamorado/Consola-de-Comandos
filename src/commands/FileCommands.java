package commands;

import core.Command;
import core.CommandRegistry;
import core.ConsoleContext;

/**
 * Responsable: Julio.
 * Comandos: Wr, Rd, Ap, Copy, Find, Info, Grep.
 * Solo se permite File / FileWriter / FileReader (BufferedReader si).
 * Wr y Ap usan ctx.io().beginCapture(...) para leer varias lineas hasta EXIT.
 */
public class FileCommands {

    public static void register(CommandRegistry registry) {
        registry.register(new Pendiente("Wr", "Escribe texto en un archivo hasta escribir EXIT."));
        registry.register(new Pendiente("Rd", "Lee y muestra el contenido de un archivo."));
        registry.register(new Pendiente("Ap", "Agrega texto al final de un archivo hasta escribir EXIT."));
        registry.register(new Pendiente("Copy", "Copia el contenido de un archivo a uno nuevo."));
        registry.register(new Pendiente("Find", "Busca archivos o carpetas por nombre, incluyendo subcarpetas."));
        registry.register(new Pendiente("Info", "Muestra tipo, ruta, tamano y fecha de modificacion."));
        registry.register(new Pendiente("Grep", "Busca un texto dentro del contenido de un archivo."));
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
