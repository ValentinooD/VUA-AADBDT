package me.valentinood.table.adapter;

import me.valentinood.model.enums.EnumOAuthProviderType;
import me.valentinood.core.database.adapter.DatabaseResultAdapter;
import me.valentinood.model.authentication.UserAuthOAuth;

import java.sql.ResultSet;
import java.sql.SQLException;

public class UserAuthOAuthDatabaseResultAdapter implements DatabaseResultAdapter<UserAuthOAuth> {
    @Override
    public UserAuthOAuth adapt(ResultSet set) throws SQLException {
        return new UserAuthOAuth(
                set.getInt(1),
                EnumOAuthProviderType.values()[set.getInt(2)],
                set.getString(3)
        );
    }
}