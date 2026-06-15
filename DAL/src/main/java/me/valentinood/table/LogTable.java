package me.valentinood.table;

import me.valentinood.core.database.Table;
import me.valentinood.model.log.LogEntry;
import me.valentinood.table.adapter.LogTableDatabaseAdapter;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class LogTable extends Table<LogEntry> {
    private static final String STATEMENT_GET_ALL_FOR_USER_ID = "select id, class, userId, logAction, log from logs where userId=? order by id desc";
    private static final String STATEMENT_INSERT_LOG = "insert into logs (class, userId, logAction, log) VALUES (?, ?, ?, ?);";

    public LogTable() {
        super("logs", new LogTableDatabaseAdapter());
    }

    public List<LogEntry> getAllFor(Integer id) throws SQLException {
        try(PreparedStatement statement = getConnection().prepareStatement(STATEMENT_GET_ALL_FOR_USER_ID)) {
            statement.setInt(1, id);
            return query(statement);
        }
    }

    public LogEntry save(LogEntry entry) throws SQLException {
        try (PreparedStatement statement = getConnection().prepareStatement(STATEMENT_INSERT_LOG, PreparedStatement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, entry.getClazz());
            statement.setInt(2, entry.getUserId());
            statement.setInt(3, entry.getAction().ordinal());
            statement.setString(4, entry.toString());

            execute(statement);

            ResultSet rs = statement.getGeneratedKeys();
            if (rs.next()) {
                entry.setId(rs.getInt(1));
            }
            return entry;
        }
    }
}
