package me.valentinood.authentication;

import me.valentinood.logging.ActionLogger;
import me.valentinood.model.enums.EnumAuthType;
import me.valentinood.model.User;
import me.valentinood.model.authentication.AuthResult;
import me.valentinood.model.enums.EnumLogAction;
import me.valentinood.repository.IUserRepository;
import me.valentinood.repository.RepositoryFactory;

import java.util.Optional;

public final class AuthService {
    private final IUserRepository userRepository = RepositoryFactory.getUserRepository();
    private final ActionLogger actionLogger = new ActionLogger(getClass());

    private AuthService() {
    }

    public AuthResult authenticate(String username, String password) {
        Optional<User> opt = userRepository.getUser(username);
        if (opt.isEmpty()) {
            return new AuthResult(AuthResult.Result.FAIL, null, "User not found");
        }
        User user = opt.get();

        if (user.getAuthType() == EnumAuthType.LOCAL) {
            if (user.getUserAuthLocal().getPassword().equals(password)) {
                return new AuthResult(AuthResult.Result.SUCCESS, user);
            } else {
                return new AuthResult(AuthResult.Result.FAIL, user, "Incorrect password");
            }
        } else if (user.getAuthType() == EnumAuthType.OAUTH) {
            return new AuthResult(AuthResult.Result.FAIL, user, "This user can only be authenticated through OAuth.");
        } else {
            return new AuthResult(AuthResult.Result.ERROR, null, "Unsupported authentication type");
        }
    }

    public boolean registerUser(User user) {
        if (userRepository.doesUserExist(user)) {
            return false;
        }

        actionLogger.log(EnumLogAction.REGISTER, user, user.toString(), user.getPackageType().name());
        return userRepository.registerUser(user);
    }

    private static final AuthService instance = new AuthService();
    public static AuthService getInstance() {
        return instance;
    }
}
