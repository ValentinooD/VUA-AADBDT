package me.valentinood.frame.post;

import me.valentinood.core.ApplicationFrame;
import me.valentinood.model.Post;
import me.valentinood.model.enums.EnumLogAction;
import me.valentinood.repository.IPostRepository;
import me.valentinood.repository.RepositoryFactory;
import org.checkerframework.checker.nullness.qual.NonNull;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;

public class PostEditDetailsFrame extends ApplicationFrame {

    private final IPostRepository postRepository = RepositoryFactory.getPostRepository();

    private JTextArea descriptionText;
    private JTextField hashtagsText;

    private Post post;

    public PostEditDetailsFrame(Post post) {
        super("AADBDT - Edit Post");
        this.post = post;
    }

    @Override
    protected JPanel buildRoot() {
        JPanel root = new JPanel(new BorderLayout(0, 15));
        root.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel fieldsPanel = new JPanel();
        fieldsPanel.setLayout(new BoxLayout(fieldsPanel, BoxLayout.Y_AXIS));

        descriptionText = new JTextArea(post.getDescription());
        hashtagsText = new JTextField(post.getHashTags());

        descriptionText.setLineWrap(true);
        descriptionText.setWrapStyleWord(true);
        descriptionText.setFont(new Font("SansSerif", Font.PLAIN, 16));

        JScrollPane descScroll = new JScrollPane(descriptionText);
        descScroll.setBorder(new TitledBorder("Description"));
        descScroll.setPreferredSize(new Dimension(400, 150));
        descScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        hashtagsText.setFont(new Font("Monospaced", Font.PLAIN, 16));
        hashtagsText.setBorder(new TitledBorder("Hashtags"));
        hashtagsText.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        hashtagsText.setAlignmentX(Component.LEFT_ALIGNMENT);

        fieldsPanel.add(descScroll);
        fieldsPanel.add(Box.createVerticalStrut(15));
        fieldsPanel.add(hashtagsText);

        JPanel buttonPanel = createBottomPanel();

        root.add(fieldsPanel, BorderLayout.CENTER);
        root.add(buttonPanel, BorderLayout.SOUTH);

        return root;
    }

    private @NonNull JPanel createBottomPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton btnCancel = new JButton("Cancel");
        JButton btnSave = new JButton("Save Changes");

        btnSave.setBackground(new Color(52, 152, 219));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFocusPainted(false);

        btnCancel.addActionListener(e -> this.dispose());
        btnSave.addActionListener(e -> saveData());

        buttonPanel.add(btnCancel);
        buttonPanel.add(btnSave);
        return buttonPanel;
    }

    private void saveData() {
        post.setHashTags(hashtagsText.getText());
        post.setDescription(descriptionText.getText());
        postRepository.update(post);

        JOptionPane.showMessageDialog(this, "Post updated successfully!");
        log(EnumLogAction.EDITED_POST, sessionUser, post.getId().toString());

        this.dispose();
    }

    @Override
    protected void launch0() {
        this.setMinimumSize(new Dimension(450, 400));
        this.pack();
        this.setLocationRelativeTo(null);
        this.setVisible(true);
    }
}