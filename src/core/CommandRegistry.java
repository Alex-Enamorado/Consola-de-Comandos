package core;

import commands.BasicCommands;
import commands.FileCommands;
import commands.NavCommands;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

public class CommandRegistry {

    private final Map<String, Command> commands = new LinkedHashMap<>();

    public void register(Command command) {
        commands.put(command.name(), command);
    }

    public Command get(String name) {
        return commands.get(name);
    }

    public Collection<Command> all() {
        return commands.values();
    }

    /** Unico punto donde se juntan los comandos de cada integrante. */
    public static CommandRegistry createDefault() {
        CommandRegistry registry = new CommandRegistry();
        BasicCommands.register(registry);
        NavCommands.register(registry);
        FileCommands.register(registry);
        return registry;
    }
}
