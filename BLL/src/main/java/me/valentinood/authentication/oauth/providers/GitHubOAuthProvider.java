package me.valentinood.authentication.oauth.providers;

import com.github.scribejava.apis.GitHubApi;
import com.github.scribejava.core.builder.ServiceBuilder;
import com.github.scribejava.core.model.OAuth2AccessToken;
import com.github.scribejava.core.model.OAuthRequest;
import com.github.scribejava.core.model.Response;
import com.github.scribejava.core.model.Verb;
import com.github.scribejava.core.oauth.OAuth20Service;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import me.valentinood.model.enums.EnumOAuthProviderType;
import me.valentinood.authentication.oauth.OAuthCallbackServer;
import me.valentinood.authentication.oauth.OAuthProvider;
import me.valentinood.model.authentication.oauth.OAuthResult;
import me.valentinood.model.authentication.oauth.OAuthUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.*;
import java.net.URI;

public class GitHubOAuthProvider implements OAuthProvider {
    private static final Logger LOGGER = LoggerFactory.getLogger(GitHubOAuthProvider.class);

    @Override
    public EnumOAuthProviderType type() {
        return EnumOAuthProviderType.GOOGLE;
    }

    @Override
    public OAuthResult authenticate() {
        OAuth20Service service = new ServiceBuilder(System.getProperty("oauth.github.key"))
                .apiSecret(System.getProperty("oauth.github.secret"))
                .callback("http://localhost:8080/callback")
                .build(GitHubApi.instance());

        OAuthUser user = null;
        try {
            OAuthCallbackServer server = new OAuthCallbackServer(8080);
            server.start();

            Desktop.getDesktop().browse(new URI(service.getAuthorizationUrl()));

            while (server.getReturnCode() == null) {
                Thread.sleep(100);
            }

            String code = server.getReturnCode();

            user = finishLogin(service, code);
        } catch (Exception ex) {
            LOGGER.error("Could not authenticate", ex);
            return new OAuthResult(false, type(), null, ex.getMessage());
        }

        return new OAuthResult(true, type(), user, null);
    }

    @Override
    public OAuthUser finishLogin(OAuth20Service service, String code) throws Exception {
        OAuth2AccessToken token = service.getAccessToken(code);

        OAuthRequest request = new OAuthRequest(Verb.GET, "https://api.github.com/user");
        service.signRequest(token, request);

        try (Response response = service.execute(request)) {
            String jsonBody = response.getBody();

            LOGGER.info("Full JSON: {}", jsonBody);

            JsonObject profile = JsonParser.parseString(jsonBody).getAsJsonObject();

            String userName = profile.has("name") && !profile.get("name").isJsonNull()
                    ? profile.get("name").getAsString()
                    : profile.get("login").getAsString();

            return new OAuthUser(profile.get("id").getAsString(),null, userName, userName);
        }
    }
}
