package me.valentinood.table;

import me.valentinood.core.database.Table;
import me.valentinood.model.User;
import me.valentinood.model.authentication.UserAuthLocal;
import me.valentinood.table.adapter.UserAuthLocalDatabaseResultAdapter;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserAuthLocalTable extends Table<UserAuthLocal> {
    public UserAuthLocalTable() {
        super("user_auth_local", new UserAuthLocalDatabaseResultAdapter());
    }

    public void insertAuth(User user) throws SQLException {
        try (PreparedStatement statement = getConnection().prepareStatement(
                "insert into " + table + " values (?, ?)", PreparedStatement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, user.getId());
            statement.setString(2, user.getUserAuthLocal().getPassword());

            execute(statement);

            ResultSet rs = statement.getGeneratedKeys();
            if (rs.next()) {
                user.getUserAuthLocal().setId(rs.getInt(1));
            }
        }
    }
}
