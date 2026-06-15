package me.valentinood.frame.post;

import me.valentinood.core.ApplicationFrame;
import me.valentinood.model.Post;
import me.valentinood.model.enums.EnumLogAction;
import me.valentinood.repository.IPostRepository;
import me.valentinood.repository.RepositoryFactory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.format.DateTimeFormatter;

public class ViewPostFrame extends ApplicationFrame {
    private final IPostRepository postRepository = RepositoryFactory.getPostRepository();

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
    private final Post post;

    private JTextArea descriptionArea;
    private JLabel hashtagsText;

    public ViewPostFrame(Post post) {
        super("AADBDT - View post by " + post.getUser().getName());
        this.post = post;
    }

    @Override
    protected JPanel buildRoot() {
        JPanel root = new JPanel(new BorderLayout(0, 0));

        JLabel imageDisplayLabel = new JLabel();
        imageDisplayLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imageDisplayLabel.setBackground(Color.BLACK);
        imageDisplayLabel.setOpaque(true);
        ImageIcon icon = new ImageIcon(post.getImagePath());
        Image scaled = icon.getImage().getScaledInstance(-1, 800, Image.SCALE_SMOOTH);
        imageDisplayLabel.setIcon(new ImageIcon(scaled));

        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(350, 0));

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        infoPanel.setOpaque(false);

        JLabel authorLabel = new JLabel(post.getUser().getName());
        authorLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        JLabel timeLabel = new JLabel(post.getUploadTime().format(DATE_FORMAT));
        timeLabel.setForeground(Color.GRAY);

        descriptionArea = new JTextArea(post.getDescription());
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setEditable(false);

        hashtagsText = new JLabel(post.getHashTags());

        infoPanel.add(authorLabel);
        infoPanel.add(timeLabel);
        infoPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        infoPanel.add(hashtagsText);
        infoPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        infoPanel.add(new JScrollPane(descriptionArea));

        JPanel actionPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        actionPanel.setBorder(new EmptyBorder(10, 20, 20, 20));
        actionPanel.setOpaque(false);

        JButton downloadButton = new JButton("Download Image");
        JButton editButton = new JButton("Edit Post");
        JButton deleteButton = new JButton("Delete Post");

        deleteButton.setForeground(Color.RED);

        actionPanel.add(downloadButton);
        if (post.isOwner(sessionUser) || sessionUser.isAdministrator()) {
            actionPanel.add(editButton);
            actionPanel.add(deleteButton);
        }

        sidebar.add(infoPanel, BorderLayout.CENTER);
        sidebar.add(actionPanel, BorderLayout.SOUTH);

        root.add(imageDisplayLabel, BorderLayout.CENTER);
        root.add(sidebar, BorderLayout.EAST);

        downloadButton.addActionListener(e -> handleDownload());
        editButton.addActionListener(e -> handleEdit());
        deleteButton.addActionListener(e -> handleDelete());

        return root;
    }

    @Override
    protected void launch0() {
        this.pack();
        this.setLocationRelativeTo(null);
        this.setVisible(true);
    }

    private void handleDownload() {
        PostImageDownloadFrame pidf = new PostImageDownloadFrame(post);
        pidf.asChildOf(this);
        pidf.launch();
    }

    private void handleEdit() {
        PostEditDetailsFrame pefd = new PostEditDetailsFrame(post);
        pefd.asChildOf(this);
        pefd.launch();

        pefd.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                descriptionArea.setText(post.getDescription());
                hashtagsText.setText(post.getHashTags());
            }
        });
    }

    private void handleDelete() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this post?", "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            postRepository.delete(post);
            log(EnumLogAction.DELETED_POST, sessionUser, post.getId().toString());

            this.dispose();
        }
    }
}
