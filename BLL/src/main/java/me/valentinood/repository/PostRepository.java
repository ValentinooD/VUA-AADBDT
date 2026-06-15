package me.valentinood.repository;

import me.valentinood.image.ImageFile;
import me.valentinood.model.Post;
import me.valentinood.model.User;
import me.valentinood.table.PostTable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

class PostRepository implements IPostRepository {
    private static final Logger LOGGER = LoggerFactory.getLogger(PostRepository.class);
    private final PostTable postTable;
    private final IUserRepository userRepository;

    public PostRepository(PostTable postTable, IUserRepository userRepository) {
        this.postTable = postTable;
        this.userRepository = userRepository;
    }

    @Override
    public boolean update(Post post) {
        try {
            LOGGER.info("Post is already saved: {}", post.getImageFile().isSaved());

            postTable.update(post);

            return true;
        } catch (SQLException ex) {
            LOGGER.error("Failed to save post", ex);
            return false;
        }
    }

    @Override
    public boolean uploadPost(Post post) throws RuntimeException {
        try {
            ImageFile file = new ImageFile(new File(post.getImagePath()));
            if (!file.isReady()) {
                throw new IllegalStateException("Image that is to be uploaded can't be accessed.");
            }

            if (post.getUser().isGuest()) {
                throw new IllegalStateException("Guest users can't upload posts!");
            }

            File saved = file.save();

            post.setImagePath(saved.getAbsolutePath());

            postTable.insertPost(post);
            return true;
        } catch (SQLException | IOException | NoSuchAlgorithmException ex) {
            LOGGER.error("Failed to upload post", ex);
            return false;
        }
    }

    @Override
    public List<Post> getAll() {
        try {
            return attachUsers(postTable.getAll());
        } catch (SQLException ex) {
            LOGGER.error("Failed to execute getAll()", ex);
            return new ArrayList<>();
        }
    }

    @Override
    public List<Post> getBatch(int batch, int size) {
        try {
            return attachUsers(postTable.getAllBatched(batch * size, size));
        } catch (SQLException ex) {
            LOGGER.error("Failed to execute getAllBatched() with batch " + batch + " and size " + size, ex);
            return new ArrayList<>();
        }
    }

    @Override
    public List<Post> getAllFor(User user) {
        try {
            return attachUsers(postTable.getAllFor(user.getId()));
        } catch (SQLException ex) {
            LOGGER.error("Failed to execute getAllFor()", ex);
            return new ArrayList<>();
        }
    }

    @Override
    public Optional<Post> getById(int id) {
        try {
            Optional<Post> opt = postTable.get(id);
            opt.ifPresent(post -> post.setUser(userRepository.getUser(post.getUserId()).get()));
            return opt;
        } catch (SQLException ex) {
            LOGGER.error("Failed to getById()", ex);
            return Optional.empty();
        }
    }

    @Override
    public boolean delete(Post post) {
        try {
            postTable.delete(post.getId());

            post.getImageFile().delete();

            return true;
        } catch (SQLException | IOException ex) {
            LOGGER.error("Failed to delete post", ex);
            return false;
        }
    }

    private List<Post> attachUsers(List<Post> list) {
        return list.stream().map(p -> p.setUser(userRepository.getUser(p.getUserId()).get())).toList();
    }
}
