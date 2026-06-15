package me.valentinood.repository;

import me.valentinood.model.Post;
import me.valentinood.model.User;

import java.util.List;
import java.util.Optional;

public interface IPostRepository {
    boolean uploadPost(Post post) throws RuntimeException;

    List<Post> getAll();
    List<Post> getBatch(int batch, int size);

    List<Post> getAllFor(User user);

    Optional<Post> getById(int id);

    boolean delete(Post post);

    boolean update(Post post);
}
