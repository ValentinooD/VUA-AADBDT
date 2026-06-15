package me.valentinood.frame.admin;

import me.valentinood.core.ApplicationFrame;
import me.valentinood.model.User;
import me.valentinood.repository.IUserRepository;
import me.valentinood.repository.RepositoryFactory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Optional;

public class AdminUsersListFrame extends ApplicationFrame {

    private final IUserRepository userRepository = RepositoryFactory.getUserRepository();

    private User selectedUser = null;

    private JTable userTable;
    private DefaultTableModel tableModel;

    private JLabel lblId, lblName, lblUsername, lblUserType, lblPackageType, lblAuthType;
    private JButton editButton;

    public AdminUsersListFrame() {
        super("AADBDT Administrator - Users manager");
    }

    @Override
    protected JPanel buildRoot() {
        JPanel root = new JPanel(new BorderLayout());

        JPanel headerPanel = new JPanel(new BorderLayout(15, 0));
        JPanel infoGrid = new JPanel(new GridLayout(2, 3, 20, 5));

        headerPanel.setBorder(new EmptyBorder(8, 8, 24, 8));

        lblId = createInfoLabel("ID");
        lblName = createInfoLabel("Name");
        lblUsername = createInfoLabel("Username");
        lblUserType = createInfoLabel("User Type");
        lblPackageType = createInfoLabel("Package");
        lblAuthType = createInfoLabel("Auth Method");

        infoGrid.add(lblId);
        infoGrid.add(lblName);
        infoGrid.add(lblUsername);
        infoGrid.add(lblUserType);
        infoGrid.add(lblPackageType);
        infoGrid.add(lblAuthType);

        editButton = new JButton("Edit");
        editButton.setEnabled(false);
        editButton.setPreferredSize(new Dimension(150, 40));

        headerPanel.add(infoGrid, BorderLayout.CENTER);
        headerPanel.add(editButton, BorderLayout.EAST);

        String[] columnNames = {"ID", "Name", "Username", "User package", "User type"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        userTable = new JTable(tableModel);
        userTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) updateTopBar();
        });

        root.add(headerPanel, BorderLayout.NORTH);
        root.add(new JScrollPane(userTable), BorderLayout.CENTER);

        return root;
    }

    @Override
    protected void launch0() {
        loadData();
        setupEvents();

        setSize(1200, 700);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void loadData() {
        tableModel.setRowCount(0);

        for (User user : userRepository.getAll()) {
            tableModel.addRow(new Object[]{user.getId(), user.getName(), user.getUsername(), user.getPackageType(), user.getUserType()});
        }
    }

    private void setupEvents() {
        editButton.addActionListener(actionEvent -> {
            if (selectedUser == null) {
                return;
            }

            AdminUserEditFrame auef = new AdminUserEditFrame(selectedUser);
            auef.asChildOf(AdminUsersListFrame.this);
            auef.launch();

            auef.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    loadData();
                }
            });
        });
    }

    private void updateTopBar() {
        int row = userTable.getSelectedRow();
        if (row != -1) {
            int id = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
            Optional<User> optUser = userRepository.getUser(id);
            if (optUser.isEmpty()) {
                throw new RuntimeException("Did not find user with id " + id + ", but is displayed in users manager list");
            }

            User user = optUser.get();

            lblId.setText("<html><font color='gray'>ID:</font> <b>" + id + "</b></html>");
            lblName.setText("<html><font color='gray'>Name:</font> <b>" + user.getName() + "</b></html>");
            lblUsername.setText("<html><font color='gray'>Username:</font> <b>" + user.getUsername() + "</b></html>");
            lblPackageType.setText("<html><font color='gray'>Package type:</font> <b>" + user.getPackageType() + "</b></html>");
            lblUserType.setText("<html><font color='gray'>User type:</font> <b>" + user.getUserType() + "</b></html>");
            lblAuthType.setText("<html><font color='gray'>Auth type:</font> <b>" + user.getAuthType() + "</b></html>");

            editButton.setEnabled(true);
            selectedUser = user;
        } else {
            clearTopBar();
        }
    }

    private void clearTopBar() {
        lblId.setText("<html><font color='gray'>ID:</font> -</html>");
        lblName.setText("<html><font color='gray'>Name:</font> -</html>");
        lblUsername.setText("<html><font color='gray'>Username:</font> -</html>");
        lblPackageType.setText("<html><font color='gray'>Package type:</font> -</html>");
        lblUserType.setText("<html><font color='gray'>User type:</font> -</html>");
        lblAuthType.setText("<html><font color='gray'>Auth type:</font> -</html>");

        editButton.setEnabled(false);
    }

    private JLabel createInfoLabel(String key) {
        JLabel label = new JLabel("<html><font color='gray'>" + key + ":</font> <b> - </b></html>");
        label.setFont(new Font("SansSerif", Font.PLAIN, 16));
        return label;
    }
}