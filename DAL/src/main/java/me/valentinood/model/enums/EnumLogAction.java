package me.valentinood.model.enums;

public enum EnumLogAction {
    OTHER("{}"),

    LOGIN("Logged in as {}"),
    REGISTER("Registered user {} with package {}"),

    CREATED_POST("User created post with image file at {}."),
    EDITED_POST("User edited post with id {}."),
    DELETED_POST("User deleted post with id {}."),
    DOWNLOAD_POST("User downloaded post {}."),

    EDIT_USER("Admin edited user {}."),
    LOGOUT("Logged out.");

    public static final String PARAM_PLACEHOLDER = "{}";
    private final String formatString;

    EnumLogAction(String formatString) {
        this.formatString = formatString;
    }

    public String getFormatString() {
        return formatString;
    }
}
