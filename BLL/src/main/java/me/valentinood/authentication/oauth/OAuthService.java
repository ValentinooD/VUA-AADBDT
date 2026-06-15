package me.valentinood.authentication.oauth;

import me.valentinood.authentication.oauth.providers.GitHubOAuthProvider;
import me.valentinood.authentication.oauth.providers.GoogleOAuthProvider;
import me.valentinood.model.authentication.oauth.OAuthResult;
import me.valentinood.model.enums.EnumOAuthProviderType;

import java.util.concurrent.CompletableFuture;

public class OAuthService {

    public CompletableFuture<OAuthResult> authenticate(EnumOAuthProviderType type) {
        return CompletableFuture.supplyAsync(() -> {
            OAuthProvider provider = getProvider(type);
            if  (provider == null) {
                throw new UnsupportedOperationException("Unsupported OAuthProvider : " + type.name());
            }
            return provider.authenticate();
        });
    }

    private OAuthProvider getProvider(EnumOAuthProviderType type) {
        switch (type) {
            case GITHUB -> { return new GitHubOAuthProvider(); }
            case GOOGLE -> { return new GoogleOAuthProvider(); }
            default -> { return null; }
        }
    }

    private static final OAuthService instance;
    static {
        instance = new OAuthService();
    }
    public static OAuthService getInstance() {
        return instance;
    }
}
