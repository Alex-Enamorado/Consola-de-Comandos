package core;

public class Dispatcher {

    private final CommandRegistry registry;
    private final ConsoleContext ctx;

    public Dispatcher(CommandRegistry registry, ConsoleContext ctx) {
        this.registry = registry;
        this.ctx = ctx;
    }

    public CommandRegistry registry() {
        return registry;
    }

    public ConsoleContext context() {
        return ctx;
    }

    public void run(String line) {
        String input = line.trim();
        if (input.isEmpty()) {
            return;
        }

        String[] parts = input.split("\\s+");
        Command command = registry.get(parts[0]);
        if (command == null) {
            ctx.io().println("'" + parts[0] + "' no se reconoce como un comando interno o externo.");
            return;
        }

        String[] args = new String[parts.length - 1];
        System.arraycopy(parts, 1, args, 0, args.length);

        try {
            command.execute(args, ctx);
        } catch (Exception e) {
            ctx.io().println("Error al ejecutar " + command.name() + ": " + e.getMessage());
        }
    }
}
