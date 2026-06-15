package me.valentinood.frame;

import me.valentinood.authentication.AuthService;
import me.valentinood.authentication.oauth.OAuthService;
import me.valentinood.core.ApplicationFrame;
import me.valentinood.core.command.Command;
import me.valentinood.model.User;
import me.valentinood.model.authentication.AuthResult;
import me.valentinood.model.authentication.oauth.OAuthResult;
import me.valentinood.model.enums.EnumOAuthProviderType;
import me.valentinood.repository.IUserRepository;
import me.valentinood.repository.RepositoryFactory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class LoginFrame extends ApplicationFrame {


    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;
    private JButton googleLoginButton;
    private JButton githubLoginButton;
    private JLabel statusLabel;

    private IUserRepository userRepository;

    public LoginFrame() {
        super("Login into application");
        userRepository = RepositoryFactory.getUserRepository();
    }

    @Override
    protected JPanel buildRoot() {
        usernameField = new JTextField(20);
        passwordField = new JPasswordField(20);
        loginButton = new JButton("Login");
        registerButton = new JButton("Register");
        googleLoginButton = new JButton("Login with Google");
        githubLoginButton = new JButton("Login with GitHub");
        statusLabel = new JLabel(" ");

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel title = new JLabel("Sign in");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        root.add(title, BorderLayout.NORTH);

        // Main container to hold both the credential form and the OAuth buttons
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        root.add(centerPanel, BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        centerPanel.add(form);

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; c.weightx = 0;
        form.add(new JLabel("Username:"), c);

        c.gridx = 1; c.gridy = 0; c.weightx = 1;
        form.add(usernameField, c);

        c.gridx = 0; c.gridy = 1; c.weightx = 0;
        form.add(new JLabel("Password:"), c);

        c.gridx = 1; c.gridy = 1; c.weightx = 1;
        form.add(passwordField, c);

        centerPanel.add(Box.createVerticalStrut(15));

        JPanel separatorPanel = new JPanel(new GridBagLayout());
        GridBagConstraints sepC = new GridBagConstraints();
        sepC.fill = GridBagConstraints.HORIZONTAL;
        sepC.weightx = 1.0;

        separatorPanel.add(new JSeparator(JSeparator.HORIZONTAL), sepC);
        JLabel orLabel = new JLabel("  or continue with  ");
        orLabel.setForeground(Color.GRAY);
        separatorPanel.add(orLabel);
        separatorPanel.add(new JSeparator(JSeparator.HORIZONTAL), sepC);

        centerPanel.add(separatorPanel);
        centerPanel.add(Box.createVerticalStrut(15));

        JPanel oauthPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        oauthPanel.add(googleLoginButton);
        oauthPanel.add(githubLoginButton);
        centerPanel.add(oauthPanel);

        JPanel bottom = new JPanel(new BorderLayout(8, 8));
        statusLabel.setForeground(new Color(222, 89, 89));
        bottom.add(statusLabel, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton cancelButton = new JButton("Cancel");

        buttons.add(registerButton);
        buttons.add(cancelButton);
        buttons.add(loginButton);
        bottom.add(buttons, BorderLayout.SOUTH);

        registerButton.addActionListener(e -> register());
        cancelButton.addActionListener(e -> dispose());
        loginButton.addActionListener(e -> doLogin());

        googleLoginButton.addActionListener(e -> doGoogleLogin());
        githubLoginButton.addActionListener(e -> doGithubLogin());

        root.add(bottom, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(loginButton);

        return root;
    }

    @Override
    public void launch0() {
        setMinimumSize(new Dimension(600, 420));
        setLocationRelativeTo(null);

        setVisible(true);
    }

    private void register() {
        setVisible(false);

        RegisterFrame registerFrame = new RegisterFrame();

        WindowListener wl = new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                registerFrame.dispose();
                setVisible(true);
            }
        };

        registerFrame.launch();
        registerFrame.setLocationRelativeTo(this);

        registerFrame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        registerFrame.addWindowListener(wl);
        registerFrame.interceptCommand(Command.COMMAND_REGISTERED, (ctx -> {
            login(ctx.getArgument(0, User.class));
            registerFrame.removeWindowListener(wl);
        }));
        registerFrame.interceptCommand(Command.COMMAND_GLOBAL_MESSAGE, ctx -> setErrorMessage(ctx.getArgument(0, String.class)));
    }

    private void doLogin() {
        if (usernameField.getText().isEmpty()) {
            usernameField.setText("valentino");
            passwordField.setText("password");
        }

        try {
            AuthResult result = AuthService.getInstance().authenticate(usernameField.getText(), new String(passwordField.getPassword()));

            if (result.getResult() == AuthResult.Result.SUCCESS) {
                login(result.getUser());
            } else {
                setErrorMessage(result.getMessage());
            }
        } catch (RuntimeException ex) {
            ex.printStackTrace();
            setErrorMessage("An internal error has occurred and we could not authenticate you");
        }
    }

    private void doGoogleLogin() {
        showDialogAwaitingOAuth(EnumOAuthProviderType.GOOGLE);
    }

    private void doGithubLogin() {
        showDialogAwaitingOAuth(EnumOAuthProviderType.GITHUB);
    }

    private void login(User user) {
        // set session
        LoginFrame.sessionUser = user;

        setEnabled(false);
        command(Command.COMMAND_LOGIN, user);
        dispose();
        setVisible(false);
    }

    public void setErrorMessage(String text) {
        statusLabel.setText(text);
    }


    private void showDialogAwaitingOAuth(EnumOAuthProviderType type) {
        CompletableFuture<OAuthResult> future = OAuthService.getInstance().authenticate(type);

        OAuthWaitingFrame frame = new OAuthWaitingFrame(this, type, future, () -> {
            setVisible(true);
        });
        setVisible(false);
        frame.launch();

        future.whenComplete((result, throwable) -> {
            usernameField.setText(result.getUser().getUsername());

            if (userRepository.isAlreadyRegisteredWithOAuth(result.getUser().getId())) {
                Optional<User> user = userRepository.getUserFromProviderBy(result.getUser().getId());
                if (user.isEmpty()) {
                    setErrorMessage("This user is not registered.");
                    return;
                }

                login(user.get());
            }
        });
    }
}