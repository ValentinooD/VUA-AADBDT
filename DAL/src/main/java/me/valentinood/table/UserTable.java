package me.valentinood.table;

import me.valentinood.core.database.Table;
import me.valentinood.model.User;
import me.valentinood.table.adapter.UserTableDatabaseResultAdapter;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class UserTable extends Table<User> {
    private static final String STATEMENT_SELECT_USER_BY_NAME = "select * from users where username = ?";
    private static final String STATEMENT_UPDATE_USER = "UPDATE users SET name=?, username=?, userType=?, userPackage=?, authType=? WHERE id=?";
    private static final String STATEMENT_INSERT_USER = "insert into users (name, username, userType, userPackage, authType) values (?, ?, ?, ?, ?)";

    public UserTable() {
        super("users", new UserTableDatabaseResultAdapter());
    }

    public Optional<User> getUser(String username) throws SQLException {
        try (PreparedStatement statement = getConnection().prepareStatement(STATEMENT_SELECT_USER_BY_NAME)) {
            statement.setString(1, username);

            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                User user = adapter.adapt(resultSet);
                return Optional.of(user);
            }
            return Optional.empty();
        }
    }

    public void insertUser(User user) throws SQLException {
        try (PreparedStatement statement = getConnection().prepareStatement(STATEMENT_INSERT_USER, PreparedStatement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, user.getName());
            statement.setString(2, user.getUsername());
            statement.setInt(3, user.getUserType().ordinal());
            statement.setInt(4, user.getPackageType().ordinal());
            statement.setInt(5, user.getAuthType().ordinal());

            execute(statement);

            ResultSet rs = statement.getGeneratedKeys();
            if (rs.next()) {
                user.setId(rs.getInt(1));
            }
        }
    }

    public void save(User user) throws SQLException {
        try (PreparedStatement statement = getConnection().prepareStatement(STATEMENT_UPDATE_USER)) {
            statement.setString(1, user.getName());
            statement.setString(2, user.getUsername());
            statement.setInt(3, user.getUserType().ordinal());
            statement.setInt(4, user.getPackageType().ordinal());
            statement.setInt(5, user.getAuthType().ordinal());
            statement.setInt(6, user.getId());

            execute(statement);
        }
    }
}
