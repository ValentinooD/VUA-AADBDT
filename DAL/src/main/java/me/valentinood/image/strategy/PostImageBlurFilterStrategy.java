package me.valentinood.image.strategy;

import me.valentinood.image.strategy.IPostImageProcessingStrategy;

import java.awt.image.BufferedImage;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;

public class PostImageBlurFilterStrategy implements IPostImageProcessingStrategy {
    @Override
    public BufferedImage apply(BufferedImage image) throws Exception {
        float[] matrix = new float[25];
        java.util.Arrays.fill(matrix, 1.0f/25.0f);
        return new ConvolveOp(new Kernel(5, 5, matrix), ConvolveOp.EDGE_NO_OP, null).filter(image, null);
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
