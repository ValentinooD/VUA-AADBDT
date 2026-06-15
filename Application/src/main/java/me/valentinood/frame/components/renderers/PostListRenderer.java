package me.valentinood.frame.components.renderers;

import me.valentinood.model.Post;

import javax.swing.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;

public class PostListRenderer extends JPanel implements ListCellRenderer<Post> {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private final JLabel authorLabel = new JLabel();
    private final JLabel dateLabel = new JLabel();
    private final JLabel imageLabel = new JLabel();
    private final JLabel hashtagsLabel = new JLabel();
    private final JTextArea descriptionArea = new JTextArea();

    public PostListRenderer() {
        super();

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        authorLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        dateLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        dateLabel.setForeground(Color.WHITE);

        headerPanel.add(authorLabel, BorderLayout.WEST);
        headerPanel.add(dateLabel, BorderLayout.EAST);

        imageLabel.setPreferredSize(new Dimension(0, 300));
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imageLabel.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230)));
        imageLabel.setOpaque(true);
        imageLabel.setBackground(new Color(245, 245, 245));

        JPanel footerPanel = new JPanel(new GridBagLayout());
        footerPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        hashtagsLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        hashtagsLabel.setForeground(new Color(79, 161, 244));

        descriptionArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setOpaque(false);
        descriptionArea.setEditable(false);
        descriptionArea.setFocusable(false);
        descriptionArea.setBorder(null);

        gbc.gridy = 0;
        footerPanel.add(hashtagsLabel, gbc);
        gbc.gridy = 1;
        gbc.insets = new Insets(5, 0, 0, 0);
        footerPanel.add(descriptionArea, gbc);

        add(headerPanel, BorderLayout.NORTH);
        add(imageLabel, BorderLayout.CENTER);
        add(footerPanel, BorderLayout.SOUTH);
    }

    @Override
    public Component getListCellRendererComponent(JList<? extends Post> list, Post value,
                                                  int index, boolean isSelected, boolean cellHasFocus) {
        authorLabel.setText(value.getUser().getUsername());
        dateLabel.setText(value.getUploadTime().format(DATE_FORMAT));

        hashtagsLabel.setText(value.getHashTags());
        descriptionArea.setText(value.getDescription());

        if (value.getImageIcon() != null) {
            imageLabel.setIcon(value.getImageIcon());
            imageLabel.setText("");
        } else {
            imageLabel.setIcon(null);
            imageLabel.setText("No Image");
        }

        Color bg = isSelected ? list.getSelectionBackground() : list.getBackground();
        setBackground(bg);
        descriptionArea.setBackground(bg);

        return this;
    }
}