package me.valentinood.model.authentication;

import me.valentinood.model.User;

public class AuthResult {
    private final Result result;
    private final User user;
    private final String message;

    public AuthResult(Result result, User user) {
        this(result, user, "No message");
    }

    public AuthResult(Result result, User user, String message) {
        this.result = result;
        this.user = user;
        this.message = message;
    }

    public User getUser() {
        return user;
    }

    public Result getResult() {
        return result;
    }

    public String getMessage() {
        return message;
    }

    public enum Result {
        SUCCESS,
        FAIL,
        ERROR
    }
}
