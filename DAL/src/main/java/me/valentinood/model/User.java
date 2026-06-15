package me.valentinood.model;

import me.valentinood.model.enums.EnumAuthType;
import me.valentinood.model.enums.EnumPackageType;
import me.valentinood.model.enums.EnumUserType;
import me.valentinood.model.authentication.UserAuthLocal;
import me.valentinood.model.authentication.UserAuthOAuth;

public class User {
    private Integer id;
    private String name;
    private String username;
    private EnumUserType userType;
    private EnumPackageType packageType;

    private EnumAuthType authType;
    private UserAuthLocal userAuthLocal;
    private UserAuthOAuth userAuthOAuth;

    public User(String username, EnumUserType userType, EnumPackageType packageType) {
        this.username = username;
        this.userType = userType;
        this.packageType = packageType;
    }

    public User(Integer id, String name, String username, EnumUserType userType, EnumPackageType packageType, EnumAuthType authType) {
        this.id = id;
        this.name = name;
        this.username = username;
        this.userType = userType;
        this.packageType = packageType;
        this.authType = authType;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public EnumUserType getUserType() {
        return userType;
    }

    public void setUserType(EnumUserType userType) {
        this.userType = userType;
    }

    public EnumPackageType getPackageType() {
        return packageType;
    }

    public void setPackageType(EnumPackageType packageType) {
        this.packageType = packageType;
    }

    public EnumAuthType getAuthType() {
        return authType;
    }

    public void setAuthType(EnumAuthType authType) {
        this.authType = authType;
    }

    public UserAuthLocal getUserAuthLocal() {
        return userAuthLocal;
    }

    public void setUserAuthLocal(UserAuthLocal userAuthLocal) {
        this.userAuthLocal = userAuthLocal;
    }

    public UserAuthOAuth getUserAuthOAuth() {
        return userAuthOAuth;
    }

    public void setUserAuthOAuth(UserAuthOAuth userAuthOAuth) {
        this.userAuthOAuth = userAuthOAuth;
    }

    public boolean isGuest() {
        return authType == EnumAuthType.GUEST || userType == EnumUserType.GUEST;
    }

    public boolean isAdministrator() {
        return userType == EnumUserType.ADMINISTRATOR;
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", authType=" + authType +
                '}';
    }
}
