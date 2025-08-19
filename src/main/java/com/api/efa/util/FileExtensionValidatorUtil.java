package com.api.efa.util;

import org.springframework.http.MediaType;

import java.util.Set;

public class FileExtensionValidatorUtil {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "png", "jpeg", "jpg");

    public static boolean isAllowedExtension(String path) {
        String ext = getFileExtension(path).toLowerCase();
        return ALLOWED_EXTENSIONS.contains(ext);
    }

    public static String getFileExtension(String path) {
        if (path == null || path.lastIndexOf('.') == -1) {
            return "";
        }
        return path.substring(path.lastIndexOf('.') + 1);
    }

    public static MediaType getMediaType(String extension) {
        switch (extension.toLowerCase()) {
            case "pdf":
                return MediaType.APPLICATION_PDF;
//            case "png":
//            case "jpeg":
//            case "jpg":
//                return MediaType.IMAGE_JPEG;
            default:
//                return MediaType.APPLICATION_OCTET_STREAM;
                return MediaType.IMAGE_PNG;
        }
    }
}
