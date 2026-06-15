package me.valentinood.authentication.oauth;

import com.github.scribejava.core.oauth.OAuth20Service;
import me.valentinood.model.authentication.oauth.OAuthResult;
import me.valentinood.model.authentication.oauth.OAuthUser;
import me.valentinood.model.enums.EnumOAuthProviderType;

public interface OAuthProvider {
    EnumOAuthProviderType type();
    OAuthResult authenticate();
    OAuthUser finishLogin(OAuth20Service service, String code) throws Exception;
}
