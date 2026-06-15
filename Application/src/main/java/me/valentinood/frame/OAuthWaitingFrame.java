package me.valentinood.frame;

import me.valentinood.core.ApplicationFrame;
import me.valentinood.model.authentication.oauth.OAuthResult;
import me.valentinood.model.enums.EnumOAuthProviderType;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.concurrent.CompletableFuture;

public final class OAuthWaitingFrame extends ApplicationFrame {
    private final Window owner;
    private final EnumOAuthProviderType providerType;

    private JLabel messageLabel;
    private JProgressBar progressBar;
    private JButton cancelButton;

    private final CompletableFuture<OAuthResult> resultFuture;
    private final Runnable onCancel;

    public OAuthWaitingFrame(Window owner,
                             EnumOAuthProviderType providerType,
                             CompletableFuture<OAuthResult> resultFuture,
                             Runnable onCancel) {
        super("Signing in");
        this.owner = owner;
        this.providerType = providerType;
        this.resultFuture = resultFuture;
        this.onCancel = onCancel;

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(420, 160));
    }

    @Override
    protected JPanel buildRoot() {
        messageLabel = new JLabel();
        progressBar = new JProgressBar();
        cancelButton = new JButton("Cancel");

        messageLabel.setText("Waiting for OAuth response from " + providerType.toString() + "...");
        progressBar.setIndeterminate(true);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.add(messageLabel, BorderLayout.NORTH);
        center.add(progressBar, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(cancelButton);

        root.add(center, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);

        return root;
    }

    @Override
    public void launch0() {
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cancel();
            }
        });

        resultFuture.whenComplete((res, ex) ->
                SwingUtilities.invokeLater(() -> {
                    setVisible(false);
                    dispose();
                })
        );

        cancelButton.addActionListener(e -> cancel());

        setUndecorated(true);
        pack();
        setLocationRelativeTo(owner);
        setVisible(true);
    }

    public void setMessage(String msg) {
        SwingUtilities.invokeLater(() -> messageLabel.setText(msg));
    }

    private void cancel() {
        setMessage("Cancelling...");
        dispose();
        try {
            if (onCancel != null) onCancel.run();
        } finally {
            // If nobody completed the future yet, complete it as canceled
            resultFuture.complete(new OAuthResult(false, null, null, null));
        }
    }
}
