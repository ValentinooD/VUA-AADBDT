package me.valentinood.frame.post;

import me.valentinood.core.ApplicationFrame;
import me.valentinood.image.EnumImageFileFormat;
import me.valentinood.model.Post;
import me.valentinood.model.User;
import me.valentinood.model.enums.EnumLogAction;
import me.valentinood.repository.IPostRepository;
import me.valentinood.repository.RepositoryFactory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;

public class UploadPostFrame extends ApplicationFrame {

    private final IPostRepository postRepository = RepositoryFactory.getPostRepository();

    private final User user;

    private JTextField hashtagField;
    private JTextArea descriptionArea;
    private JLabel imagePreviewLabel;
    private JButton postButton;
    private JButton selectFileButton;

    private File selectedFile = null;

    public UploadPostFrame(User user) {
        super("AADBDT - Upload post");
        this.user = user;
    }

    @Override
    protected JPanel buildRoot() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));
        imagePreviewLabel = new JLabel("", SwingConstants.CENTER);
        imagePreviewLabel.setPreferredSize(new Dimension(300, 300));
        imagePreviewLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        handleImageSelection();

        selectFileButton = new JButton("Select Picture");
        leftPanel.add(imagePreviewLabel, BorderLayout.CENTER);
        leftPanel.add(selectFileButton, BorderLayout.SOUTH);

        JPanel rightPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        rightPanel.add(new JLabel("Hashtags:"), gbc);
        gbc.gridx = 1;
        hashtagField = new JTextField(20);
        rightPanel.add(hashtagField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        rightPanel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1;
        descriptionArea = new JTextArea(8, 20);
        descriptionArea.setLineWrap(true);
        rightPanel.add(new JScrollPane(descriptionArea), gbc);

        postButton = new JButton("Upload Post");
        postButton.setFont(new Font("SansSerif", Font.BOLD, 14));

        root.add(leftPanel, BorderLayout.WEST);
        root.add(rightPanel, BorderLayout.CENTER);
        root.add(postButton, BorderLayout.SOUTH);

        if (user.isGuest()) {
            postButton.setEnabled(false);
        }

        return root;
    }

    @Override
    protected void launch0() {
        setupEvents();

        this.pack();
        this.setResizable(false);
        this.setLocationRelativeTo(null);
        this.setVisible(true);
    }

    private void setupEvents() {
        selectFileButton.addActionListener(this::actionSelectFileButton);
        postButton.addActionListener(this::actionMakePostButton);
    }

    private void actionSelectFileButton(ActionEvent al) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("Image files", EnumImageFileFormat.valuesAsFileExtensions()));

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            selectedFile = fileChooser.getSelectedFile();
            handleImageSelection();
        }
    }

    private void handleImageSelection() {
        if (selectedFile == null) {
            imagePreviewLabel.setText("No Image Selected");
            imagePreviewLabel.setIcon(null);
            return;
        }

        ImageIcon originalIcon = new ImageIcon(selectedFile.getAbsolutePath());
        Image image = originalIcon.getImage();

        Image scaledImage = image.getScaledInstance(300, 300, Image.SCALE_SMOOTH);

        imagePreviewLabel.setIcon(new ImageIcon(scaledImage));
        imagePreviewLabel.setText("");
    }

    private void actionMakePostButton(ActionEvent al) {
        Post post = new Post(selectedFile.getAbsolutePath(), user, hashtagField.getText(), descriptionArea.getText());
        postRepository.uploadPost(post);

        log(EnumLogAction.CREATED_POST, user, post.getImagePath());

        dispose();
    }
}