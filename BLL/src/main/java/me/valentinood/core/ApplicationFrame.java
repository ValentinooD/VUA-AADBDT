package me.valentinood.core;

import me.valentinood.core.command.Command;
import me.valentinood.core.command.CommandContext;
import me.valentinood.logging.ActionLogger;
import me.valentinood.model.User;
import me.valentinood.model.enums.EnumLogAction;

import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.HashMap;
import java.util.Map;

public abstract class ApplicationFrame extends JFrame {
    protected static User sessionUser = null;
    private ApplicationFrame parentFrame = null;
    private final Map<Long, Command> commandsMap;
    private final ActionLogger actionLogger = new ActionLogger(getClass());

    protected ApplicationFrame(String title) {
        super(title);

        this.commandsMap = new HashMap<>();

        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    }

    protected abstract JPanel buildRoot();
    protected abstract void launch0();

    public void launch() {
        setContentPane(buildRoot());
        launch0();
    }

    public void interceptCommand(long commandId, Command command) {
        commandsMap.put(commandId, command);
    }

    protected void command(long commandId, Object... args) {
        if (commandsMap.containsKey(commandId)) {
            commandsMap.get(commandId).run(new CommandContext(args));
        }
    }

    public void asChildOf(ApplicationFrame frame) {
        parentFrame = frame;

        frame.setEnabled(false);
        this.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                frame.setEnabled(true);
            }
        });
    }

    public void log(EnumLogAction action, User user, String... params) {
        actionLogger.log(action, user, params);
    }

    @Override
    public void dispose() {
        if (parentFrame != null) {
            parentFrame.setEnabled(true);
        }

        super.dispose();
    }
}
