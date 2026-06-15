package me.valentinood.model.authentication.oauth;

import me.valentinood.model.enums.EnumOAuthProviderType;

public class OAuthResult {
    private final boolean ok;
    private final EnumOAuthProviderType provider;
    private final OAuthUser user;
    private final String message;

    public OAuthResult(boolean ok, EnumOAuthProviderType provider, OAuthUser user, String message) {
        this.ok = ok;
        this.provider = provider;
        this.user = user;
        this.message = message;
    }

    public boolean isOk() {
        return ok;
    }

    public EnumOAuthProviderType getProvider() {
        return provider;
    }

    public OAuthUser getUser() {
        return user;
    }

    public String getMessage() {
        return message;
    }
}
