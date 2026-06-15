package me.valentinood.core.database;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public final class Database {
    private static final Logger LOGGER = LoggerFactory.getLogger(Database.class);

    private final Map<Class<?>, Table<?>> tables;
    private Connection connection;

    private Database() {
        tables = new HashMap<>();
    }

    public <T> T getTable(Class<T> clazz) {
        return (T) tables.get(clazz);
    }

    public Table<?> registerTable(Table<?> table) {
        tables.put(table.getClass(), table);
        return table;
    }

    public Connection getConnection() throws SQLException {
        if (connection == null) {
            connection = DriverManager.getConnection("jdbc:mariadb://localhost:3306/aadbdt", "user", "user");
            LOGGER.info("Created connection to {}", connection.getMetaData().getURL());
        }

        return connection;
    }

    private static  Database instance;
    public static Database getInstance() {
        if (instance == null) {
            instance = new Database();
        }
        return instance;
    }


}
