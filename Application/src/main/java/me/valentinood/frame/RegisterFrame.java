package me.valentinood.frame;

import me.valentinood.authentication.AuthService;
import me.valentinood.core.command.Command;
import me.valentinood.model.enums.*;
import me.valentinood.authentication.oauth.OAuthService;
import me.valentinood.core.ApplicationFrame;
import me.valentinood.model.User;
import me.valentinood.model.authentication.UserAuthLocal;
import me.valentinood.model.authentication.UserAuthOAuth;
import me.valentinood.model.authentication.oauth.OAuthResult;
import me.valentinood.repository.IUserRepository;
import me.valentinood.repository.RepositoryFactory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.Arrays;
import java.util.concurrent.CompletableFuture;

public class RegisterFrame extends ApplicationFrame {
    private JLabel passwordLabel;
    private JLabel confirmPasswordLabel;

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;

    private JComboBox<EnumPackageType> packageCombo;
    private JCheckBox showPasswords;

    private JButton registerButton;
    private JButton googleButton;
    private JButton githubButton;
    private JButton backToLoginButton;

    private JLabel statusLabel;

    private boolean usingOAuth = false;
    private EnumOAuthProviderType providerType;
    private String userIdFromProvider;

    private IUserRepository userRepository;

    public RegisterFrame() {
        super("Register into application");
        userRepository = RepositoryFactory.getUserRepository();
    }

    @Override
    protected JPanel buildRoot() {
        usernameField = new JTextField(20);
        passwordField = new JPasswordField(20);
        confirmPasswordField = new JPasswordField(20);

        packageCombo = new JComboBox<>(EnumPackageType.values());

        showPasswords = new JCheckBox("Show passwords");

        registerButton = new JButton("Create account");
        googleButton = new JButton("Continue with Google");
        githubButton = new JButton("Continue with GitHub");
        backToLoginButton = new JButton("Back to Login");

        statusLabel = new JLabel(" ");

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel title = new JLabel("Create your account");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        root.add(title, BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        root.add(center, BorderLayout.CENTER);

        JPanel socialRow = new JPanel(new GridLayout(1, 2, 10, 0));
        socialRow.add(googleButton);
        socialRow.add(githubButton);
        socialRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        center.add(socialRow);

        center.add(Box.createVerticalStrut(12));
        center.add(makeSeparatorWithText("or register with username"));
        center.add(Box.createVerticalStrut(12));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; c.weightx = 0;
        form.add(new JLabel("Username:"), c);

        c.gridx = 1; c.gridy = 0; c.weightx = 1;
        form.add(usernameField, c);

        passwordLabel = new JLabel("Password:");
        c.gridx = 0; c.gridy = 1;
        form.add(passwordLabel, c);

        c.gridx = 1; c.gridy = 1;
        form.add(passwordField, c);

        confirmPasswordLabel = new JLabel("Confirm Password:");
        c.gridx = 0; c.gridy = 2;
        form.add(confirmPasswordLabel, c);

        c.gridx = 1; c.gridy = 2;
        form.add(confirmPasswordField, c);

        c.gridx = 0; c.gridy = 3;
        form.add(new JLabel("Package type:"), c);

        c.gridx = 1; c.gridy = 3;
        form.add(packageCombo, c);

        c.gridx = 1; c.gridy = 4;
        form.add(showPasswords, c);

        center.add(form);

        JPanel bottom = new JPanel(new BorderLayout(8, 8));
        statusLabel.setForeground(new Color(180, 40, 40));
        bottom.add(statusLabel, BorderLayout.NORTH);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.add(backToLoginButton);
        actions.add(registerButton);
        bottom.add(actions, BorderLayout.SOUTH);

        root.add(bottom, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(registerButton);

        setUsingOAuth(false);

        return root;
    }

    @Override
    public void launch0() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(520, 500));
        setLocationRelativeTo(null);

        setupEvents();
        setVisible(true);
    }

