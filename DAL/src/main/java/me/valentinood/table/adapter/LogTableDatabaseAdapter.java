package me.valentinood.table.adapter;

import me.valentinood.core.database.adapter.DatabaseResultAdapter;
import me.valentinood.model.log.LogEntry;
import me.valentinood.model.enums.EnumLogAction;

import java.sql.ResultSet;
import java.sql.SQLException;

public class LogTableDatabaseAdapter implements DatabaseResultAdapter<LogEntry> {
    @Override
    public LogEntry adapt(ResultSet set) throws SQLException {
        return new LogEntry(
                set.getInt(1),
                set.getString(2),
                set.getInt(3),
                EnumLogAction.values()[set.getInt(4)],
                set.getString(5)
        );
    }
}
