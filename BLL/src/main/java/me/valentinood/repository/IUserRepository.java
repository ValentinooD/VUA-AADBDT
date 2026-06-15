package me.valentinood.repository;

import me.valentinood.model.User;

import java.util.List;
import java.util.Optional;

public interface IUserRepository {

    boolean registerUser(User user);

    List<User> getAll();
    Optional<User> getUser(int id);
    Optional<User> getUser(String username);

    void save(User user);

    boolean doesUserExist(User user);
    boolean isAlreadyRegisteredWithOAuth(String userIdFromProvider);
    Optional<User> getUserFromProviderBy(String providerId);
}
