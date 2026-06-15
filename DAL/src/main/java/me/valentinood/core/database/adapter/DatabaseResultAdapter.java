package me.valentinood.core.database.adapter;

import java.sql.ResultSet;
import java.sql.SQLException;

public interface DatabaseResultAdapter<T> {
    T adapt(ResultSet set) throws SQLException;
}
