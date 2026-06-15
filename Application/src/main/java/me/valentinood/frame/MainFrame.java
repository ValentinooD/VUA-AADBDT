package me.valentinood.frame;

import me.valentinood.core.ApplicationFrame;
import me.valentinood.frame.admin.AdminUsersListFrame;
import me.valentinood.frame.components.PostListComponent;
import me.valentinood.frame.post.UploadPostFrame;
import me.valentinood.frame.post.ViewPostFrame;
import me.valentinood.model.Post;
import me.valentinood.model.log.LogEntry;
import me.valentinood.repository.IPostRepository;
import me.valentinood.repository.RepositoryFactory;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class MainFrame extends ApplicationFrame {
    private final IPostRepository postRepository;

    private PostListComponent postList;
    private JButton uploadButton;
    private JMenuItem quitMenuItem;
    private JMenuItem userListMenuItem;

    public MainFrame() {
        super("AADBDT Project Assignment");
        this.postRepository = RepositoryFactory.getPostRepository();
    }

    @Override
    protected JPanel buildRoot() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel navPanel = new JPanel(new BorderLayout());

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        JTextField searchField = new JTextField(12);
        JButton searchButton = new JButton("Search");
        searchPanel.add(searchField);
        searchPanel.add(searchButton);

        JButton profileButton = new JButton(sessionUser.getUsername());

        navPanel.add(searchPanel, BorderLayout.WEST);
        navPanel.add(profileButton, BorderLayout.EAST);

        postList = new PostListComponent(this.postRepository);
        postList.loadBatch();

        JScrollPane scrollPane = new JScrollPane(postList);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        JPanel bottomPanel = new JPanel(new GridLayout(1, 1));
        uploadButton = new JButton("Upload New Post");
        bottomPanel.add(uploadButton);

        root.add(navPanel, BorderLayout.NORTH);
        root.add(scrollPane, BorderLayout.CENTER);
        root.add(bottomPanel, BorderLayout.SOUTH);

        createMenu();

        return root;
    }

    @Override
    protected void launch0() {
        setupEvents();

        setSize(700, 1200);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void createMenu() {
        JMenuBar menuBar = new JMenuBar();

        JMenu general = new JMenu("General");
        JMenu adminMenu = new JMenu("Administrator");

        quitMenuItem = new JMenuItem("Quit");
        general.add(quitMenuItem);

        // Admin components
        userListMenuItem = new JMenuItem("Users list");
        adminMenu.add(userListMenuItem);

        // Add to menu bar
        menuBar.add(general);
        if (sessionUser.isAdministrator()) {
            menuBar.add(adminMenu);
        }

        this.setJMenuBar(menuBar);
    }

    private void setupEvents() {
        uploadButton.addActionListener(actionEvent -> {
            UploadPostFrame upf = new UploadPostFrame(sessionUser);
            upf.asChildOf(MainFrame.this);
            upf.launch();

            upf.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    postList.loadBatch();
                }
            });
        });

        postList.addListSelectionListener(listSelectionEvent -> {
            Post post = ((PostListComponent) listSelectionEvent.getSource()).getSelectedValue();

            if (post == null) {
                return;
            }

            ViewPostFrame vpf = new ViewPostFrame(post);
            vpf.asChildOf(MainFrame.this);
            vpf.launch();
        });

        quitMenuItem.addActionListener(e -> dispose());

        userListMenuItem.addActionListener(actionEvent -> {
            AdminUsersListFrame aulf = new AdminUsersListFrame();
            aulf.asChildOf(MainFrame.this);
            aulf.launch();
        });
    }
}
