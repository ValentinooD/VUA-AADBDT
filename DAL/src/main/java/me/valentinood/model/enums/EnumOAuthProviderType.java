package me.valentinood.model.enums;

public enum EnumOAuthProviderType {
    GITHUB("GitHub"),
    GOOGLE("Google");

    private final String prettyName;

    EnumOAuthProviderType(String prettyName) {
        this.prettyName = prettyName;
    }

    @Override
    public String toString() {
        return prettyName;
    }
}
