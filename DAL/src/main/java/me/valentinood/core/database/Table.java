package me.valentinood.core.database;

import me.valentinood.core.database.adapter.DatabaseResultAdapter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Table<T> {
    private static final Logger LOGGER = LoggerFactory.getLogger(Table.class);
    protected final String table;

    protected Database database = Database.getInstance();
    protected DatabaseResultAdapter<T> adapter;

    public Table(String table, DatabaseResultAdapter<T> adapter) {
        this.table = table;
        this.adapter = adapter;
    }

    public List<T> getAll() throws SQLException {
        return query(database.getConnection().prepareStatement("select * from " + table + " order by id desc"));
    }

    public List<T> getAllBatched(int offset, int limit) throws SQLException {
        return query(database.getConnection().prepareStatement("select * from " + table + " order by id desc limit " + limit + " offset " + offset));
    }

    public void delete(Long id) throws SQLException {
        try (PreparedStatement statement = getConnection().prepareStatement("delete from " + table + " where id = ?")) {
            statement.setLong(1, id);
            execute(statement);
        }
    }

    public Optional<T> get(int id) throws SQLException {
        try (PreparedStatement statement = database.getConnection().prepareStatement("select * from " + table + " where id = ?")) {
            statement.setInt(1, id);

            List<T> list = query(statement);
            if  (list.isEmpty()) {
                return Optional.empty();
            }
            return Optional.of(list.getFirst());
        }
    }

    public List<T> query(PreparedStatement statement) throws SQLException {
//        LOGGER.info(statement.toString());

        statement.setFetchSize(1000);
        ResultSet set = statement.executeQuery();
        List<T> list = new ArrayList<>();

        while (set.next()) {
            list.add(adapter.adapt(set));
        }

        return list;
    }

    public void execute(PreparedStatement statement) throws SQLException {
//        LOGGER.info(statement.toString());
        statement.executeUpdate();
    }

    public Database getDatabase() {
        return database;
    }

    public String getTable() {
        return table;
    }

    public DatabaseResultAdapter<T> getAdapter() {
        return adapter;
    }

    public void setAdapter(DatabaseResultAdapter<T> adapter) {
        this.adapter = adapter;
    }

    public void setDatabase(Database database) {
        this.database = database;
    }

    public Connection getConnection() throws SQLException {
        return database.getConnection();
    }
}
