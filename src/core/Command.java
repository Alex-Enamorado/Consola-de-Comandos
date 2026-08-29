package core;

public interface Command {
    String name();
    String description();
    void execute(String[] args, ConsoleContext ctx);
}
