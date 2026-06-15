package me.valentinood.table.adapter;


import me.valentinood.core.database.adapter.DatabaseResultAdapter;
import me.valentinood.model.authentication.UserAuthLocal;

import java.sql.ResultSet;
import java.sql.SQLException;

public class UserAuthLocalDatabaseResultAdapter implements DatabaseResultAdapter<UserAuthLocal> {
    @Override
    public UserAuthLocal adapt(ResultSet set) throws SQLException {
        return new UserAuthLocal(
                set.getInt(1),
                set.getString(2)
        );
    }
}