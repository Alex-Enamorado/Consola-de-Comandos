package commands;

import core.Command;
import core.CommandRegistry;
import core.ConsoleContext;
import core.LineCapture;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Responsable: Julio.
 * Comandos: Wr, Rd, Ap, Copy, Find, Info, Grep.
 * Solo se permite File / FileWriter / FileReader (BufferedReader si).
 * Wr y Ap usan ctx.io().beginCapture(...) para leer varias lineas hasta EXIT.
 */
public class FileCommands {

    private static final String FIN = "EXIT";

    public static void register(CommandRegistry registry) {
        registry.register(new Wr());
        registry.register(new Rd());
        registry.register(new Ap());
        registry.register(new Copy());
        registry.register(new Find());
        registry.register(new Info());
        registry.register(new Grep());
    }

    private static File resolver(ConsoleContext ctx, String nombre) {
        File objetivo = ctx.workspace().child(ctx.current(), nombre);
        return ctx.workspace().isInside(objetivo) ? objetivo : null;
    }

    private static String fecha(long milisegundos) {
        return new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date(milisegundos));
    }

    private static void escribir(String[] args, ConsoleContext ctx, boolean agregar) {
        String comando = agregar ? "Ap" : "Wr";
        if (args.length != 1) {
            ctx.io().println("Uso: " + comando + " <archivo.ext>");
            return;
        }

        File archivo = resolver(ctx, args[0]);
        if (archivo == null) {
            ctx.io().println("No se puede salir de la carpeta raiz.");
            return;
        }
        if (archivo.isDirectory()) {
            ctx.io().println(args[0] + " es una carpeta, no un archivo.");
            return;
        }
        if (agregar && !archivo.exists()) {
            ctx.io().println("No existe el archivo " + args[0] + ".");
            return;
        }

        FileWriter writer;
        try {
            writer = new FileWriter(archivo, agregar);
        } catch (IOException e) {
            ctx.io().println("No se pudo abrir " + args[0] + ": " + e.getMessage());
            return;
        }

        ctx.io().println((agregar ? "Agregando texto a " : "Escribiendo en ") + args[0]
                + ". Escribe " + FIN + " para terminar.");
        ctx.io().beginCapture(new Escritura(ctx, writer, args[0]));
    }

    private static class Escritura implements LineCapture {

        private final ConsoleContext ctx;
        private final FileWriter writer;
        private final String nombre;
        private int lineas;

        Escritura(ConsoleContext ctx, FileWriter writer, String nombre) {
            this.ctx = ctx;
            this.writer = writer;
            this.nombre = nombre;
        }

        public boolean onLine(String linea) {
            if (FIN.equals(linea.trim())) {
                try {
                    writer.close();
                } catch (IOException e) {
                    ctx.io().println("No se pudo cerrar " + nombre + ": " + e.getMessage());
                    return false;
                }
                ctx.io().println(lineas + " linea(s) guardada(s) en " + nombre + ".");
                return false;
            }

            try {
                writer.write(linea);
                writer.write(System.lineSeparator());
                writer.flush();
                lineas++;
            } catch (IOException e) {
                ctx.io().println("No se pudo escribir en " + nombre + ": " + e.getMessage());
                cerrar();
                return false;
            }
            return true;
        }

        private void cerrar() {
            try {
                writer.close();
            } catch (IOException e) {
                ctx.io().println("No se pudo cerrar " + nombre + ": " + e.getMessage());
            }
        }
    }

    static class Wr implements Command {
        public String name() { return "Wr"; }
        public String description() { return "Escribe texto en un archivo hasta escribir EXIT."; }

        public void execute(String[] args, ConsoleContext ctx) {
            escribir(args, ctx, false);
        }
    }

    static class Ap implements Command {
        public String name() { return "Ap"; }
        public String description() { return "Agrega texto al final de un archivo hasta escribir EXIT."; }

        public void execute(String[] args, ConsoleContext ctx) {
            escribir(args, ctx, true);
        }
    }

    static class Rd implements Command {
        public String name() { return "Rd"; }
        public String description() { return "Lee y muestra el contenido de un archivo."; }

        public void execute(String[] args, ConsoleContext ctx) {
            if (args.length != 1) {
                ctx.io().println("Uso: Rd <archivo.ext>");
                return;
            }

            File archivo = resolver(ctx, args[0]);
            if (archivo == null) {
                ctx.io().println("No se puede salir de la carpeta raiz.");
                return;
            }
            if (!archivo.exists()) {
                ctx.io().println("No existe el archivo " + args[0] + ".");
                return;
            }
            if (archivo.isDirectory()) {
                ctx.io().println(args[0] + " es una carpeta, no un archivo.");
                return;
            }

            try (BufferedReader reader = new BufferedReader(new FileReader(archivo))) {
                String linea;
                int total = 0;
                while ((linea = reader.readLine()) != null) {
                    ctx.io().println(linea);
                    total++;
                }
                if (total == 0) {
                    ctx.io().println("(el archivo esta vacio)");
                }
            } catch (IOException e) {
                ctx.io().println("No se pudo leer " + args[0] + ": " + e.getMessage());
            }
        }
    }

    static class Copy implements Command {
        public String name() { return "Copy"; }
        public String description() { return "Copia el contenido de un archivo a uno nuevo."; }

        public void execute(String[] args, ConsoleContext ctx) {
            if (args.length != 2) {
                ctx.io().println("Uso: Copy <origen> <destino>");
                return;
            }

            File origen = resolver(ctx, args[0]);
            File destino = resolver(ctx, args[1]);
            if (origen == null || destino == null) {
                ctx.io().println("No se puede salir de la carpeta raiz.");
                return;
            }
            if (!origen.exists()) {
                ctx.io().println("No existe el archivo " + args[0] + ".");
                return;
            }
            if (origen.isDirectory()) {
                ctx.io().println(args[0] + " es una carpeta, solo se pueden copiar archivos.");
                return;
            }
            if (destino.exists()) {
                ctx.io().println("Ya existe " + args[1] + ". Elimina o renombra el destino primero.");
                return;
            }

            try (BufferedReader reader = new BufferedReader(new FileReader(origen));
                 FileWriter writer = new FileWriter(destino)) {
                char[] buffer = new char[4096];
                int leidos;
                while ((leidos = reader.read(buffer)) != -1) {
                    writer.write(buffer, 0, leidos);
                }
                ctx.io().println("1 archivo(s) copiado(s).");
            } catch (IOException e) {
                ctx.io().println("No se pudo copiar " + args[0] + ": " + e.getMessage());
            }
        }
    }

    static class Find implements Command {
        public String name() { return "Find"; }
        public String description() { return "Busca archivos o carpetas por nombre, incluyendo subcarpetas."; }

        public void execute(String[] args, ConsoleContext ctx) {
            if (args.length != 1) {
                ctx.io().println("Uso: Find <nombre>");
                return;
            }

            ctx.io().println("Buscando \"" + args[0] + "\" desde "
                    + ctx.workspace().display(ctx.current()) + "...");
            int encontrados = buscar(ctx, ctx.current(), args[0].toLowerCase());
            if (encontrados == 0) {
                ctx.io().println("No se encontraron coincidencias de \"" + args[0] + "\".");
            } else {
                ctx.io().println(encontrados + " coincidencia(s) encontrada(s).");
            }
        }

        /** Recorre la carpeta y sus subcarpetas contando los nombres que coinciden. */
        private int buscar(ConsoleContext ctx, File carpeta, String texto) {
            File[] contenido = carpeta.listFiles();
            if (contenido == null) {
                return 0;
            }

            int encontrados = 0;
            for (File hijo : contenido) {
                if (hijo.getName().toLowerCase().contains(texto)) {
                    ctx.io().println((hijo.isDirectory() ? "<DIR>  " : "       ")
                            + ctx.workspace().display(hijo));
                    encontrados++;
                }
                if (hijo.isDirectory()) {
                    encontrados += buscar(ctx, hijo, texto);
                }
            }
            return encontrados;
        }
    }

    static class Info implements Command {
        public String name() { return "Info"; }
        public String description() { return "Muestra tipo, ruta, tamano y fecha de modificacion."; }

        public void execute(String[] args, ConsoleContext ctx) {
            if (args.length != 1) {
                ctx.io().println("Uso: Info <nombre>");
                return;
            }

            File objetivo = resolver(ctx, args[0]);
            if (objetivo == null) {
                ctx.io().println("No se puede salir de la carpeta raiz.");
                return;
            }
            if (!objetivo.exists()) {
                ctx.io().println("No existe el archivo o carpeta " + args[0] + ".");
                return;
            }

            boolean esCarpeta = objetivo.isDirectory();
            String tamano;
            if (esCarpeta) {
                File[] contenido = objetivo.listFiles();
                tamano = (contenido == null ? 0 : contenido.length) + " elemento(s)";
            } else {
                tamano = objetivo.length() + " bytes";
            }

            ctx.io().println("Nombre:      " + objetivo.getName());
            ctx.io().println("Tipo:        " + (esCarpeta ? "Carpeta" : "Archivo"));
            ctx.io().println("Ruta:        " + ctx.workspace().display(objetivo));
            ctx.io().println("Tamano:      " + tamano);
            ctx.io().println("Modificado:  " + fecha(objetivo.lastModified()));
        }
    }

    static class Grep implements Command {
        public String name() { return "Grep"; }
        public String description() { return "Busca un texto dentro del contenido de un archivo."; }

        public void execute(String[] args, ConsoleContext ctx) {
            if (args.length < 2) {
                ctx.io().println("Uso: Grep <texto> <archivo.ext>");
                return;
            }

            // El ultimo argumento es el archivo, todo lo anterior es la frase buscada.
            String nombre = args[args.length - 1];
            StringBuilder frase = new StringBuilder(args[0]);
            for (int i = 1; i < args.length - 1; i++) {
                frase.append(" ").append(args[i]);
            }
            String texto = frase.toString();
            // La frase tambien se puede escribir entre comillas: Grep "buenos dias" notas.txt
            if (texto.length() > 2 && texto.startsWith("\"") && texto.endsWith("\"")) {
                texto = texto.substring(1, texto.length() - 1);
            }

            File archivo = resolver(ctx, nombre);
            if (archivo == null) {
                ctx.io().println("No se puede salir de la carpeta raiz.");
                return;
            }
            if (!archivo.exists()) {
                ctx.io().println("No existe el archivo " + nombre + ".");
                return;
            }
            if (archivo.isDirectory()) {
                ctx.io().println(nombre + " es una carpeta, no un archivo.");
                return;
            }

            ctx.io().println("Buscando \"" + texto + "\" en " + nombre + "...");

            String buscado = texto.toLowerCase();
            int coincidencias = 0;
            try (BufferedReader reader = new BufferedReader(new FileReader(archivo))) {
                String linea;
                int numero = 0;
                while ((linea = reader.readLine()) != null) {
                    numero++;
                    if (linea.toLowerCase().contains(buscado)) {
                        ctx.io().println("L\u00ednea " + numero + ": " + linea);
                        coincidencias++;
                    }
                }
            } catch (IOException e) {
                ctx.io().println("No se pudo leer " + nombre + ": " + e.getMessage());
                return;
            }

            if (coincidencias == 0) {
                ctx.io().println("No se encontraron coincidencias de \"" + texto + "\" en " + nombre + ".");
            } else {
                ctx.io().println(coincidencias + " coincidencia(s) encontrada(s).");
            }
        }
    }
}
