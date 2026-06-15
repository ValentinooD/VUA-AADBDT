package me.valentinood.core.command;

import java.util.List;

public class CommandContext {
    private final List<Object> arguments;

    public CommandContext(Object... arguments) {
        this.arguments = List.of(arguments);
    }

    public <T> T getArgument(int index, Class<T> clazz) {
        if (arguments.get(index) == null) {
            return null;
        }

        if (!arguments.get(index).getClass().equals(clazz)) {
            return null;
        }

        return (T) arguments.get(index);
    }

    public Object getArgument(int index) {
        return getArgument(index, Object.class);
    }
}
