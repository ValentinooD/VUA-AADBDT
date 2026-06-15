package me.valentinood.model;

import me.valentinood.image.ImageFile;

import javax.swing.*;
import java.io.File;
import java.time.LocalDateTime;

public class Post {
    private Long id;
    private String imagePath;
    private Integer userId;
    private LocalDateTime uploadTime;
    private String hashTags;
    private String description;

    private transient ImageFile imageFile;
    private transient ImageIcon imageIcon;
    private transient User user;

    public Post(String imagePath, User user, String hashTags, String description) {
        this.imagePath = imagePath;
        this.user = user;
        this.uploadTime = LocalDateTime.now();
        this.hashTags = hashTags;
        this.description = description;
    }

    public Post(Long id, String imagePath, Integer userId, LocalDateTime uploadTime, String hashTags, String description) {
        this.id = id;
        this.imagePath = imagePath;
        this.userId = userId;
        this.uploadTime = uploadTime;
        this.hashTags = hashTags;
        this.description = description;
    }

    public ImageIcon getImageIcon() {
        if (imageIcon == null) {
            imageIcon = new ImageIcon(new File(imagePath).getAbsolutePath());
        }
        return imageIcon;
    }

    public ImageFile getImageFile() {
        if (imageFile == null) {
            imageFile = new ImageFile(new File(imagePath));
        }
        return imageFile;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public LocalDateTime getUploadTime() {
        return uploadTime;
    }

    public void setUploadTime(LocalDateTime uploadTime) {
        this.uploadTime = uploadTime;
    }

    public String getHashTags() {
        return hashTags;
    }

    public void setHashTags(String hashTags) {
        this.hashTags = hashTags;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public User getUser() {
        return user;
    }

    public Post setUser(User user) {
        this.user = user;
        return this;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public boolean isOwner(User user) {
        return userId.equals(user.getId());
    }
}
