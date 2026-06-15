package me.valentinood.frame.post;

import me.valentinood.core.ApplicationFrame;
import me.valentinood.image.ImageBuilder;
import me.valentinood.image.strategy.PostImageBlurFilterStrategy;
import me.valentinood.image.strategy.PostImageResizeStrategy;
import me.valentinood.image.strategy.PostImageSepiaFilterStrategy;
import me.valentinood.model.Post;
import me.valentinood.model.enums.EnumLogAction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.io.File;

public class PostImageDownloadFrame extends ApplicationFrame {
    private static final Logger LOGGER = LoggerFactory.getLogger(PostImageDownloadFrame.class);

    private final Post post;

    private JTextField pathText, widthText, heightText;
    private JComboBox<String> formatComboBox;
    private JCheckBox sepiaCheckbox, blurCheckbox;
    private JButton downloadButton, browseButton;

    public PostImageDownloadFrame(Post post) {
        super("AADBDT - Download post");
        this.post = post;
    }

    @Override
    protected JPanel buildRoot() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel pathPanel = new JPanel(new BorderLayout(5, 5));
        pathPanel.setBorder(new TitledBorder("Download Location"));
        pathText = new JTextField(System.getProperty("user.home") + File.separator + "Desktop" + File.separator + "exported_post.png");
        browseButton = new JButton("...");
        browseButton.addActionListener(e -> selectFileLocation());
        pathPanel.add(pathText, BorderLayout.CENTER);
        pathPanel.add(browseButton, BorderLayout.EAST);

        JPanel settingsPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        settingsPanel.setBorder(new TitledBorder("Image Settings"));

        widthText = new JTextField("800");
        heightText = new JTextField("600");
        formatComboBox = new JComboBox<>(new String[]{"PNG", "JPG", "BMP"});

        settingsPanel.add(new JLabel("Width (px):"));
        settingsPanel.add(widthText);
        settingsPanel.add(new JLabel("Height (px):"));
        settingsPanel.add(heightText);
        settingsPanel.add(new JLabel("Format:"));
        settingsPanel.add(formatComboBox);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 5));
        filterPanel.setBorder(new TitledBorder("Filters"));
        sepiaCheckbox = new JCheckBox("Apply Sepia");
        blurCheckbox = new JCheckBox("Apply Blur");
        filterPanel.add(sepiaCheckbox);
        filterPanel.add(blurCheckbox);

        downloadButton = new JButton("Process and Download");
        downloadButton.setFont(new Font("SansSerif", Font.BOLD, 13));
        downloadButton.addActionListener(e -> download());

        JPanel centerContainer = new JPanel(new GridLayout(2, 1, 0, 10));
        centerContainer.add(settingsPanel);
        centerContainer.add(filterPanel);

        root.add(pathPanel, BorderLayout.NORTH);
        root.add(centerContainer, BorderLayout.CENTER);
        root.add(downloadButton, BorderLayout.SOUTH);

        return root;
    }

    private void selectFileLocation() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            pathText.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    private void download() {
        ImageBuilder ib = new ImageBuilder(post.getImageIcon().getImage());

        if (sepiaCheckbox.isSelected()) {
            ib.getStrategies().add(new PostImageSepiaFilterStrategy());
        }
        if (blurCheckbox.isSelected()) {
            ib.getStrategies().add(new PostImageBlurFilterStrategy());
        }
        ib.getStrategies().add(new PostImageResizeStrategy(Integer.parseInt(widthText.getText()), Integer.parseInt(heightText.getText())));

        try {
            ib.process();
            ib.writeToFile(new File(pathText.getText()), (String) formatComboBox.getSelectedItem());

            LOGGER.info("Saved image to {}", pathText.getText());

            log(EnumLogAction.DOWNLOAD_POST, sessionUser, post.getId().toString());

            dispose();
        } catch (Exception ex) {
            LOGGER.error("Failed to save image", ex);
        }
    }

    @Override
    protected void launch0() {
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }
}