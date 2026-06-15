package me.valentinood.table;

import me.valentinood.core.database.Table;
import me.valentinood.model.Post;
import me.valentinood.table.adapter.PostTableDatabaseAdapter;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class PostTable extends Table<Post> {
    private static final String STATEMENT_INSERT_POST = "insert into posts (authorId, imagePath, uploadTime, hashtags, description) values (?, ?, ?, ?, ?);";
    private static final String STATEMENT_GET_POST = "select id, authorId, imagePath, uploadTime, hashtags, description from posts where authorId = ?;";
    private static final String STATEMENT_UPDATE_POST = "update posts set authorId=?, imagePath=?, uploadTime=?, hashtags=?, description=? where id=?;";

    public PostTable() {
        super("posts", new PostTableDatabaseAdapter());
    }

    public void insertPost(Post post) throws SQLException {
        try (PreparedStatement statement = getConnection().prepareStatement(STATEMENT_INSERT_POST, PreparedStatement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, post.getUser().getId());
            statement.setString(2, post.getImagePath());
            statement.setString(3, post.getUploadTime().toString());
            statement.setString(4, post.getHashTags());
            statement.setString(5, post.getDescription());

            execute(statement);

            ResultSet rs = statement.getGeneratedKeys();
            if (rs.next()) {
                post.setId(rs.getLong(1));
            }
        }
    }

    public List<Post> getAllFor(int userId) throws SQLException {
        try (PreparedStatement statement = getConnection().prepareStatement(STATEMENT_GET_POST)) {
            statement.setInt(1, userId);
            return query(statement);
        }
    }

    public void update(Post post) throws SQLException {
        try (PreparedStatement statement = getConnection().prepareStatement(STATEMENT_UPDATE_POST)) {
            statement.setInt(1, post.getUserId());
            statement.setString(2, post.getImagePath());
            statement.setString(3, post.getUploadTime().toString());
            statement.setString(4, post.getHashTags());
            statement.setString(5, post.getDescription());
            statement.setLong(6, post.getId());

            execute(statement);
        }
    }
}
