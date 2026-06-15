package me.valentinood.image.strategy;

import net.coobird.thumbnailator.Thumbnails;

import java.awt.image.BufferedImage;

public class PostImageResizeStrategy implements IPostImageProcessingStrategy {
    private final int width;
    private final int height;

    public PostImageResizeStrategy(int width, int height) {
        this.width = width;
        this.height = height;
    }

    @Override
    public BufferedImage apply(BufferedImage image) throws Exception {
        return Thumbnails.of(image).size(width, height).asBufferedImage();
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null) return false;
        return this.getClass().equals(obj.getClass());
    }

    @Override
    public int hashCode() {
        return 0;
    }
}
