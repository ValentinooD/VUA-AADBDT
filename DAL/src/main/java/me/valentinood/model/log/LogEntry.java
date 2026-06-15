package me.valentinood.model.log;

import me.valentinood.model.User;
import me.valentinood.model.enums.EnumLogAction;

public class LogEntry {
    private Integer id;
    private final String clazz;
    private final Integer userId;
    private final EnumLogAction action;
    private final String text;

    private User user;

    public LogEntry(Integer id, String clazz, Integer userId, EnumLogAction action, String text) {
        this.id = id;
        this.clazz = clazz;
        this.userId = userId;
        this.action = action;
        this.text = text;
    }

    public LogEntry(String clazz, Integer userId, EnumLogAction action, String text) {
        this.clazz = clazz;
        this.userId = userId;
        this.action = action;
        this.text = text;
    }

    public Integer getId() {
        return id;
    }

    public String getClazz() {
        return clazz;
    }

    public Integer getUserId() {
        return userId;
    }

    public EnumLogAction getAction() {
        return action;
    }

    public String getText() {
        return text;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    @Override
    public String toString() {
        return getText();
    }
}