    private JComponent makeSeparatorWithText(String text) {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.weightx = 1;
        p.add(new JSeparator(), c);

        c.gridx = 1; c.weightx = 0;
        JLabel lbl = new JLabel("  " + text + "  ");
        lbl.setForeground(Color.GRAY);
        p.add(lbl, c);

        c.gridx = 2; c.weightx = 1;
        p.add(new JSeparator(), c);

        return p;
    }

    private void setupEvents() {
        final char pwEcho = passwordField.getEchoChar();
        final char cpwEcho = confirmPasswordField.getEchoChar();

        showPasswords.addActionListener(e -> {
            boolean show = showPasswords.isSelected();
            passwordField.setEchoChar(show ? (char) 0 : pwEcho);
            confirmPasswordField.setEchoChar(show ? (char) 0 : cpwEcho);
        });

        registerButton.addActionListener(this::onRegister);

        googleButton.addActionListener(e ->
                showDialogAwaitingOAuth(EnumOAuthProviderType.GOOGLE));

        githubButton.addActionListener(e ->
                showDialogAwaitingOAuth(EnumOAuthProviderType.GITHUB));

        backToLoginButton.addActionListener(e -> dispose());
    }

    private void showDialogAwaitingOAuth(EnumOAuthProviderType type) {
        CompletableFuture<OAuthResult> future = OAuthService.getInstance().authenticate(type);

        OAuthWaitingFrame frame = new OAuthWaitingFrame(this, type, future, () -> {
            setVisible(true);
        });
        setVisible(false);
        frame.launch();

        future.whenComplete((result, throwable) -> {
            setVisible(true);
            setUsingOAuth(true);
            usernameField.setText(result.getUser().getUsername());
            userIdFromProvider = result.getUser().getId();
            providerType = type;

            if (userRepository.isAlreadyRegisteredWithOAuth(userIdFromProvider)) {
                setVisible(false);
                dispose();
                command(Command.COMMAND_GLOBAL_MESSAGE, String.format("Account %s is already registered with OAuth", result.getUser().getUsername()));
            }
        });
    }

    private void setUsingOAuth(boolean bool) {
        this.usingOAuth = bool;
        passwordLabel.setVisible(!this.usingOAuth);
        confirmPasswordLabel.setVisible(!this.usingOAuth);
        passwordField.setVisible(!this.usingOAuth);
        confirmPasswordField.setVisible(!this.usingOAuth);
    }

    private void onRegister(ActionEvent e) {
        statusLabel.setText(" ");

        String username = usernameField.getText().trim();
        char[] pw = passwordField.getPassword();
        char[] cpw = confirmPasswordField.getPassword();
        EnumPackageType pkg = (EnumPackageType) packageCombo.getSelectedItem();

        try {
            if (username.isEmpty()) {
                statusLabel.setText("Please enter a username.");
                return;
            }
            if (pw.length == 0 && !usingOAuth) {
                statusLabel.setText("Please enter a password.");
                return;
            }
            if (!Arrays.equals(pw, cpw) && !usingOAuth) {
                statusLabel.setText("Passwords do not match.");
                return;
            }

            User user = createUser(username, pkg, pw);

            if (AuthService.getInstance().registerUser(user)) {
                setEnabled(false);
                command(Command.COMMAND_REGISTERED, user);
                dispose();
                setVisible(false);
            } else {
                statusLabel.setText("Failed to register.");
            }

        } finally {
            Arrays.fill(pw, '\0');
            Arrays.fill(cpw, '\0');
        }
    }

    private User createUser(String username, EnumPackageType pkg, char[] pw) {
        User user = new User(
                null,
                username,
                username,
                EnumUserType.USER,
                pkg,
                usingOAuth ? EnumAuthType.OAUTH : EnumAuthType.LOCAL
        );
        if (usingOAuth) {
            user.setUserAuthOAuth(new UserAuthOAuth(
                    null,
                    providerType,
                    userIdFromProvider
            ));
        } else {
            user.setUserAuthLocal(new UserAuthLocal(
                    null,
                    new String(pw)
            ));
        }
        return user;
    }
}
