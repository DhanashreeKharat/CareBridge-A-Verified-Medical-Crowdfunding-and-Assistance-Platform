package com.carebridge.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.Arrays;

@Service
public class FileStorageService {

    @Value("${carebridge.upload.dir}")
    private String uploadDir;

    private static final String[] DISALLOWED_EXTENSIONS = {
        ".exe", ".bat", ".sh", ".cmd", ".js", ".vbs", ".msi", ".jar", ".com", ".scr"
    };

    public String storeFile(MultipartFile file, String prefix) throws IOException {
        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
        String lowerName = originalFilename.toLowerCase();

        for (String ext : DISALLOWED_EXTENSIONS) {
            if (lowerName.endsWith(ext)) {
                throw new IllegalArgumentException("Security violation: Executable or script files are strictly prohibited!");
            }
        }

        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String fileName = prefix + "_" + System.currentTimeMillis() + "_" + originalFilename.replaceAll("[^a-zA-Z0-9._-]", "_");
        Path filePath = uploadPath.resolve(fileName);

        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
        }

        return fileName;
    }
}
