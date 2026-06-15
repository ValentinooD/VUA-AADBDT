package me.valentinood.frame.admin;

import me.valentinood.core.ApplicationFrame;
import me.valentinood.frame.post.ViewPostFrame;
import me.valentinood.model.Post;
import me.valentinood.model.User;
import me.valentinood.model.enums.EnumAuthType;
import me.valentinood.model.enums.EnumPackageType;
import me.valentinood.model.enums.EnumUserType;
import me.valentinood.model.enums.EnumLogAction;
import me.valentinood.model.log.LogEntry;
import me.valentinood.repository.ILogRepository;
import me.valentinood.repository.IPostRepository;
import me.valentinood.repository.IUserRepository;
import me.valentinood.repository.RepositoryFactory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Optional;

public class AdminUserEditFrame extends ApplicationFrame {

    private final IUserRepository userRepository = RepositoryFactory.getUserRepository();
    private final IPostRepository postRepository = RepositoryFactory.getPostRepository();
    private final ILogRepository logRepository = RepositoryFactory.getLogRepository();

    private final User selectedUser;

    private JTextField txtName, txtUsername;
    private JComboBox<EnumUserType> cbUserType;
    private JComboBox<EnumPackageType> cbPackageType;
    private JComboBox<EnumAuthType> cbAuthType;
    private JButton postEditButton, postDeleteButton;

    private JTable postsTable;

    private DefaultTableModel postsModel;
    private DefaultTableModel eventsModel;

    public AdminUserEditFrame(User selectedUser) {
        super("Edit User - " + selectedUser.getUsername());
        this.selectedUser = selectedUser;
    }

    @Override
    protected JPanel buildRoot() {
        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBorder(new EmptyBorder(15, 15, 15, 15));

        root.add(createUserFormPanel(), BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();

        tabbedPane.addTab("User Posts", createPostsTab());
        tabbedPane.addTab("Activity Events", createEventsTab());

        root.add(tabbedPane, BorderLayout.CENTER);

        JButton btnSaveAll = new JButton("Save Profile Changes");
        btnSaveAll.setPreferredSize(new Dimension(0, 40));
        btnSaveAll.addActionListener(e -> saveUser());
        root.add(btnSaveAll, BorderLayout.SOUTH);

        return root;
    }

    private JPanel createUserFormPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(new TitledBorder("User Profile Information"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 8, 4, 8);

        txtName = new JTextField(selectedUser.getName());
        txtUsername = new JTextField(selectedUser.getUsername());
        cbUserType = new JComboBox<>(EnumUserType.values());
        cbUserType.setSelectedItem(selectedUser.getUserType());
        cbPackageType = new JComboBox<>(EnumPackageType.values());
        cbPackageType.setSelectedItem(selectedUser.getPackageType());
        cbAuthType = new JComboBox<>(EnumAuthType.values());
        cbAuthType.setSelectedItem(selectedUser.getAuthType());

        addFormRow(formPanel, "Full Name:", txtName, gbc, 0);
        addFormRow(formPanel, "Username:", txtUsername, gbc, 1);
        addFormRow(formPanel, "User Type:", cbUserType, gbc, 2);
        addFormRow(formPanel, "Package:", cbPackageType, gbc, 3);
        addFormRow(formPanel, "Auth Method:", cbAuthType, gbc, 4);

        cbAuthType.setEnabled(false);

        return formPanel;
    }

    private JPanel createPostsTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        String[] columns = {"ID", "Hashtags", "Description", "Created At"};
        postsModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        postsTable = new JTable(postsModel);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        postEditButton = new JButton("Edit Post");
        postDeleteButton = new JButton("Delete Post");
        postDeleteButton.setForeground(Color.RED);

        actions.add(postEditButton);
        actions.add(postDeleteButton);

        panel.add(new JScrollPane(postsTable), BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createEventsTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        String[] columns = {"Action", "Log"};
        eventsModel = new DefaultTableModel(columns, 0);
        JTable eventsTable = new JTable(eventsModel);

        panel.add(new JScrollPane(eventsTable));

        return panel;
    }

    private void loadData() {
        postsModel.setRowCount(0);
        for (Post post : postRepository.getAllFor(selectedUser)) {
            postsModel.addRow(new Object[]{post.getId(), post.getHashTags(), post.getDescription(), post.getUploadTime().toString()});
        }

        eventsModel.setRowCount(0);
        for (LogEntry entry : logRepository.getAllFor(selectedUser)) {
            eventsModel.addRow(new Object[]{
                    entry.getAction().name(),
                    entry.getText()});
        }
    }

    private void addFormRow(JPanel panel, String label, JComponent comp, GridBagConstraints gbc, int row) {
        gbc.gridy = row;
        gbc.gridx = 0; gbc.weightx = 0.0;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panel.add(comp, gbc);
    }

    @Override
    protected void launch0() {
        loadData();
        setupEvents();

        setSize(1000, 800);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void setupEvents() {
        postEditButton.addActionListener(actionEvent -> {
            int row = postsTable.getSelectedRow();
            if (row != -1) {
                int id = Integer.parseInt(postsModel.getValueAt(row, 0).toString());
                Optional<Post> opt = postRepository.getById(id);
                if (opt.isEmpty()) {
                    throw new RuntimeException("Attempting to view post which is listed but is not found in the database. ID: " + id);
                }

                ViewPostFrame vpf = new ViewPostFrame(opt.get());
                vpf.asChildOf(AdminUserEditFrame.this);
                vpf.launch();

                vpf.addWindowListener(new WindowAdapter() {
                    @Override
                    public void windowClosed(WindowEvent e) {
                        loadData();
                    }
                });
            }
        });
    }

    private void saveUser() {
        selectedUser.setName(txtName.getText());
        selectedUser.setUsername(txtUsername.getText());
        selectedUser.setUserType((EnumUserType) cbUserType.getSelectedItem());
        selectedUser.setPackageType((EnumPackageType) cbPackageType.getSelectedItem());
        selectedUser.setAuthType((EnumAuthType) cbAuthType.getSelectedItem());

        userRepository.save(selectedUser);
        log(EnumLogAction.EDIT_USER, sessionUser, selectedUser.toString());

        JOptionPane.showMessageDialog(this, "Profile updated successfully!");

        dispose();
    }
}