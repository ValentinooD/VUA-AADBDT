package me.valentinood.table;

import me.valentinood.core.database.Table;
import me.valentinood.model.User;
import me.valentinood.model.authentication.UserAuthOAuth;
import me.valentinood.table.adapter.UserAuthOAuthDatabaseResultAdapter;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class UserAuthOAuthTable extends Table<UserAuthOAuth> {
    private static final String STATEMENT_SELECT_BY_PROVIDER_ID = "SELECT id, provider, id_from_provider FROM user_auth_oauth WHERE id_from_provider = ?";


    public UserAuthOAuthTable() {
        super("user_auth_oauth", new UserAuthOAuthDatabaseResultAdapter());
    }

    public void insertAuth(User user) throws SQLException {
        try (PreparedStatement statement = getConnection().prepareStatement(
                "insert into " + table + " values (?, ?, ?)", PreparedStatement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, user.getId());
            statement.setInt(2, user.getUserAuthOAuth().getProvider().ordinal());
            statement.setString(3, user.getUserAuthOAuth().getIdFromProvider());

            execute(statement);
            ResultSet rs = statement.getGeneratedKeys();
            if (rs.next()) {
                user.getUserAuthOAuth().setId(rs.getInt(1));
            }
        }
    }

    public Optional<UserAuthOAuth> getByProviderId(String id) throws SQLException {
        try (PreparedStatement statement = getConnection().prepareStatement(STATEMENT_SELECT_BY_PROVIDER_ID)) {
            statement.setString(1, id);
            List<UserAuthOAuth> results = query(statement);
            if (results.isEmpty()) {
                return Optional.empty();
            }

            return Optional.of(results.get(0));
        }
    }
}
