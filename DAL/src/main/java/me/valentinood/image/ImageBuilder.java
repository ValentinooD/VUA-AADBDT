package me.valentinood.image;

import me.valentinood.image.strategy.IPostImageProcessingStrategy;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

public class ImageBuilder {
    private final Image image;
    private final Set<IPostImageProcessingStrategy> strategies;

    private BufferedImage bufferedImage;

    public ImageBuilder(Image image) {
        this.image = image;
        this.strategies = new HashSet<>();
    }

    public Set<IPostImageProcessingStrategy> getStrategies() {
        return strategies;
    }

    public void process() throws Exception {
        bufferedImage = new BufferedImage(image.getWidth(null), image.getHeight(null), BufferedImage.TYPE_INT_ARGB);

        Graphics2D bGr = bufferedImage.createGraphics();
        bGr.drawImage(image, 0, 0, null);
        bGr.dispose();

        for (IPostImageProcessingStrategy strategy : strategies) {
            bufferedImage = strategy.apply(bufferedImage);
        }
    }

    public void writeToFile(File file, String format) throws IOException {
        ImageIO.write(bufferedImage, format, file);
    }
}