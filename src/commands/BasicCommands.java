package commands;

import core.Command;
import core.CommandRegistry;
import core.ConsoleContext;
import java.text.SimpleDateFormat;
import java.util.Date;

/** Responsable: Marcelo. */
public class BasicCommands {

    public static void register(CommandRegistry registry) {
        registry.register(new Cls());
        registry.register(new DateCmd());
        registry.register(new TimeCmd());
        registry.register(new Exit());
        registry.register(new Help(registry));
    }

    static class Cls implements Command {
        public String name() { return "Cls"; }
        public String description() { return "Limpia el area de salida de la consola."; }
        public void execute(String[] args, ConsoleContext ctx) {
            ctx.io().clear();
        }
    }

    static class DateCmd implements Command {
        public String name() { return "Date"; }
        public String description() { return "Muestra la fecha actual del sistema."; }
        public void execute(String[] args, ConsoleContext ctx) {
            ctx.io().println(new SimpleDateFormat("dd/MM/yyyy").format(new Date()));
        }
    }

    static class TimeCmd implements Command {
        public String name() { return "Time"; }
        public String description() { return "Muestra la hora actual del sistema."; }
        public void execute(String[] args, ConsoleContext ctx) {
            ctx.io().println(new SimpleDateFormat("HH:mm:ss").format(new Date()));
        }
    }

    static class Exit implements Command {
        public String name() { return "Exit"; }
        public String description() { return "Cierra la aplicacion."; }
        public void execute(String[] args, ConsoleContext ctx) {
            ctx.io().close();
        }
    }

    static class Help implements Command {
        private final CommandRegistry registry;

        Help(CommandRegistry registry) {
            this.registry = registry;
        }

        public String name() { return "Help"; }
        public String description() { return "Muestra la lista de comandos disponibles."; }

        public void execute(String[] args, ConsoleContext ctx) {
            ctx.io().println("Comandos disponibles:");
            for (Command command : registry.all()) {
                ctx.io().println(String.format("  %-8s %s", command.name(), command.description()));
            }
        }
    }
}
