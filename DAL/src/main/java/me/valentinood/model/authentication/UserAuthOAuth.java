package me.valentinood.model.authentication;

import me.valentinood.model.enums.EnumOAuthProviderType;

public class UserAuthOAuth {
    private Integer id;
    private EnumOAuthProviderType provider;
    private String idFromProvider;

    public UserAuthOAuth(Integer id, EnumOAuthProviderType provider, String idFromProvider) {
        this.id = id;
        this.provider = provider;
        this.idFromProvider = idFromProvider;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public EnumOAuthProviderType getProvider() {
        return provider;
    }

    public void setProvider(EnumOAuthProviderType provider) {
        this.provider = provider;
    }

    public String getIdFromProvider() {
        return idFromProvider;
    }

    public void setIdFromProvider(String idFromProvider) {
        this.idFromProvider = idFromProvider;
    }
}
