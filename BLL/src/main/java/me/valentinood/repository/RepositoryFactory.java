package me.valentinood.repository;

import me.valentinood.core.database.Database;
import me.valentinood.table.*;

public final class RepositoryFactory {

    private static final UserAuthLocalTable userAuthLocalTable;
    private static final UserAuthOAuthTable userAuthOAuthTable;
    private static final UserTable userTable;
    private static final PostTable postTable;
    private static final LogTable logTable;

    private static final IUserRepository userRepository;
    private static final IPostRepository postRepository;
    private static final ILogRepository logRepository;

    static {
        userAuthLocalTable = (UserAuthLocalTable) Database.getInstance().registerTable(new UserAuthLocalTable());
        userAuthOAuthTable = (UserAuthOAuthTable) Database.getInstance().registerTable(new UserAuthOAuthTable());
        userTable = (UserTable) Database.getInstance().registerTable(new UserTable());
        postTable = (PostTable) Database.getInstance().registerTable(new PostTable());
        logTable = (LogTable) Database.getInstance().registerTable(new LogTable());

        userRepository = new UserRepository(userTable, userAuthLocalTable, userAuthOAuthTable);
        postRepository = new PostRepository(postTable, userRepository);
        logRepository = new LogRepository(logTable, userRepository);

    }

    public static IUserRepository getUserRepository() {
        return userRepository;
    }

    public static IPostRepository getPostRepository() {
        return postRepository;
    }

    public static ILogRepository getLogRepository() {
        return logRepository;
    }

    private RepositoryFactory() {
    }
}
