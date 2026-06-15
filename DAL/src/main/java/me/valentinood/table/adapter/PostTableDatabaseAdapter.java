package me.valentinood.table.adapter;

import me.valentinood.core.database.adapter.DatabaseResultAdapter;
import me.valentinood.model.Post;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

public class PostTableDatabaseAdapter implements DatabaseResultAdapter<Post> {
    @Override
    public Post adapt(ResultSet set) throws SQLException {
        LocalDateTime time = LocalDateTime.now();

        return new Post(
                set.getLong(1),
                set.getString(3),
                set.getInt(2),
                time,
                set.getString(5),
                set.getString(6)
        );
    }
}