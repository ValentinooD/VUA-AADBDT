package me.valentinood.core.command;

public interface Command {
    public static final long COMMAND_LOGIN = 0;
    public static final long COMMAND_REGISTERED = 2;
    public static final long COMMAND_GLOBAL_MESSAGE = 3;

    void run(CommandContext ctx);
}
