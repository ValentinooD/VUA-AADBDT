package me.valentinood.image.strategy;

import java.awt.*;
import java.awt.image.BufferedImage;

public class PostImageSepiaFilterStrategy implements IPostImageProcessingStrategy {
    @Override
    public BufferedImage apply(BufferedImage image) throws Exception {
        BufferedImage res = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                Color c = new Color(image.getRGB(x, y));
                int r = (int)(c.getRed()*0.393 + c.getGreen()*0.769 + c.getBlue()*0.189);
                int g = (int)(c.getRed()*0.349 + c.getGreen()*0.686 + c.getBlue()*0.168);
                int b = (int)(c.getRed()*0.272 + c.getGreen()*0.534 + c.getBlue()*0.131);
                res.setRGB(x, y, new Color(Math.min(255, r), Math.min(255, g), Math.min(255, b)).getRGB());
            }
        }
        return res;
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
