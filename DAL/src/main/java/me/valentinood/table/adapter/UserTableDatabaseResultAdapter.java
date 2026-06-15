package me.valentinood.table.adapter;

import me.valentinood.model.enums.EnumAuthType;
import me.valentinood.model.enums.EnumPackageType;
import me.valentinood.model.enums.EnumUserType;
import me.valentinood.core.database.adapter.DatabaseResultAdapter;
import me.valentinood.model.User;

import java.sql.ResultSet;
import java.sql.SQLException;

public class UserTableDatabaseResultAdapter implements DatabaseResultAdapter<User> {
    @Override
    public User adapt(ResultSet set) throws SQLException {
        return new User(
                set.getInt(1),
                set.getString(2),
                set.getString(3),
                EnumUserType.values()[set.getInt(4)],
                EnumPackageType.values()[set.getInt(5)],
                EnumAuthType.values()[set.getInt(6)]
        );
    }
}