package com.store.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class FileSaveUtil {

    private static final long MAX_PROFILE_IMAGE_SIZE = 5L * 1024 * 1024;
    private static final Map<String, String> ALLOWED_IMAGE_TYPES = Map.of(
            ".jpg", "image/jpeg",
            ".jpeg", "image/jpeg",
            ".png", "image/png",
            ".gif", "image/gif",
            ".webp", "image/webp"
    );

    private final Path profileImageDirectory = Path.of(
            System.getProperty("user.home"),
            "mini_store_uploads",
            "profile-images"
    );

    public String saveProfileImage(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return null;
        }

        if (file.getSize() > MAX_PROFILE_IMAGE_SIZE) {
            throw new IllegalArgumentException("Profile images must be 5 MB or smaller.");
        }

        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.lastIndexOf('.') >= 0) {
            extension = originalFilename.substring(originalFilename.lastIndexOf('.'))
                    .toLowerCase(Locale.ROOT);
        }

        String expectedContentType = ALLOWED_IMAGE_TYPES.get(extension);
        String contentType = file.getContentType();
        if (expectedContentType == null || contentType == null
                || !expectedContentType.equalsIgnoreCase(contentType)) {
            throw new IllegalArgumentException("Choose a JPG, PNG, GIF, or WebP image.");
        }

        Files.createDirectories(profileImageDirectory);
        String filename = UUID.randomUUID() + extension;
        Path destination = profileImageDirectory.resolve(filename).normalize();
        if (!destination.startsWith(profileImageDirectory.normalize())) {
            throw new IllegalArgumentException("Invalid profile image filename.");
        }

        file.transferTo(destination);
        return "/uploads/profile-images/" + filename;
    }
}
