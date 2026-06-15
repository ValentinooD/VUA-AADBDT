package me.valentinood.model.authentication.oauth;

public class OAuthUser {
    private final String userId;
    private final String email;
    private final String name;
    private final String username;

    public OAuthUser(String userId, String email, String name, String username) {
        this.userId = userId;
        this.email = email;
        this.name = name;
        this.username = username;
    }

    public String getId() {
        return userId;
    }

    public String getEmail() {
        return email;
    }

    public String getName() {
        return name;
    }

    public String getUsername() {
        return username;
    }

}
