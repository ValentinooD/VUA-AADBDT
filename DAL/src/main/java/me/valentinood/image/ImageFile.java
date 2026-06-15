package me.valentinood.image;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.security.NoSuchAlgorithmException;

public class ImageFile {
    private static final Logger LOGGER = LoggerFactory.getLogger(ImageFile.class);
    private static final String SAVE_DIRECTORY = "/opt/vua-aadbdt/images/";

    private File file;
    private File src = null;
    private File dst = null;

    public ImageFile(File file) {
        this.file = file;
    }

    public File getFile() {
        return file;
    }

    public File getSource() {
        return src;
    }

    public File getDestination() {
        return dst;
    }

    public boolean isReady() {
        return file.exists() && file.canRead();
    }

    public boolean isSaved() {
        try {
            return new File(SAVE_DIRECTORY + getChecksum(file)).exists();
        } catch (IOException | NoSuchAlgorithmException ex) {
            LOGGER.error("Checking file exists failed {}", file.getAbsolutePath(), ex);
            return false;
        }
    }

    public File save() throws IOException, NoSuchAlgorithmException {
        src = file;
        dst = new File(SAVE_DIRECTORY + getChecksum(src));

        try (FileOutputStream fos = new FileOutputStream(dst)) {
            Files.copy(src.toPath(), fos);
        }

        file = dst;

        LOGGER.info("Saved file from {} to {}", src.getAbsolutePath(), dst.getAbsolutePath());

        return dst;
    }

    public void delete() throws IOException {
        Files.delete(file.toPath());
        LOGGER.info("Deleted file {}", file.toPath());
    }

    private String getChecksum(File target) throws IOException, NoSuchAlgorithmException {
        byte[] data = Files.readAllBytes(target.toPath());
        byte[] hash = java.security.MessageDigest.getInstance("SHA-1").digest(data);
        return java.util.HexFormat.of().formatHex(hash);
    }
}
