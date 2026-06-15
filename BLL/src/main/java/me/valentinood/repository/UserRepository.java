package me.valentinood.repository;

import me.valentinood.model.enums.EnumAuthType;
import me.valentinood.model.User;
import me.valentinood.model.authentication.UserAuthLocal;
import me.valentinood.model.authentication.UserAuthOAuth;
import me.valentinood.table.UserAuthLocalTable;
import me.valentinood.table.UserAuthOAuthTable;
import me.valentinood.table.UserTable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

class UserRepository implements IUserRepository {
    private static final Logger LOGGER = LoggerFactory.getLogger(UserRepository.class);

    private final UserTable userTable;
    private final UserAuthLocalTable userAuthLocalTable;
    private final UserAuthOAuthTable userAuthOAuthTable;

    public UserRepository(UserTable userTable, UserAuthLocalTable userAuthLocalTable, UserAuthOAuthTable userAuthOAuthTable) {
        this.userTable = userTable;
        this.userAuthLocalTable = userAuthLocalTable;
        this.userAuthOAuthTable = userAuthOAuthTable;
    }

    @Override
    public boolean registerUser(User user) {
        try {
            userTable.insertUser(user);

            if (user.getAuthType() == EnumAuthType.LOCAL) {
                userAuthLocalTable.insertAuth(user);

            } else if (user.getAuthType() == EnumAuthType.OAUTH) {
                userAuthOAuthTable.insertAuth(user);

            } else {
                throw new UnsupportedOperationException("Unsupported auth type: " + user.getAuthType());
            }

            return true;
        } catch (SQLException ex) {
            LOGGER.error("Could not register user", ex);
            return false;
        }
    }

    @Override
    public void save(User user) {
        try {
            userTable.save(user);
            // TODO: save password
        } catch (SQLException ex) {
            LOGGER.error("Could not save user", ex);
        }
    }

    @Override
    public List<User> getAll() {
        try {
            List<User> list = userTable.getAll();
            for (User user : list) {
                fillAuthentication(user);
            }
            return list;
        } catch (SQLException ex) {
            LOGGER.error("Failed to getAll()", ex);
            return new ArrayList<>();
        }
    }

    @Override
    public Optional<User> getUser(int id) {
        try {
            Optional<User> opt = userTable.get(id);
            if (opt.isPresent()) {
                fillAuthentication(opt.get());
            }
            return opt;
        } catch (SQLException ex) {
            LOGGER.error("Could not get user", ex);
            return Optional.empty();
        }
    }

    @Override
    public Optional<User> getUser(String username) {
        try {
            Optional<User> opt = userTable.getUser(username);
            if (opt.isPresent()) {
                fillAuthentication(opt.get());
            }
            return opt;
        } catch (SQLException ex) {
            LOGGER.error("Could not get user", ex);
            return Optional.empty();
        }
    }

    private void fillAuthentication(User user) throws SQLException {
        if (user.getAuthType() == EnumAuthType.LOCAL) {
            Optional<UserAuthLocal> ual = userAuthLocalTable.get(user.getId());
            if (ual.isEmpty()) {
                throw new RuntimeException("UserAuthLocal data for " + user.getId() + " does not exist. Auth type is " + user.getAuthType());
            }
            user.setUserAuthLocal(ual.get());
        } else if (user.getAuthType() == EnumAuthType.OAUTH) {
            Optional<UserAuthOAuth> uao = userAuthOAuthTable.get(user.getId());
            if (uao.isEmpty()) {
                throw new RuntimeException("UserAuthOAuth data for " + user.getId() + " does not exist. Auth type is " + user.getAuthType());
            }
            user.setUserAuthOAuth(uao.get());
        } else {
            throw new UnsupportedOperationException("Unsupported auth type: " + user.getAuthType());
        }
    }

    @Override
    public boolean doesUserExist(User user) {
        try {
            if (user.getAuthType() == EnumAuthType.LOCAL) {
                return userAuthLocalTable.get(user.getId()).isPresent();
            } else if (user.getAuthType() == EnumAuthType.OAUTH) {
                return isAlreadyRegisteredWithOAuth(user.getUserAuthOAuth().getIdFromProvider());
            }
        } catch (SQLException ex) {
           throw new RuntimeException(ex);
        }
        return false;
    }

    @Override
    public boolean isAlreadyRegisteredWithOAuth(String userIdFromProvider) {
        try {
            return userAuthOAuthTable.getByProviderId(userIdFromProvider).isPresent();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<User> getUserFromProviderBy(String providerId) {
        try {
            Optional<UserAuthOAuth> uau = userAuthOAuthTable.getByProviderId(providerId);
            if (uau.isEmpty()) {
                return Optional.empty();
            }

            return userTable.get(uau.get().getId());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
