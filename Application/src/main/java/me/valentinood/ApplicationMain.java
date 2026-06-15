package me.valentinood;

import com.formdev.flatlaf.FlatDarkLaf;
import me.valentinood.core.command.Command;
import me.valentinood.frame.LoginFrame;
import me.valentinood.frame.MainFrame;
import me.valentinood.logging.ActionLogger;
import me.valentinood.model.User;
import me.valentinood.model.enums.EnumLogAction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ApplicationMain implements Runnable {
    private static final Logger LOGGER = LoggerFactory.getLogger(ApplicationMain.class);
    private final ActionLogger actionLogger = new ActionLogger(getClass());

    @Override
    public void run() {
        boolean ret = FlatDarkLaf.setup();
        if (!ret) {
            LOGGER.error("Did not setup look and feel. Using default Swing Look and feel");
        }

        loadProperties();

        LoginFrame loginFrame = new LoginFrame();
        loginFrame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        loginFrame.interceptCommand(Command.COMMAND_LOGIN, ctx -> {
            initMain(ctx.getArgument(0, User.class));
            loginFrame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            loginFrame.dispose();
        });
        loginFrame.launch();
    }

    private void initMain(User user) {
        MainFrame main = new MainFrame();
        main.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        main.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                actionLogger.log(EnumLogAction.LOGOUT, user);
            }
        });

        main.launch();
        LOGGER.info("Logged in as {}", user);
        actionLogger.log(EnumLogAction.LOGIN, user, user.toString());
    }

    private void loadProperties() {
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("oauth.properties")) {
            Properties prop = new Properties();
            prop.load(input);

            System.getProperties().putAll(prop);
        } catch (IOException ex) {
            LOGGER.error("Could not read oauth.properties.");
            LOGGER.error(ex.getMessage(), ex);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new ApplicationMain());
    }
}