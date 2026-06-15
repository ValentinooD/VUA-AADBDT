package me.valentinood.image;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public enum EnumImageFileFormat {
    PNG("png"),
    JPG("jpg", "jpeg"),
    BMP("bmp");

    private final String[] extensions;

    EnumImageFileFormat(String... extensions) {
        this.extensions = extensions;
    }

    public String[] getExtensions() {
        return extensions;
    }

    public static String[] valuesAsFileExtensions() {
        List<String> list = new ArrayList<>();
        for (EnumImageFileFormat v : values()) {
            Collections.addAll(list, v.extensions);
        }

        return list.toArray(String[]::new);
    }
}
