package me.valentinood.image.strategy;

import me.valentinood.core.strategy.IStrategy;

import java.awt.image.BufferedImage;

public interface IPostImageProcessingStrategy extends IStrategy {
    BufferedImage apply(BufferedImage image) throws Exception;

    boolean equals(Object o);
    int hashCode();
}
