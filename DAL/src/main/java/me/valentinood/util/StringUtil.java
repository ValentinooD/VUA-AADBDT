package me.valentinood.util;

public final class StringUtil {
    public static int count(String str, String pattern) {
        int count = 0;
        while (str.contains(pattern)) {
            int index = str.indexOf(pattern);
            str = str.substring(index + pattern.length());
            count++;
        }
        return count;
    }

    private StringUtil() {}
}
